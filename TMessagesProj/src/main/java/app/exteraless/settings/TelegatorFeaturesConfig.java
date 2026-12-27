package app.exteraless.settings;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

/**
 * Central configuration for native Telegator Features, Restrictions Bypass,
 * Media & Calls additions, Strict Downloads, and Debug logging.
 */
public final class TelegatorFeaturesConfig {

    private static final String PREFS_NAME = "telegator_features";

    // Media & Downloads
    public static final String KEEP_BACKGROUND_DOWNLOADS = "keep_bg_downloads";
    public static final String ALWAYS_SHOW_DOWNLOAD_MANAGER = "always_show_download_manager";
    public static final String RENAME_FILE_BEFORE_SEND = "rename_file_before_send";
    public static final String STRICT_DOWNLOADS = "strict_downloads";
    public static final String CLEAN_MEDIA_METADATA = "clean_media_metadata";
    public static final String SAVE_FILENAME_DATE = "save_filename_date";
    public static final String MUTE_CAMERA_SHUTTER = "mute_camera_shutter";
    public static final String KEEP_SCREEN_ON_RECORDING = "keep_screen_on_recording";
    public static final String DISABLE_NEXT_MUSIC_AUTOPLAY = "disable_next_music_autoplay";
    public static final String CALL_ROTATION = "call_rotation";
    public static final String DISABLE_CALL_DEBUG_UPLOAD = "disable_call_debug_upload";
    public static final String DISABLE_CALL_RATING = "disable_call_rating";

    // Restrictions Bypass
    public static final String SAVE_ANY_STORY = "save_any_story";
    public static final String AUTO_SAVE_STORIES = "auto_save_stories";
    public static final String DISABLE_FLAG_SECURE = "disable_flag_secure";
    public static final String HIDE_SCREENSHOT_NOTIFICATIONS = "hide_screenshot_notifications";
    public static final String BYPASS_GIF_RESTRICTIONS = "bypass_gif_restrictions";
    public static final String LOCAL_CUSTOM_EMOJI = "local_custom_emoji";
    public static final String LOCAL_REACTIONS = "local_reactions";
    public static final String UNLIMITED_FOLDER_CHATS = "unlimited_folder_chats";
    public static final String LOCAL_FOLDERS = "local_folders";
    public static final String HIDE_SPONSORED_MESSAGES = "hide_sponsored_messages";
    public static final String HIDE_PROXY_SPONSOR_CHAT = "hide_proxy_sponsor_chat";
    public static final String HIDE_BUSINESS_BOT_BANNER = "hide_business_bot_banner";

    // Chats & Messages
    public static final String ONLINE_DOT_IN_CHAT = "online_dot_in_chat";
    public static final String KEEP_DELETED_IN_NOTIFICATIONS = "keep_deleted_in_notifications";
    public static final String NO_FORWARD_LIMIT = "no_forward_limit";
    public static final String HIDE_BOT_BUTTON = "hide_bot_button";
    public static final String ALWAYS_SHOW_SCHEDULE = "always_show_schedule";
    public static final String DISABLE_EMOJI_SUGGESTIONS = "disable_emoji_suggestions";
    public static final String HIDE_STAR_REACTION = "hide_star_reaction";
    public static final String DISABLE_LINK_PREVIEW = "disable_link_preview";

    // Privacy & Safety
    public static final String HIDE_PHONE_IN_PROFILE = "hide_phone_in_profile";
    public static final String CONFIRM_EXTERNAL_LINKS = "confirm_external_links";
    public static final String DISABLE_AUTO_WEB_LOGIN = "disable_auto_web_login";

    // Navigation & Profiles
    public static final String UNREAD_BADGE_ON_BACK = "unread_badge_on_back";
    public static final String MUTUAL_CONTACT_INDICATOR = "mutual_contact_indicator";

    // Debug & Logging
    public static final String LOGS_REDACT = "logs_redact";

    private TelegatorFeaturesConfig() {}

    private static SharedPreferences prefs() {
        Context ctx = ApplicationLoader.applicationContext;
        return ctx == null ? null : ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static boolean defaultValue(String key) {
        return KEEP_DELETED_IN_NOTIFICATIONS.equals(key)
                || LOGS_REDACT.equals(key);
    }

    public static boolean isEnabled(String key) {
        return isEnabled(key, defaultValue(key));
    }

    public static boolean isEnabled(String key, boolean defaultValue) {
        SharedPreferences p = prefs();
        return p == null ? defaultValue : p.getBoolean(key, defaultValue);
    }

    public static void setEnabled(String key, boolean enabled) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putBoolean(key, enabled).apply();
        }
    }

    public static boolean toggle(String key) {
        boolean next = !isEnabled(key);
        setEnabled(key, next);
        return next;
    }
}
