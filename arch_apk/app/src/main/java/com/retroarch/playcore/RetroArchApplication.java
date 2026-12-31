package com.retroarch.playcore;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.os.Environment;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class RetroArchApplication extends Application {
    private static final String TAG = "ArchBootstrap";
    private static final String PREFS_NAME = "arch_bootstrap_prefs";
    private static final String KEY_INIT_VERSION = "init_version";
    private static final int INIT_VERSION = 1;

    @Override
    public void onCreate() {
        super.onCreate();
        ensureInitialized(this);
    }

    public static File getConfigFile(Context ctx) {
        return new File(ctx.getFilesDir(), "arch.cfg");
    }

    public static synchronized void ensureInitialized(Context ctx) {
        try {
            File filesDir = ctx.getFilesDir();
            File cfgFile = getConfigFile(ctx);

            // Pasta interna comum para ROMs do usuário
            File userRoot = new File(Environment.getExternalStorageDirectory(), "Arch");
            File romsDir = new File(userRoot, "roms");
            File savesDir = new File(userRoot, "saves");
            File statesDir = new File(userRoot, "states");
            File screenshotsDir = new File(userRoot, "screenshots");

            mkdirSafe(romsDir);
            mkdirSafe(savesDir);
            mkdirSafe(statesDir);
            mkdirSafe(screenshotsDir);
            File configDir = new File(userRoot, "config");
            mkdirSafe(configDir);

            // Fallback interno caso o usuário ainda não tenha concedido permissão de armazenamento
            File internalSaves = new File(filesDir, "saves");
            File internalStates = new File(filesDir, "states");
            File internalScreenshots = new File(filesDir, "screenshots");
            mkdirSafe(internalSaves);
            mkdirSafe(internalStates);
            mkdirSafe(internalScreenshots);

            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            File legacyCfg = new File(filesDir, "retroarch.cfg");
            if (legacyCfg.exists()) {
                //noinspection ResultOfMethodCallIgnored
                legacyCfg.delete();
            }
            boolean needsCopy = prefs.getInt(KEY_INIT_VERSION, 0) < INIT_VERSION || !cfgFile.exists();

            if (needsCopy) {
                AssetManager am = ctx.getAssets();
                copyAssetDir(am, "assets", new File(filesDir, "assets"));
                copyAssetDir(am, "shaders", new File(filesDir, "shaders"));
                copyAssetDir(am, "autoconfig", new File(filesDir, "autoconfig"));
                File infoDir = new File(filesDir, "info");
                deleteRecursive(infoDir);
                mkdirSafe(infoDir);
                copyAssetDir(am, "info", infoDir);
                copyAssetDir(am, "system", new File(filesDir, "system"));

                String savePath = savesDir.canWrite() ? savesDir.getAbsolutePath() : internalSaves.getAbsolutePath();
                String statePath = statesDir.canWrite() ? statesDir.getAbsolutePath() : internalStates.getAbsolutePath();
                String shotPath = screenshotsDir.canWrite() ? screenshotsDir.getAbsolutePath() : internalScreenshots.getAbsolutePath();
                String configPath = savesDir.canWrite() ? new File(userRoot, "config").getAbsolutePath() : new File(filesDir, "config").getAbsolutePath();

                String cfg = readAssetString(am, "default_arch.cfg");
                cfg = setCfgKey(cfg, "libretro_directory", ctx.getApplicationInfo().nativeLibraryDir);
                cfg = setCfgKey(cfg, "libretro_info_path", new File(filesDir, "info").getAbsolutePath());
                cfg = setCfgKey(cfg, "assets_directory", new File(filesDir, "assets").getAbsolutePath());
                cfg = setCfgKey(cfg, "joypad_autoconfig_dir", new File(filesDir, "autoconfig").getAbsolutePath());
                cfg = setCfgKey(cfg, "video_shader_dir", new File(filesDir, "shaders").getAbsolutePath());
                cfg = setCfgKey(cfg, "system_directory", new File(filesDir, "system").getAbsolutePath());
                cfg = setCfgKey(cfg, "audio_filter_dir", new File(filesDir, "filters/audio").getAbsolutePath());
                cfg = setCfgKey(cfg, "video_filter_dir", new File(filesDir, "filters/video").getAbsolutePath());
                cfg = setCfgKey(cfg, "rgui_browser_directory", romsDir.getAbsolutePath());
                cfg = setCfgKey(cfg, "savefile_directory", savePath);
                cfg = setCfgKey(cfg, "savestate_directory", statePath);
                cfg = setCfgKey(cfg, "screenshot_directory", shotPath);
                cfg = setCfgKey(cfg, "rgui_config_directory", configPath);
                cfg = setCfgKey(cfg, "ozone_menu_color_theme", "gray_dark");
                cfg = setCfgKey(cfg, "camera_driver", "null");
                cfg = setCfgKey(cfg, "camera_allow", "false");
                cfg = setCfgKey(cfg, "location_driver", "null");
                cfg = setCfgKey(cfg, "location_allow", "false");
                cfg = setCfgKey(cfg, "midi_driver", "null");
                cfg = setCfgKey(cfg, "record_driver", "null");
                cfg = setCfgKey(cfg, "settings_show_recording", "false");
                cfg = setCfgKey(cfg, "settings_show_camera", "false");
                cfg = setCfgKey(cfg, "core_info_cache_enable", "false");
                cfg = setCfgKey(cfg, "input_enable_hotkey_btn", "nul");
                cfg = setCfgKey(cfg, "input_rewind_btn", "104");
                cfg = setCfgKey(cfg, "input_hold_fast_forward_btn", "105");
                cfg = setCfgKey(cfg, "input_save_state_btn", "106");
                cfg = setCfgKey(cfg, "input_load_state_btn", "107");
                cfg = setCfgKey(cfg, "rewind_enable", "true");
                cfg = setCfgKey(cfg, "menu_show_rewind", "true");
                cfg = setCfgKey(cfg, "settings_show_frame_throttle", "true");
                cfg = setCfgKey(cfg, "rewind_buffer_size", "20971520");
                cfg = setCfgKey(cfg, "rewind_granularity", "2");
                cfg = setCfgKey(cfg, "fastforward_frameskip", "true");
                cfg = setCfgKey(cfg, "input_menu_toggle_gamepad_combo", "4");
                cfg = setCfgKey(cfg, "video_scale_integer", "true");
                cfg = setCfgKey(cfg, "video_scale_integer_axis", "0");
                cfg = setCfgKey(cfg, "video_scale_integer_scaling", "2");

                writeString(cfgFile, cfg);
                prefs.edit().putInt(KEY_INIT_VERSION, INIT_VERSION).apply();
                Log.i(TAG, "Arch bootstrap completed: " + cfgFile.getAbsolutePath());
            } else {
                // Keep dynamic nativeLibraryDir & info path valid after app updates
                refreshCorePaths(cfgFile, ctx.getApplicationInfo().nativeLibraryDir,
                        new File(filesDir, "info").getAbsolutePath(),
                        savesDir.canWrite() ? userRoot.getAbsolutePath() : null);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Arch bootstrap error", t);
        }
    }

    private static void mkdirSafe(File dir) {
        try {
            if (!dir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            }
        } catch (Throwable ignored) {}
    }

    private static void copyAssetDir(AssetManager am, String assetPath, File outDir) throws IOException {
        String[] list = am.list(assetPath);
        if (list == null || list.length == 0) {
            copyAssetFile(am, assetPath, outDir);
            return;
        }
        mkdirSafe(outDir);
        for (String name : list) {
            String subAsset = assetPath + "/" + name;
            File subOut = new File(outDir, name);
            String[] subList = am.list(subAsset);
            if (subList != null && subList.length > 0) {
                copyAssetDir(am, subAsset, subOut);
            } else {
                copyAssetFile(am, subAsset, subOut);
            }
        }
    }

    private static void copyAssetFile(AssetManager am, String assetPath, File outFile) throws IOException {
        File parent = outFile.getParentFile();
        if (parent != null) mkdirSafe(parent);
        try (InputStream in = am.open(assetPath);
             OutputStream out = new FileOutputStream(outFile)) {
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
        }
    }

    private static String readAssetString(AssetManager am, String assetPath) throws IOException {
        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        try (InputStream in = am.open(assetPath)) {
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) != -1) {
                bos.write(buf, 0, n);
            }
        }
        return new String(bos.toByteArray(), StandardCharsets.UTF_8);
    }

    private static void writeString(File file, String content) throws IOException {
        File parent = file.getParentFile();
        if (parent != null) mkdirSafe(parent);
        try (OutputStream out = new FileOutputStream(file)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        File[] children = f.listFiles();
        if (children != null) {
            for (File c : children) deleteRecursive(c);
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }

    private static void refreshCorePaths(File cfgFile, String coreDir, String infoDir, String writableArchRoot) {
        try {
            if (!cfgFile.exists()) return;
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            try (InputStream in = new java.io.FileInputStream(cfgFile)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
            }
            String text = new String(bos.toByteArray(), StandardCharsets.UTF_8);
            text = setCfgKey(text, "libretro_directory", coreDir);
            text = setCfgKey(text, "libretro_info_path", infoDir);
            text = setCfgKey(text, "core_info_cache_enable", "false");
            if (writableArchRoot != null) {
                text = setCfgKey(text, "rgui_browser_directory", writableArchRoot + "/roms");
                text = setCfgKey(text, "savefile_directory", writableArchRoot + "/saves");
                text = setCfgKey(text, "savestate_directory", writableArchRoot + "/states");
                text = setCfgKey(text, "screenshot_directory", writableArchRoot + "/screenshots");
                text = setCfgKey(text, "rgui_config_directory", writableArchRoot + "/config");
            }
            writeString(cfgFile, text);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to refresh core paths", t);
        }
    }

    private static String setCfgKey(String text, String key, String value) {
        String line = key + " = \"" + value + "\"";
        String regex = "(?m)^" + key + "\\s*=.*$";
        if (java.util.regex.Pattern.compile(regex).matcher(text).find()) {
            return text.replaceAll(regex, java.util.regex.Matcher.quoteReplacement(line));
        }
        return text + (text.endsWith("\n") ? "" : "\n") + line + "\n";
    }
}
