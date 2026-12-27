package app.exteraless.contacts;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Paint;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.Emoji;
import org.telegram.messenger.FileLog;
import org.telegram.ui.Components.AnimatedEmojiSpan;

/**
 * Local-only custom emoji support for contact names.
 * - Legacy single badge: stored under "u_<userId>" (long documentId)
 * - Inline multi-emoji for first & last name: stored under "inline_<userId>" (JSON)
 * Plain fallback emoji text is saved to Telegram's server; custom emoji spans stay local.
 */
public final class ContactCustomEmoji {

    private static final String PREFS_NAME = "contact_custom_emojis";
    private static final String KEY_PREFIX = "u_";
    private static final String INLINE_PREFIX = "inline_";

    private ContactCustomEmoji() {}

    private static SharedPreferences prefs() {
        Context ctx = ApplicationLoader.applicationContext;
        return ctx == null ? null : ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static Long get(long userId) {
        if (userId == 0) {
            return null;
        }
        SharedPreferences p = prefs();
        if (p == null) {
            return null;
        }
        long id = p.getLong(KEY_PREFIX + userId, 0L);
        return id != 0L ? id : null;
    }

    public static void set(long userId, long documentId) {
        if (userId == 0) {
            return;
        }
        SharedPreferences p = prefs();
        if (p == null) {
            return;
        }
        if (documentId == 0L) {
            p.edit().remove(KEY_PREFIX + userId).apply();
        } else {
            p.edit().putLong(KEY_PREFIX + userId, documentId).apply();
        }
    }

    public static void clear(long userId) {
        set(userId, 0L);
    }

    public static boolean hasInline(long userId) {
        if (userId == 0) {
            return false;
        }
        SharedPreferences p = prefs();
        return p != null && p.contains(INLINE_PREFIX + userId);
    }

    private static JSONArray extractSpansJson(CharSequence text) {
        JSONArray arr = new JSONArray();
        if (!(text instanceof Spanned)) {
            return arr;
        }
        Spanned sp = (Spanned) text;
        AnimatedEmojiSpan[] spans = sp.getSpans(0, sp.length(), AnimatedEmojiSpan.class);
        if (spans == null || spans.length == 0) {
            return arr;
        }
        for (AnimatedEmojiSpan span : spans) {
            if (span == null) {
                continue;
            }
            int start = sp.getSpanStart(span);
            int end = sp.getSpanEnd(span);
            long docId = span.getDocumentId();
            if (start >= 0 && end > start && docId != 0L) {
                JSONArray entry = new JSONArray();
                entry.put(start);
                entry.put(end - start);
                entry.put(docId);
                arr.put(entry);
            }
        }
        return arr;
    }

    public static void saveInlineNames(long userId, CharSequence first, CharSequence last) {
        if (userId == 0) {
            return;
        }
        SharedPreferences p = prefs();
        if (p == null) {
            return;
        }
        JSONArray fe = extractSpansJson(first);
        JSONArray le = extractSpansJson(last);
        if (fe.length() == 0 && le.length() == 0) {
            p.edit().remove(INLINE_PREFIX + userId).apply();
            return;
        }
        try {
            JSONObject obj = new JSONObject();
            obj.put("f", first != null ? first.toString() : "");
            obj.put("fe", fe);
            obj.put("l", last != null ? last.toString() : "");
            obj.put("le", le);
            // Clear legacy single badge so inline emojis don't duplicate
            p.edit()
                    .putString(INLINE_PREFIX + userId, obj.toString())
                    .remove(KEY_PREFIX + userId)
                    .apply();
        } catch (Exception e) {
            FileLog.e("ContactCustomEmoji.saveInlineNames", e);
        }
    }

    private static void applySpanArray(SpannableStringBuilder sb, int baseOffset, JSONArray arr, Paint.FontMetricsInt fm) {
        if (arr == null || arr.length() == 0) {
            return;
        }
        int totalLen = sb.length();
        for (int i = 0; i < arr.length(); i++) {
            JSONArray e = arr.optJSONArray(i);
            if (e == null || e.length() < 3) {
                continue;
            }
            int start = baseOffset + e.optInt(0, -1);
            int len = e.optInt(1, 0);
            long docId = e.optLong(2, 0L);
            int end = start + len;
            if (start < 0 || len <= 0 || end > totalLen || docId == 0L) {
                continue;
            }
            Emoji.EmojiSpan[] old = sb.getSpans(start, end, Emoji.EmojiSpan.class);
            if (old != null) {
                for (Emoji.EmojiSpan o : old) {
                    sb.removeSpan(o);
                }
            }
            AnimatedEmojiSpan[] oldA = sb.getSpans(start, end, AnimatedEmojiSpan.class);
            if (oldA != null) {
                for (AnimatedEmojiSpan o : oldA) {
                    sb.removeSpan(o);
                }
            }
            sb.setSpan(new AnimatedEmojiSpan(docId, fm), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    public static CharSequence applyToField(long userId, boolean isLastName, CharSequence text, Paint.FontMetricsInt fm) {
        if (userId == 0 || TextUtils.isEmpty(text)) {
            return text;
        }
        SharedPreferences p = prefs();
        if (p == null) {
            return text;
        }
        String raw = p.getString(INLINE_PREFIX + userId, null);
        if (TextUtils.isEmpty(raw)) {
            return text;
        }
        try {
            JSONObject obj = new JSONObject(raw);
            String saved = obj.optString(isLastName ? "l" : "f", "");
            JSONArray spans = obj.optJSONArray(isLastName ? "le" : "fe");
            if (spans == null || spans.length() == 0 || !saved.equals(text.toString())) {
                return text;
            }
            SpannableStringBuilder sb = new SpannableStringBuilder(text);
            applySpanArray(sb, 0, spans, fm);
            return sb;
        } catch (Exception e) {
            FileLog.e("ContactCustomEmoji.applyToField", e);
            return text;
        }
    }

    public static CharSequence applyToDisplayName(long userId, CharSequence text, Paint.FontMetricsInt fm) {
        if (userId == 0 || TextUtils.isEmpty(text)) {
            return text;
        }
        SharedPreferences p = prefs();
        if (p == null) {
            return text;
        }
        String raw = p.getString(INLINE_PREFIX + userId, null);
        if (TextUtils.isEmpty(raw)) {
            return text;
        }
        try {
            JSONObject obj = new JSONObject(raw);
            String f = obj.optString("f", "");
            JSONArray fe = obj.optJSONArray("fe");
            String l = obj.optString("l", "");
            JSONArray le = obj.optJSONArray("le");
            boolean hasF = !TextUtils.isEmpty(f) && fe != null && fe.length() > 0;
            boolean hasL = !TextUtils.isEmpty(l) && le != null && le.length() > 0;
            if (!hasF && !hasL) {
                return text;
            }
            String s = text.toString();
            int fIdx = hasF ? s.indexOf(f) : -1;
            int searchFrom = (fIdx >= 0) ? (fIdx + f.length()) : 0;
            int lIdx = hasL ? s.indexOf(l, searchFrom) : -1;
            if (lIdx < 0 && hasL && searchFrom > 0) {
                lIdx = s.indexOf(l);
            }
            if (fIdx < 0 && lIdx < 0) {
                return text;
            }
            SpannableStringBuilder sb = (text instanceof SpannableStringBuilder)
                    ? (SpannableStringBuilder) text
                    : new SpannableStringBuilder(text);
            if (fIdx >= 0) {
                applySpanArray(sb, fIdx, fe, fm);
            }
            if (lIdx >= 0) {
                applySpanArray(sb, lIdx, le, fm);
            }
            return sb;
        } catch (Exception e) {
            FileLog.e("ContactCustomEmoji.applyToDisplayName", e);
            return text;
        }
    }
}
