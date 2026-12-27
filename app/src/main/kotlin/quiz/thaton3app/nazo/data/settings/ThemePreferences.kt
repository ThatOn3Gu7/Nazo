package quiz.thaton3app.nazo.data.settings

import android.content.Context
import android.content.SharedPreferences

/**
 * Non-sensitive UI preferences: selected light/dark mode, built-in or custom
 * accent palette, launcher presentation, and other Appearance choices.
 */
class ThemePreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("nazo_theme", Context.MODE_PRIVATE)

    var mode: String
        get() = prefs.getString(KEY_MODE, "system") ?: "system"
        set(value) = prefs.edit().putString(KEY_MODE, value).apply()

    var accent: String
        get() = prefs.getString(KEY_ACCENT, "mint") ?: "mint"
        set(value) = prefs.edit().putString(KEY_ACCENT, value).apply()

    /** Encoded six-role custom palettes. Empty means the editor's safe starter palette. */
    var customLightPalette: String
        get() = prefs.getString(KEY_CUSTOM_LIGHT_PALETTE, "") ?: ""
        private set(value) = prefs.edit().putString(KEY_CUSTOM_LIGHT_PALETTE, value).apply()

    var customDarkPalette: String
        get() = prefs.getString(KEY_CUSTOM_DARK_PALETTE, "") ?: ""
        private set(value) = prefs.edit().putString(KEY_CUSTOM_DARK_PALETTE, value).apply()

    /** Saves both variants in one transaction so a process stop cannot split the pair. */
    fun saveCustomPalettes(light: String, dark: String) {
        prefs.edit()
            .putString(KEY_CUSTOM_LIGHT_PALETTE, light)
            .putString(KEY_CUSTOM_DARK_PALETTE, dark)
            .apply()
    }

    /** Which OS-theme variant of the launcher icon is currently applied: "light" | "dark" | "". */
    var appliedLauncherNight: String
        get() = prefs.getString(KEY_LAUNCHER_NIGHT, "") ?: ""
        set(value) = prefs.edit().putString(KEY_LAUNCHER_NIGHT, value).apply()

    /** Whether the launcher icon should follow the device OS dark/light theme. */
    var iconFollowsOsTheme: Boolean
        get() = prefs.getBoolean(KEY_ICON_FOLLOWS_OS, true)
        set(value) = prefs.edit().putBoolean(KEY_ICON_FOLLOWS_OS, value).apply()

    /** Which app icon the user picked ("light" | "dark" | "sakura" | "lantern" | ...).
     *  Only meaningful when [iconFollowsOsTheme] is false. May name a retired
     *  variant after an update — callers should pass it through
     *  `LauncherIconSwitcher.sanitize`. */
    var appIcon: String
        get() = prefs.getString(KEY_APP_ICON, "light") ?: "light"
        set(value) = prefs.edit().putString(KEY_APP_ICON, value).apply()

    /** Whether the bottom navigation bar floats as an elevated pill (true) or is a
     *  solid bar (false). The solid surface may extend behind a gesture handle,
     *  but always stays above tappable three-button system navigation. */
    var floatingNavBar: Boolean
        get() = prefs.getBoolean(KEY_FLOATING_NAV, false)
        set(value) = prefs.edit().putBoolean(KEY_FLOATING_NAV, value).apply()

    /** Which game mode ("QUIZ" | "GUESSING") was last played/selected — pre-selected
     *  on the Home screen when the app launches. */
    var lastMode: String
        get() = prefs.getString(KEY_LAST_MODE, "QUIZ") ?: "QUIZ"
        set(value) = prefs.edit().putString(KEY_LAST_MODE, value).apply()

    /** Guessing-game image reveal style: "blur" or "pixel". */
    var guessRevealStyle: String
        get() = prefs.getString(KEY_GUESS_REVEAL_STYLE, "pixel") ?: "pixel"
        set(value) = prefs.edit().putString(KEY_GUESS_REVEAL_STYLE, value).apply()

    /** Whether the Guessing Game auto-crops each round's mystery image to the
     *  character's face + upper body (vision/PortraitCrop). When off, the
     *  original (un-cropped) image is shown as fetched. */
    var guessAutoCrop: Boolean
        get() = prefs.getBoolean(KEY_GUESS_AUTO_CROP, true)
        set(value) = prefs.edit().putBoolean(KEY_GUESS_AUTO_CROP, value).apply()

    /**
     * Ambient background style variant. The persisted "rain" id renders
     * Sakura Rain; "snow" renders Snowfall; "storm" renders Distant Storm.
     * Existing ids remain compatible with app upgrades and widgets.
     */
    var backgroundStyle: String
        get() = prefs.getString(KEY_BG_STYLE, "shapes") ?: "shapes"
        set(value) = prefs.edit().putString(KEY_BG_STYLE, value).apply()

    /** Equipped level-unlocked profile title, or null for no title. */
    var selectedTitleId: String?
        get() = prefs.getString(KEY_SELECTED_TITLE, null)
        set(value) = prefs.edit().putString(KEY_SELECTED_TITLE, value).apply()

    /**
     * End-of-game celebration preset shown on quiz and guessing completion
     * screens. Stable ids select both the motion and its matching particle art:
     * "none" | "burst" | "festive" | "rain" | "cannons" | "fireworks".
     */
    var celebrationStyle: String
        get() = prefs.getString(KEY_CELEBRATION_STYLE, "burst") ?: "burst"
        set(value) = prefs.edit().putString(KEY_CELEBRATION_STYLE, value).apply()

    /** Tap effect on the Home screen's Generate button: "twinkle" | "meteors". */
    var sparkleStyle: String
        get() = prefs.getString(KEY_SPARKLE_STYLE, "twinkle") ?: "twinkle"
        set(value) = prefs.edit().putString(KEY_SPARKLE_STYLE, value).apply()

    /** Whether tapping anywhere in the app spawns interactive touch ripple bursts. */
    var touchRipples: Boolean
        get() = prefs.getBoolean(KEY_TOUCH_RIPPLES, false)
        set(value) = prefs.edit().putBoolean(KEY_TOUCH_RIPPLES, value).apply()

    private companion object {
        const val KEY_MODE = "theme_mode"
        const val KEY_ACCENT = "theme_accent"
        const val KEY_CUSTOM_LIGHT_PALETTE = "custom_palette_light"
        const val KEY_CUSTOM_DARK_PALETTE = "custom_palette_dark"
        const val KEY_LAUNCHER_NIGHT = "launcher_night"
        const val KEY_ICON_FOLLOWS_OS = "icon_follows_os"
        const val KEY_APP_ICON = "app_icon"
        const val KEY_FLOATING_NAV = "floating_nav"
        const val KEY_LAST_MODE = "last_game_mode"
        const val KEY_GUESS_REVEAL_STYLE = "guess_reveal_style"
        const val KEY_GUESS_AUTO_CROP = "guess_auto_crop"
        const val KEY_BG_STYLE = "background_style"
        const val KEY_SELECTED_TITLE = "selected_profile_title"
        const val KEY_CELEBRATION_STYLE = "celebration_style"
        const val KEY_TOUCH_RIPPLES = "touch_ripples_enabled"
        const val KEY_SPARKLE_STYLE = "generate_sparkle_style"
    }
}
