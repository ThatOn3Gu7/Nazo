#!/usr/bin/env python3
"""Render Nazo's original, deterministic sound-effect library.

The app ships the resulting PCM WAV files and never runs this synthesis code on
a player's device.  Keeping the source here makes every asset reproducible and
keeps the complete library free of third-party sample or licence dependencies.
"""

from __future__ import annotations

import argparse
import math
import random
import struct
import wave
from dataclasses import dataclass
from pathlib import Path
from typing import Callable

SAMPLE_RATE = 32_000
ROOT = Path(__file__).resolve().parents[1]
OUTPUT_DIR = ROOT / "app" / "src" / "main" / "res" / "raw"


@dataclass(frozen=True)
class Note:
    midi: int
    start: float
    duration: float
    velocity: float


@dataclass(frozen=True)
class Cue:
    duration: float
    notes: tuple[Note, ...]


CUES: dict[str, Cue] = {
    # The answer pair is deliberately concise. Correct opens into a fifth;
    # wrong settles downward without using an alarm-like buzz.
    "correct": Cue(
        0.39,
        (
            Note(76, 0.000, 0.22, 0.66),
            Note(83, 0.068, 0.30, 0.82),
        ),
    ),
    "wrong": Cue(
        0.44,
        (
            Note(60, 0.000, 0.27, 0.62),
            Note(55, 0.082, 0.34, 0.55),
        ),
    ),
    "complete": Cue(
        0.82,
        (
            Note(72, 0.000, 0.30, 0.52),
            Note(76, 0.085, 0.34, 0.57),
            Note(79, 0.170, 0.39, 0.62),
            Note(84, 0.265, 0.54, 0.78),
        ),
    ),
    "record": Cue(
        1.08,
        (
            Note(79, 0.000, 0.34, 0.48),
            Note(84, 0.095, 0.43, 0.56),
            Note(88, 0.190, 0.52, 0.64),
            Note(91, 0.305, 0.72, 0.78),
            Note(96, 0.430, 0.58, 0.34),
        ),
    ),
    "celeb_burst": Cue(
        0.62,
        (
            Note(72, 0.000, 0.29, 0.56),
            Note(84, 0.022, 0.45, 0.72),
            Note(91, 0.105, 0.46, 0.66),
        ),
    ),
    "celeb_festive": Cue(
        0.84,
        (
            Note(72, 0.000, 0.27, 0.44),
            Note(76, 0.060, 0.30, 0.48),
            Note(79, 0.120, 0.34, 0.53),
            Note(84, 0.180, 0.42, 0.63),
            Note(88, 0.250, 0.56, 0.76),
        ),
    ),
    "celeb_rain": Cue(
        0.88,
        (
            Note(88, 0.000, 0.42, 0.62),
            Note(84, 0.090, 0.44, 0.58),
            Note(81, 0.180, 0.46, 0.54),
            Note(76, 0.270, 0.58, 0.68),
        ),
    ),
    "celeb_cannons": Cue(
        0.84,
        (
            Note(67, 0.000, 0.33, 0.48),
            Note(79, 0.018, 0.39, 0.57),
            Note(72, 0.215, 0.38, 0.54),
            Note(84, 0.235, 0.56, 0.75),
        ),
    ),
    "celeb_fireworks": Cue(
        0.94,
        (
            Note(79, 0.000, 0.30, 0.42),
            Note(83, 0.070, 0.34, 0.48),
            Note(86, 0.140, 0.40, 0.55),
            Note(91, 0.220, 0.54, 0.70),
            Note(95, 0.315, 0.58, 0.66),
        ),
    ),
}


def midi_frequency(midi: int) -> float:
    return 440.0 * 2.0 ** ((midi - 69) / 12.0)


def smoothstep(value: float) -> float:
    value = max(0.0, min(1.0, value))
    return value * value * (3.0 - 2.0 * value)


def mix_note(buffer: list[float], note: Note, renderer: Callable[..., list[float]], seed: int) -> None:
    rendered = renderer(
        midi_frequency(note.midi),
        note.duration,
        note.velocity,
        random.Random(seed),
    )
    offset = round(note.start * SAMPLE_RATE)
    available = min(len(rendered), len(buffer) - offset)
    for index in range(max(0, available)):
        buffer[offset + index] += rendered[index]


def signature_note(frequency: float, duration: float, velocity: float, rng: random.Random) -> list[float]:
    """A close, tactile string pluck with a very small crystal highlight."""
    count = round(duration * SAMPLE_RATE)
    period = max(2, round(SAMPLE_RATE / frequency))
    ring = [(rng.random() * 2.0 - 1.0) for _ in range(period)]
    ring_index = 0
    phase = 0.0
    output = [0.0] * count
    previous_noise = 0.0

    for index in range(count):
        time = index / SAMPLE_RATE
        attack = smoothstep(time / 0.0035)
        release = smoothstep((duration - time) / 0.035)
        pitch = frequency * (1.0 + 0.010 * math.exp(-time / 0.014))
        phase += 2.0 * math.pi * pitch / SAMPLE_RATE

        pluck = ring[ring_index]
        following = ring[(ring_index + 1) % period]
        ring[ring_index] = 0.4990 * (pluck + following)
        ring_index = (ring_index + 1) % period

        body = (
            math.sin(phase) * math.exp(-time / (duration * 0.52))
            + 0.28 * math.sin(2.0 * phase + 0.18) * math.exp(-time / (duration * 0.29))
            + 0.10 * math.sin(3.0 * phase + 0.44) * math.exp(-time / (duration * 0.20))
        )
        crystal = 0.085 * math.sin(4.01 * phase + 0.30) * math.exp(-time / 0.105)
        noise = rng.random() * 2.0 - 1.0
        click = (noise - previous_noise) * math.exp(-time / 0.008)
        previous_noise = noise
        output[index] = velocity * attack * release * (
            0.43 * pluck + 0.43 * body + crystal + 0.025 * click
        )
    return output


def softwood_note(frequency: float, duration: float, velocity: float, rng: random.Random) -> list[float]:
    """A felted wood/mallet model built from short, damped body modes."""
    count = round(duration * SAMPLE_RATE)
    phase = 0.0
    output = [0.0] * count
    low_noise = 0.0
    ratios = (1.0, 1.97, 3.06, 4.18)
    amplitudes = (0.72, 0.22, 0.10, 0.045)
    decays = (0.125, 0.072, 0.048, 0.034)

    for index in range(count):
        time = index / SAMPLE_RATE
        attack = smoothstep(time / 0.0018)
        release = smoothstep((duration - time) / 0.026)
        phase += 2.0 * math.pi * frequency / SAMPLE_RATE
        body = sum(
            amplitude * math.sin(phase * ratio + ratio * 0.17) * math.exp(-time / decay)
            for ratio, amplitude, decay in zip(ratios, amplitudes, decays)
        )
        noise = rng.random() * 2.0 - 1.0
        low_noise += 0.22 * (noise - low_noise)
        felt = low_noise * math.exp(-time / 0.010)
        warm_knock = math.sin(phase * 0.50) * math.exp(-time / 0.045)
        output[index] = velocity * attack * release * (0.78 * body + 0.12 * felt + 0.10 * warm_knock)
    return output


def triangle(phase: float, frequency: float, harmonics: int = 7) -> float:
    value = 0.0
    sign = 1.0
    for number in range(1, harmonics * 2, 2):
        if number * frequency >= SAMPLE_RATE * 0.47:
            break
        value += sign * math.sin(number * phase) / (number * number)
        sign *= -1.0
    return value * (8.0 / (math.pi * math.pi))


def pixel_note(frequency: float, duration: float, velocity: float, rng: random.Random) -> list[float]:
    """A rounded, band-limited retro voice without the old square-wave rasp."""
    count = round(duration * SAMPLE_RATE)
    phase = 0.0
    sub_phase = 0.0
    output = [0.0] * count

    for index in range(count):
        time = index / SAMPLE_RATE
        attack = smoothstep(time / 0.0025)
        release = smoothstep((duration - time) / 0.030)
        hold = math.exp(-time / (duration * 0.72))
        pitch = frequency * (1.0 + 0.018 * math.exp(-time / 0.018))
        phase += 2.0 * math.pi * pitch / SAMPLE_RATE
        sub_phase += math.pi * pitch / SAMPLE_RATE
        bright = triangle(phase, pitch, harmonics=5)
        sub = math.sin(sub_phase)
        tiny_tick = (1.0 if index % 12 < 6 else -1.0) * math.exp(-time / 0.006)
        raw = attack * release * hold * (0.78 * bright + 0.16 * sub + 0.022 * tiny_tick)
        # Very light amplitude quantisation supplies pixel texture without alias-heavy distortion.
        output[index] = velocity * round(raw * 192.0) / 192.0
    return output


def prism_note(frequency: float, duration: float, velocity: float, rng: random.Random) -> list[float]:
    """A clean glass voice using struck, gently inharmonic resonant modes."""
    count = round(duration * SAMPLE_RATE)
    output = [0.0] * count
    ratios = (1.0, 2.01, 2.73, 4.07, 5.91)
    amplitudes = (0.60, 0.24, 0.16, 0.075, 0.040)
    decay_scale = (0.88, 0.61, 0.43, 0.29, 0.20)
    phases = [rng.random() * 0.4 for _ in ratios]

    for index in range(count):
        time = index / SAMPLE_RATE
        attack = smoothstep(time / 0.0028)
        release = smoothstep((duration - time) / 0.055)
        body = 0.0
        for ratio, amplitude, scale, phase_offset in zip(ratios, amplitudes, decay_scale, phases):
            body += amplitude * math.sin(
                2.0 * math.pi * frequency * ratio * time + phase_offset
            ) * math.exp(-time / max(0.035, duration * scale))
        shine = 0.025 * math.sin(2.0 * math.pi * (frequency * 7.03) * time) * math.exp(-time / 0.075)
        output[index] = velocity * attack * release * (body + shine)
    return output


THEMES: dict[str, Callable[..., list[float]]] = {
    "nazo": signature_note,
    "pixel": pixel_note,
    "softwood": softwood_note,
    "prism": prism_note,
}


def add_noise_burst(
    buffer: list[float],
    start: float,
    duration: float,
    amplitude: float,
    seed: int,
    bright: bool = False,
) -> None:
    rng = random.Random(seed)
    offset = round(start * SAMPLE_RATE)
    count = min(round(duration * SAMPLE_RATE), len(buffer) - offset)
    low = 0.0
    previous = 0.0
    for index in range(max(0, count)):
        time = index / SAMPLE_RATE
        noise = rng.random() * 2.0 - 1.0
        low += 0.12 * (noise - low)
        colored = (noise - previous) * 0.50 if bright else low
        previous = noise
        envelope = smoothstep(time / 0.002) * math.exp(-time / max(0.008, duration * 0.23))
        buffer[offset + index] += colored * envelope * amplitude


def add_sine_sweep(
    buffer: list[float],
    start: float,
    duration: float,
    start_frequency: float,
    end_frequency: float,
    amplitude: float,
) -> None:
    offset = round(start * SAMPLE_RATE)
    count = min(round(duration * SAMPLE_RATE), len(buffer) - offset)
    phase = 0.0
    for index in range(max(0, count)):
        progress = index / max(1, count - 1)
        frequency = start_frequency * (end_frequency / start_frequency) ** progress
        phase += 2.0 * math.pi * frequency / SAMPLE_RATE
        envelope = smoothstep(progress / 0.10) * smoothstep((1.0 - progress) / 0.28)
        buffer[offset + index] += math.sin(phase) * envelope * amplitude


def apply_room(buffer: list[float], theme: str) -> list[float]:
    """Small early reflections add depth while answer cues remain immediate."""
    taps = {
        "nazo": ((0.021, 0.090), (0.037, 0.055), (0.061, 0.025)),
        "softwood": ((0.016, 0.040), (0.031, 0.022)),
        "pixel": ((0.026, 0.028),),
        "prism": ((0.029, 0.085), (0.053, 0.052), (0.083, 0.026)),
    }[theme]
    dry = buffer[:]
    for delay, gain in taps:
        offset = round(delay * SAMPLE_RATE)
        for index in range(offset, len(buffer)):
            buffer[index] += dry[index - offset] * gain
    return buffer


def render(theme: str, cue_name: str, cue: Cue) -> list[float]:
    buffer = [0.0] * round(cue.duration * SAMPLE_RATE)
    renderer = THEMES[theme]
    theme_index = tuple(THEMES).index(theme)
    cue_index = tuple(CUES).index(cue_name)
    base_seed = 10_000 + theme_index * 1_000 + cue_index * 100

    for index, note in enumerate(cue.notes):
        mix_note(buffer, note, renderer, base_seed + index)

    # Event-specific foley makes each interaction more than a recycled melody.
    if cue_name == "wrong":
        add_sine_sweep(buffer, 0.020, 0.235, 145.0, 92.0, 0.045)
        add_noise_burst(buffer, 0.000, 0.065, 0.025, base_seed + 51)
    elif cue_name == "record":
        add_noise_burst(buffer, 0.305, 0.180, 0.035, base_seed + 52, bright=True)
    elif cue_name == "celeb_burst":
        add_noise_burst(buffer, 0.000, 0.130, 0.080, base_seed + 53, bright=True)
    elif cue_name == "celeb_festive":
        for index in range(5):
            add_noise_burst(buffer, index * 0.060, 0.042, 0.018, base_seed + 60 + index)
    elif cue_name == "celeb_rain":
        for index in range(6):
            add_noise_burst(buffer, 0.020 + index * 0.052, 0.035, 0.012, base_seed + 70 + index, bright=True)
    elif cue_name == "celeb_cannons":
        add_sine_sweep(buffer, 0.000, 0.145, 105.0, 55.0, 0.090)
        add_noise_burst(buffer, 0.000, 0.120, 0.075, base_seed + 81)
        add_sine_sweep(buffer, 0.215, 0.145, 118.0, 62.0, 0.085)
        add_noise_burst(buffer, 0.215, 0.120, 0.070, base_seed + 82)
    elif cue_name == "celeb_fireworks":
        add_sine_sweep(buffer, 0.020, 0.275, 310.0, 1_460.0, 0.042)
        add_noise_burst(buffer, 0.300, 0.210, 0.055, base_seed + 91, bright=True)

    apply_room(buffer, theme)

    # Remove tiny DC offsets, use a gentle mastering curve, then match peaks so
    # no selectable pack wins merely by being louder.
    mean = sum(buffer) / len(buffer)
    mastered = [math.tanh((sample - mean) * 1.18) / math.tanh(1.18) for sample in buffer]
    peak = max(abs(sample) for sample in mastered) or 1.0
    target_peak = 0.68 if cue_name in {"correct", "wrong"} else 0.74
    # Sustained glass and pixel partials carry more perceived energy than a
    # tactile pluck at the same numerical peak, so trim them before export.
    theme_trim = {"nazo": 1.0, "softwood": 1.0, "pixel": 0.82, "prism": 0.86}[theme]
    scale = target_peak * theme_trim / peak
    fade_count = round(0.018 * SAMPLE_RATE)
    for index in range(len(mastered)):
        fade = 1.0
        if index >= len(mastered) - fade_count:
            fade = smoothstep((len(mastered) - 1 - index) / max(1, fade_count - 1))
        mastered[index] *= scale * fade
    return mastered


def write_wave(path: Path, samples: list[float]) -> None:
    pcm = bytearray()
    for sample in samples:
        value = round(max(-1.0, min(1.0, sample)) * 32767.0)
        pcm.extend(struct.pack("<h", value))
    with wave.open(str(path), "wb") as destination:
        destination.setnchannels(1)
        destination.setsampwidth(2)
        destination.setframerate(SAMPLE_RATE)
        destination.writeframes(pcm)


def render_library(output_dir: Path) -> list[Path]:
    output_dir.mkdir(parents=True, exist_ok=True)
    rendered: list[Path] = []
    for theme in THEMES:
        for cue_name, cue in CUES.items():
            path = output_dir / f"sfx_{theme}_{cue_name}.wav"
            write_wave(path, render(theme, cue_name, cue))
            rendered.append(path)
    return rendered


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, default=OUTPUT_DIR)
    args = parser.parse_args()
    rendered = render_library(args.output)
    total = sum(path.stat().st_size for path in rendered)
    print(f"Rendered {len(rendered)} original cues to {args.output} ({total / 1024:.1f} KiB)")


if __name__ == "__main__":
    main()
