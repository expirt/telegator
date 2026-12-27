package app.exteraless.settings;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.os.Debug;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.TextCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.ItemOptions;
import org.telegram.ui.Components.RecyclerListView;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.exteraless.utils.LogsHelper;
import tw.nekomimi.nekogram.settings.BaseNekoSettingsActivity;
import tw.nekomimi.nekogram.ui.cells.HeaderCell;

/**
 * 1:1 port of entinyGram's DebugSettingsActivity (tg://entinySettings/debug-open).
 */
public class OpenExteraDebugActivity extends BaseNekoSettingsActivity {

    private static final int TYPE_LOGS_ROW = 100;
    private static final int TYPE_HEAP_ROW = 101;

    private int logsHeaderRow;
    private int logsEnabledRow;
    private int logsRedactRow;
    private int logsActionsRow;
    private int heapActionsRow;
    private int logsDividerRow;

    private int toolsHeaderRow;
    private int copySysInfoRow;
    private int footerRow;

    private TextView logsSizeText;
    private TextView heapUsageText;
    private long logsSize = -1L;

    @Override
    protected void updateRows() {
        super.updateRows();

        logsHeaderRow = addRow("logsHeader");
        logsEnabledRow = addRow("logsEnabled");
        if (LogsHelper.isEnabled()) {
            logsRedactRow = addRow("logsRedact");
            logsActionsRow = addRow("logsActions");
            heapActionsRow = addRow("heapActions");
        } else {
            logsRedactRow = -1;
            logsActionsRow = -1;
            heapActionsRow = -1;
        }
        logsDividerRow = addRow();

        toolsHeaderRow = addRow("toolsHeader");
        copySysInfoRow = addRow("copySysInfo");
        footerRow = addRow();
    }

    @Override
    protected String getActionBarTitle() {
        return "Logs & Debug";
    }

    @Override
    public int getSearchGuid() {
        return 24600;
    }

    @Override
    public int getSearchIcon() {
        return R.drawable.msg_log;
    }

    @Override
    public String getSearchPrefix() {
        return "OEDebug";
    }

    @Override
    protected String getKey() {
        return "telegator_debug";
    }

    @Override
    protected BaseListAdapter createAdapter(Context context) {
        return new ListAdapter(context);
    }

    @Override
    protected void onItemClick(View view, int position, float x, float y) {
        if (position == logsEnabledRow) {
            if (LogsHelper.isEnabled()) {
                LogsHelper.setEnabled(false);
                if (view instanceof TextCheckCell) {
                    ((TextCheckCell) view).setChecked(false);
                }
                rebuildRowsAndNotify();
            } else {
                Activity activity = getParentActivity();
                if (activity == null) {
                    return;
                }
                showDialog(new AlertDialog.Builder(activity, getResourceProvider())
                        .setTitle("Enable App Logs?")
                        .setMessage("Telegator will record runtime diagnostics and errors locally (capped at 25 MB). Avoid sharing raw logs if redaction is disabled.")
                        .setPositiveButton("Enable", (d, w) -> {
                            LogsHelper.setEnabled(true);
                            refreshLogsSize();
                            rebuildRowsAndNotify();
                        })
                        .setNegativeButton("Cancel", null)
                        .create());
            }
        } else if (position == logsRedactRow) {
            boolean next = TelegatorFeaturesConfig.toggle(TelegatorFeaturesConfig.LOGS_REDACT);
            if (view instanceof TextCheckCell) {
                ((TextCheckCell) view).setChecked(next);
            }
        } else if (position == copySysInfoRow) {
            AndroidUtilities.addToClipboard(LogsHelper.buildSystemInfo());
            BulletinFactory.of(this).createCopyBulletin("System info copied").show();
        }
    }

    private void rebuildRowsAndNotify() {
        updateRows();
        if (listAdapter != null) {
            listAdapter.notifyDataSetChanged();
        }
    }

    private String logsSizeLabel() {
        return "Logs size: " + (logsSize < 0 ? "…" : AndroidUtilities.formatFileSize(logsSize));
    }

    private void refreshLogsSize() {
        logsSize = -1L;
        if (logsSizeText != null) {
            logsSizeText.setText(logsSizeLabel());
        }
        Utilities.globalQueue.postRunnable(() -> {
            long size = LogsHelper.computeSize();
            AndroidUtilities.runOnUIThread(() -> {
                logsSize = size;
                if (logsSizeText != null) {
                    logsSizeText.setText(logsSizeLabel());
                }
            });
        });
    }

    private void refreshHeapUsage() {
        if (heapUsageText == null) {
            return;
        }
        Runtime rt = Runtime.getRuntime();
        long used = rt.totalMemory() - rt.freeMemory();
        heapUsageText.setText("Heap: " + AndroidUtilities.formatFileSize(used)
                + " / " + AndroidUtilities.formatFileSize(rt.maxMemory()));
    }

    private ImageView makeIconButton(Context ctx, int iconRes, String desc, View.OnClickListener listener) {
        ImageView iv = new ImageView(ctx);
        iv.setImageResource(iconRes);
        iv.setColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteGrayIcon), PorterDuff.Mode.MULTIPLY);
        iv.setBackground(Theme.createSelectorDrawable(Theme.getColor(Theme.key_listSelector), Theme.RIPPLE_MASK_CIRCLE_20DP));
        iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        iv.setContentDescription(desc);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
        iv.setOnClickListener(listener);
        return iv;
    }

    private View createLogsActionRow(Context ctx) {
        LinearLayout row = new LinearLayout(ctx) {
            @Override
            protected void dispatchDraw(Canvas canvas) {
                super.dispatchDraw(canvas);
                canvas.drawLine(dp(20), getHeight() - 1f, getWidth(), getHeight(), Theme.dividerPaint);
            }
        };
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(50));
        row.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        row.setPadding(dp(21), 0, dp(8), 0);

        logsSizeText = new TextView(ctx);
        logsSizeText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        logsSizeText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f);
        logsSizeText.setText(logsSizeLabel());
        row.addView(logsSizeText, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        row.addView(makeIconButton(ctx, R.drawable.msg_delete, "Clear logs", v -> {
            FileLog.cleanupLogs();
            refreshLogsSize();
            BulletinFactory.of(this).createSimpleBulletin(R.raw.chats_infotip, "Logs cleared").show();
        }));
        row.addView(makeIconButton(ctx, R.drawable.msg_shareout, "Share logs", anchor -> {
            ItemOptions opts = ItemOptions.makeOptions(this, anchor);
            opts.add(R.drawable.msg_archive, "Share all logs (.zip)", () -> {
                Activity a = getParentActivity();
                if (a != null) {
                    LogsHelper.shareZip(a, ok -> {
                        if (!ok) {
                            BulletinFactory.of(this).createErrorBulletin("No logs available to share").show();
                        }
                    });
                }
            });
            opts.add(R.drawable.msg_log, "Share current log (.txt)", () -> {
                Activity a = getParentActivity();
                if (a != null) {
                    LogsHelper.shareCurrent(a, ok -> {
                        if (!ok) {
                            BulletinFactory.of(this).createErrorBulletin("No active log file found").show();
                        }
                    });
                }
            });
            opts.setGravity(Gravity.END).show();
        }));
        refreshLogsSize();
        return row;
    }

    private View createHeapActionRow(Context ctx) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(50));
        row.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        row.setPadding(dp(21), 0, dp(8), 0);

        heapUsageText = new TextView(ctx);
        heapUsageText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        heapUsageText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f);
        row.addView(heapUsageText, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        row.addView(makeIconButton(ctx, R.drawable.msg_reset, "Run GC", v -> {
            Runtime.getRuntime().gc();
            refreshHeapUsage();
            BulletinFactory.of(this).createSimpleBulletin(R.raw.chats_infotip, "Garbage collection finished").show();
        }));
        row.addView(makeIconButton(ctx, R.drawable.msg_download, "Save heap dump", v -> confirmHeapDump()));
        refreshHeapUsage();
        return row;
    }

    private void confirmHeapDump() {
        Activity activity = getParentActivity();
        if (activity == null) {
            return;
        }
        showDialog(new AlertDialog.Builder(activity, getResourceProvider())
                .setTitle("Create Heap Dump")
                .setMessage("This freezes the app briefly and saves an .hprof file inside the logs directory.")
                .setPositiveButton("Continue", (d, w) -> {
                    AlertDialog progress = new AlertDialog(activity, AlertDialog.ALERT_TYPE_MESSAGE);
                    progress.setMessage("Writing heap dump…");
                    progress.setCanCancel(false);
                    progress.show();
                    AndroidUtilities.runOnUIThread(() -> {
                        boolean ok = false;
                        try {
                            File dir = AndroidUtilities.getLogsDir();
                            if (dir != null) {
                                dir.mkdirs();
                                String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
                                File out = new File(dir, "telegator-heap-" + stamp + ".hprof");
                                Debug.dumpHprofData(out.getAbsolutePath());
                                ok = true;
                            }
                        } catch (Throwable e) {
                            FileLog.e(e);
                        } finally {
                            progress.dismiss();
                            refreshLogsSize();
                            refreshHeapUsage();
                        }
                        if (ok) {
                            BulletinFactory.of(this).createSimpleBulletin(R.raw.chats_infotip, "Heap dump saved to logs folder").show();
                        } else {
                            BulletinFactory.of(this).createErrorBulletin("Failed to write heap dump").show();
                        }
                    }, 150);
                })
                .setNegativeButton("Cancel", null)
                .create());
    }

    private class ListAdapter extends BaseListAdapter {

        public ListAdapter(Context context) {
            super(context);
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            if (viewType == TYPE_LOGS_ROW) {
                return new RecyclerListView.Holder(createLogsActionRow(mContext));
            } else if (viewType == TYPE_HEAP_ROW) {
                return new RecyclerListView.Holder(createHeapActionRow(mContext));
            }
            return super.onCreateViewHolder(parent, viewType);
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position, boolean partial) {
            switch (holder.getItemViewType()) {
                case TYPE_HEADER: {
                    HeaderCell cell = (HeaderCell) holder.itemView;
                    if (position == logsHeaderRow) {
                        cell.setText("Logs");
                    } else if (position == toolsHeaderRow) {
                        cell.setText("Diagnostics");
                    }
                    break;
                }
                case TYPE_CHECK: {
                    TextCheckCell cell = (TextCheckCell) holder.itemView;
                    if (position == logsEnabledRow) {
                        cell.setTextAndCheck("Enable Logs", LogsHelper.isEnabled(), LogsHelper.isEnabled());
                    } else if (position == logsRedactRow) {
                        cell.setTextAndValueAndCheck("Redact sensitive values",
                                "Masks phone numbers, tokens, and API keys when sharing logs.",
                                TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.LOGS_REDACT), true, true);
                    }
                    break;
                }
                case TYPE_TEXT: {
                    TextCell cell = (TextCell) holder.itemView;
                    if (position == copySysInfoRow) {
                        cell.setTextAndIcon("Copy system info", R.drawable.msg_copy, false);
                    }
                    break;
                }
                case TYPE_LOGS_ROW: {
                    refreshLogsSize();
                    break;
                }
                case TYPE_HEAP_ROW: {
                    refreshHeapUsage();
                    break;
                }
                case TYPE_INFO_PRIVACY: {
                    TextInfoPrivacyCell cell = (TextInfoPrivacyCell) holder.itemView;
                    cell.setText("Logs are capped at 25 MB and written locally only when enabled.");
                    break;
                }
            }
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            int type = holder.getItemViewType();
            return type == TYPE_CHECK || type == TYPE_TEXT;
        }

        @Override
        public int getItemViewType(int position) {
            if (position == logsHeaderRow || position == toolsHeaderRow) {
                return TYPE_HEADER;
            } else if (position == logsActionsRow) {
                return TYPE_LOGS_ROW;
            } else if (position == heapActionsRow) {
                return TYPE_HEAP_ROW;
            } else if (position == logsDividerRow) {
                return TYPE_SHADOW;
            } else if (position == footerRow) {
                return TYPE_INFO_PRIVACY;
            } else if (position == copySysInfoRow) {
                return TYPE_TEXT;
            }
            return TYPE_CHECK;
        }
    }
}
