package app.exteraless.settings;

import android.app.Activity;
import android.content.Context;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.FlagSecureReason;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;

import tw.nekomimi.nekogram.NekoConfig;
import tw.nekomimi.nekogram.settings.BaseNekoSettingsActivity;
import tw.nekomimi.nekogram.ui.cells.HeaderCell;
import xyz.nextalone.nagram.NaConfig;

/**
 * 1:1 port of entinyGram's Restrictions bypass screen (PrivacySchemas.RESTRICTED).
 * Consolidates all restriction-bypassing settings detached from other Telegator screens.
 */
public class OpenExteraRestrictionsActivity extends BaseNekoSettingsActivity {

    private int contentHeaderRow;
    private int saveAnyStoryRow;
    private int autoSaveStoriesRow;
    private int protectedChatsRow;
    private int disableFlagSecureRow;
    private int hideScreenshotNotifRow;
    private int bypassGifRestrictionsRow;
    private int contentDividerRow;

    private int premiumHeaderRow;
    private int localPremiumRow;
    private int localCustomEmojiRow;
    private int localReactionsRow;
    private int premiumDividerRow;

    private int limitsHeaderRow;
    private int unlimitedPinnedRow;
    private int unlimitedFavStickersRow;
    private int unlimitedFolderChatsRow;
    private int localFoldersRow;
    private int limitsDividerRow;

    private int adsHeaderRow;
    private int hideSponsoredRow;
    private int hideProxySponsorRow;
    private int hideBusinessBotBannerRow;
    private int bottomDividerRow;

    @Override
    protected void updateRows() {
        super.updateRows();

        contentHeaderRow = addRow("contentHeader");
        saveAnyStoryRow = addRow("saveAnyStory");
        autoSaveStoriesRow = addRow("autoSaveStories");
        protectedChatsRow = addRow("protectedChats");
        disableFlagSecureRow = addRow("disableFlagSecure");
        hideScreenshotNotifRow = addRow("hideScreenshotNotif");
        bypassGifRestrictionsRow = addRow("bypassGifRestrictions");
        contentDividerRow = addRow();

        premiumHeaderRow = addRow("premiumHeader");
        localPremiumRow = addRow("localPremium");
        localCustomEmojiRow = addRow("localCustomEmoji");
        localReactionsRow = addRow("localReactions");
        premiumDividerRow = addRow();

        limitsHeaderRow = addRow("limitsHeader");
        unlimitedPinnedRow = addRow("unlimitedPinnedDialogs");
        unlimitedFavStickersRow = addRow("unlimitedFavStickers");
        unlimitedFolderChatsRow = addRow("unlimitedFolderChats");
        localFoldersRow = addRow("localFolders");
        limitsDividerRow = addRow();

        adsHeaderRow = addRow("adsHeader");
        hideSponsoredRow = addRow("hideSponsoredMessages");
        hideProxySponsorRow = addRow("hideProxySponsorChat");
        hideBusinessBotBannerRow = addRow("hideBusinessBotBanner");
        bottomDividerRow = addRow();
    }

    @Override
    protected String getActionBarTitle() {
        return "Restrictions bypass";
    }

    @Override
    public int getSearchGuid() {
        return 24500;
    }

    @Override
    public int getSearchIcon() {
        return R.drawable.msg_permissions;
    }

    @Override
    public String getSearchPrefix() {
        return "OERestrictions";
    }

    @Override
    protected String getKey() {
        return "telegator_restrictions";
    }

    @Override
    protected BaseListAdapter createAdapter(Context context) {
        return new ListAdapter(context);
    }

    @Override
    protected void onItemClick(View view, int position, float x, float y) {
        if (position == saveAnyStoryRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.SAVE_ANY_STORY));
        } else if (position == autoSaveStoriesRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.AUTO_SAVE_STORIES));
        } else if (position == protectedChatsRow) {
            boolean enabled = NaConfig.INSTANCE.getForwardProtectedAsCopy().toggleConfigBool();
            setChecked(view, enabled);
            Activity activity = getParentActivity();
            if (enabled && activity != null) {
                showDialog(new AlertDialog.Builder(activity, getResourceProvider())
                        .setTitle("Protected chats")
                        .setMessage("Allows forwarding, copying, and saving media from protected chats where Telegram disables it.")
                        .setPositiveButton("OK", null)
                        .create());
            }
        } else if (position == disableFlagSecureRow) {
            boolean enabled = TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.DISABLE_FLAG_SECURE);
            setChecked(view, enabled);
            if (getParentActivity() != null && getParentActivity().getWindow() != null) {
                FlagSecureReason.tg_update(getParentActivity().getWindow());
            }
            if (getParentLayout() != null) {
                getParentLayout().rebuildAllFragmentViews(false, false);
            }
        } else if (position == hideScreenshotNotifRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.HIDE_SCREENSHOT_NOTIFICATIONS));
        } else if (position == bypassGifRestrictionsRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.BYPASS_GIF_RESTRICTIONS));
        } else if (position == localPremiumRow) {
            boolean enabled = NekoConfig.localPremium.toggleConfigBool();
            setChecked(view, enabled);
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.mainUserInfoChanged);
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.reloadInterface);
            NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.currentUserPremiumStatusChanged);
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.premiumStatusChangedGlobal);
        } else if (position == localCustomEmojiRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.LOCAL_CUSTOM_EMOJI));
        } else if (position == localReactionsRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.LOCAL_REACTIONS));
        } else if (position == unlimitedPinnedRow) {
            setChecked(view, NekoConfig.unlimitedPinnedDialogs.toggleConfigBool());
        } else if (position == unlimitedFavStickersRow) {
            boolean next = !NekoConfig.unlimitedFavedStickers.Bool();
            NekoConfig.unlimitedFavedStickers.setConfigBool(next);
            NaConfig.INSTANCE.getUnlimitedSavedGifs().setConfigBool(next);
            setChecked(view, next);
        } else if (position == unlimitedFolderChatsRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.UNLIMITED_FOLDER_CHATS));
        } else if (position == localFoldersRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.LOCAL_FOLDERS));
        } else if (position == hideSponsoredRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.HIDE_SPONSORED_MESSAGES));
        } else if (position == hideProxySponsorRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.HIDE_PROXY_SPONSOR_CHAT));
            getNotificationCenter().postNotificationName(NotificationCenter.dialogsNeedReload, true);
        } else if (position == hideBusinessBotBannerRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.HIDE_BUSINESS_BOT_BANNER));
        }
    }

    private static void setChecked(View view, boolean checked) {
        if (view instanceof TextCheckCell) {
            ((TextCheckCell) view).setChecked(checked);
        }
    }

    private class ListAdapter extends BaseListAdapter {

        public ListAdapter(Context context) {
            super(context);
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position, boolean partial) {
            switch (holder.getItemViewType()) {
                case TYPE_HEADER: {
                    HeaderCell cell = (HeaderCell) holder.itemView;
                    if (position == contentHeaderRow) {
                        cell.setText("Content Protection");
                    } else if (position == premiumHeaderRow) {
                        cell.setText("Premium Unlock");
                    } else if (position == limitsHeaderRow) {
                        cell.setText("Unlimited Limits");
                    } else if (position == adsHeaderRow) {
                        cell.setText("Ads");
                    }
                    break;
                }
                case TYPE_CHECK: {
                    TextCheckCell cell = (TextCheckCell) holder.itemView;
                    if (position == saveAnyStoryRow) {
                        cell.setTextAndValueAndCheck("Save any story",
                                "Allows downloading any story to gallery without Premium requirements or author restrictions.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.SAVE_ANY_STORY), true, true);
                    } else if (position == autoSaveStoriesRow) {
                        cell.setTextAndValueAndCheck("Auto-save viewed stories",
                                "Saves every story you open to the gallery, once. Your own stories are skipped.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.AUTO_SAVE_STORIES), true, true);
                    } else if (position == protectedChatsRow) {
                        cell.setTextAndValueAndCheck("Protected chats",
                                "Forward, copy and save messages and media from private channels and chats where this is not allowed.",
                                NaConfig.INSTANCE.getForwardProtectedAsCopy().Bool(), true, true);
                    } else if (position == disableFlagSecureRow) {
                        cell.setTextAndValueAndCheck("Disable FLAG_SECURE",
                                "Turns off the screenshot block: allows screenshots and screen recording in secret chats, view-once media, and protected channels.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.DISABLE_FLAG_SECURE), true, true);
                    } else if (position == hideScreenshotNotifRow) {
                        cell.setTextAndValueAndCheck("Hide Screenshot Notifications",
                                "Don't let the other side know when you screenshot a secret chat.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.HIDE_SCREENSHOT_NOTIFICATIONS), true, true);
                    } else if (position == bypassGifRestrictionsRow) {
                        cell.setTextAndValueAndCheck("Bypass GIF restrictions",
                                "Allow saving and sending GIFs that the server marks as restricted.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.BYPASS_GIF_RESTRICTIONS), true, false);
                    } else if (position == localPremiumRow) {
                        cell.setTextAndValueAndCheck("Local Telegram Premium",
                                "Unlocks client-side Premium perks, but server-side ones (uploads, cloud limits) still need an official subscription.",
                                NekoConfig.localPremium.Bool(), true, true);
                    } else if (position == localCustomEmojiRow) {
                        cell.setTextAndValueAndCheck("Local Custom Emoji",
                                "Sends Premium emoji as hidden links so other clients can still show them. Pair with Local Telegram Premium.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.LOCAL_CUSTOM_EMOJI), true, true);
                    } else if (position == localReactionsRow) {
                        cell.setTextAndValueAndCheck("Local reactions",
                                "Lets you put up to 3 reactions on a message without Premium. Extra ones are kept locally on this device.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.LOCAL_REACTIONS), true, false);
                    } else if (position == unlimitedPinnedRow) {
                        cell.setTextAndValueAndCheck("Unlimited Pinned Chats",
                                "Pin more chats than Telegram allows. Extra pins stay on this device.",
                                NekoConfig.unlimitedPinnedDialogs.Bool(), true, true);
                    } else if (position == unlimitedFavStickersRow) {
                        cell.setTextAndValueAndCheck("Unlimited Favorite Stickers & GIFs",
                                "Removes the local cap on favorite stickers and GIFs; the server keeps them all anyway.",
                                NekoConfig.unlimitedFavedStickers.Bool(), true, true);
                    } else if (position == unlimitedFolderChatsRow) {
                        cell.setTextAndValueAndCheck("Unlimited chats per folder",
                                "Add more chats to a folder than Telegram allows. Extras stay on this device.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.UNLIMITED_FOLDER_CHATS), true, true);
                    } else if (position == localFoldersRow) {
                        cell.setTextAndValueAndCheck("Local folders",
                                "Create folders beyond Telegram's limit. Extra folders stay on this device.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.LOCAL_FOLDERS), true, false);
                    } else if (position == hideSponsoredRow) {
                        cell.setTextAndValueAndCheck("Hide sponsored messages (AdBlock)",
                                "Disables sponsored ads in channels and News feed, and prevents loading promotional messages.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.HIDE_SPONSORED_MESSAGES), true, true);
                    } else if (position == hideProxySponsorRow) {
                        cell.setTextAndValueAndCheck("Hide proxy sponsor chat",
                                "Blocks the promoted chat/channel some MTProto proxies pin to the top of your chat list while connected.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.HIDE_PROXY_SPONSOR_CHAT), true, true);
                    } else if (position == hideBusinessBotBannerRow) {
                        cell.setTextAndValueAndCheck("Hide business bot banner",
                                "Hides the business bot panel above the chat. Start or stop the bot from the chat menu.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.HIDE_BUSINESS_BOT_BANNER), true, false);
                    }
                    break;
                }
                case TYPE_INFO_PRIVACY: {
                    TextInfoPrivacyCell cell = (TextInfoPrivacyCell) holder.itemView;
                    cell.setText(null);
                    break;
                }
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (position == contentHeaderRow || position == premiumHeaderRow
                    || position == limitsHeaderRow || position == adsHeaderRow) {
                return TYPE_HEADER;
            } else if (position == contentDividerRow || position == premiumDividerRow
                    || position == limitsDividerRow) {
                return TYPE_SHADOW;
            } else if (position == bottomDividerRow) {
                return TYPE_INFO_PRIVACY;
            }
            return TYPE_CHECK;
        }
    }
}
