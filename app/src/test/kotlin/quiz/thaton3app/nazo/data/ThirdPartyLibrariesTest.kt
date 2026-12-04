package quiz.thaton3app.nazo.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThirdPartyLibrariesTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "gradle/libs.versions.toml").isFile }

    private fun declaredReleaseModules(): Set<String> {
        val catalog = File(repoRoot, "gradle/libs.versions.toml").readText()
        val build = File(repoRoot, "app/build.gradle.kts").readText()
        val modulesByAccessor = Regex(
            """^([\w-]+)\s*=\s*\{\s*group = "([^"]+)", name = "([^"]+)",?""",
            RegexOption.MULTILINE,
        ).findAll(catalog).associate { match ->
            val (alias, group, artifact) = match.destructured
            alias.replace('-', '.') to "$group:$artifact"
        }
        val catalogModules = Regex("""implementation\(libs\.([\w.]+)\)""")
            .findAll(build)
            .map { match ->
                val accessor = match.groupValues[1]
                requireNotNull(modulesByAccessor[accessor]) {
                    "No module found in the version catalog for $accessor"
                }
            }
        val literalModules = Regex(
            """implementation\("([^":]+:[^":]+)(?::[^"]+)?"\)"""
        ).findAll(build).map { it.groupValues[1] }
        return (catalogModules + literalModules).toSet()
    }

    @Test
    fun `license inventory covers every top level release module`() {
        val declared = declaredReleaseModules()
        val represented = NAZO_LIBRARIES.map(ThirdPartyLibrary::module).toSet()

        assertEquals(
            declared + setOf(
                "org.jetbrains.kotlin:kotlin-stdlib",
                "org.jetbrains.kotlinx:kotlinx-coroutines-android",
            ),
            represented,
        )
        assertFalse(represented.contains("androidx.compose:compose-bom"))
    }

    @Test
    fun `inventory is stable searchable and license complete`() {
        assertEquals(18, NAZO_LIBRARIES.size)
        assertEquals(
            NAZO_LIBRARIES.map(ThirdPartyLibrary::name).sorted(),
            NAZO_LIBRARIES.map(ThirdPartyLibrary::name),
        )
        assertEquals(
            NAZO_LIBRARIES.size,
            NAZO_LIBRARIES.map(ThirdPartyLibrary::name).distinct().size,
        )
        assertEquals(
            NAZO_LIBRARIES.size,
            NAZO_LIBRARIES.map(ThirdPartyLibrary::module).distinct().size,
        )
        assertTrue(NAZO_LIBRARIES.all { it.license == "Apache-2.0" })
        assertTrue(NAZO_LIBRARIES.all { it.url.startsWith("https://") })

        val surfacedModules = NAZO_LIBRARIES.map(ThirdPartyLibrary::name).toSet()
        assertTrue("Coil GIF" in surfacedModules)
        assertTrue("Compose UI Graphics" in surfacedModules)
        assertTrue("Compose UI Tooling Preview" in surfacedModules)
        assertTrue("Lifecycle Runtime Compose" in surfacedModules)
        assertTrue("Media3 Effect" in surfacedModules)
    }

    @Test
    fun `displayed versions follow the dependency declarations`() {
        val versions = NAZO_LIBRARIES.associate { it.name to it.version }

        assertEquals("1.11.0", versions.getValue("Activity Compose"))
        assertEquals("2.7.0", versions.getValue("Coil GIF"))
        assertEquals("BOM 2025.10.01", versions.getValue("Compose UI Graphics"))
        assertEquals("1.3.7", versions.getValue("AndroidX ExifInterface"))
        assertEquals("2.9.2", versions.getValue("Lifecycle Runtime Compose"))
        assertEquals("1.5.1", versions.getValue("Media3 Effect"))
        assertEquals("2.9.1", versions.getValue("WorkManager KTX"))

        val catalog = File(repoRoot, "gradle/libs.versions.toml").readText()
        val build = File(repoRoot, "app/build.gradle.kts").readText()
        assertTrue(catalog.contains("work = \"2.9.1\""))
        assertTrue(catalog.contains("androidx-work-runtime-ktx ="))
        assertTrue(build.contains("implementation(libs.androidx.work.runtime.ktx)"))
        assertFalse(build.contains("androidx.work:work-runtime-ktx:2.9.1"))
    }

    @Test
    fun `license screen searches and displays Maven modules`() {
        val screen = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/LicensesScreen.kt",
        ).readText()

        assertTrue(screen.contains("it.module.contains(q, ignoreCase = true)"))
        assertTrue(screen.contains("text = library.module"))
        assertTrue(screen.contains("Search libraries, modules, licenses"))
    }
}
