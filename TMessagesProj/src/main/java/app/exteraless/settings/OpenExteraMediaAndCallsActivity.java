package app.exteraless.settings;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.TextCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Cells.TextSettingsCell;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.SlideChooseView;

import java.util.regex.Pattern;

import app.exteraless.chats.ChatsConfig;
import app.exteraless.general.GeneralConfig;
import tw.nekomimi.nekogram.NekoConfig;
import tw.nekomimi.nekogram.settings.BaseNekoSettingsActivity;
import tw.nekomimi.nekogram.ui.cells.HeaderCell;
import xyz.nextalone.nagram.NaConfig;

/**
 * 1:1 port of entinyGram's Media & Calls hierarchy (MediaSchemas.kt + CameraSoundSettingsActivity + Downloads):
 * - Root hub: Photos & Video, Camera & Sound, Voice & Music, Calls, Downloads (Strict Downloads).
 * - Consolidates settings detached from OpenExteraChatsActivity, OpenExteraGeneralActivity, and TelegatorFeaturesActivity.
 */
public class OpenExteraMediaAndCallsActivity extends BaseNekoSettingsActivity {

    public static final int SCREEN_ROOT = 0;
    public static final int SCREEN_PHOTOS_VIDEO = 1;
    public static final int SCREEN_CAMERA_SOUND = 2;
    public static final int SCREEN_VOICE_MUSIC = 3;
    public static final int SCREEN_CALLS = 4;
    public static final int SCREEN_DOWNLOADS = 5;

    private static final int TYPE_SLIDE = 100;
    private static final Pattern SAVE_PATH_PATTERN = Pattern.compile("[a-zA-Z0-9._/-]+");

    private final int screen;

    // Root hub rows
    private int photosVideoLinkRow = -1;
    private int cameraSoundLinkRow = -1;
    private int voiceMusicLinkRow = -1;
    private int callsLinkRow = -1;
    private int downloadsLinkRow = -1;
    private int rootDividerRow = -1;

    // Photos & Video rows
    private int sendingHeaderRow = -1;
    private int cleanMetadataRow = -1;
    private int renameDocsRow = -1;
    private int alwaysSendHdRow = -1;
    private int hdrPhotosRow = -1;
    private int sendMp4AsVideoRow = -1;
    private int sendingDividerRow = -1;
    private int videoGifHeaderRow = -1;
    private int preferOriginalQualityRow = -1;
    private int enhancedVideoBitrateRow = -1;
    private int showSmallGifRow = -1;
    private int doubleTapSeekRow = -1;
    private int swipeToPipRow = -1;
    private int unmuteVolumeRow = -1;
    private int dontAutoplayWidgetsRow = -1;
    private int videoGifDividerRow = -1;
    private int viewerHeaderRow = -1;
    private int noBlurMediaRow = -1;
    private int pauseVideoRow = -1;
    private int pauseRoundRow = -1;
    private int viewerDividerRow = -1;

    // Camera & Sound rows
    private int cameraHeaderRow = -1;
    private int cameraMirrorRow = -1;
    private int startWideAngleRow = -1;
    private int cameraStabilizationRow = -1;
    private int extendedFpsRow = -1;
    private int zoomSliderRow = -1;
    private int staticZoomRow = -1;
    private int rememberCameraRow = -1;
    private int cameraDividerRow = -1;
    private int attachCameraHeaderRow = -1;
    private int muteShutterRow = -1;
    private int disableInstantCameraRow = -1;
    private int saveCameraToGalleryRow = -1;
    private int fullCameraSettingsRow = -1;
    private int attachCameraDividerRow = -1;

    // Voice & Music rows
    private int voiceHeaderRow = -1;
    private int keepScreenOnRecRow = -1;
    private int voiceEnhanceRow = -1;
    private int pauseVoiceRow = -1;
    private int disableProximityRow = -1;
    private int voiceDividerRow = -1;
    private int autoplayHeaderRow = -1;
    private int dontAutoplayNextVoiceRow = -1;
    private int disableNextMusicAutoplayRow = -1;
    private int autoplayDividerRow = -1;

    // Calls rows
    private int callsHeaderRow = -1;
    private int callRotationRow = -1;
    private int disableCallDebugUploadRow = -1;
    private int disableCallRatingRow = -1;
    private int confirmBeforeCallRow = -1;
    private int callsDividerRow = -1;

    // Downloads rows
    private int speedHeaderRow = -1;
    private int downloadSpeedRow = -1;
    private int strictDownloadsRow = -1;
    private int uploadBoostRow = -1;
    private int keepBgDownloadsRow = -1;
    private int alwaysShowDownloadManagerRow = -1;
    private int speedDividerRow = -1;
    private int storageHeaderRow = -1;
    private int saveToChatSubfolderRow = -1;
    private int savePathRow = -1;
    private int saveFilenameDateRow = -1;
    private int storageDividerRow = -1;

    public OpenExteraMediaAndCallsActivity() {
        this(SCREEN_ROOT);
    }

    public OpenExteraMediaAndCallsActivity(int screen) {
        super();
        this.screen = screen;
    }

    @Override
    public boolean onFragmentCreate() {
        ChatsConfig.ensureLoaded();
        GeneralConfig.init();
        return super.onFragmentCreate();
    }

    @Override
    protected void updateRows() {
        super.updateRows();
        resetRows();
        switch (screen) {
            case SCREEN_PHOTOS_VIDEO:
                sendingHeaderRow = addRow("sendingHeader");
                cleanMetadataRow = addRow("cleanMediaMetadata");
                renameDocsRow = addRow("renameDocuments");
                alwaysSendHdRow = addRow("alwaysSendInHD");
                hdrPhotosRow = addRow("hdrPhotos");
                sendMp4AsVideoRow = addRow("sendMp4AsVideo");
                sendingDividerRow = addRow();

                videoGifHeaderRow = addRow("videoGifHeader");
                preferOriginalQualityRow = addRow("preferOriginalQuality");
                enhancedVideoBitrateRow = addRow("enhancedVideoBitrate");
                showSmallGifRow = addRow("showSmallGIF");
                doubleTapSeekRow = addRow("doubleTapSeekDuration");
                swipeToPipRow = addRow("swipeToPip");
                unmuteVolumeRow = addRow("unmuteWithVolumeButtons");
                dontAutoplayWidgetsRow = addRow("dontAutoplayWidgets");
                videoGifDividerRow = addRow();

                viewerHeaderRow = addRow("viewerHeader");
                noBlurMediaRow = addRow("noBlurMedia");
                pauseVideoRow = addRow("pauseVideo");
                pauseRoundRow = addRow("pauseRound");
                viewerDividerRow = addRow();
                break;

            case SCREEN_CAMERA_SOUND:
                cameraHeaderRow = addRow("cameraHeader");
                cameraMirrorRow = addRow("cameraMirrorMode");
                startWideAngleRow = addRow("startWithWideAngle");
                cameraStabilizationRow = addRow("cameraStabilization");
                extendedFpsRow = addRow("extendedFps");
                zoomSliderRow = addRow("zoomSlider");
                staticZoomRow = addRow("staticZoom");
                rememberCameraRow = addRow("rememberLastUsedCamera");
                cameraDividerRow = addRow();

                attachCameraHeaderRow = addRow("attachCameraHeader");
                muteShutterRow = addRow("muteCameraShutter");
                disableInstantCameraRow = addRow("disableInstantCamera");
                saveCameraToGalleryRow = addRow("saveCameraToGallery");
                fullCameraSettingsRow = addRow("fullCameraSettings");
                attachCameraDividerRow = addRow();
                break;

            case SCREEN_VOICE_MUSIC:
                voiceHeaderRow = addRow("voiceHeader");
                keepScreenOnRecRow = addRow("keepScreenOnRecording");
                voiceEnhanceRow = addRow("voiceEnhance");
                pauseVoiceRow = addRow("pauseVoice");
                disableProximityRow = addRow("disableProximity");
                voiceDividerRow = addRow();

                autoplayHeaderRow = addRow("autoplayHeader");
                dontAutoplayNextVoiceRow = addRow("dontAutoplayNextVoice");
                disableNextMusicAutoplayRow = addRow("disableNextMusicAutoplay");
                autoplayDividerRow = addRow();
                break;

            case SCREEN_CALLS:
                callsHeaderRow = addRow("callsHeader");
                callRotationRow = addRow("callRotation");
                disableCallDebugUploadRow = addRow("disableCallDebugUpload");
                disableCallRatingRow = addRow("disableCallRating");
                confirmBeforeCallRow = addRow("confirmBeforeCall");
                callsDividerRow = addRow();
                break;

            case SCREEN_DOWNLOADS:
                speedHeaderRow = addRow("speedHeader");
                downloadSpeedRow = addRow("downloadSpeed");
                strictDownloadsRow = addRow("strictDownloads");
                uploadBoostRow = addRow("uploadBoost");
                keepBgDownloadsRow = addRow("keepBgDownloads");
                alwaysShowDownloadManagerRow = addRow("alwaysShowDownloadManager");
                speedDividerRow = addRow();

                storageHeaderRow = addRow("storageHeader");
                saveToChatSubfolderRow = addRow("saveToChatSubfolder");
                savePathRow = addRow("savePath");
                saveFilenameDateRow = addRow("saveFilenameDate");
                storageDividerRow = addRow();
                break;

            default:
                photosVideoLinkRow = addRow("mediaPhotosVideo");
                cameraSoundLinkRow = addRow("cameraSound");
                voiceMusicLinkRow = addRow("mediaVoiceMusic");
                callsLinkRow = addRow("mediaCalls");
                downloadsLinkRow = addRow("mediaDownloads");
                rootDividerRow = addRow();
                break;
        }
    }

    private void resetRows() {
        photosVideoLinkRow = cameraSoundLinkRow = voiceMusicLinkRow = callsLinkRow = downloadsLinkRow = rootDividerRow = -1;
        sendingHeaderRow = cleanMetadataRow = renameDocsRow = alwaysSendHdRow = hdrPhotosRow = sendMp4AsVideoRow = sendingDividerRow = -1;
        videoGifHeaderRow = preferOriginalQualityRow = enhancedVideoBitrateRow = showSmallGifRow = doubleTapSeekRow = swipeToPipRow = unmuteVolumeRow = dontAutoplayWidgetsRow = videoGifDividerRow = -1;
        viewerHeaderRow = noBlurMediaRow = pauseVideoRow = pauseRoundRow = viewerDividerRow = -1;
        cameraHeaderRow = cameraMirrorRow = startWideAngleRow = cameraStabilizationRow = extendedFpsRow = zoomSliderRow = staticZoomRow = rememberCameraRow = cameraDividerRow = -1;
        attachCameraHeaderRow = muteShutterRow = disableInstantCameraRow = saveCameraToGalleryRow = fullCameraSettingsRow = attachCameraDividerRow = -1;
        voiceHeaderRow = keepScreenOnRecRow = voiceEnhanceRow = pauseVoiceRow = disableProximityRow = voiceDividerRow = -1;
        autoplayHeaderRow = dontAutoplayNextVoiceRow = disableNextMusicAutoplayRow = autoplayDividerRow = -1;
        callsHeaderRow = callRotationRow = disableCallDebugUploadRow = disableCallRatingRow = confirmBeforeCallRow = callsDividerRow = -1;
        speedHeaderRow = downloadSpeedRow = strictDownloadsRow = uploadBoostRow = keepBgDownloadsRow = alwaysShowDownloadManagerRow = speedDividerRow = -1;
        storageHeaderRow = saveToChatSubfolderRow = savePathRow = saveFilenameDateRow = storageDividerRow = -1;
    }

    @Override
    protected String getActionBarTitle() {
        switch (screen) {
            case SCREEN_PHOTOS_VIDEO:
                return "Photos & Video";
            case SCREEN_CAMERA_SOUND:
                return "Camera & Sound";
            case SCREEN_VOICE_MUSIC:
                return "Voice & Music";
            case SCREEN_CALLS:
                return "Calls";
            case SCREEN_DOWNLOADS:
                return "Downloads";
            default:
                return "Media and Calls";
        }
    }

    @Override
    public int getSearchGuid() {
        return 24400 + screen;
    }

    @Override
    public int getSearchIcon() {
        return R.drawable.msg_media;
    }

    @Override
    public String getSearchPrefix() {
        return "OEMedia";
    }

    @Override
    protected String getKey() {
        return "telegator_media_" + screen;
    }

    @Override
    protected BaseListAdapter createAdapter(Context context) {
        return new ListAdapter(context);
    }

    @Override
    protected void onItemClick(View view, int position, float x, float y) {
        // Root links
        if (position == photosVideoLinkRow) {
            presentFragment(new OpenExteraMediaAndCallsActivity(SCREEN_PHOTOS_VIDEO));
        } else if (position == cameraSoundLinkRow) {
            presentFragment(new OpenExteraMediaAndCallsActivity(SCREEN_CAMERA_SOUND));
        } else if (position == voiceMusicLinkRow) {
            presentFragment(new OpenExteraMediaAndCallsActivity(SCREEN_VOICE_MUSIC));
        } else if (position == callsLinkRow) {
            presentFragment(new OpenExteraMediaAndCallsActivity(SCREEN_CALLS));
        } else if (position == downloadsLinkRow) {
            presentFragment(new OpenExteraMediaAndCallsActivity(SCREEN_DOWNLOADS));
        } else if (position == fullCameraSettingsRow) {
            presentFragment(new OpenExteraChatsActivity(OpenExteraChatsActivity.SCREEN_MEDIA));
        }
        // Photos & Video toggles
        else if (position == cleanMetadataRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.CLEAN_MEDIA_METADATA));
        } else if (position == renameDocsRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.RENAME_FILE_BEFORE_SEND));
        } else if (position == alwaysSendHdRow) {
            setChecked(view, ChatsConfig.alwaysSendInHD.toggleConfigBool());
        } else if (position == hdrPhotosRow) {
            setChecked(view, ChatsConfig.hdrPhotos.toggleConfigBool());
        } else if (position == sendMp4AsVideoRow) {
            setChecked(view, NaConfig.INSTANCE.getSendMp4DocumentAsVideo().toggleConfigBool());
        } else if (position == preferOriginalQualityRow) {
            setChecked(view, ChatsConfig.preferOriginalQuality.toggleConfigBool());
        } else if (position == enhancedVideoBitrateRow) {
            setChecked(view, NaConfig.INSTANCE.getEnhancedVideoBitrate().toggleConfigBool());
        } else if (position == showSmallGifRow) {
            setChecked(view, NaConfig.INSTANCE.getShowSmallGIF().toggleConfigBool());
        } else if (position == doubleTapSeekRow) {
            showDoubleTapSeekDialog();
        } else if (position == swipeToPipRow) {
            setChecked(view, ChatsConfig.swipeToPip.toggleConfigBool());
        } else if (position == unmuteVolumeRow) {
            setChecked(view, ChatsConfig.unmuteWithVolumeButtons.toggleConfigBool());
        } else if (position == dontAutoplayWidgetsRow) {
            setChecked(view, ChatsConfig.dontAutoplayWidgets.toggleConfigBool());
        } else if (position == noBlurMediaRow) {
            setChecked(view, GeneralConfig.noBlurMedia.toggleConfigBool());
            if (getParentLayout() != null) {
                getParentLayout().rebuildAllFragmentViews(false, false);
            }
        } else if (position == pauseVideoRow) {
            setChecked(view, NekoConfig.autoPauseVideo.toggleConfigBool());
        } else if (position == pauseRoundRow) {
            setChecked(view, ChatsConfig.pauseOnMinimizeRound.toggleConfigBool());
        }
        // Camera & Sound toggles
        else if (position == cameraMirrorRow) {
            setChecked(view, ChatsConfig.cameraMirrorMode.toggleConfigBool());
        } else if (position == startWideAngleRow) {
            setChecked(view, ChatsConfig.startWithWideAngleCamera.toggleConfigBool());
        } else if (position == cameraStabilizationRow) {
            setChecked(view, ChatsConfig.cameraStabilization.toggleConfigBool());
        } else if (position == extendedFpsRow) {
            setChecked(view, ChatsConfig.extendedFramesPerSecond.toggleConfigBool());
        } else if (position == zoomSliderRow) {
            setChecked(view, ChatsConfig.zoomSlider.toggleConfigBool());
        } else if (position == staticZoomRow) {
            setChecked(view, ChatsConfig.staticZoom.toggleConfigBool());
        } else if (position == rememberCameraRow) {
            setChecked(view, ChatsConfig.rememberLastUsedCamera.toggleConfigBool());
        } else if (position == muteShutterRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.MUTE_CAMERA_SHUTTER));
        } else if (position == disableInstantCameraRow) {
            setChecked(view, NekoConfig.disableInstantCamera.toggleConfigBool());
        } else if (position == saveCameraToGalleryRow) {
            setChecked(view, NekoConfig.saveCameraToGallery.toggleConfigBool());
        }
        // Voice & Music toggles
        else if (position == keepScreenOnRecRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.KEEP_SCREEN_ON_RECORDING));
        } else if (position == voiceEnhanceRow) {
            setChecked(view, NaConfig.INSTANCE.getNoiseSuppressAndVoiceEnhance().toggleConfigBool());
        } else if (position == pauseVoiceRow) {
            setChecked(view, ChatsConfig.pauseOnMinimizeVoice.toggleConfigBool());
        } else if (position == disableProximityRow) {
            setChecked(view, NekoConfig.disableProximityEvents.toggleConfigBool());
        } else if (position == dontAutoplayNextVoiceRow) {
            setChecked(view, NaConfig.INSTANCE.getDontAutoPlayNextVoice().toggleConfigBool());
        } else if (position == disableNextMusicAutoplayRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.DISABLE_NEXT_MUSIC_AUTOPLAY));
        }
        // Calls toggles
        else if (position == callRotationRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.CALL_ROTATION));
        } else if (position == disableCallDebugUploadRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.DISABLE_CALL_DEBUG_UPLOAD));
        } else if (position == disableCallRatingRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.DISABLE_CALL_RATING));
        } else if (position == confirmBeforeCallRow) {
            setChecked(view, NekoConfig.askBeforeCall.toggleConfigBool());
        }
        // Downloads toggles
        else if (position == strictDownloadsRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.STRICT_DOWNLOADS));
        } else if (position == uploadBoostRow) {
            setChecked(view, NekoConfig.uploadBoost.toggleConfigBool());
        } else if (position == keepBgDownloadsRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.KEEP_BACKGROUND_DOWNLOADS));
        } else if (position == alwaysShowDownloadManagerRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.ALWAYS_SHOW_DOWNLOAD_MANAGER));
        } else if (position == saveToChatSubfolderRow) {
            setChecked(view, NaConfig.INSTANCE.getSaveToChatSubfolder().toggleConfigBool());
        } else if (position == savePathRow) {
            showCustomSavePathDialog();
        } else if (position == saveFilenameDateRow) {
            setChecked(view, TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.SAVE_FILENAME_DATE));
        }
    }

    private void showDoubleTapSeekDialog() {
        Context ctx = getParentActivity();
        if (ctx == null) {
            return;
        }
        CharSequence[] options = new CharSequence[]{"5s", "10s", "15s", "20s", "30s"};
        showDialog(new AlertDialog.Builder(ctx, getResourceProvider())
                .setTitle("Double-tap seek duration")
                .setItems(options, (d, which) -> {
                    ChatsConfig.doubleTapSeekDuration.setConfigInt(which);
                    if (listAdapter != null) {
                        listAdapter.notifyItemChanged(doubleTapSeekRow);
                    }
                })
                .setNegativeButton("Cancel", null)
                .create());
    }

    private void showCustomSavePathDialog() {
        Context context = getParentActivity();
        if (context == null) {
            return;
        }
        EditTextBoldCursor editText = new EditTextBoldCursor(context);
        editText.lineYFix = true;
        editText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18);
        editText.setText(NekoConfig.customSavePath.String());
        editText.setTextColor(getThemedColor(Theme.key_dialogTextBlack));
        editText.setHintColor(getThemedColor(Theme.key_groupcreate_hintText));
        editText.setHintText("Telegram");
        editText.setFocusable(true);
        editText.setSingleLine(true);
        editText.setBackground(null);
        editText.setLineColors(getThemedColor(Theme.key_windowBackgroundWhiteInputField),
                getThemedColor(Theme.key_windowBackgroundWhiteInputFieldActivated),
                getThemedColor(Theme.key_text_RedRegular));
        editText.setCursorColor(getThemedColor(Theme.key_windowBackgroundWhiteInputFieldActivated));
        editText.setPadding(0, dp(6), 0, dp(6));

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.addView(editText, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 24f, 0f, 24f, 4f));
        TextView hint = new TextView(context);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        hint.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteGrayText));
        hint.setText("Allowed characters: letters, numbers, ., _, -, /");
        container.addView(hint, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 24f, 0f, 24f, 10f));

        showDialog(new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Download directory")
                .setView(container)
                .setPositiveButton("Done", (dialog, which) -> {
                    String value = editText.getText() == null ? "" : editText.getText().toString().trim();
                    if (!TextUtils.isEmpty(value) && !SAVE_PATH_PATTERN.matcher(value).matches()) {
                        AndroidUtilities.shakeView(editText);
                        return;
                    }
                    NekoConfig.customSavePath.setConfigString(value);
                    if (listAdapter != null) {
                        listAdapter.notifyItemChanged(savePathRow);
                    }
                })
                .setNegativeButton("Cancel", null)
                .create());
    }

    private static void setChecked(View view, boolean checked) {
        if (view instanceof TextCheckCell) {
            ((TextCheckCell) view).setChecked(checked);
        }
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
                    PorterDuff.Mode.MULTIPLY));
            chevron.setVisibility(View.VISIBLE);
        }
    }

    private String seekDurationLabel() {
        String[] labels = new String[]{"5s", "10s", "15s", "20s", "30s"};
        int idx = ChatsConfig.doubleTapSeekDuration.Int();
        return idx >= 0 && idx < labels.length ? labels[idx] : "10s";
    }

    private class ListAdapter extends BaseListAdapter {

        public ListAdapter(Context context) {
            super(context);
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            if (viewType == TYPE_SLIDE) {
                SlideChooseView slide = new SlideChooseView(mContext, getResourceProvider());
                slide.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                return new org.telegram.ui.Components.RecyclerListView.Holder(slide);
            }
            return super.onCreateViewHolder(parent, viewType);
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position, boolean partial) {
            switch (holder.getItemViewType()) {
                case TYPE_HEADER: {
                    HeaderCell cell = (HeaderCell) holder.itemView;
                    if (position == sendingHeaderRow) {
                        cell.setText("Sending");
                    } else if (position == videoGifHeaderRow) {
                        cell.setText("Video & GIF");
                    } else if (position == viewerHeaderRow) {
                        cell.setText("Viewer & Playback");
                    } else if (position == cameraHeaderRow) {
                        cell.setText("Round Videos & Camera");
                    } else if (position == attachCameraHeaderRow) {
                        cell.setText("Attachment Camera & Sound");
                    } else if (position == voiceHeaderRow) {
                        cell.setText("Voice Messages");
                    } else if (position == autoplayHeaderRow) {
                        cell.setText("Autoplay");
                    } else if (position == callsHeaderRow) {
                        cell.setText("Calls");
                    } else if (position == speedHeaderRow) {
                        cell.setText("Download & Upload Speed");
                    } else if (position == storageHeaderRow) {
                        cell.setText("Storage");
                    }
                    break;
                }
                case TYPE_SLIDE: {
                    SlideChooseView slide = (SlideChooseView) holder.itemView;
                    slide.setCallback(index -> GeneralConfig.downloadSpeedBoost.setConfigInt(index));
                    slide.setOptions(GeneralConfig.downloadSpeedBoost.Int(), "Off", "Fast", "Ultra");
                    break;
                }
                case TYPE_TEXT: {
                    TextCell cell = (TextCell) holder.itemView;
                    if (position == photosVideoLinkRow) {
                        cell.setTextAndIcon("Photos & Video", R.drawable.msg_media, true);
                    } else if (position == cameraSoundLinkRow) {
                        cell.setTextAndIcon("Camera & Sound", R.drawable.msg_camera, true);
                    } else if (position == voiceMusicLinkRow) {
                        cell.setTextAndIcon("Voice & Music", R.drawable.msg_voice_phone, true);
                    } else if (position == callsLinkRow) {
                        cell.setTextAndIcon("Calls", R.drawable.msg_calls, true);
                    } else if (position == downloadsLinkRow) {
                        cell.setTextAndIcon("Downloads", R.drawable.msg_download, false);
                    } else if (position == fullCameraSettingsRow) {
                        cell.setTextAndIcon("Advanced Camera & Transcribe", R.drawable.msg_settings, false);
                    }
                    applyChevron(cell);
                    break;
                }
                case TYPE_SETTINGS: {
                    TextSettingsCell cell = (TextSettingsCell) holder.itemView;
                    if (position == doubleTapSeekRow) {
                        cell.setTextAndValue("Double-tap seek duration", seekDurationLabel(), true);
                    } else if (position == savePathRow) {
                        String path = NekoConfig.customSavePath.String();
                        cell.setTextAndValue("Download directory", TextUtils.isEmpty(path) ? "Default" : path, true);
                    }
                    break;
                }
                case TYPE_CHECK: {
                    TextCheckCell cell = (TextCheckCell) holder.itemView;
                    if (position == cleanMetadataRow) {
                        cell.setTextAndValueAndCheck("Clean media metadata",
                                "Strip EXIF and identifying metadata before sending photos or videos.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.CLEAN_MEDIA_METADATA), true, true);
                    } else if (position == renameDocsRow) {
                        cell.setTextAndValueAndCheck("Rename files before sending",
                                "Show a rename button in the media/file picker before uploading.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.RENAME_FILE_BEFORE_SEND), true, true);
                    } else if (position == alwaysSendHdRow) {
                        cell.setTextAndCheck("Always send photos in HD", ChatsConfig.alwaysSendInHD.Bool(), true);
                    } else if (position == hdrPhotosRow) {
                        cell.setTextAndCheck("HDR photos", ChatsConfig.hdrPhotos.Bool(), true);
                    } else if (position == sendMp4AsVideoRow) {
                        cell.setTextAndCheck("Send MP4 documents as video", NaConfig.INSTANCE.getSendMp4DocumentAsVideo().Bool(), false);
                    } else if (position == preferOriginalQualityRow) {
                        cell.setTextAndCheck("Prefer original video quality", ChatsConfig.preferOriginalQuality.Bool(), true);
                    } else if (position == enhancedVideoBitrateRow) {
                        cell.setTextAndCheck("Enhanced video bitrate", NaConfig.INSTANCE.getEnhancedVideoBitrate().Bool(), true);
                    } else if (position == showSmallGifRow) {
                        cell.setTextAndCheck("Show small GIFs", NaConfig.INSTANCE.getShowSmallGIF().Bool(), true);
                    } else if (position == swipeToPipRow) {
                        cell.setTextAndCheck("Swipe to Picture-in-Picture", ChatsConfig.swipeToPip.Bool(), true);
                    } else if (position == unmuteVolumeRow) {
                        cell.setTextAndCheck("Unmute video with volume buttons", ChatsConfig.unmuteWithVolumeButtons.Bool(), true);
                    } else if (position == dontAutoplayWidgetsRow) {
                        cell.setTextAndCheck("Don't autoplay widgets", ChatsConfig.dontAutoplayWidgets.Bool(), false);
                    } else if (position == noBlurMediaRow) {
                        cell.setTextAndValueAndCheck("Remove blur on media spoilers",
                                "Display spoiler media clearly without tapping.", GeneralConfig.noBlurMedia(), true, true);
                    } else if (position == pauseVideoRow) {
                        cell.setTextAndCheck("Pause video on minimize", NekoConfig.autoPauseVideo.Bool(), true);
                    } else if (position == pauseRoundRow) {
                        cell.setTextAndCheck("Pause round video on minimize", ChatsConfig.pauseOnMinimizeRound.Bool(), false);
                    } else if (position == cameraMirrorRow) {
                        cell.setTextAndCheck("Mirror front camera", ChatsConfig.cameraMirrorMode.Bool(), true);
                    } else if (position == startWideAngleRow) {
                        cell.setTextAndCheck("Start with wide-angle camera", ChatsConfig.startWithWideAngleCamera.Bool(), true);
                    } else if (position == cameraStabilizationRow) {
                        cell.setTextAndCheck("Camera stabilization", ChatsConfig.cameraStabilization.Bool(), true);
                    } else if (position == extendedFpsRow) {
                        cell.setTextAndCheck("Extended FPS", ChatsConfig.extendedFramesPerSecond.Bool(), true);
                    } else if (position == zoomSliderRow) {
                        cell.setTextAndCheck("Zoom slider", ChatsConfig.zoomSlider.Bool(), true);
                    } else if (position == staticZoomRow) {
                        cell.setTextAndCheck("Static zoom", ChatsConfig.staticZoom.Bool(), true);
                    } else if (position == rememberCameraRow) {
                        cell.setTextAndCheck("Remember last used camera", ChatsConfig.rememberLastUsedCamera.Bool(), false);
                    } else if (position == muteShutterRow) {
                        cell.setTextAndCheck("Mute camera shutter", TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.MUTE_CAMERA_SHUTTER), true);
                    } else if (position == disableInstantCameraRow) {
                        cell.setTextAndCheck("Disable instant camera", NekoConfig.disableInstantCamera.Bool(), true);
                    } else if (position == saveCameraToGalleryRow) {
                        cell.setTextAndCheck("Save camera photos to gallery", NekoConfig.saveCameraToGallery.Bool(), true);
                    } else if (position == keepScreenOnRecRow) {
                        cell.setTextAndValueAndCheck("Keep screen on while recording",
                                "Prevent the screen from dimming during voice or round video recording.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.KEEP_SCREEN_ON_RECORDING), true, true);
                    } else if (position == voiceEnhanceRow) {
                        cell.setTextAndCheck("Noise suppression & voice enhance", NaConfig.INSTANCE.getNoiseSuppressAndVoiceEnhance().Bool(), true);
                    } else if (position == pauseVoiceRow) {
                        cell.setTextAndCheck("Pause voice on minimize", ChatsConfig.pauseOnMinimizeVoice.Bool(), true);
                    } else if (position == disableProximityRow) {
                        cell.setTextAndCheck("Disable proximity sensor", NekoConfig.disableProximityEvents.Bool(), false);
                    } else if (position == dontAutoplayNextVoiceRow) {
                        cell.setTextAndCheck("Disable next voice autoplay", NaConfig.INSTANCE.getDontAutoPlayNextVoice().Bool(), true);
                    } else if (position == disableNextMusicAutoplayRow) {
                        cell.setTextAndCheck("Disable next music autoplay", TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.DISABLE_NEXT_MUSIC_AUTOPLAY), false);
                    } else if (position == callRotationRow) {
                        cell.setTextAndCheck("Allow call screen rotation", TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.CALL_ROTATION), true);
                    } else if (position == disableCallDebugUploadRow) {
                        cell.setTextAndValueAndCheck("Disable call debug upload",
                                "Stop uploading VoIP diagnostics after calls end.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.DISABLE_CALL_DEBUG_UPLOAD), true, true);
                    } else if (position == disableCallRatingRow) {
                        cell.setTextAndCheck("Disable call rating prompt", TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.DISABLE_CALL_RATING), true);
                    } else if (position == confirmBeforeCallRow) {
                        cell.setTextAndCheck("Confirm before calling", NekoConfig.askBeforeCall.Bool(), false);
                    } else if (position == strictDownloadsRow) {
                        cell.setTextAndValueAndCheck("Strict downloads",
                                "Never mark partial or cancelled media transfers as finished; verifies full writes and drops late cancelled chunks.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.STRICT_DOWNLOADS), true, true);
                    } else if (position == uploadBoostRow) {
                        cell.setTextAndCheck("Faster uploads", NekoConfig.uploadBoost.Bool(), true);
                    } else if (position == keepBgDownloadsRow) {
                        cell.setTextAndValueAndCheck("Keep background downloads",
                                "Continue downloading files after leaving a chat.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.KEEP_BACKGROUND_DOWNLOADS), true, true);
                    } else if (position == alwaysShowDownloadManagerRow) {
                        cell.setTextAndValueAndCheck("Always show download manager",
                                "Keep the download manager shortcut accessible.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.ALWAYS_SHOW_DOWNLOAD_MANAGER), true, false);
                    } else if (position == saveToChatSubfolderRow) {
                        cell.setTextAndCheck("Save to chat subfolder", NaConfig.INSTANCE.getSaveToChatSubfolder().Bool(), true);
                    } else if (position == saveFilenameDateRow) {
                        cell.setTextAndValueAndCheck("Append date to saved filenames",
                                "Keep unique filenames when saving media.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.SAVE_FILENAME_DATE), true, false);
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
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            int t = holder.getItemViewType();
            return t == TYPE_TEXT || t == TYPE_CHECK || t == TYPE_SETTINGS;
        }

        @Override
        public int getItemViewType(int position) {
            if (position == sendingHeaderRow || position == videoGifHeaderRow || position == viewerHeaderRow
                    || position == cameraHeaderRow || position == attachCameraHeaderRow
                    || position == voiceHeaderRow || position == autoplayHeaderRow
                    || position == callsHeaderRow || position == speedHeaderRow || position == storageHeaderRow) {
                return TYPE_HEADER;
            } else if (position == sendingDividerRow || position == videoGifDividerRow
                    || position == cameraDividerRow || position == voiceDividerRow || position == speedDividerRow) {
                return TYPE_SHADOW;
            } else if (position == rootDividerRow || position == viewerDividerRow || position == attachCameraDividerRow
                    || position == autoplayDividerRow || position == callsDividerRow || position == storageDividerRow) {
                return TYPE_INFO_PRIVACY;
            } else if (position == downloadSpeedRow) {
                return TYPE_SLIDE;
            } else if (position == doubleTapSeekRow || position == savePathRow) {
                return TYPE_SETTINGS;
            } else if (position == photosVideoLinkRow || position == cameraSoundLinkRow
                    || position == voiceMusicLinkRow || position == callsLinkRow
                    || position == downloadsLinkRow || position == fullCameraSettingsRow) {
                return TYPE_TEXT;
            }
            return TYPE_CHECK;
        }
    }
}
