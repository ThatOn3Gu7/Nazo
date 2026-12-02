package quiz.thaton3app.nazo.data.settings

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import quiz.thaton3app.nazo.challenge.ChallengePackProgressJson
import quiz.thaton3app.nazo.challenge.ChallengePackProgressStore
import quiz.thaton3app.nazo.data.profile.AvatarPayload
import quiz.thaton3app.nazo.data.profile.ProfileImageStore
import quiz.thaton3app.nazo.records.RivalGhostJson
import quiz.thaton3app.nazo.records.RivalGhostStore
import java.io.File
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.LinkedHashSet

/**
 * Serializes the app's user-data SharedPreferences stores into a single portable
 * JSON bundle and writes it to either an SAF [Uri] (manual backup, user-chosen
 * location) or a fixed app-external file (automatic backup).
 *
 * Included stores: quiz stats, profile, theme, saved collections, curated-pack
 * progress, friendly rival ghosts, gentle-return acknowledgement, and AI provider models. API-key ciphertext is deliberately excluded: it is bound
 * to one Android Keystore and is neither portable nor useful in a backup.
 * Restore therefore leaves the destination install's current encrypted keys untouched. Internal
 * update-checker stores are also excluded (not user data).
 *
 * SharedPreferences values are type-tagged on export so they round-trip exactly
 * (Boolean / Int / Long / Float / String / Set<String>). A `content://` gallery
 * profile picture is skipped because that URI is not portable across devices —
 * the username and any emoji/remote-url picture are kept. An owned custom
 * avatar (`file://` into this app's private storage) additionally travels as
 * the bundle's optional `picture` payload (see [AvatarPayload]) so the avatar
 * itself — photo or animation — survives a restore on this or any other
 * device.
 *
 * Bundle versions: 1 = stores only (every backup exported before picture
 * support); 2 = stores plus an optional `picture` object. Restore accepts both
 * and refuses anything else rather than misreading it.
 *
 * Restore is validated in full before a single preference is touched: the
 * bundle must carry a supported `version`, and any store name outside [STORES]
 * is dropped, so a crafted file can never address — or `clear()` — a
 * preferences file that is not part of the backup set. The restore writes
 * commit synchronously (and reports failure) so the caller only reports
 * success after the data is durably applied.
 *
 * Every entry point that reads, writes or parses files runs that work on
 * [Dispatchers.IO], so callers may invoke them from the main thread without
 * freezing the UI. Automatic backups are replaced atomically
 * ([writeFileAtomically]) so a failed write never destroys the last good one.
 */
object BackupRepository {

    /** Store-name allowlist: the only preferences files export/restore may touch. */
    internal val STORES = listOf(
        "nazo_stats",
        "nazo_theme",
        AccessibilityPreferences.PREFS_NAME,
        "nazo_profile",
        "nazo_provider_models",
        // nazo_secure is intentionally not portable: its ciphertext can only
        // be opened by the Android Keystore key that created it.
        "nazo_records",
        "nazo_daily",
        "nazo_sound",
        "nazo_reminders",
        StreakRoutinePreferences.PREFS_NAME,
        GentleReturnPreferences.PREFS_NAME,
        "nazo_qhistory",   // persistent question anti-repeat memory
        "nazo_missed",     // practice deck (missed questions)
        "nazo_collections", // player-saved Home challenge setups
        ChallengePackProgressStore.PREFS_NAME, // curated pack bests and completions
        "nazo_rival_ghosts", // local score-and-time profiles for friendly races
    )
    private const val PROFILE_PICTURE_KEY = "profile_picture_uri"

    /** Bundle format written by [buildJson]. 1 = stores only; 2 = + optional `picture`. */
    private const val SCHEMA_VERSION = 2

    /**
     * One human-readable line of a backup bundle's contents.
     *
     * [entries] is the real number of stored values in that category, counted
     * either from the live SharedPreferences (before an export) or from the
     * parsed bundle (before a restore) — never a hard-coded list.
     */
    data class BackupCategory(
        val store: String,
        val label: String,
        val description: String,
        val entries: Int,
        /**
         * True for stores that hold things the user actually produced (stats,
         * records, profile, practice deck). False for pure preference stores,
         * which exist on a brand-new install and so must not make an otherwise
         * empty backup look like it contains progress.
         */
        val isProgress: Boolean,
    )

    /** Stores that represent earned progress rather than settings. */
    private val PROGRESS_STORES = setOf(
        "nazo_stats", "nazo_records", "nazo_daily", "nazo_qhistory", "nazo_missed",
        "nazo_collections", ChallengePackProgressStore.PREFS_NAME,
        "nazo_rival_ghosts", "nazo_profile",
    )

    private fun labelFor(store: String): Pair<String, String> = when (store) {
        "nazo_stats" -> "Quiz statistics" to "Quizzes, mastery, weekly recaps and totals"
        "nazo_theme" -> "Appearance" to "Theme, built-in or custom palette, profile title and icon"
        AccessibilityPreferences.PREFS_NAME -> "Accessibility" to
            "Home layout, motion, contrast, text size, timer and haptic assists"
        "nazo_profile" -> "Profile" to "Username and avatar"
        "nazo_provider_models" -> "AI providers" to "Selected provider and models"
        "nazo_records" -> "Personal records" to "Best scores, speed, streaks and milestone timeline"
        "nazo_daily" -> "Daily challenge" to "Streak days and daily bonus state"
        "nazo_sound" -> "Sound" to "Audio cue and sound-style preferences"
        "nazo_reminders" -> "Reminders" to "Scheduled practice notifications"
        StreakRoutinePreferences.PREFS_NAME -> "Streak routine" to "Daily, weekly or weekend practice goal"
        GentleReturnPreferences.PREFS_NAME -> "Welcome back" to "Acknowledged return period"
        "nazo_qhistory" -> "Question history" to "Anti-repeat memory of seen questions"
        "nazo_missed" -> "Practice deck" to "Questions you answered incorrectly"
        "nazo_collections" -> "Quiz collections" to "Saved Home challenge setups"
        ChallengePackProgressStore.PREFS_NAME -> "Challenge packs" to
            "Curated pack best scores, mastery and completions"
        "nazo_rival_ghosts" -> "Friendly rivals" to "Local best score-and-time profiles"
        else -> store.removePrefix("nazo_").replaceFirstChar { it.uppercase() } to "App data"
    }

    /**
     * What a manual backup taken right now would contain. Empty stores are left
     * out so the preview never promises data the user does not have.
     *
     * Reads every store (and the avatar file) to count real entries, so it runs
     * on [Dispatchers.IO] like the rest of the file work.
     */
    suspend fun summarizeLocal(context: Context): List<BackupCategory> = withContext(Dispatchers.IO) {
        val stores = buildJson(context).optJSONObject("stores") ?: return@withContext emptyList()
        STORES.mapNotNull { name ->
            val count = stores.optJSONObject(name)?.length() ?: 0
            if (count == 0) return@mapNotNull null
            val (label, description) = labelFor(name)
            BackupCategory(name, label, description, count, name in PROGRESS_STORES)
        }
    }

    /**
     * Parse + validate, then describe the bundle. Null when the file is invalid.
     * Reads and parses on [Dispatchers.IO]; cancellation propagates.
     */
    suspend fun inspectUri(context: Context, uri: Uri): List<BackupCategory>? = try {
        withContext(Dispatchers.IO) {
            val content = context.contentResolver.openInputStream(uri)
                ?.bufferedReader()?.use { it.readText() }
            if (content == null) null else summarizeParsed(parseAndValidate(content))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

    /** Same as [inspectUri] for the on-device automatic backup file. */
    suspend fun inspectPath(context: Context, path: String): List<BackupCategory>? = try {
        withContext(Dispatchers.IO) {
            summarizeParsed(parseAndValidate(File(path).readText(Charsets.UTF_8)))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

    private fun summarizeParsed(
        parsed: ParsedBackup
    ): List<BackupCategory> = parsed.stores.mapNotNull { (name, entry) ->
        if (entry.isEmpty()) return@mapNotNull null
        val (label, description) = labelFor(name)
        BackupCategory(name, label, description, entry.size, name in PROGRESS_STORES)
    }

    fun autoBackupPath(context: Context): String =
        File(context.getExternalFilesDir(null), "Nazo/auto_backup.json").absolutePath

    /**
     * What was actually written, measured during the write itself.
     *
     * Captured here rather than recomputed later so the Last Backup card never
     * has to reopen (or even keep) the file to describe it — which matters for
     * manual backups, whose SAF uri we deliberately do not retain.
     */
    data class BackupReceipt(
        val epoch: Long,
        val sizeBytes: Long,
        val records: Int,
        val categories: List<BackupCategory>,
        val automatic: Boolean,
    )

    /**
     * Writes a manual backup to a user-chosen SAF destination. Reading the
     * stores, serializing and the stream write all run on [Dispatchers.IO].
     * (SAF destinations cannot be replaced atomically — there is no rename
     * primitive across a document provider — so a failed manual export leaves
     * whatever the provider produced and reports the failure.)
     */
    suspend fun exportToUri(context: Context, uri: Uri): BackupReceipt = withContext(Dispatchers.IO) {
        val json = buildJson(context)
        val bytes = json.toString().toByteArray(Charsets.UTF_8)
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(bytes)
        } ?: throw IllegalStateException("Unable to open backup destination")
        receiptFor(json, bytes.size.toLong(), automatic = false)
    }

    /**
     * Writes the automatic backup to the fixed on-device file. Runs on
     * [Dispatchers.IO] and goes through [writeFileAtomically], so an
     * interrupted write can never destroy the previous backup.
     */
    suspend fun exportToPath(context: Context, path: String): BackupReceipt = withContext(Dispatchers.IO) {
        val json = buildJson(context)
        val bytes = json.toString().toByteArray(Charsets.UTF_8)
        val file = File(path)
        file.parentFile?.mkdirs()
        writeFileAtomically(file, bytes)
        receiptFor(json, bytes.size.toLong(), automatic = true)
    }

    /**
     * Replaces [target] with [bytes] only once the new content is fully
     * written: the bytes go to a temp file in the same directory first (flushed
     * to disk) and are moved over the target afterwards. A failed or
     * interrupted write therefore leaves the previous backup untouched — the
     * old direct overwrite could destroy it halfway through. [writeTemp] is
     * injectable so tests can simulate a partway failure.
     */
    internal fun writeFileAtomically(
        target: File,
        bytes: ByteArray,
        writeTemp: (File, ByteArray) -> Unit = { file, data ->
            java.io.FileOutputStream(file).use { out ->
                out.write(data)
                out.fd.sync()
            }
        },
    ) {
        val tmp = File(target.parentFile, target.name + ".tmp")
        try {
            writeTemp(tmp, bytes)
            try {
                Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE)
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
        } finally {
            // A no-op once the move consumed the temp file; cleans up a partial
            // temp after a failure so the directory cannot fill up with them.
            tmp.delete()
        }
    }

    /** Describes an export from the bundle already in hand — no re-read. */
    private fun receiptFor(json: JSONObject, sizeBytes: Long, automatic: Boolean): BackupReceipt {
        val stores = json.optJSONObject("stores")
        val categories = STORES.mapNotNull { name ->
            val count = stores?.optJSONObject(name)?.length() ?: 0
            if (count == 0) return@mapNotNull null
            val (label, description) = labelFor(name)
            BackupCategory(name, label, description, count, name in PROGRESS_STORES)
        }
        return BackupReceipt(
            epoch = System.currentTimeMillis(),
            sizeBytes = sizeBytes,
            records = categories.sumOf { it.entries },
            categories = categories,
            automatic = automatic,
        )
    }

    private fun buildJson(context: Context): JSONObject {
        val root = JSONObject()
        root.put("version", SCHEMA_VERSION)
        root.put("createdAt", System.currentTimeMillis())
        val stores = JSONObject()
        for (name in STORES) {
            val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
            val map = JSONObject()
            for ((k, v) in prefs.all) {
                // Skip gallery content:// profile pictures — not portable.
                if (name == "nazo_profile" && k == PROFILE_PICTURE_KEY &&
                    v is String && v.startsWith("content://")
                ) {
                    continue
                }
                map.put(k, toTagged(v))
            }
            stores.put(name, map)
        }
        root.put("stores", stores)
        // Carry the accepted avatar's BYTES alongside its path when it is one
        // of our own files (emoji/remote values need nothing; a missing or
        // unusable file simply yields no payload and restores as a v1 bundle).
        val picture = AvatarPayload.pictureJsonFor(
            context.getSharedPreferences("nazo_profile", Context.MODE_PRIVATE)
                .getString(PROFILE_PICTURE_KEY, null),
        ) { path -> File(path).readBytes() }
        if (picture != null) root.put("picture", picture)
        return root
    }

    private fun toTagged(v: Any?): JSONObject {
        val o = JSONObject()
        when (v) {
            is String -> {
                o.put("t", "string")
                o.put("v", v)
            }
            is Boolean -> {
                o.put("t", "bool")
                o.put("v", v)
            }
            is Int -> {
                o.put("t", "int")
                o.put("v", v)
            }
            is Long -> {
                o.put("t", "long")
                o.put("v", v)
            }
            is Float -> {
                o.put("t", "float")
                o.put("v", v)
            }
            is Set<*> -> {
                val arr = JSONArray()
                (v as Set<*>).forEach { if (it is String) arr.put(it) }
                o.put("t", "string_set")
                o.put("v", arr)
            }
            else -> {
                o.put("t", "string")
                o.put("v", v?.toString() ?: "")
            }
        }
        return o
    }

    suspend fun importFromUri(context: Context, uri: Uri) {
        // File I/O + synchronous commit below stay off the main thread.
        withContext(Dispatchers.IO) {
            val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: throw IllegalStateException("Unable to read backup file")
            val parsed = parseAndValidate(content)
            applyValidated(context, parsed.stores)
            applyPicture(context, parsed)
        }
    }

    suspend fun importFromPath(context: Context, path: String) {
        withContext(Dispatchers.IO) {
            val file = File(path)
            if (!file.exists()) throw IllegalStateException("No auto-backup file found")
            val parsed = parseAndValidate(file.readText(Charsets.UTF_8))
            applyValidated(context, parsed.stores)
            applyPicture(context, parsed)
        }
    }

    /**
     * Rewrites `profile_picture_uri` after the stores have been restored.
     *
     * With a picture payload the image is written to a NEW local avatar file
     * (see [ProfileImageStore.restoreAvatar]) and the pref points at it — never
     * at the source device's path. Without one (legitimate v1 backups) the
     * restored value is kept only while its file still exists here. Either way
     * the user's gallery original is never touched, and a missing, corrupt or
     * oversized payload just falls back to no picture (the initials avatar).
     * Does nothing unless `nazo_profile` was part of this restore.
     */
    private suspend fun applyPicture(context: Context, parsed: ParsedBackup) {
        val entry = parsed.stores["nazo_profile"] ?: return
        val prefs = context.getSharedPreferences("nazo_profile", Context.MODE_PRIVATE)
        val restoredValue = entry[PROFILE_PICTURE_KEY]?.second as? String
        val newAvatarUri = parsed.picture?.let { payload ->
            ProfileImageStore.restoreAvatar(context, payload).getOrNull()
        }
        val resolved = AvatarPayload.resolveRestoredPictureUri(restoredValue, newAvatarUri) { path ->
            File(path).exists()
        }
        if (!prefs.edit().putString(PROFILE_PICTURE_KEY, resolved).commit()) {
            throw IllegalStateException("Unable to write restored profile picture")
        }
    }

    /** True only if the file is a well-formed Nazo backup bundle. */
    suspend fun validateUri(context: Context, uri: Uri): Boolean {
        return try {
            withContext(Dispatchers.IO) {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: return@withContext false
                parseAndValidate(content)
                true
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun validatePath(context: Context, path: String): Boolean {
        return try {
            withContext(Dispatchers.IO) {
                parseAndValidate(File(path).readText(Charsets.UTF_8))
                true
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    /** A fully validated bundle: the stores to write plus the optional avatar payload. */
    internal data class ParsedBackup(
        val stores: Map<String, Map<String, Pair<String, Any?>>>,
        val picture: AvatarPayload.Payload?,
    )

    /**
     * Parse and fully validate the backup JSON into memory. Throws if the file is
     * malformed or structurally invalid, so [applyValidated] only ever runs on a
     * verified bundle (no partial / corrupting restores).
     *
     * Two hard gates protect preferences that are not part of the backup set:
     * the bundle must declare a supported `version` (1 = stores only, 2 =
     * stores + optional picture — anything else is a future format or a corrupt
     * file, and is refused rather than misread), and store names outside
     * [STORES] are skipped entirely, so they never reach the apply step and can
     * never be addressed or cleared. The picture payload is decoded leniently
     * ([AvatarPayload.decode]): a missing/corrupt/oversized image becomes a
     * null payload and the restore falls back like a v1 bundle — only the
     * bundle's structure is a hard error.
     */
    internal fun parseAndValidate(content: String): ParsedBackup {
        val root = JSONObject(content)
        when (root.optInt("version", -1)) {
            1, 2 -> Unit
            else -> throw IllegalArgumentException("Invalid backup file (unsupported version)")
        }
        val stores = root.optJSONObject("stores")
            ?: throw IllegalArgumentException("Invalid backup file (missing 'stores')")
        val pending = LinkedHashMap<String, MutableMap<String, Pair<String, Any?>>>()
        for (name in stores.keys().asSequence().toList()) {
            if (name !in STORES) continue
            val map = stores.optJSONObject(name)
                ?: throw IllegalArgumentException("Invalid backup file (store '$name')")
            val entry = LinkedHashMap<String, Pair<String, Any?>>()
            for (k in map.keys().asSequence().toList()) {
                val tv = map.optJSONObject(k)
                    ?: throw IllegalArgumentException("Invalid backup file (entry '$k')")
                val t = tv.optString("t")
                val v: Any? = when (t) {
                    "string" -> tv.optString("v", "")
                    "bool" -> tv.optBoolean("v")
                    "int" -> tv.optInt("v")
                    "long" -> tv.optLong("v")
                    "float" -> tv.optDouble("v").toFloat()
                    "string_set" -> {
                        val arr = tv.optJSONArray("v") ?: JSONArray()
                        val set = LinkedHashSet<String>()
                        for (i in 0 until arr.length()) set.add(arr.optString(i))
                        set
                    }
                    else -> throw IllegalArgumentException("Invalid backup file (type '$t')")
                }
                entry[k] = t to v
            }
            if (name == "nazo_stats") validateQuizStatsEntry(entry)
            if (name == GentleReturnPreferences.PREFS_NAME) {
                validateGentleReturnEntry(entry)
            }
            if (name == RivalGhostStore.PREFS_NAME) validateRivalGhostsEntry(entry)
            if (name == ChallengePackProgressStore.PREFS_NAME) {
                validateChallengePackProgressEntry(entry)
            }
            pending[name] = entry
        }
        return ParsedBackup(pending, AvatarPayload.decode(root.optJSONObject("picture")))
    }

    /** A corrupt aggregate must never be committed and crash every stats consumer. */
    private fun validateQuizStatsEntry(entry: Map<String, Pair<String, Any?>>) {
        val tagged = entry[QuizStatsStore.KEY] ?: return
        if (tagged.first != "string" || tagged.second !is String) {
            throw IllegalArgumentException("Invalid backup file (quiz statistics type)")
        }
        try {
            QuizStatsJson.decode(tagged.second as String)
        } catch (e: org.json.JSONException) {
            throw IllegalArgumentException("Invalid backup file (quiz statistics)", e)
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("Invalid backup file (quiz statistics)", e)
        }
    }

    private fun validateGentleReturnEntry(entry: Map<String, Pair<String, Any?>>) {
        val tagged = entry[GentleReturnPreferences.KEY_ACKNOWLEDGED_ACTIVITY_DAY] ?: return
        if (tagged.first != "long" || tagged.second !is Long) {
            throw IllegalArgumentException("Invalid backup file (welcome-back acknowledgement type)")
        }
    }

    private fun validateRivalGhostsEntry(entry: Map<String, Pair<String, Any?>>) {
        val tagged = entry[RivalGhostStore.KEY] ?: return
        if (tagged.first != "string" || tagged.second !is String) {
            throw IllegalArgumentException("Invalid backup file (friendly rivals type)")
        }
        try {
            RivalGhostJson.decode(tagged.second as String)
        } catch (e: org.json.JSONException) {
            throw IllegalArgumentException("Invalid backup file (friendly rivals)", e)
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("Invalid backup file (friendly rivals)", e)
        }
    }

    private fun validateChallengePackProgressEntry(entry: Map<String, Pair<String, Any?>>) {
        val tagged = entry[ChallengePackProgressStore.KEY] ?: return
        if (tagged.first != "string" || tagged.second !is String) {
            throw IllegalArgumentException("Invalid backup file (challenge packs type)")
        }
        try {
            ChallengePackProgressJson.decode(tagged.second as String)
        } catch (e: org.json.JSONException) {
            throw IllegalArgumentException("Invalid backup file (challenge packs)", e)
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("Invalid backup file (challenge packs)", e)
        }
    }

    private fun applyValidated(
        context: Context,
        pending: Map<String, Map<String, Pair<String, Any?>>>,
    ) = applyValidated({ name -> context.getSharedPreferences(name, Context.MODE_PRIVATE) }, pending)

    /**
     * Writes a validated bundle into SharedPreferences. Only names in [STORES]
     * are ever written — the loop follows the allowlist, not the bundle — so
     * even a hand-crafted [pending] map can never touch (or `clear()`) a
     * preferences file outside the backup set. Writes commit synchronously and
     * a failed commit throws, so the caller never reports success for a restore
     * that did not durably land.
     */
    internal fun applyValidated(
        getPrefs: (String) -> SharedPreferences,
        pending: Map<String, Map<String, Pair<String, Any?>>>,
    ) {
        for (name in STORES) {
            val entry = pending[name] ?: continue
            val edit = getPrefs(name).edit()
            edit.clear()
            for ((k, pair) in entry) {
                val (t, v) = pair
                when (t) {
                    "string" -> edit.putString(k, v as String)
                    "bool" -> edit.putBoolean(k, v as Boolean)
                    "int" -> edit.putInt(k, v as Int)
                    "long" -> edit.putLong(k, v as Long)
                    "float" -> edit.putFloat(k, v as Float)
                    "string_set" -> edit.putStringSet(
                        k,
                        (v as? Set<*>)?.mapNotNull { it as? String }?.toSet().orEmpty()
                    )
                }
            }
            if (!edit.commit()) {
                throw IllegalStateException("Unable to write restored store '$name'")
            }
        }
    }
}

/** Bridges a fresh export's measurements into the cached [BackupPrefs.LastBackup]. */
fun BackupRepository.BackupReceipt.toLastBackup(): BackupPrefs.LastBackup =
    BackupPrefs.LastBackup(
        epoch = epoch,
        sizeBytes = sizeBytes,
        records = records,
        categories = categories.map { it.label },
        automatic = automatic,
    )
