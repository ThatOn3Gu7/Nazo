package quiz.thaton3app.nazo.data.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GentleReturnPreferencesTest {

    @Test
    fun acknowledgementPersistsLocallyAndCanBeCleared() {
        val sharedPreferences = FakeSharedPreferences()
        val preferences = GentleReturnPreferences(sharedPreferences)

        assertNull(preferences.acknowledgedActivityEpochDay)
        preferences.acknowledgedActivityEpochDay = 20_000L
        assertEquals(
            20_000L,
            GentleReturnPreferences(sharedPreferences).acknowledgedActivityEpochDay,
        )

        preferences.acknowledgedActivityEpochDay = null
        assertNull(GentleReturnPreferences(sharedPreferences).acknowledgedActivityEpochDay)
    }

    @Test
    fun acknowledgementRoundTripsThroughPortableBackupData() {
        assertTrue(GentleReturnPreferences.PREFS_NAME in BackupRepository.STORES)
        val parsed = BackupRepository.parseAndValidate(
            """
                {
                  "version": 2,
                  "stores": {
                    "${GentleReturnPreferences.PREFS_NAME}": {
                      "${GentleReturnPreferences.KEY_ACKNOWLEDGED_ACTIVITY_DAY}": {
                        "t": "long",
                        "v": 20000
                      }
                    }
                  }
                }
            """.trimIndent(),
        )
        val target = FakeSharedPreferences()

        BackupRepository.applyValidated({ target }, parsed.stores)

        assertEquals(20_000L, GentleReturnPreferences(target).acknowledgedActivityEpochDay)
    }

    @Test
    fun backupRejectsAnAcknowledgementWithTheWrongType() {
        val invalid =
            """{"version":2,"stores":{"${GentleReturnPreferences.PREFS_NAME}":{"${GentleReturnPreferences.KEY_ACKNOWLEDGED_ACTIVITY_DAY}":{"t":"string","v":"20000"}}}}"""

        assertThrows(IllegalArgumentException::class.java) {
            BackupRepository.parseAndValidate(invalid)
        }
    }
}
