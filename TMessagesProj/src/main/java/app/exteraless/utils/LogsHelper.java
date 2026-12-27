package app.exteraless.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.PowerManager;
import android.os.Process;
import android.os.UserManager;

import androidx.core.content.FileProvider;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.Utilities;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import app.exteraless.settings.TelegatorFeaturesConfig;

/**
 * Port of entinyGram's LogsHelper + SystemInfo for Telegator's Logs & Debug screen.
 */
public final class LogsHelper {

    private static final String SYSTEM_PREFS = "systemConfig";
    private static final String LOGS_ENABLED_KEY = "logsEnabled";
    private static final long MAX_LOGS_BYTES = 25L * 1024L * 1024L;

    private static final boolean handlerFromStartup = BuildVars.LOGS_ENABLED;
    private static boolean handlerInstalled = false;
    private static final AtomicBoolean trimQueued = new AtomicBoolean(false);

    private LogsHelper() {}

    public static boolean isEnabled() {
        return BuildVars.LOGS_ENABLED;
    }

    public static void setEnabled(boolean enabled) {
        if (BuildVars.LOGS_ENABLED == enabled) {
            return;
        }
        BuildVars.LOGS_ENABLED = enabled;
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx != null) {
            SharedPreferences prefs = ctx.getSharedPreferences(SYSTEM_PREFS, Context.MODE_PRIVATE);
            prefs.edit().putBoolean(LOGS_ENABLED_KEY, enabled).apply();
        }
        if (enabled) {
            installFatalHandler();
            trimIfNeeded();
        } else {
            FileLog.cleanupLogs();
        }
    }

    private static void installFatalHandler() {
        if (handlerFromStartup || handlerInstalled) {
            return;
        }
        handlerInstalled = true;
        final Thread.UncaughtExceptionHandler past = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, exception) -> {
            FileLog.fatal(exception, false);
            if (past != null) {
                past.uncaughtException(thread, exception);
            }
        });
    }

    public static void trimIfNeeded() {
        if (!BuildVars.LOGS_ENABLED || !trimQueued.compareAndSet(false, true)) {
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            try {
                File dir = AndroidUtilities.getLogsDir();
                if (dir == null) {
                    return;
                }
                File[] arr = dir.listFiles();
                if (arr == null || arr.length == 0) {
                    return;
                }
                List<File> files = new ArrayList<>();
                long total = 0L;
                for (File f : arr) {
                    if (f != null && f.isFile()) {
                        files.add(f);
                        total += f.length();
                    }
                }
                files.sort(Comparator.comparingLong(File::lastModified));
                while (total > MAX_LOGS_BYTES && files.size() > 1) {
                    File oldest = files.remove(0);
                    total -= oldest.length();
                    oldest.delete();
                }
            } finally {
                trimQueued.set(false);
            }
        });
    }

    public static long computeSize() {
        File dir = AndroidUtilities.getLogsDir();
        return dir == null ? 0L : dirSize(dir);
    }

    private static long dirSize(File dir) {
        long sum = 0L;
        File[] list = dir.listFiles();
        if (list == null) {
            return 0L;
        }
        for (File f : list) {
            if (f != null) {
                sum += f.isFile() ? f.length() : dirSize(f);
            }
        }
        return sum;
    }

    public static File currentLogFile() {
        File dir = AndroidUtilities.getLogsDir();
        if (dir == null) {
            return null;
        }
        File[] list = dir.listFiles(f -> f != null && f.isFile() && f.getName().endsWith(".txt") && !f.getName().endsWith("_mtproto.txt"));
        if (list == null || list.length == 0) {
            return null;
        }
        File latest = null;
        for (File f : list) {
            if (latest == null || f.lastModified() > latest.lastModified()) {
                latest = f;
            }
        }
        return latest;
    }

    public static String buildSystemInfo() {
        StringBuilder sb = new StringBuilder();
        Context ctx = ApplicationLoader.applicationContext;
        sb.append("Telegator ").append(BuildVars.BUILD_VERSION_STRING);
        try {
            if (ctx != null) {
                android.content.pm.PackageInfo pi = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
                long code = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ? pi.getLongVersionCode() : pi.versionCode;
                sb.append(" (").append(pi.versionName).append(" / ").append(code).append(")");
            }
        } catch (Throwable ignored) {}
        sb.append("\nAndroid ").append(Build.VERSION.RELEASE).append(" (SDK ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("Device ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                .append(" (").append(Build.FINGERPRINT).append(")\n");
        sb.append("Performance class current=")
                .append(SharedConfig.performanceClassName(SharedConfig.getDevicePerformanceClass()))
                .append(", measured=")
                .append(SharedConfig.performanceClassName(SharedConfig.measureDevicePerformanceClass()))
                .append("\n");
        sb.append("Time ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.US).format(new Date())).append("\n");
        if (ctx != null) {
            try {
                UserManager um = (UserManager) ctx.getSystemService(Context.USER_SERVICE);
                long serial = um != null ? um.getSerialNumberForUser(Process.myUserHandle()) : -1;
                sb.append("User serial=").append(serial).append("\n");
            } catch (Throwable ignored) {}
            try {
                PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
                boolean exempt = pm != null && pm.isIgnoringBatteryOptimizations(ctx.getPackageName());
                sb.append("Battery optimization ").append(exempt ? "exempt" : "optimized").append("\n");
            } catch (Throwable ignored) {}
            try {
                ApplicationInfo ai = ctx.getApplicationInfo();
                sb.append("Install external=").append((ai.flags & ApplicationInfo.FLAG_EXTERNAL_STORAGE) != 0).append("\n");
                sb.append("External storage ").append(Environment.getExternalStorageState())
                        .append(" emulated=").append(Environment.isExternalStorageEmulated())
                        .append(" removable=").append(Environment.isExternalStorageRemovable()).append("\n");
            } catch (Throwable ignored) {}
            try {
                String[] perms = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), PackageManager.GET_PERMISSIONS).requestedPermissions;
                if (perms != null) {
                    Arrays.sort(perms);
                    sb.append("Storage/Media permissions:\n");
                    for (String p : perms) {
                        if (p.contains("STORAGE") || p.contains("READ_MEDIA_")) {
                            boolean granted = ctx.checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED;
                            if ("android.permission.MANAGE_EXTERNAL_STORAGE".equals(p) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                granted = Environment.isExternalStorageManager();
                            }
                            sb.append("  ").append(p.replace("android.permission.", "")).append("=").append(granted ? "granted" : "denied").append("\n");
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        sb.append("Logs redact=").append(TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.LOGS_REDACT)).append("\n");
        sb.append("Strict downloads=").append(TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.STRICT_DOWNLOADS)).append("\n");
        return sb.toString();
    }

    private static String redactLine(String line) {
        if (!TelegatorFeaturesConfig.isEnabled(TelegatorFeaturesConfig.LOGS_REDACT) || line == null) {
            return line;
        }
        String out = line.replaceAll("\\b\\+?\\d{8,15}\\b", "<redacted-num>");
        out = out.replaceAll("(?i)(token|api_key|apikey|password|secret|auth)[=:\"\\s]+[^\\s,\"']+", "$1=<redacted>");
        return out;
    }

    public static void shareCurrent(Activity activity, Utilities.Callback<Boolean> onDone) {
        stageAndShare(activity, "text/plain", true, onDone);
    }

    public static void shareZip(Activity activity, Utilities.Callback<Boolean> onDone) {
        stageAndShare(activity, "application/zip", false, onDone);
    }

    private static void stageAndShare(Activity activity, String mime, boolean singleText, Utilities.Callback<Boolean> onDone) {
        Utilities.globalQueue.postRunnable(() -> {
            File staged = null;
            try {
                File cacheDir = AndroidUtilities.getCacheDir();
                if (cacheDir != null) {
                    cacheDir.mkdirs();
                    File[] old = cacheDir.listFiles(f -> f != null && f.getName().startsWith("telegator-log"));
                    if (old != null) {
                        for (File f : old) {
                            f.delete();
                        }
                    }
                }
                String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
                if (singleText) {
                    File src = currentLogFile();
                    if (src != null && cacheDir != null) {
                        File dst = new File(cacheDir, "telegator-log-" + stamp + ".txt");
                        try (BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(dst));
                             java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(new FileInputStream(src), StandardCharsets.UTF_8))) {
                            out.write(buildSystemInfo().getBytes(StandardCharsets.UTF_8));
                            out.write("\n\n".getBytes(StandardCharsets.UTF_8));
                            String line;
                            while ((line = reader.readLine()) != null) {
                                out.write(redactLine(line).getBytes(StandardCharsets.UTF_8));
                                out.write('\n');
                            }
                        }
                        staged = dst;
                    }
                } else {
                    File dir = AndroidUtilities.getLogsDir();
                    if (dir != null && cacheDir != null) {
                        File dst = new File(cacheDir, "telegator-logs-" + stamp + ".zip");
                        byte[] buf = new byte[8192];
                        try (ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(dst)))) {
                            zos.putNextEntry(new ZipEntry("system_info.txt"));
                            zos.write(buildSystemInfo().getBytes(StandardCharsets.UTF_8));
                            zos.closeEntry();
                            File[] files = dir.listFiles();
                            if (files != null) {
                                for (File f : files) {
                                    if (f == null || !f.isFile()) {
                                        continue;
                                    }
                                    zos.putNextEntry(new ZipEntry(f.getName()));
                                    try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(f))) {
                                        int n;
                                        while ((n = bis.read(buf)) != -1) {
                                            zos.write(buf, 0, n);
                                        }
                                    }
                                    zos.closeEntry();
                                }
                            }
                        }
                        staged = dst;
                    }
                }
            } catch (Throwable e) {
                FileLog.e(e);
            }
            final File finalFile = staged;
            AndroidUtilities.runOnUIThread(() -> {
                if (finalFile == null || activity == null) {
                    if (onDone != null) {
                        onDone.run(false);
                    }
                    return;
                }
                try {
                    Uri uri = FileProvider.getUriForFile(activity,
                            ApplicationLoader.applicationContext.getPackageName() + ".provider", finalFile);
                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType(mime);
                    intent.putExtra(Intent.EXTRA_STREAM, uri);
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    activity.startActivity(Intent.createChooser(intent, "Share Logs"));
                    if (onDone != null) {
                        onDone.run(true);
                    }
                } catch (Throwable e) {
                    FileLog.e(e);
                    if (onDone != null) {
                        onDone.run(false);
                    }
                }
            });
        });
    }
}
