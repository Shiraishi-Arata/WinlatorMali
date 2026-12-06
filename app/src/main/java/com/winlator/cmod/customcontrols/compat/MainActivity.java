package com.winlator.cmod.customcontrols.compat;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.inputmethod.InputMethodManager;

import com.winlator.cmod.XServerDisplayActivity;

/**
 * Host-side hooks used by the ported editor. {@code ControlButton} calls these
 * for the special "Keyboard" and "Mouse" bindings, which in PojavLauncher live
 * on {@code MainActivity}.
 */
public class MainActivity {
    private static final String TAG = "MainActivityStub";

    /** Called by {@link XServerDisplayActivity} so the hooks reach the live UI. */
    public static void setCurrentActivity(Activity activity) {
        currentActivity = activity != null ? new java.lang.ref.WeakReference<>(activity) : null;
    }

    private static java.lang.ref.WeakReference<Activity> currentActivity;

    public static void switchKeyboardState() {
        Activity activity = currentActivity != null ? currentActivity.get() : null;
        if (activity == null) {
            Log.d(TAG, "switchKeyboardState: no activity");
            return;
        }
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0);
    }

    public static void toggleMouse(Context context) {
        Activity activity = currentActivity != null ? currentActivity.get() : null;
        if (activity == null && context instanceof Activity) activity = (Activity) context;
        if (activity instanceof XServerDisplayActivity) {
            ((XServerDisplayActivity) activity).toggleVirtualMouse();
        } else {
            Log.d(TAG, "toggleMouse: not in a game");
        }
    }

    public static void showKeyboard(Context context) {
        if (context == null) return;
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0);
    }
}
