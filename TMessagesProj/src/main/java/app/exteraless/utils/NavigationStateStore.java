package app.exteraless.utils;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

public final class NavigationStateStore {

    private static final String PREFS_NAME = "telegator_nav_state";

    private static final String KEY_LAST_SCREEN = "last_screen";
    private static final String KEY_LAST_DIALOG_ID = "last_dialog_id";
    private static final String KEY_LAST_TOPIC_ID = "last_topic_id";
    private static final String KEY_RESTORE_PENDING = "restore_pending";

    public static final String SCREEN_NONE = "";
    public static final String SCREEN_CHAT = "chat";
    public static final String SCREEN_EXTERA_SETTINGS = "extera_settings";
    public static final String SCREEN_SETTINGS = "settings";

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private NavigationStateStore() {
    }

    public static final class LastScreen {
        public final String type;
        public final long dialogId;
        public final long topicId;

        LastScreen(String type, long dialogId, long topicId) {
            this.type = type;
            this.dialogId = dialogId;
            this.topicId = topicId;
        }
    }

    public static void saveSharedMediaTab(long dialogId, long topicId, int tabType) {
        if (dialogId == 0 || tabType < 0) {
            return;
        }
        prefs().edit().putInt(tabKey(dialogId, topicId), tabType).apply();
    }

    public static int getSharedMediaTab(long dialogId, long topicId) {
        if (dialogId == 0) {
            return -1;
        }
        return prefs().getInt(tabKey(dialogId, topicId), -1);
    }

    public static void saveSharedMediaScroll(long dialogId, long topicId, int tabType, int position, int topOffset) {
        if (dialogId == 0 || tabType < 0 || position < 0) {
            return;
        }
        String base = scrollKey(dialogId, topicId, tabType);
        prefs().edit()
                .putInt(base + "_pos", position)
                .putInt(base + "_off", topOffset)
                .apply();
    }

    public static int[] getSharedMediaScroll(long dialogId, long topicId, int tabType) {
        if (dialogId == 0 || tabType < 0) {
            return null;
        }
        SharedPreferences p = prefs();
        String base = scrollKey(dialogId, topicId, tabType);
        int pos = p.getInt(base + "_pos", -1);
        if (pos < 0) {
            return null;
        }
        int off = p.getInt(base + "_off", 0);
        return new int[]{pos, off};
    }

    public static void saveLastScreen(String type, long dialogId, long topicId) {
        String safeType = type == null ? SCREEN_NONE : type;
        prefs().edit()
                .putString(KEY_LAST_SCREEN, safeType)
                .putLong(KEY_LAST_DIALOG_ID, dialogId)
                .putLong(KEY_LAST_TOPIC_ID, topicId)
                .putBoolean(KEY_RESTORE_PENDING, false)
                .apply();
    }

    public static LastScreen consumeLastScreenForColdStart() {
        SharedPreferences p = prefs();
        String type = p.getString(KEY_LAST_SCREEN, SCREEN_NONE);
        if (type == null || type.isEmpty()) {
            return null;
        }
        if (p.getBoolean(KEY_RESTORE_PENDING, false)) {
            // Previous restore crashed before settling; clear to avoid boot-loops.
            p.edit()
                    .putString(KEY_LAST_SCREEN, SCREEN_NONE)
                    .putBoolean(KEY_RESTORE_PENDING, false)
                    .apply();
            return null;
        }
        long dialogId = p.getLong(KEY_LAST_DIALOG_ID, 0L);
        long topicId = p.getLong(KEY_LAST_TOPIC_ID, 0L);
        p.edit().putBoolean(KEY_RESTORE_PENDING, true).apply();
        return new LastScreen(type, dialogId, topicId);
    }

    public static void markRestoreCompleted() {
        prefs().edit().putBoolean(KEY_RESTORE_PENDING, false).apply();
    }

    private static String tabKey(long dialogId, long topicId) {
        return "sm_tab_" + dialogId + "_" + topicId;
    }

    private static String scrollKey(long dialogId, long topicId, int tabType) {
        return "sm_scr_" + dialogId + "_" + topicId + "_" + tabType;
    }
}
