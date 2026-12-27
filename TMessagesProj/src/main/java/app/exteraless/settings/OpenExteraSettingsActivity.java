package app.exteraless.settings;

import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.ReplacementSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.ActionBarMenu;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.TextCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;

import tw.nekomimi.nekogram.settings.BaseNekoSettingsActivity;

/**
 * Root Telegator Preferences screen styled 1:1 after entinyGram's InuSettingsActivity
 * (InuSettingsHeader + inline SettingsBadge pills + full category hub).
 * Telegram's original SettingsActivity is left completely untouched.
 */
public class OpenExteraSettingsActivity extends BaseNekoSettingsActivity {

    private static final int MENU_CLOUD = 1;
    private static final int MENU_SEARCH = 2;

    private static final int TYPE_ABOUT = 100;

    private int headerRow;
    private int headerShadowRow;

    private int telegatorFeaturesRow;
    private int featuredShadowRow;

    private int appearanceRow;
    private int chatsRow;
    private int mediaAndCallsRow;
    private int aiRow;
    private int privacyRow;
    private int restrictionsBypassRow;
    private int generalRow;
    private int pluginsRow;
    private int debugRow;
    private int otherRow;
    private int channelRow;
    private int sourceRow;
    private int footerShadowRow;

    @Override
    protected void updateRows() {
        super.updateRows();

        headerRow = addRow("about");
        headerShadowRow = addRow();

        telegatorFeaturesRow = addRow("telegatorFeatures");
        featuredShadowRow = addRow();

        appearanceRow = addRow("appearance");
        chatsRow = addRow("chats");
        mediaAndCallsRow = addRow("mediaAndCalls");
        aiRow = addRow("ai");
        privacyRow = addRow("privacy");
        restrictionsBypassRow = addRow("restrictionsBypass");
        generalRow = addRow("general");
        pluginsRow = addRow("plugins");
        debugRow = addRow("debugLogs");
        otherRow = addRow("other");
        channelRow = addRow("channel");
        sourceRow = addRow("source");
        footerShadowRow = addRow();
    }

    @Override
    public View createView(Context context) {
        View view = super.createView(context);
        getMessagesController().getContentSettings(null);
        if (listView != null) {
            listView.setOverScrollMode(View.OVER_SCROLL_NEVER);
            listView.setVerticalScrollBarEnabled(false);
        }
        if (actionBar != null) {
            final ActionBarMenu menu = actionBar.createMenu();
            menu.addItem(MENU_SEARCH, R.drawable.outline_header_search, getResourceProvider());
            menu.addItem(MENU_CLOUD, R.drawable.cloud_sync, getResourceProvider());
            actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
                @Override
                public void onItemClick(int id) {
                    if (id == -1) {
                        finishFragment();
                    } else if (id == MENU_CLOUD) {
                        presentFragment(new OpenExteraCloudActivity());
                    } else if (id == MENU_SEARCH) {
                        showSettingsSearchDialog();
                    }
                }
            });
        }
        return view;
    }

    @Override
    protected String getActionBarTitle() {
        return getString(R.string.OpenExtera);
    }

    @Override
    public int getSearchGuid() {
        return 24000;
    }

    @Override
    public int getSearchIcon() {
        return R.drawable.msg_settings_old;
    }

    @Override
    public String getSearchPrefix() {
        return "OpenExtera";
    }

    @Override
    protected String getKey() {
        return "Telegator";
    }

    @Override
    protected BaseListAdapter createAdapter(Context context) {
        return new ListAdapter(context);
    }

    @Override
    protected void onItemClick(View view, int position, float x, float y) {
        if (position == telegatorFeaturesRow) {
            presentFragment(new TelegatorFeaturesActivity());
        } else if (position == appearanceRow) {
            presentFragment(new OpenExteraAppearanceActivity());
        } else if (position == chatsRow) {
            presentFragment(new OpenExteraChatsActivity());
        } else if (position == mediaAndCallsRow) {
            presentFragment(new OpenExteraMediaAndCallsActivity());
        } else if (position == aiRow) {
            presentFragment(new OpenExteraAiHubActivity());
        } else if (position == privacyRow) {
            presentFragment(new OpenExteraAyuMomentsActivity());
        } else if (position == restrictionsBypassRow) {
            presentFragment(new OpenExteraRestrictionsActivity());
        } else if (position == generalRow) {
            presentFragment(new OpenExteraGeneralActivity());
        } else if (position == pluginsRow) {
            presentFragment(new app.exteraless.plugins.ui.PluginsActivity());
        } else if (position == debugRow) {
            presentFragment(new OpenExteraDebugActivity());
        } else if (position == otherRow) {
            presentFragment(new OpenExteraOtherActivity());
        } else if (position == channelRow) {
            getMessagesController().openByUserName("exteraless", this, 1);
        } else if (position == sourceRow) {
            org.telegram.messenger.browser.Browser.openUrl(getParentActivity(),
                    "https://github.com/expirt/telegator");
        }
    }

    private static CharSequence withInlineBadge(CharSequence text, String badgeLabel, boolean beforeTitle, int tintColor) {
        SpannableStringBuilder sb = new SpannableStringBuilder();
        SpannableString pill = new SpannableString(" ");
        pill.setSpan(new PillSpan(badgeLabel, tintColor), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (beforeTitle) {
            sb.append(pill).append("  ").append(text);
        } else {
            sb.append(text).append(" ").append(pill);
        }
        return sb;
    }

    private static void applyChevron(TextCell cell) {
        cell.setImageLeft(21);
        cell.setOffsetFromImage(71);
        ImageView chevron = cell.getValueImageView();
        if (chevron != null) {
            chevron.setImageResource(R.drawable.msg_arrowright);
            chevron.setScaleX(LocaleController.isRTL ? -1f : 1f);
            chevron.setColorFilter(new PorterDuffColorFilter(
                    Theme.getColor(Theme.key_windowBackgroundWhiteGrayIcon),
                    PorterDuff.Mode.MULTIPLY
            ));
            chevron.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Compact horizontal header matching entinyGram's InuSettingsHeader.kt.
     */
    private static class EntinyStyleHeaderView extends LinearLayout {
        private final GradientDrawable iconBg = new GradientDrawable();
        private final ImageView icon;
        private final TextView title;
        private final TextView subtitle;

        EntinyStyleHeaderView(Context context) {
            super(context);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER);
            setPaddingRelative(
                    AndroidUtilities.dp(16f),
                    AndroidUtilities.dp(10f),
                    AndroidUtilities.dp(42f),
                    AndroidUtilities.dp(12f)
            );

            iconBg.setShape(GradientDrawable.RECTANGLE);
            iconBg.setCornerRadius(AndroidUtilities.dp(28f));

            icon = new ImageView(context);
            icon.setImageResource(R.drawable.msg_settings_old);
            icon.setBackground(iconBg);
            int iconPad = AndroidUtilities.dp(13f);
            icon.setPadding(iconPad, iconPad, iconPad, iconPad);
            addView(icon, LayoutHelper.createLinear(56, 56));

            LinearLayout texts = new LinearLayout(context);
            texts.setOrientation(VERTICAL);
            texts.setGravity(Gravity.CENTER_VERTICAL);

            title = new TextView(context);
            title.setText(BuildVars.isBetaApp() ? "Telegator Beta" : "Telegator");
            title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18f);
            title.setTypeface(AndroidUtilities.bold());
            title.setSingleLine(true);
            title.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(title, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

            subtitle = new TextView(context);
            subtitle.setText(resolveVersionLabel(context));
            subtitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f);
            subtitle.setSingleLine(true);
            subtitle.setEllipsize(TextUtils.TruncateAt.END);
            LayoutParams subLp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            subLp.topMargin = AndroidUtilities.dp(2f);
            texts.addView(subtitle, subLp);

            LayoutParams textsLp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            textsLp.setMarginStart(AndroidUtilities.dp(14f));
            textsLp.gravity = Gravity.CENTER_VERTICAL;
            addView(texts, textsLp);

            updateColors();
        }

        private static String resolveVersionLabel(Context context) {
            try {
                PackageInfo info = context.getPackageManager()
                        .getPackageInfo(ApplicationLoader.applicationContext.getPackageName(), 0);
                long code = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                        ? info.getLongVersionCode()
                        : info.versionCode;
                return info.versionName + " (" + code + ")";
            } catch (Throwable ignored) {
                return BuildVars.BUILD_VERSION_STRING;
            }
        }

        void updateColors() {
            int accent = Theme.getColor(Theme.key_windowBackgroundWhiteBlueIcon);
            iconBg.setColor(Theme.multAlpha(accent, 0.18f));
            icon.setColorFilter(accent, PorterDuff.Mode.SRC_IN);
            title.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
            subtitle.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2));
        }
    }

    /**
     * Inline tinted pill span matching entinyGram's SettingsBadge.PillSpan.
     */
    private static class PillSpan extends ReplacementSpan {
        private final String label;
        private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float padX = AndroidUtilities.dp(6f);
        private final float padY = AndroidUtilities.dp(2.5f);

        PillSpan(String label, int tint) {
            this.label = label;
            textPaint.setTypeface(AndroidUtilities.bold());
            textPaint.setTextSize(AndroidUtilities.dp(11f));
            textPaint.setColor(tint);
            bgPaint.setColor(tint);
            bgPaint.setAlpha(40);
        }

        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
            return (int) (textPaint.measureText(label) + padX * 2f) + AndroidUtilities.dp(2f);
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
            float w = textPaint.measureText(label);
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float cy = y + (paint.ascent() + paint.descent()) / 2f;
            float half = (fm.descent - fm.ascent) / 2f + padY;
            float left = x + AndroidUtilities.dp(1f);
            float r = AndroidUtilities.dp(5f);
            AndroidUtilities.rectTmp.set(left, cy - half, left + w + padX * 2f, cy + half);
            canvas.drawRoundRect(AndroidUtilities.rectTmp, r, r, bgPaint);
            canvas.drawText(label, left + padX, cy - (fm.ascent + fm.descent) / 2f, textPaint);
        }
    }

    private class ListAdapter extends BaseListAdapter {

        public ListAdapter(Context context) {
            super(context);
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            if (viewType == TYPE_ABOUT) {
                EntinyStyleHeaderView view = new EntinyStyleHeaderView(mContext);
                view.setOnClickListener(v -> showDialog(new app.exteraless.updater.UpdaterSheet(OpenExteraSettingsActivity.this)));
                view.setTag(RecyclerListView.TAG_NOT_SECTION);
                view.setLayoutParams(new RecyclerView.LayoutParams(
                        RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT));
                return new RecyclerListView.Holder(view);
            }
            return super.onCreateViewHolder(parent, viewType);
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position, boolean partial) {
            switch (holder.getItemViewType()) {
                case TYPE_ABOUT: {
                    if (holder.itemView instanceof EntinyStyleHeaderView) {
                        ((EntinyStyleHeaderView) holder.itemView).updateColors();
                    }
                    break;
                }
                case TYPE_TEXT: {
                    TextCell cell = (TextCell) holder.itemView;
                    if (position == telegatorFeaturesRow) {
                        CharSequence label = withInlineBadge(
                                "Telegator Features",
                                "NEW",
                                false,
                                Theme.getColor(Theme.key_featuredStickers_addButton)
                        );
                        cell.setTextAndIcon(label, R.drawable.msg_settings, false);
                    } else if (position == appearanceRow) {
                        cell.setTextAndIcon(getString(R.string.OpenExteraAppearance), R.drawable.msg_theme, true);
                    } else if (position == chatsRow) {
                        cell.setTextAndIcon(getString(R.string.OpenExteraChats), R.drawable.msg_discussion, true);
                    } else if (position == mediaAndCallsRow) {
                        cell.setTextAndIcon("Media and Calls", R.drawable.msg_media, true);
                    } else if (position == aiRow) {
                        cell.setTextAndIcon(getString(R.string.OpenExteraAiAndTranslate), R.drawable.ai_chat, true);
                    } else if (position == privacyRow) {
                        cell.setTextAndIcon(getString(R.string.OpenExteraPrivacy), R.drawable.ayu_ghost, true);
                    } else if (position == restrictionsBypassRow) {
                        cell.setTextAndIcon("Restrictions bypass", R.drawable.msg_permissions, true);
                    } else if (position == generalRow) {
                        cell.setTextAndIcon("System & Network", R.drawable.msg_speed, true);
                    } else if (position == pluginsRow) {
                        CharSequence label = withInlineBadge(
                                getString(R.string.OpenExteraPlugins),
                                "BETA",
                                true,
                                Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader)
                        );
                        cell.setTextAndIcon(label, R.drawable.msg_plugins, true);
                    } else if (position == debugRow) {
                        cell.setTextAndIcon("Logs & Debug", R.drawable.msg_log, true);
                    } else if (position == otherRow) {
                        cell.setTextAndIcon(getString(R.string.OpenExteraOther), R.drawable.msg_fave, true);
                    } else if (position == channelRow) {
                        cell.setTextAndValueAndIcon(getString(R.string.ProfileChannel),
                                "@exteraless", R.drawable.msg_channel, true);
                    } else if (position == sourceRow) {
                        cell.setTextAndValueAndIcon(getString(R.string.OpenExteraSource),
                                "GitHub", R.drawable.msg_language, false);
                    }
                    applyChevron(cell);
                    break;
                }
                case TYPE_INFO_PRIVACY: {
                    TextInfoPrivacyCell cell = (TextInfoPrivacyCell) holder.itemView;
                    if (position == footerShadowRow) {
                        cell.setText(null);
                        cell.setBackground(Theme.getThemedDrawable(mContext,
                                R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow));
                    }
                    break;
                }
            }
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return holder.getItemViewType() == TYPE_TEXT;
        }

        @Override
        public int getItemViewType(int position) {
            if (position == headerRow) {
                return TYPE_ABOUT;
            } else if (position == headerShadowRow || position == featuredShadowRow) {
                return TYPE_SHADOW;
            } else if (position == footerShadowRow) {
                return TYPE_INFO_PRIVACY;
            }
            return TYPE_TEXT;
        }
    }
}
