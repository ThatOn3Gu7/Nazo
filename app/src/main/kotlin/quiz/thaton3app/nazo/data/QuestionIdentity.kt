package quiz.thaton3app.nazo.data

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.text.Normalizer
import java.util.Locale

/**
 * One deterministic identity policy for local, generated, cached, restored,
 * recently seen, and missed questions.
 *
 * Display-only differences do not create new questions: compatibility forms,
 * case, apostrophes, punctuation, and repeated whitespace are normalized before
 * the franchise and prompt are hashed. The franchise remains part of the input
 * so generic prompts from different anime never suppress each other.
 */
object QuestionIdentity {
    private const val VERSION = "q1"
    private const val LEGACY_VERSION = "legacy-text1"
    private const val HEX = "0123456789abcdef"
    private val apostrophes = Regex("['’`´]")
    private val separators = Regex("[^\\p{L}\\p{N}]+")
    private val supportedKey = Regex("^(q1|legacy-text1):[0-9a-f]{64}$")
    private val digest = MessageDigest.getInstance("SHA-256")

    fun create(anime: String, text: String): String =
        "$VERSION:${sha256(normalize(anime) + "\u001F" + normalize(text))}"

    /** Compatibility key for old history rows that did not retain a franchise. */
    fun legacyTextKey(text: String): String =
        "$LEGACY_VERSION:${sha256(normalize(text))}"

    fun isSupportedKey(value: String): Boolean = supportedKey.matches(value)

    internal fun normalize(value: String): String = Normalizer
        .normalize(value, Normalizer.Form.NFKC)
        .lowercase(Locale.ROOT)
        .replace(apostrophes, "")
        .replace(separators, " ")
        .trim()

    private fun sha256(value: String): String = synchronized(digest) {
        val bytes = digest.digest(value.toByteArray(StandardCharsets.UTF_8))
        buildString(bytes.size * 2) {
            bytes.forEach { byte ->
                val value = byte.toInt() and 0xff
                append(HEX[value ushr 4])
                append(HEX[value and 0x0f])
            }
        }
    }
}
