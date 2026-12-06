package com.winlator.cmod.customcontrols.compat;

import android.content.Context;
import android.hardware.display.DisplayManager;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.widget.Toast;

import com.winlator.cmod.core.FileUtils;
import com.winlator.cmod.core.UnitUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;

/**
 * Shim exposing the subset of PojavLauncher's {@code com.winlator.cmod.customcontrols.compat.Tools}
 * used by the ported Zalith/Yukari control editor.
 */
public class Tools {
    private static final String TAG = "ControlEditor";

    public static final Gson GLOBAL_GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Density-scaled metrics; initialized from the editor activity before use. */
    public static DisplayMetrics currentDisplayMetrics = new DisplayMetrics();

    /**
     * Initialises the control-layout coordinate space. Uses the real display
     * metrics rather than the window's, so {@code ${screen_width}} /
     * {@code ${screen_height}} mean the same thing in the editor and in the
     * in-game overlay even when the window is inset by the system bars.
     */
    public static void initMetrics(Context context) {
        if (context == null) return;

        DisplayMetrics metrics = new DisplayMetrics();
        DisplayManager displayManager = (DisplayManager) context.getSystemService(Context.DISPLAY_SERVICE);
        Display display = displayManager != null ? displayManager.getDisplay(Display.DEFAULT_DISPLAY) : null;
        if (display != null) {
            display.getRealMetrics(metrics);
        } else {
            metrics = context.getResources().getDisplayMetrics();
        }

        currentDisplayMetrics = metrics;
        CallbackBridge.physicalWidth = metrics.widthPixels;
        CallbackBridge.physicalHeight = metrics.heightPixels;
    }

    public static float dpToPx(float dp) {
        return dp * currentDisplayMetrics.density;
    }

    public static float pxToDp(float px) {
        return px / currentDisplayMetrics.density;
    }

    public static String read(String path) throws java.io.IOException {
        return FileUtils.readString(new File(path));
    }

    public static String read(File path) throws java.io.IOException {
        return FileUtils.readString(path);
    }

    public static void write(String path, String content) throws java.io.IOException {
        File file = new File(path);
        File parent = file.getParentFile();
        if (parent != null && !parent.isDirectory()) parent.mkdirs();
        FileUtils.writeString(file, content);
    }

    public static boolean isValidString(String string) {
        return string != null && !string.isEmpty();
    }

    public static void showError(Context ctx, Throwable e) {
        showError(ctx, e != null ? e.getMessage() : null, e, false);
    }

    public static void showError(final Context ctx, final Throwable e, final boolean exitIfOk) {
        showError(ctx, e != null ? e.getMessage() : null, e, exitIfOk);
    }

    public static void showError(final Context ctx, final String rolledMessage, final Throwable e) {
        showError(ctx, rolledMessage, e, false);
    }

    public static void showError(final Context ctx, final int rolledMessage, final Throwable e) {
        showError(ctx, ctx != null ? ctx.getString(rolledMessage) : null, e, false);
    }

    public static void showError(final Context ctx, final String rolledMessage, final Throwable e, boolean exitIfOk) {
        Log.e(TAG, rolledMessage == null ? "Error" : rolledMessage, e);
        if (ctx != null) {
            String msg = rolledMessage == null && e != null ? e.getMessage() : rolledMessage;
            if (msg == null) msg = "Unknown error";
            Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show();
        }
    }
}
