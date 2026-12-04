package quiz.thaton3app.nazo

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.NAZO_CHANGELOG

/** End-to-end policy tests for the script Gradle runs before tag release assembly. */
class ReleaseGuardTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, ".github/scripts/validate_release_build.py").isFile }
    private val script = File(repoRoot, ".github/scripts/validate_release_build.py")
    private val notesScript = File(repoRoot, ".github/scripts/gen_release_notes.py")
    private val releaseWorkflow = File(repoRoot, ".github/workflows/build-release.yml")

    @Test
    fun exactVersionTagWithCompleteSigningInputsPasses() {
        val keystore = Files.createTempFile("nazo-release", ".jks").toFile().apply {
            writeBytes(byteArrayOf(1, 2, 3))
        }
        try {
            val result = runGuard(
                tag = "v15.0",
                version = "15.0",
                keystore = keystore,
                credentialsPresent = true,
            )
            assertEquals(result.output, 0, result.code)
        } finally {
            keystore.delete()
        }
    }

    @Test
    fun tagMustBeSupportedAndExactlyMatchVersionName() {
        val keystore = Files.createTempFile("nazo-release", ".jks").toFile().apply { writeText("x") }
        try {
            val mismatch = runGuard("v15.0-beta02", "15.0", keystore, true)
            assertNotEquals(0, mismatch.code)
            assertTrue(mismatch.output.contains("does not match"))

            val malformed = runGuard("vnext", "next", keystore, true)
            assertNotEquals(0, malformed.code)
            assertTrue(malformed.output.contains("not a supported"))
        } finally {
            keystore.delete()
        }
    }

    @Test
    fun officialTagCannotBuildWithoutEverySigningInputAndKeystore() {
        val missingCredentials = runGuard(
            tag = "v15.0",
            version = "15.0",
            keystore = File(repoRoot, "missing-release-key.jks"),
            credentialsPresent = false,
        )

        assertNotEquals(0, missingCredentials.code)
        assertTrue(missingCredentials.output.contains("signing properties"))
        assertTrue(missingCredentials.output.contains("keystore is missing"))
    }

    @Test
    fun unsignedReleaseAssemblyRemainsAvailableForOrdinaryPrChecks() {
        val result = runGuard(
            tag = "arena/branch",
            version = "15.0",
            keystore = File(repoRoot, "missing-release-key.jks"),
            credentialsPresent = false,
            refType = "branch",
        )

        assertEquals(result.output, 0, result.code)
    }

    @Test
    fun stableGitHubNotesAndInAppChangelogUseTheSameHandwrittenPoints() {
        val release = NAZO_CHANGELOG.first()
        assertEquals("15.0", release.version)

        val ledger = File(repoRoot, "RELEASE_NOTES.md").readText()
        val start = "<!--NAZO_RELEASE_${release.version}_START-->"
        val end = "<!--NAZO_RELEASE_${release.version}_END-->"
        val body = ledger.substringAfter(start).substringBefore(end)

        release.changes.forEach { point ->
            assertTrue("GitHub notes are missing: $point", body.contains("- $point"))
        }
    }

    @Test
    fun handwrittenReleaseKeepsRawCommitsInGitHubOnlyDisclosure() {
        val process = ProcessBuilder(
            "python3",
            notesScript.absolutePath,
        )
            .directory(repoRoot)
            .redirectErrorStream(true)
            .apply { environment()["GITHUB_REF_NAME"] = "v15.0" }
            .start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        val code = process.waitFor()

        assertEquals(output, 0, code)
        val curated = output.substringAfter("<!--NAZO_NOTES_START-->")
            .substringBefore("<!--NAZO_NOTES_END-->")
        val disclosure = output.substringAfter("<!--NAZO_NOTES_END-->")
        assertTrue(curated.contains("# Nazo 15.0 — Mastery in Motion"))
        assertFalse(curated.contains("/commit/"))
        assertTrue(disclosure.contains("<details>"))
        assertTrue(disclosure.contains("All commits since the previous official release ("))
        assertTrue(disclosure.contains("https://github.com/ThatOn3Gu7/Nazo/commit/"))
    }

    @Test
    fun releaseWorkflowRangesFromThePreviousOfficialStableTag() {
        val workflow = releaseWorkflow.readText()
        assertTrue(workflow.contains("git tag --list 'v*' --sort=-version:refname"))
        assertTrue(workflow.contains("grep -E '^v[0-9]+\\.[0-9]+(\\.[0-9]+)?$'"))
        assertTrue(workflow.contains("grep -Fxv \"\$GITHUB_REF_NAME\""))
        assertTrue(workflow.contains("git merge-base --is-ancestor \"\$PREV\" HEAD"))
        assertTrue(workflow.contains("git show -s --format='%s' \"\$PREV^{commit}\""))
        assertTrue(workflow.contains("RANGE=\"\$BASE..HEAD\""))
        assertTrue(workflow.contains("gen_release_notes.py \"\$RANGE\" \"\$LABEL\""))
    }

    private fun runGuard(
        tag: String,
        version: String,
        keystore: File,
        credentialsPresent: Boolean,
        refType: String = "tag",
    ): Result {
        val command = mutableListOf(
            "python3",
            script.absolutePath,
            "--version", version,
            "--version-code", "15",
            "--keystore", keystore.absolutePath,
        )
        if (credentialsPresent) command += "--credentials-present"
        val process = ProcessBuilder(command)
            .directory(repoRoot)
            .redirectErrorStream(true)
            .apply {
                environment()["GITHUB_ACTIONS"] = "true"
                environment()["GITHUB_REF_TYPE"] = refType
                environment()["GITHUB_REF_NAME"] = tag
            }
            .start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        return Result(process.waitFor(), output)
    }

    private data class Result(val code: Int, val output: String)
}
