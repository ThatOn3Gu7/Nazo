package quiz.thaton3app.nazo.daily

import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.LinkedHashMap
import java.util.Locale
import quiz.thaton3app.nazo.data.LocalQuestionBank
import quiz.thaton3app.nazo.data.Question

/** Calendar cadence used to derive a reproducible challenge period. */
internal enum class SeededChallengeCadence(val codePrefix: String) {
    DAILY("D"),
    WEEKLY("W"),
}

/** One local-calendar period. Weekly periods always run Monday through Sunday. */
internal data class SeededChallengePeriod(
    val cadence: SeededChallengeCadence,
    val startEpochDay: Long,
    val endEpochDay: Long,
) {
    init {
        require(startEpochDay >= 0L)
        require(endEpochDay >= startEpochDay)
    }

    companion object {
        fun day(epochDay: Long): SeededChallengePeriod {
            require(epochDay >= 0L)
            return SeededChallengePeriod(
                cadence = SeededChallengeCadence.DAILY,
                startEpochDay = epochDay,
                endEpochDay = epochDay,
            )
        }

        fun weekContaining(epochDay: Long): SeededChallengePeriod {
            require(epochDay >= 0L)
            // 1970-01-01 (epoch day 0) was Thursday, three days after Monday.
            val daysSinceMonday = Math.floorMod(epochDay + 3L, 7L)
            val monday = epochDay - daysSinceMonday
            return SeededChallengePeriod(
                cadence = SeededChallengeCadence.WEEKLY,
                startEpochDay = monday,
                endEpochDay = monday + 6L,
            )
        }
    }
}

/** Exact generated deck plus a compact code players and bug reports can compare. */
internal data class SeededChallengeSet(
    val period: SeededChallengePeriod,
    val algorithmVersion: Int,
    val questions: List<Question>,
    val fingerprint: String,
) {
    init {
        require(algorithmVersion >= 0)
    }

    val code: String = buildString {
        append(period.cadence.codePrefix)
        append(algorithmVersion)
        append('-')
        append(period.startEpochDay.toString(36).uppercase(Locale.ROOT))
        append('-')
        append(fingerprint)
    }
}

/**
 * Versioned, provider-independent challenge generation.
 *
 * Questions and options are ranked by SHA-256 of their stable identity plus the
 * calendar period. This avoids dependence on collection order or Kotlin's
 * pseudo-random implementation: the same algorithm version, local bank, and
 * period produce byte-for-byte equivalent decks on every supported device.
 */
internal object SeededChallengeSets {
    const val ALGORITHM_VERSION = 1
    const val WEEKLY_QUESTION_COUNT = DailyLadder.QUESTION_COUNT * 2
    private const val CACHE_LIMIT = 16
    private const val FINGERPRINT_BYTES = 5
    private val codePattern = Regex("^([DW])(\\d+)-([0-9A-Z]+)-([0-9A-F]{10})$")

    private val cache = object : LinkedHashMap<SeededChallengePeriod, SeededChallengeSet>(
        CACHE_LIMIT,
        0.75f,
        true,
    ) {
        override fun removeEldestEntry(
            eldest: MutableMap.MutableEntry<SeededChallengePeriod, SeededChallengeSet>?,
        ): Boolean = size > CACHE_LIMIT
    }

    fun daily(epochDay: Long): SeededChallengeSet = cached(
        period = SeededChallengePeriod.day(epochDay),
        stageMultiplier = 1,
    )

    fun weekly(epochDay: Long): SeededChallengeSet = cached(
        period = SeededChallengePeriod.weekContaining(epochDay),
        stageMultiplier = 2,
    )

    /** Codes a persisted deck without regenerating it; version 0 denotes legacy selection. */
    fun exactDailyCode(
        epochDay: Long,
        questions: List<Question>,
        algorithmVersion: Int,
    ): String = exactCode(
        period = SeededChallengePeriod.day(epochDay),
        questions = questions,
        algorithmVersion = algorithmVersion,
    )

    fun isExactDailyCode(
        code: String,
        epochDay: Long,
        questions: List<Question>,
    ): Boolean {
        val match = codePattern.matchEntire(code) ?: return false
        if (match.groupValues[1] != SeededChallengeCadence.DAILY.codePrefix) return false
        val version = match.groupValues[2].toIntOrNull() ?: return false
        return code == exactDailyCode(epochDay, questions, version)
    }

    /** Test/debug entry point proving authored pool order cannot change a set. */
    internal fun generate(
        period: SeededChallengePeriod,
        stageMultiplier: Int,
        pool: List<Question>,
    ): SeededChallengeSet {
        require(stageMultiplier > 0)
        require(pool.map(Question::identity).distinct().size == pool.size) {
            "Seeded challenge identities must be unique"
        }
        val distinctPool = pool
        val namespace = namespace(period, ALGORITHM_VERSION)
        val selected = mutableListOf<Question>()

        DailyLadder.stages.forEach { stage ->
            val eligible = distinctPool.filter { question ->
                stage.acceptsDifficulty(question.difficulty) &&
                    selected.none { it.identity == question.identity }
            }
            selected += stableOrder(
                items = eligible,
                namespace = namespace + listOf("stage", stage.name),
                key = Question::identity,
            ).take(stage.questionCount * stageMultiplier)
        }

        val targetCount = DailyLadder.QUESTION_COUNT * stageMultiplier
        if (selected.size < targetCount) {
            val remaining = distinctPool.filter { candidate ->
                selected.none { it.identity == candidate.identity }
            }
            selected += stableOrder(
                items = remaining,
                namespace = namespace + "top-up",
                key = Question::identity,
            ).take(targetCount - selected.size)
        }

        check(selected.size == targetCount) {
            "Question pool cannot satisfy the seeded challenge size"
        }
        val orderedQuestions = selected.mapIndexed { index, question ->
            val stableOptions = stableOrder(
                items = question.options,
                namespace = namespace + listOf(
                    "options",
                    index.toString(),
                    question.identity,
                ),
                key = { it },
            )
            question.copy(options = stableOptions).withStableIdentity(question.identity)
        }
        return SeededChallengeSet(
            period = period,
            algorithmVersion = ALGORITHM_VERSION,
            questions = orderedQuestions,
            fingerprint = fingerprint(namespace, orderedQuestions),
        )
    }

    private fun exactCode(
        period: SeededChallengePeriod,
        questions: List<Question>,
        algorithmVersion: Int,
    ): String {
        require(algorithmVersion >= 0)
        val namespace = namespace(period, algorithmVersion)
        return SeededChallengeSet(
            period = period,
            algorithmVersion = algorithmVersion,
            questions = questions,
            fingerprint = fingerprint(namespace, questions),
        ).code
    }

    private fun namespace(
        period: SeededChallengePeriod,
        algorithmVersion: Int,
    ): List<String> = listOf(
        "nazo-seeded-challenge",
        "v$algorithmVersion",
        period.cadence.name,
        period.startEpochDay.toString(),
        period.endEpochDay.toString(),
    )

    @Synchronized
    private fun cached(
        period: SeededChallengePeriod,
        stageMultiplier: Int,
    ): SeededChallengeSet = cache.getOrPut(period) {
        generate(
            period = period,
            stageMultiplier = stageMultiplier,
            pool = LocalQuestionBank.stablePool(),
        )
    }

    private fun <T> stableOrder(
        items: List<T>,
        namespace: List<String>,
        key: (T) -> String,
    ): List<T> = items
        .map { item ->
            val stableKey = key(item)
            RankedValue(
                value = item,
                stableKey = stableKey,
                digest = digest(namespace + stableKey),
            )
        }
        .sortedWith { first, second ->
            compareUnsigned(first.digest, second.digest)
                .takeIf { it != 0 }
                ?: first.stableKey.compareTo(second.stableKey)
        }
        .map { it.value }

    private fun fingerprint(
        namespace: List<String>,
        questions: List<Question>,
    ): String {
        val parts = namespace.toMutableList()
        questions.forEach { question ->
            parts += question.identity
            parts += question.difficulty
            parts += question.correctAnswer
            parts += question.explanation
            parts += question.options
        }
        return digest(parts)
            .take(FINGERPRINT_BYTES)
            .joinToString(separator = "") { byte ->
                "%02X".format(Locale.ROOT, byte.toInt() and 0xFF)
            }
    }

    private fun digest(parts: List<String>): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        parts.forEach { part ->
            val bytes = part.toByteArray(Charsets.UTF_8)
            digest.update(ByteBuffer.allocate(Int.SIZE_BYTES).putInt(bytes.size).array())
            digest.update(bytes)
        }
        return digest.digest()
    }

    private fun compareUnsigned(first: ByteArray, second: ByteArray): Int {
        first.indices.forEach { index ->
            val comparison = (first[index].toInt() and 0xFF)
                .compareTo(second[index].toInt() and 0xFF)
            if (comparison != 0) return comparison
        }
        return first.size.compareTo(second.size)
    }

    private data class RankedValue<T>(
        val value: T,
        val stableKey: String,
        val digest: ByteArray,
    )
}
