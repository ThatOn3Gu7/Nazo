#!/usr/bin/env python3
"""Render Nazo's deterministic procedural sound library.

This is an offline sound-design tool, not a runtime synthesizer.  It combines
physical modelling, modal resonators, FM/additive synthesis, filtered stochastic
excitation, granular particles, synthetic spaces, and cue-specific mastering.
The Android app ships only the resulting mono PCM WAV files, so this richer
rendering work never competes with the UI or reintroduces first-play latency.

Reproduce the committed assets with:

    python -m pip install -r tools/requirements-sound.txt
    python tools/generate_sound_assets.py

No samples, learned models, or third-party audio enter the signal path.  Every
sample is derived from deterministic mathematics and seeded noise.
"""

from __future__ import annotations

import argparse
import hashlib
import math
import wave
from collections.abc import Callable, Iterable
from pathlib import Path

import numpy as np
from numpy.typing import NDArray
from scipy import signal

SAMPLE_RATE = 48_000
ROOT = Path(__file__).resolve().parents[1]
OUTPUT_DIR = ROOT / "app" / "src" / "main" / "res" / "raw"
FloatAudio = NDArray[np.float64]

CUES = (
    "correct",
    "wrong",
    "complete",
    "record",
    "celeb_burst",
    "celeb_festive",
    "celeb_rain",
    "celeb_cannons",
    "celeb_fireworks",
)
THEMES = ("nazo", "pixel", "softwood", "prism")

# Minimum distinct attacks required of each theme's "correct" cue (see
# distinct_attack_count). Most themes keep the energetic six-note flourish,
# but Nazo Signature (the default) deliberately uses a soft two-note legato
# "ding~dong" instead — a rapid multi-note run read as a busy, artificial
# "clank" rather than the warm, rewarding chime a correct answer should be.
MIN_CORRECT_ATTACKS: dict[str, int] = {
    "nazo": 2,
    "pixel": 6,
    "softwood": 6,
    "prism": 6,
}

# Duration is part of each cue's character rather than a shared melody template.
DURATIONS: dict[str, dict[str, float]] = {
    "nazo": {
        "correct": 0.68,
        "wrong": 0.50,
        "complete": 1.12,
        "record": 1.55,
        "celeb_burst": 0.72,
        "celeb_festive": 1.18,
        "celeb_rain": 1.24,
        "celeb_cannons": 1.02,
        "celeb_fireworks": 1.42,
    },
    "pixel": {
        "correct": 0.58,
        "wrong": 0.43,
        "complete": 0.92,
        "record": 1.36,
        "celeb_burst": 0.58,
        "celeb_festive": 0.96,
        "celeb_rain": 1.08,
        "celeb_cannons": 0.86,
        "celeb_fireworks": 1.28,
    },
    "softwood": {
        "correct": 0.65,
        "wrong": 0.46,
        "complete": 1.06,
        "record": 1.42,
        "celeb_burst": 0.68,
        "celeb_festive": 1.14,
        "celeb_rain": 1.20,
        "celeb_cannons": 0.98,
        "celeb_fireworks": 1.22,
    },
    "prism": {
        "correct": 0.76,
        "wrong": 0.58,
        "complete": 1.24,
        "record": 1.72,
        "celeb_burst": 0.78,
        "celeb_festive": 1.28,
        "celeb_rain": 1.34,
        "celeb_cannons": 1.06,
        "celeb_fireworks": 1.58,
    },
}

# Whole-file RMS goals intentionally differ by event. Wrong feedback is gentle;
# rare rewards and celebrations have more weight without winning by peak alone.
TARGET_RMS = {
    "correct": 0.105,
    "wrong": 0.082,
    "complete": 0.112,
    "record": 0.118,
    "celeb_burst": 0.115,
    "celeb_festive": 0.112,
    "celeb_rain": 0.098,
    "celeb_cannons": 0.120,
    "celeb_fireworks": 0.110,
}


def samples(duration: float) -> int:
    return max(1, round(duration * SAMPLE_RATE))


def time_axis(duration: float) -> FloatAudio:
    return np.arange(samples(duration), dtype=np.float64) / SAMPLE_RATE


def blank(duration: float) -> FloatAudio:
    return np.zeros(samples(duration), dtype=np.float64)


def midi(note: float) -> float:
    return 440.0 * 2.0 ** ((note - 69.0) / 12.0)


def add(destination: FloatAudio, source: FloatAudio, start: float = 0.0, gain: float = 1.0) -> None:
    offset = round(start * SAMPLE_RATE)
    if offset >= len(destination) or offset + len(source) <= 0:
        return
    source_start = max(0, -offset)
    target_start = max(0, offset)
    count = min(len(source) - source_start, len(destination) - target_start)
    if count > 0:
        destination[target_start : target_start + count] += source[source_start : source_start + count] * gain


def raised_envelope(
    duration: float,
    attack: float,
    release: float,
    sustain: float = 1.0,
) -> FloatAudio:
    t = time_axis(duration)
    envelope = np.full_like(t, sustain)
    if attack > 0.0:
        attack_progress = np.clip(t / attack, 0.0, 1.0)
        envelope *= np.sin(attack_progress * math.pi / 2.0) ** 2
    if release > 0.0:
        release_progress = np.clip((duration - t) / release, 0.0, 1.0)
        envelope *= np.sin(release_progress * math.pi / 2.0) ** 2
    return envelope


def exp_envelope(duration: float, decay: float, attack: float = 0.0015) -> FloatAudio:
    t = time_axis(duration)
    return np.exp(-t / max(decay, 1e-4)) * raised_envelope(duration, attack, 0.012)


def lowpass(audio: FloatAudio, cutoff: float, order: int = 4) -> FloatAudio:
    cutoff = min(cutoff, SAMPLE_RATE * 0.48)
    return signal.sosfilt(signal.butter(order, cutoff, "lowpass", fs=SAMPLE_RATE, output="sos"), audio)


def highpass(audio: FloatAudio, cutoff: float, order: int = 3) -> FloatAudio:
    cutoff = max(10.0, cutoff)
    return signal.sosfilt(signal.butter(order, cutoff, "highpass", fs=SAMPLE_RATE, output="sos"), audio)


def bandpass(audio: FloatAudio, low: float, high: float, order: int = 3) -> FloatAudio:
    low = max(12.0, low)
    high = min(SAMPLE_RATE * 0.48, max(low + 20.0, high))
    return signal.sosfilt(
        signal.butter(order, (low, high), "bandpass", fs=SAMPLE_RATE, output="sos"),
        audio,
    )


def colored_noise(
    duration: float,
    rng: np.random.Generator,
    low: float = 40.0,
    high: float = 14_000.0,
) -> FloatAudio:
    noise = rng.normal(0.0, 1.0, samples(duration))
    if low > 20.0 and high < SAMPLE_RATE * 0.47:
        noise = bandpass(noise, low, high)
    elif low > 20.0:
        noise = highpass(noise, low)
    elif high < SAMPLE_RATE * 0.47:
        noise = lowpass(noise, high)
    peak = np.max(np.abs(noise)) or 1.0
    return noise / peak


def sine_glide(
    duration: float,
    start_frequency: float,
    end_frequency: float,
    amplitude: float = 1.0,
    attack: float = 0.003,
    release: float = 0.04,
    curve: float = 1.0,
) -> FloatAudio:
    t = time_axis(duration)
    progress = np.clip(t / max(duration, 1e-6), 0.0, 1.0) ** curve
    frequency = start_frequency * (end_frequency / start_frequency) ** progress
    phase = 2.0 * math.pi * np.cumsum(frequency) / SAMPLE_RATE
    return np.sin(phase) * raised_envelope(duration, attack, release) * amplitude


def fm_voice(
    duration: float,
    frequency: float,
    ratio: float,
    index: float,
    index_decay: float,
    amplitude_decay: float,
    pitch_end: float | None = None,
) -> FloatAudio:
    t = time_axis(duration)
    if pitch_end is None:
        instantaneous = np.full_like(t, frequency)
    else:
        progress = np.clip(t / duration, 0.0, 1.0)
        instantaneous = frequency * (pitch_end / frequency) ** progress
    carrier_phase = 2.0 * math.pi * np.cumsum(instantaneous) / SAMPLE_RATE
    modulation = index * np.exp(-t / index_decay) * np.sin(carrier_phase * ratio + 0.31)
    body = np.sin(carrier_phase + modulation)
    return body * exp_envelope(duration, amplitude_decay, attack=0.0018)


def modal_impact(
    duration: float,
    fundamental: float,
    ratios: Iterable[float],
    amplitudes: Iterable[float],
    decays: Iterable[float],
    rng: np.random.Generator,
    hardness: float = 0.45,
    pitch_drop: float = 0.0,
) -> FloatAudio:
    """Physically inspired struck body: resonant modes plus contact excitation."""
    t = time_axis(duration)
    body = np.zeros_like(t)
    drop = 1.0 + pitch_drop * np.exp(-t / 0.018)
    phase_base = 2.0 * math.pi * fundamental * np.cumsum(drop) / SAMPLE_RATE
    for ratio, amplitude, decay in zip(ratios, amplitudes, decays):
        phase = phase_base * ratio + rng.uniform(-0.22, 0.22)
        # High modes die faster, the strongest material cue for natural impacts.
        body += amplitude * np.sin(phase) * np.exp(-t / max(decay, 0.003))

    contact_duration = 0.0012 + (1.0 - hardness) * 0.006
    contact = colored_noise(duration, rng, low=500.0, high=15_000.0)
    contact *= np.exp(-t / contact_duration) * (0.12 + hardness * 0.26)
    low_body = np.sin(phase_base * 0.48) * np.exp(-t / 0.040) * (1.0 - hardness) * 0.16
    return (body + contact + low_body) * raised_envelope(duration, 0.0005, 0.018)


def karplus_pluck(
    duration: float,
    frequency: float,
    rng: np.random.Generator,
    damping: float = 0.996,
    brightness: float = 0.48,
) -> FloatAudio:
    """Fractionally simple digital waveguide for string/bamboo-like attacks."""
    count = samples(duration)
    delay = max(3, round(SAMPLE_RATE / frequency))
    ring = rng.uniform(-1.0, 1.0, delay)
    ring = lowpass(ring, 2_200.0 + brightness * 9_000.0, order=2)
    output = np.zeros(count, dtype=np.float64)
    index = 0
    previous = 0.0
    for sample_index in range(count):
        current = ring[index]
        following = ring[(index + 1) % delay]
        averaged = 0.5 * (current + following)
        filtered = (brightness * averaged + (1.0 - brightness) * previous) * damping
        ring[index] = filtered
        previous = filtered
        output[sample_index] = current
        index = (index + 1) % delay
    return output * raised_envelope(duration, 0.001, 0.025)


def wood_hit(
    duration: float,
    frequency: float,
    rng: np.random.Generator,
    depth: float = 0.5,
) -> FloatAudio:
    ratios = (1.0, 2.73, 5.15, 7.42, 10.8)
    amplitudes = (0.74, 0.22, 0.105, 0.052, 0.022)
    decays = tuple((0.20 - depth * 0.085) / (1.0 + index * 0.55) for index in range(5))
    impact = modal_impact(
        duration,
        frequency,
        ratios,
        amplitudes,
        decays,
        rng,
        hardness=0.26 + depth * 0.22,
        pitch_drop=0.008,
    )
    cavity = sine_glide(duration, frequency * 0.48, frequency * 0.44, 0.20, 0.001, 0.06)
    cavity *= np.exp(-time_axis(duration) / (0.055 + depth * 0.055))
    return lowpass(impact + cavity, 8_500.0)


def glass_hit(
    duration: float,
    frequency: float,
    rng: np.random.Generator,
    frost: float = 0.0,
) -> FloatAudio:
    ratios = (1.0, 2.01, 2.72, 4.08, 5.91, 8.27)
    amplitudes = (0.58, 0.24, 0.16, 0.080, 0.042, 0.022)
    base_decay = 0.34 * (1.0 - frost * 0.58)
    decays = tuple(base_decay / (1.0 + index * 0.25) for index in range(6))
    result = modal_impact(
        duration,
        frequency,
        ratios,
        amplitudes,
        decays,
        rng,
        hardness=0.91 - frost * 0.42,
        pitch_drop=0.001,
    )
    return lowpass(result, 7_000.0 if frost > 0.5 else 15_500.0)


def drum_hit(
    duration: float,
    frequency: float,
    rng: np.random.Generator,
    tightness: float = 0.5,
) -> FloatAudio:
    t = time_axis(duration)
    pitch_end = frequency * (0.54 + tightness * 0.16)
    tone = sine_glide(duration, frequency * (1.8 - tightness * 0.25), pitch_end, 1.0, 0.0008, 0.06, 0.45)
    tone *= np.exp(-t / (0.11 + (1.0 - tightness) * 0.13))
    skin = colored_noise(duration, rng, low=90.0, high=3_500.0)
    skin *= np.exp(-t / (0.016 + tightness * 0.018)) * 0.42
    knock = modal_impact(
        duration,
        frequency * 1.35,
        (1.0, 1.59, 2.14, 2.91),
        (0.42, 0.25, 0.12, 0.06),
        (0.085, 0.055, 0.038, 0.026),
        rng,
        hardness=0.34,
        pitch_drop=0.025,
    )
    return lowpass(tone + skin + knock * 0.35, 8_000.0)


def paper_snap(duration: float, rng: np.random.Generator, weight: float = 0.5) -> FloatAudio:
    t = time_axis(duration)
    crack = colored_noise(duration, rng, low=650.0, high=15_000.0)
    crack *= np.exp(-t / (0.012 + weight * 0.018))
    flap = colored_noise(duration, rng, low=120.0, high=2_800.0)
    flap *= np.exp(-t / (0.045 + weight * 0.055))
    flutter = np.sin(2.0 * math.pi * (27.0 + weight * 11.0) * t) * np.exp(-t / 0.14)
    return (crack * 0.72 + flap * (0.24 + weight * 0.18)) * (1.0 + 0.16 * flutter)


def air_sweep(
    duration: float,
    rng: np.random.Generator,
    rising: bool = True,
    brightness: float = 0.6,
) -> FloatAudio:
    noise = colored_noise(duration, rng, low=120.0, high=15_000.0)
    t = time_axis(duration)
    progress = np.clip(t / duration, 0.0, 1.0)
    gesture = np.sin(math.pi * progress) ** 1.6
    low_band = bandpass(noise, 180.0, 1_300.0)
    high_band = bandpass(noise, 1_200.0, 12_000.0)
    if rising:
        color = low_band * (1.0 - progress) + high_band * progress * brightness
    else:
        color = high_band * (1.0 - progress) * brightness + low_band * progress
    return color * gesture


def sparkle_cluster(
    duration: float,
    rng: np.random.Generator,
    density: int,
    low_frequency: float,
    high_frequency: float,
    decay: float = 0.10,
) -> FloatAudio:
    result = blank(duration)
    for index in range(density):
        start = rng.uniform(0.0, max(0.001, duration - 0.07))
        grain_duration = min(duration - start, rng.uniform(0.045, 0.15))
        frequency = math.exp(rng.uniform(math.log(low_frequency), math.log(high_frequency)))
        grain = glass_hit(grain_duration, frequency, rng, frost=rng.uniform(0.1, 0.65))
        grain *= exp_envelope(grain_duration, decay * rng.uniform(0.65, 1.2), attack=0.0005)
        add(result, grain, start, rng.uniform(0.16, 0.48))
    return result


def rainstick(duration: float, rng: np.random.Generator, wooden: bool = False) -> FloatAudio:
    result = blank(duration)
    count = max(12, round(duration * 28))
    for _ in range(count):
        start = rng.beta(1.3, 1.8) * max(0.001, duration - 0.035)
        grain_duration = rng.uniform(0.020, 0.060)
        if wooden:
            grain = wood_hit(grain_duration, rng.uniform(520.0, 1_450.0), rng, depth=0.25)
        else:
            grain = glass_hit(grain_duration, rng.uniform(1_800.0, 5_200.0), rng, frost=0.45)
        add(result, grain, start, rng.uniform(0.055, 0.20))
    bed = colored_noise(duration, rng, low=700.0 if wooden else 1_800.0, high=9_000.0)
    bed *= raised_envelope(duration, 0.06, 0.18) * 0.035
    return result + bed


def digital_voice(
    duration: float,
    start_frequency: float,
    end_frequency: float,
    rng: np.random.Generator,
    metallic: float = 0.5,
) -> FloatAudio:
    base = fm_voice(
        duration,
        start_frequency,
        ratio=1.5 + metallic * 1.73,
        index=1.0 + metallic * 4.2,
        index_decay=0.025 + metallic * 0.065,
        amplitude_decay=duration * 0.55,
        pitch_end=end_frequency,
    )
    t = time_axis(duration)
    phase = 2.0 * math.pi * np.cumsum(
        np.linspace(start_frequency * 0.5, end_frequency * 0.5, len(t))
    ) / SAMPLE_RATE
    sub = np.sin(phase) * np.exp(-t / (duration * 0.58)) * 0.22
    tick = colored_noise(duration, rng, low=2_200.0, high=14_000.0)
    tick *= np.exp(-t / 0.007) * 0.12
    return base + sub + tick


def bitcrush(audio: FloatAudio, bits: int = 9, hold: int = 2) -> FloatAudio:
    levels = float(2 ** (bits - 1))
    crushed = np.round(np.clip(audio, -1.0, 1.0) * levels) / levels
    if hold > 1:
        indices = np.arange(len(crushed)) // hold * hold
        indices = np.minimum(indices, len(crushed) - 1)
        crushed = crushed[indices]
    return crushed


def crackle(duration: float, rng: np.random.Generator, density: float, bright: bool = True) -> FloatAudio:
    result = blank(duration)
    event_count = rng.poisson(duration * density)
    kernel_duration = 0.018 if bright else 0.032
    for _ in range(event_count):
        start = rng.uniform(0.0, max(0.001, duration - kernel_duration))
        kernel = colored_noise(
            kernel_duration,
            rng,
            low=1_800.0 if bright else 180.0,
            high=15_000.0 if bright else 4_500.0,
        )
        kernel *= exp_envelope(kernel_duration, 0.004 if bright else 0.010, attack=0.0002)
        add(result, kernel, start, rng.uniform(0.08, 0.38))
    return result


def synthetic_space(
    audio: FloatAudio,
    rng: np.random.Generator,
    size: float,
    wet: float,
    dark: float = 0.3,
) -> FloatAudio:
    """Deterministic early reflections plus a short decorrelated convolution tail."""
    if wet <= 0.0:
        return audio
    ir_duration = 0.08 + size * 0.34
    ir = blank(ir_duration)
    ir[0] = 1.0
    for _ in range(10 + round(size * 16)):
        delay = rng.uniform(0.009, ir_duration * 0.78)
        index = min(len(ir) - 1, round(delay * SAMPLE_RATE))
        ir[index] += rng.uniform(-1.0, 1.0) * math.exp(-delay / (0.035 + size * 0.12)) * 0.34
    tail = colored_noise(ir_duration, rng, low=120.0, high=14_000.0 * (1.0 - dark * 0.65))
    tail_time = time_axis(ir_duration)
    tail *= np.exp(-tail_time / (0.035 + size * 0.14)) * (0.028 + size * 0.030)
    ir += tail
    reverberated = signal.fftconvolve(audio, ir, mode="full")[: len(audio)]
    return audio * (1.0 - wet * 0.28) + reverberated * wet


# ---------------------------------------------------------------------------
# Nazo Signature — warm anime-adventure tactility. Physical string, bamboo,
# paper, breath and restrained magical accents change material by event.
# ---------------------------------------------------------------------------


def render_nazo(cue: str, rng: np.random.Generator) -> FloatAudio:
    duration = DURATIONS["nazo"][cue]
    out = blank(duration)

    if cue == "correct":
        # A soft, warm rising fourth ("ding~dong") rather than a fast
        # six-note flourish: two legato plucks, generously overlapped, with
        # no percussive click layer underneath. That click (plus the bright
        # glass sparkle the six-note run used to end on) read as a busy,
        # artificial "clank" rather than a single rewarding chime — closer to
        # the warm, minimal feel of a mobile-app success ding than to an
        # arpeggiated run.
        add(out, karplus_pluck(0.46, midi(74), rng, 0.997, 0.40), 0.000, 0.36)
        add(out, karplus_pluck(0.52, midi(79), rng, 0.997, 0.40), 0.150, 0.42)
        # A very quiet, soft-edged shimmer under the second note's sustain —
        # not a separate hit — gives it a touch of warmth without adding a
        # distinct attack.
        add(out, glass_hit(0.34, midi(91), rng, frost=0.70), 0.160, 0.045)
        out = synthetic_space(out, rng, size=0.30, wet=0.17, dark=0.42)

    elif cue == "wrong":
        add(out, drum_hit(0.40, 108.0, rng, tightness=0.22), 0.000, 0.44)
        add(out, wood_hit(0.31, 184.0, rng, depth=0.82), 0.018, 0.42)
        add(out, sine_glide(0.32, 196.0, 126.0, 0.20, 0.006, 0.08, 0.62), 0.025)
        add(out, air_sweep(0.30, rng, rising=False, brightness=0.22), 0.035, 0.08)
        out = lowpass(out, 6_800.0)

    elif cue == "complete":
        notes = ((0.00, 67), (0.13, 72), (0.28, 76), (0.48, 79))
        for index, (start, note) in enumerate(notes):
            add(out, karplus_pluck(0.43, midi(note), rng, 0.995, 0.46), start, 0.42 + index * 0.055)
            add(out, wood_hit(0.22, midi(note) * 0.72, rng, 0.33), start, 0.13)
        add(out, air_sweep(0.62, rng, rising=True, brightness=0.38), 0.05, 0.07)
        add(out, sparkle_cluster(0.49, rng, 6, 1_900.0, 4_800.0), 0.44, 0.22)
        out = synthetic_space(out, rng, size=0.39, wet=0.18, dark=0.42)

    elif cue == "record":
        add(out, drum_hit(0.60, 84.0, rng, tightness=0.30), 0.000, 0.34)
        add(out, air_sweep(0.74, rng, rising=True, brightness=0.58), 0.02, 0.11)
        chord = ((0.13, 69), (0.25, 76), (0.39, 81), (0.57, 88))
        for index, (start, note) in enumerate(chord):
            add(out, karplus_pluck(0.58, midi(note), rng, 0.996, 0.52), start, 0.33 + index * 0.035)
        add(out, glass_hit(0.78, midi(93), rng, frost=0.14), 0.52, 0.24)
        add(out, sparkle_cluster(0.76, rng, 14, 2_200.0, 7_800.0, 0.13), 0.51, 0.30)
        out = synthetic_space(out, rng, size=0.66, wet=0.24, dark=0.28)

    elif cue == "celeb_burst":
        add(out, paper_snap(0.34, rng, weight=0.72), 0.000, 0.86)
        add(out, drum_hit(0.30, 122.0, rng, tightness=0.62), 0.000, 0.31)
        for start, note in ((0.06, 79), (0.12, 86), (0.20, 91)):
            add(out, karplus_pluck(0.30, midi(note), rng, 0.993, 0.58), start, 0.21)
        add(out, crackle(0.45, rng, 32.0, bright=True), 0.07, 0.23)

    elif cue == "celeb_festive":
        for start, frequency, gain in ((0.00, 102.0, 0.54), (0.22, 126.0, 0.44), (0.43, 92.0, 0.58)):
            add(out, drum_hit(0.42, frequency, rng, tightness=0.48), start, gain)
        for start, note in ((0.11, 76), (0.34, 79), (0.56, 83), (0.69, 88)):
            add(out, glass_hit(0.34, midi(note), rng, frost=0.36), start, 0.19)
        add(out, paper_snap(0.35, rng, weight=0.35), 0.62, 0.34)
        out = synthetic_space(out, rng, size=0.38, wet=0.14, dark=0.44)

    elif cue == "celeb_rain":
        add(out, rainstick(1.08, rng, wooden=False), 0.02, 0.73)
        add(out, air_sweep(0.82, rng, rising=False, brightness=0.48), 0.14, 0.08)
        for start, note in ((0.08, 91), (0.31, 86), (0.57, 81), (0.82, 76)):
            add(out, glass_hit(0.29, midi(note), rng, frost=0.48), start, 0.16)
        out = synthetic_space(out, rng, size=0.51, wet=0.18, dark=0.35)

    elif cue == "celeb_cannons":
        for start, frequency in ((0.00, 92.0), (0.31, 108.0)):
            add(out, drum_hit(0.48, frequency, rng, tightness=0.18), start, 0.58)
            add(out, paper_snap(0.31, rng, weight=0.92), start, 0.53)
            add(out, air_sweep(0.28, rng, rising=True, brightness=0.22), start + 0.02, 0.16)
        add(out, sparkle_cluster(0.42, rng, 7, 1_500.0, 4_200.0), 0.43, 0.20)

    elif cue == "celeb_fireworks":
        add(out, sine_glide(0.48, 310.0, 2_300.0, 0.12, 0.02, 0.04, 0.75), 0.00)
        add(out, air_sweep(0.47, rng, rising=True, brightness=0.74), 0.00, 0.13)
        add(out, paper_snap(0.26, rng, weight=0.42), 0.43, 0.48)
        add(out, crackle(0.66, rng, 58.0, bright=True), 0.44, 0.47)
        add(out, sparkle_cluster(0.72, rng, 16, 2_600.0, 9_000.0, 0.14), 0.46, 0.42)
        out = synthetic_space(out, rng, size=0.72, wet=0.23, dark=0.23)

    return out


# ---------------------------------------------------------------------------
# Neon Circuit — punchy futuristic feedback. FM sidebands, controlled bit depth,
# data ticks, sub pulses and glitch gestures replace generic square-wave bleeps.
# ---------------------------------------------------------------------------


def render_pixel(cue: str, rng: np.random.Generator) -> FloatAudio:
    duration = DURATIONS["pixel"][cue]
    out = blank(duration)

    if cue == "correct":
        pattern = (
            (0.000, 520.0),
            (0.047, 660.0),
            (0.096, 785.0),
            (0.185, 1_045.0),
            (0.238, 990.0),
            (0.296, 1_320.0),
        )
        for index, (start, frequency) in enumerate(pattern):
            voice = fm_voice(0.19, frequency, 2.0, 1.8, 0.020, 0.080)
            add(out, voice, start, 0.20 if index < 3 else 0.25)
        add(out, digital_voice(0.24, 880.0, 1_850.0, rng, metallic=0.48), 0.286, 0.16)
        for start in (0.000, 0.096, 0.185, 0.296):
            tick = colored_noise(0.025, rng, 2_400.0, 13_000.0) * exp_envelope(0.025, 0.005)
            add(out, tick, start, 0.05)
        out = synthetic_space(bitcrush(out, bits=11, hold=1), rng, 0.18, 0.07, 0.12)

    elif cue == "wrong":
        add(out, digital_voice(0.31, 520.0, 118.0, rng, metallic=0.76), 0.000, 0.53)
        add(out, sine_glide(0.33, 188.0, 62.0, 0.32, 0.002, 0.055, 0.48), 0.016)
        glitch = colored_noise(0.20, rng, low=500.0, high=8_500.0)
        gate = (np.sin(2.0 * math.pi * 43.0 * time_axis(0.20)) > 0.34).astype(float)
        add(out, bitcrush(glitch * gate * exp_envelope(0.20, 0.085), 7, 4), 0.03, 0.17)
        out = lowpass(out, 9_500.0)

    elif cue == "complete":
        events = ((0.00, 330.0, 620.0), (0.10, 495.0, 930.0), (0.23, 660.0, 1_320.0))
        for index, (start, low, high) in enumerate(events):
            add(out, digital_voice(0.29, low, high, rng, 0.36 + index * 0.13), start, 0.34)
        add(out, sine_glide(0.51, 74.0, 168.0, 0.36, 0.006, 0.08, 0.72), 0.13)
        add(out, crackle(0.39, rng, 42.0, bright=True), 0.31, 0.13)
        out = synthetic_space(bitcrush(out, 12, 1), rng, 0.22, 0.08, 0.16)

    elif cue == "record":
        add(out, sine_glide(0.62, 48.0, 126.0, 0.62, 0.012, 0.09, 0.60), 0.00)
        add(out, air_sweep(0.74, rng, rising=True, brightness=0.68), 0.02, 0.10)
        for index, (start, frequency) in enumerate(((0.17, 420.0), (0.31, 630.0), (0.48, 945.0))):
            voice = fm_voice(0.52, frequency, 2.414, 4.8, 0.11, 0.29)
            add(out, voice, start, 0.26 + index * 0.035)
        add(out, digital_voice(0.52, 1_200.0, 2_900.0, rng, 0.84), 0.69, 0.25)
        add(out, crackle(0.54, rng, 52.0, True), 0.62, 0.20)
        out = synthetic_space(out, rng, 0.48, 0.16, 0.12)

    elif cue == "celeb_burst":
        add(out, digital_voice(0.25, 95.0, 520.0, rng, 0.82), 0.000, 0.58)
        for index in range(9):
            start = 0.055 + index * 0.027 + rng.uniform(-0.006, 0.006)
            frequency = rng.uniform(850.0, 3_400.0)
            add(out, fm_voice(0.11, frequency, 1.73, 3.1, 0.018, 0.045), start, 0.13)
        add(out, crackle(0.31, rng, 70.0, True), 0.03, 0.25)
        out = bitcrush(out, 9, 2)

    elif cue == "celeb_festive":
        for start, low, high in ((0.00, 240.0, 740.0), (0.19, 310.0, 1_060.0), (0.40, 390.0, 1_560.0)):
            add(out, digital_voice(0.33, low, high, rng, 0.58), start, 0.36)
        ribbon = sine_glide(0.64, 180.0, 2_600.0, 0.16, 0.014, 0.05, 0.76)
        ribbon *= 0.72 + 0.28 * np.sin(2.0 * math.pi * 19.0 * time_axis(0.64))
        add(out, ribbon, 0.08)
        add(out, crackle(0.43, rng, 44.0, True), 0.43, 0.16)

    elif cue == "celeb_rain":
        for index in range(18):
            start = 0.03 + index * 0.047 + rng.uniform(-0.013, 0.013)
            frequency = rng.choice((740.0, 880.0, 1_110.0, 1_480.0, 2_220.0))
            grain = fm_voice(0.12, frequency, 2.0, 1.8, 0.012, 0.050)
            add(out, bitcrush(grain, 9, rng.integers(1, 4)), start, rng.uniform(0.09, 0.23))
        data_bed = colored_noise(0.90, rng, low=1_200.0, high=12_000.0)
        gate = (np.sin(2.0 * math.pi * 31.0 * time_axis(0.90)) > 0.82).astype(float)
        add(out, data_bed * gate, 0.03, 0.045)

    elif cue == "celeb_cannons":
        for start, base in ((0.00, 118.0), (0.27, 148.0)):
            add(out, sine_glide(0.42, base * 3.6, base, 0.52, 0.0008, 0.08, 0.34), start)
            add(out, digital_voice(0.30, base * 8.0, base * 2.0, rng, 0.91), start, 0.52)
            burst = colored_noise(0.17, rng, 220.0, 8_500.0) * exp_envelope(0.17, 0.035)
            add(out, burst, start, 0.31)
        add(out, crackle(0.42, rng, 36.0, True), 0.07, 0.14)
        out = bitcrush(out, 10, 2)

    elif cue == "celeb_fireworks":
        for start, end in ((0.00, 2_100.0), (0.26, 3_100.0)):
            add(out, sine_glide(0.38, 220.0, end, 0.15, 0.02, 0.02, 0.84), start)
            add(out, air_sweep(0.35, rng, True, 0.75), start, 0.08)
        add(out, digital_voice(0.38, 1_400.0, 180.0, rng, 0.94), 0.38, 0.31)
        add(out, digital_voice(0.35, 2_100.0, 260.0, rng, 0.88), 0.66, 0.25)
        add(out, crackle(0.72, rng, 78.0, True), 0.39, 0.42)
        out = synthetic_space(bitcrush(out, 10, 1), rng, 0.43, 0.13, 0.10)

    return out


# ---------------------------------------------------------------------------
# Softwood — warm, deep and organic. Different wooden cavities, mallets, drums,
# bamboo, seed-like grains and dry rooms avoid a single marimba patch.
# ---------------------------------------------------------------------------


def render_softwood(cue: str, rng: np.random.Generator) -> FloatAudio:
    duration = DURATIONS["softwood"][cue]
    out = blank(duration)

    if cue == "correct":
        pattern = ((0.000, 67), (0.060, 71), (0.122, 74), (0.230, 79), (0.292, 76), (0.356, 79))
        for index, (start, note) in enumerate(pattern):
            gain = 0.20 if index < 3 else 0.25
            add(out, wood_hit(0.25, midi(note), rng, depth=0.18), start, gain)
            add(out, karplus_pluck(0.27, midi(note) * 2.0, rng, 0.990, 0.29), start, 0.08)
        add(out, rainstick(0.24, rng, wooden=True), 0.285, 0.055)
        out = synthetic_space(out, rng, 0.14, 0.06, 0.78)

    elif cue == "wrong":
        add(out, wood_hit(0.39, 174.0, rng, depth=0.96), 0.000, 0.61)
        add(out, drum_hit(0.34, 82.0, rng, tightness=0.12), 0.014, 0.29)
        add(out, wood_hit(0.19, 620.0, rng, depth=0.48), 0.012, 0.12)
        add(out, sine_glide(0.30, 148.0, 102.0, 0.12, 0.003, 0.07, 0.58), 0.035)
        out = lowpass(out, 5_200.0)

    elif cue == "complete":
        for index, (start, note) in enumerate(((0.00, 60), (0.15, 67), (0.32, 72), (0.53, 76))):
            add(out, wood_hit(0.38, midi(note), rng, depth=0.30 + index * 0.08), start, 0.42)
        add(out, drum_hit(0.42, 92.0, rng, tightness=0.40), 0.49, 0.27)
        add(out, rainstick(0.36, rng, wooden=True), 0.57, 0.13)
        out = synthetic_space(out, rng, 0.20, 0.09, 0.68)

    elif cue == "record":
        add(out, drum_hit(0.62, 68.0, rng, tightness=0.16), 0.000, 0.50)
        for index, (start, note) in enumerate(((0.10, 55), (0.29, 62), (0.49, 67), (0.72, 74))):
            add(out, wood_hit(0.52, midi(note), rng, depth=0.30), start, 0.34 + index * 0.035)
        add(out, karplus_pluck(0.55, midi(81), rng, 0.995, 0.28), 0.75, 0.25)
        add(out, rainstick(0.55, rng, wooden=True), 0.70, 0.17)
        out = synthetic_space(out, rng, 0.34, 0.12, 0.72)

    elif cue == "celeb_burst":
        add(out, wood_hit(0.31, 176.0, rng, depth=0.72), 0.000, 0.62)
        add(out, paper_snap(0.30, rng, weight=0.60), 0.000, 0.39)
        for index in range(8):
            start = 0.055 + index * 0.035 + rng.uniform(-0.007, 0.008)
            add(out, wood_hit(0.12, rng.uniform(640.0, 1_900.0), rng, 0.18), start, 0.11)

    elif cue == "celeb_festive":
        rhythm = ((0.00, 112.0, 0.50), (0.18, 164.0, 0.30), (0.36, 104.0, 0.48), (0.61, 184.0, 0.32))
        for start, frequency, gain in rhythm:
            add(out, drum_hit(0.38, frequency, rng, tightness=0.52), start, gain)
        for start, note in ((0.10, 72), (0.30, 76), (0.53, 79), (0.78, 84)):
            add(out, wood_hit(0.27, midi(note), rng, depth=0.23), start, 0.22)
        add(out, rainstick(0.38, rng, wooden=True), 0.66, 0.12)

    elif cue == "celeb_rain":
        add(out, rainstick(1.10, rng, wooden=True), 0.01, 0.83)
        for start, frequency in ((0.09, 1_180.0), (0.33, 840.0), (0.58, 620.0), (0.84, 470.0)):
            add(out, wood_hit(0.26, frequency, rng, depth=0.18), start, 0.16)
        out = synthetic_space(out, rng, 0.25, 0.10, 0.75)

    elif cue == "celeb_cannons":
        for start, frequency in ((0.00, 74.0), (0.30, 86.0)):
            add(out, drum_hit(0.53, frequency, rng, tightness=0.10), start, 0.65)
            add(out, wood_hit(0.35, frequency * 2.1, rng, depth=0.94), start, 0.42)
            add(out, colored_noise(0.18, rng, 80.0, 1_400.0) * exp_envelope(0.18, 0.042), start, 0.15)

    elif cue == "celeb_fireworks":
        for start, note in ((0.00, 62), (0.12, 69), (0.25, 74)):
            add(out, karplus_pluck(0.36, midi(note), rng, 0.992, 0.35), start, 0.24)
        add(out, paper_snap(0.29, rng, weight=0.38), 0.37, 0.39)
        add(out, rainstick(0.61, rng, wooden=True), 0.38, 0.33)
        for start, frequency in ((0.44, 1_260.0), (0.57, 1_820.0), (0.75, 2_460.0)):
            add(out, wood_hit(0.23, frequency, rng, depth=0.12), start, 0.15)
        out = synthetic_space(out, rng, 0.37, 0.12, 0.58)

    return out


# ---------------------------------------------------------------------------
# Astral Veil — magical, ambient and mysterious. Frosted glass, inharmonic
# resonances, reverse air, distant sub energy and sparse particles bloom in a
# larger space while ordinary answer feedback remains concise.
# ---------------------------------------------------------------------------


def render_prism(cue: str, rng: np.random.Generator) -> FloatAudio:
    duration = DURATIONS["prism"][cue]
    out = blank(duration)

    if cue == "correct":
        pattern = ((0.000, 79), (0.068, 83), (0.138, 86), (0.258, 91), (0.330, 88), (0.405, 91))
        for index, (start, note) in enumerate(pattern):
            frost = 0.20 if index < 3 else 0.10
            add(out, glass_hit(0.36, midi(note), rng, frost=frost), start, 0.18 if index < 3 else 0.23)
        add(out, sine_glide(0.38, 520.0, 1_680.0, 0.075, 0.018, 0.070, 0.76), 0.105)
        add(out, sparkle_cluster(0.31, rng, 6, 3_000.0, 8_500.0, 0.10), 0.385, 0.12)
        out = synthetic_space(out, rng, 0.61, 0.24, 0.20)

    elif cue == "wrong":
        add(out, glass_hit(0.45, midi(62), rng, frost=0.86), 0.000, 0.44)
        add(out, fm_voice(0.42, 246.0, 2.73, 2.4, 0.055, 0.22, 138.0), 0.025, 0.25)
        add(out, air_sweep(0.36, rng, rising=False, brightness=0.30), 0.06, 0.11)
        out = synthetic_space(lowpass(out, 7_200.0), rng, 0.62, 0.20, 0.56)

    elif cue == "complete":
        chord = ((0.00, 69, 0.34), (0.16, 76, 0.31), (0.34, 81, 0.29), (0.54, 88, 0.26))
        for start, note, gain in chord:
            add(out, glass_hit(0.66, midi(note), rng, frost=0.18), start, gain)
        add(out, air_sweep(0.78, rng, rising=True, brightness=0.50), 0.04, 0.07)
        add(out, sparkle_cluster(0.58, rng, 10, 2_800.0, 8_500.0, 0.16), 0.48, 0.26)
        out = synthetic_space(out, rng, 0.78, 0.29, 0.25)

    elif cue == "record":
        add(out, sine_glide(0.78, 58.0, 118.0, 0.32, 0.020, 0.14, 0.56), 0.000)
        add(out, air_sweep(0.86, rng, rising=True, brightness=0.54), 0.04, 0.12)
        for start, note in ((0.16, 64), (0.37, 71), (0.60, 78), (0.84, 88)):
            add(out, glass_hit(0.76, midi(note), rng, frost=0.10), start, 0.25)
        add(out, fm_voice(0.82, midi(83), 2.414, 4.2, 0.20, 0.52), 0.50, 0.13)
        add(out, sparkle_cluster(0.78, rng, 18, 2_100.0, 10_000.0, 0.18), 0.70, 0.35)
        out = synthetic_space(out, rng, 0.96, 0.34, 0.18)

    elif cue == "celeb_burst":
        add(out, glass_hit(0.44, 1_120.0, rng, frost=0.08), 0.000, 0.39)
        add(out, colored_noise(0.22, rng, 2_200.0, 16_000.0) * exp_envelope(0.22, 0.026), 0.00, 0.25)
        add(out, sparkle_cluster(0.55, rng, 13, 2_400.0, 9_500.0, 0.12), 0.04, 0.44)
        out = synthetic_space(out, rng, 0.62, 0.25, 0.16)

    elif cue == "celeb_festive":
        ribbon = sine_glide(0.82, 220.0, 2_100.0, 0.13, 0.025, 0.07, 0.84)
        ribbon *= 0.70 + 0.30 * np.sin(2.0 * math.pi * 7.5 * time_axis(0.82))
        add(out, ribbon, 0.00)
        add(out, air_sweep(0.78, rng, True, 0.68), 0.00, 0.11)
        for start, note in ((0.14, 74), (0.31, 81), (0.50, 86), (0.72, 93)):
            add(out, glass_hit(0.43, midi(note), rng, frost=0.22), start, 0.21)
        add(out, sparkle_cluster(0.49, rng, 8, 3_000.0, 9_800.0), 0.62, 0.27)
        out = synthetic_space(out, rng, 0.88, 0.30, 0.19)

    elif cue == "celeb_rain":
        add(out, rainstick(1.17, rng, wooden=False), 0.01, 0.76)
        for start, note in ((0.03, 96), (0.24, 91), (0.48, 86), (0.75, 81), (0.98, 76)):
            add(out, glass_hit(0.33, midi(note), rng, frost=0.33), start, 0.17)
        add(out, fm_voice(0.96, 310.0, 2.73, 1.6, 0.18, 0.58, 185.0), 0.18, 0.08)
        out = synthetic_space(out, rng, 0.93, 0.31, 0.28)

    elif cue == "celeb_cannons":
        for start, base in ((0.00, 132.0), (0.33, 166.0)):
            add(out, sine_glide(0.50, base * 2.8, base, 0.32, 0.002, 0.11, 0.36), start)
            add(out, fm_voice(0.46, base * 4.0, 2.414, 5.2, 0.055, 0.20), start, 0.43)
            add(out, glass_hit(0.39, base * 14.0, rng, frost=0.32), start + 0.035, 0.31)
        add(out, sparkle_cluster(0.48, rng, 10, 2_300.0, 7_400.0), 0.45, 0.28)
        out = synthetic_space(out, rng, 0.73, 0.26, 0.25)

    elif cue == "celeb_fireworks":
        for start, end in ((0.00, 2_600.0), (0.31, 3_700.0)):
            add(out, sine_glide(0.47, 260.0, end, 0.11, 0.025, 0.025, 0.87), start)
            add(out, air_sweep(0.43, rng, True, 0.78), start, 0.09)
        add(out, glass_hit(0.61, 1_460.0, rng, frost=0.05), 0.44, 0.28)
        add(out, glass_hit(0.55, 2_180.0, rng, frost=0.04), 0.78, 0.24)
        add(out, crackle(0.84, rng, 46.0, True), 0.46, 0.31)
        add(out, sparkle_cluster(0.91, rng, 21, 2_500.0, 11_000.0, 0.17), 0.47, 0.39)
        out = synthetic_space(out, rng, 1.0, 0.36, 0.12)

    return out


RENDERERS: dict[str, Callable[[str, np.random.Generator], FloatAudio]] = {
    "nazo": render_nazo,
    "pixel": render_pixel,
    "softwood": render_softwood,
    "prism": render_prism,
}


def deterministic_seed(theme: str, cue: str) -> int:
    digest = hashlib.sha256(f"nazo-procedural-v2:{theme}:{cue}".encode()).digest()
    return int.from_bytes(digest[:8], "little")


def master(audio: FloatAudio, cue: str) -> FloatAudio:
    """Phone-speaker-aware finishing without flattening each cue's dynamics."""
    audio = np.nan_to_num(audio.astype(np.float64), copy=False)
    audio -= float(np.mean(audio))
    audio = highpass(audio, 32.0, order=2)
    audio = lowpass(audio, 16_500.0, order=3)

    # A mild compressor: smooth absolute amplitude, then turn down only peaks.
    detector = signal.lfilter([0.012], [1.0, -0.988], np.abs(audio))
    threshold = 0.21
    compression = np.ones_like(audio)
    over = detector > threshold
    compression[over] = (threshold + (detector[over] - threshold) / 3.0) / detector[over]
    audio *= compression

    current_rms = math.sqrt(float(np.mean(audio * audio))) or 1.0
    audio *= TARGET_RMS[cue] / current_rms
    audio = np.tanh(audio * 1.17) / math.tanh(1.17)
    shaped_rms = math.sqrt(float(np.mean(audio * audio))) or 1.0
    audio *= TARGET_RMS[cue] / shaped_rms

    peak = float(np.max(np.abs(audio))) or 1.0
    peak_limit = 0.82 if cue in {"correct", "wrong"} else 0.88
    if peak > peak_limit:
        audio *= peak_limit / peak

    # Guaranteed click-free boundaries while retaining deliberately hard attacks.
    fade_in = min(samples(0.0008), len(audio))
    fade_out = min(samples(0.024), len(audio))
    audio[:fade_in] *= np.sin(np.linspace(0.0, math.pi / 2.0, fade_in)) ** 2
    audio[-fade_out:] *= np.sin(np.linspace(math.pi / 2.0, 0.0, fade_out)) ** 2
    return np.clip(audio, -0.98, 0.98)


def render(theme: str, cue: str) -> FloatAudio:
    rng = np.random.default_rng(deterministic_seed(theme, cue))
    designed = RENDERERS[theme](cue, rng)
    expected = samples(DURATIONS[theme][cue])
    if len(designed) != expected:
        raise ValueError(f"{theme}/{cue}: renderer returned {len(designed)} samples, expected {expected}")
    return master(designed, cue)


def write_wave(path: Path, audio: FloatAudio) -> None:
    pcm = np.round(np.clip(audio, -1.0, 1.0) * 32767.0).astype("<i2")
    with wave.open(str(path), "wb") as destination:
        destination.setnchannels(1)
        destination.setsampwidth(2)
        destination.setframerate(SAMPLE_RATE)
        destination.writeframes(pcm.tobytes())


def spectral_centroid(audio: FloatAudio) -> float:
    spectrum = np.abs(np.fft.rfft(audio * np.hanning(len(audio))))
    frequencies = np.fft.rfftfreq(len(audio), 1.0 / SAMPLE_RATE)
    total = float(np.sum(spectrum)) or 1.0
    return float(np.sum(spectrum * frequencies) / total)


def distinct_attack_count(audio: FloatAudio) -> int:
    """Estimate separated attacks from rises in non-overlapping 5 ms RMS windows."""
    window_size = SAMPLE_RATE // 200
    complete = len(audio) // window_size * window_size
    windows = audio[:complete].reshape(-1, window_size)
    energies = np.sqrt(np.mean(windows * windows, axis=1))
    rises = np.diff(energies)
    if not len(rises):
        return 0
    threshold = float(np.max(rises)) * 0.20
    peaks: list[int] = []
    for index in range(1, len(rises) - 1):
        is_peak = rises[index] >= threshold and rises[index] >= rises[index - 1] and rises[index] > rises[index + 1]
        if is_peak and (not peaks or index - peaks[-1] >= 7):
            peaks.append(index)
    return len(peaks) + 1


def render_library(output_dir: Path) -> list[Path]:
    output_dir.mkdir(parents=True, exist_ok=True)
    rendered: list[Path] = []
    fingerprints: set[str] = set()
    for theme in THEMES:
        for cue in CUES:
            audio = render(theme, cue)
            fingerprint = hashlib.sha256(audio.tobytes()).hexdigest()
            if fingerprint in fingerprints:
                raise ValueError(f"{theme}/{cue} duplicated another rendered cue")
            fingerprints.add(fingerprint)
            path = output_dir / f"sfx_{theme}_{cue}.wav"
            write_wave(path, audio)
            rendered.append(path)
            rms = math.sqrt(float(np.mean(audio * audio)))
            attacks = distinct_attack_count(audio) if cue == "correct" else None
            if attacks is not None and attacks < MIN_CORRECT_ATTACKS[theme]:
                raise ValueError(f"{theme}/{cue} has only {attacks} distinct attacks")
            attack_summary = f" attacks={attacks}" if attacks is not None else ""
            print(
                f"{theme:8} {cue:18} {len(audio) / SAMPLE_RATE:4.2f}s "
                f"rms={rms:0.3f} peak={np.max(np.abs(audio)):0.3f} "
                f"centroid={spectral_centroid(audio):5.0f}Hz{attack_summary}"
            )
    return rendered


def write_auditions(audition_dir: Path) -> list[Path]:
    audition_dir.mkdir(parents=True, exist_ok=True)
    paths: list[Path] = []
    pause = blank(0.30)
    long_pause = blank(0.68)

    for theme in THEMES:
        pieces: list[FloatAudio] = []
        for cue in CUES:
            pieces.extend((render(theme, cue), pause if cue != "record" else long_pause))
        path = audition_dir / f"audition_{theme}.wav"
        write_wave(path, np.concatenate(pieces))
        paths.append(path)

    comparison: list[FloatAudio] = []
    for theme in THEMES:
        for cue in ("correct", "wrong", "complete", "record"):
            comparison.extend((render(theme, cue), pause))
        comparison.append(long_pause)
    path = audition_dir / "audition_all_styles.wav"
    write_wave(path, np.concatenate(comparison))
    paths.append(path)
    return paths


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, default=OUTPUT_DIR)
    parser.add_argument(
        "--audition-dir",
        type=Path,
        help="also write listening reels (not Android resources) to this directory",
    )
    args = parser.parse_args()
    rendered = render_library(args.output)
    if args.audition_dir:
        auditions = write_auditions(args.audition_dir)
        print(f"Wrote {len(auditions)} audition reels to {args.audition_dir}")
    total = sum(path.stat().st_size for path in rendered)
    print(f"Rendered {len(rendered)} procedural cues ({total / 1024:.1f} KiB) to {args.output}")


if __name__ == "__main__":
    main()
