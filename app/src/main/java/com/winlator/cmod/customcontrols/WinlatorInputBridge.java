package com.winlator.cmod.customcontrols;

import android.util.ArrayMap;

import com.winlator.cmod.customcontrols.compat.CallbackBridge;
import com.winlator.cmod.customcontrols.compat.LwjglGlfwKeycode;
import com.winlator.cmod.winhandler.MouseEventFlags;
import com.winlator.cmod.winhandler.WinHandler;
import com.winlator.cmod.xserver.Pointer;
import com.winlator.cmod.xserver.XKeycode;
import com.winlator.cmod.xserver.XServer;

import java.util.Map;

/**
 * Routes input produced by the ported Zalith/Yukari overlay into Winlator's
 * own X11 input pipeline, so on-screen buttons behave exactly like the legacy
 * {@code InputControlsView} ones.
 */
public class WinlatorInputBridge implements CallbackBridge.InputBridge {

    private static final byte MOUSE_WHEEL_DELTA = 120;

    /** GLFW keycodes (as stored in control layouts) to X11 keycodes. */
    private static final Map<Integer, XKeycode> GLFW_TO_X = new ArrayMap<>();

    static {
        // Printable keys
        put(LwjglGlfwKeycode.GLFW_KEY_SPACE, XKeycode.KEY_SPACE);
        put(LwjglGlfwKeycode.GLFW_KEY_APOSTROPHE, XKeycode.KEY_APOSTROPHE);
        put(LwjglGlfwKeycode.GLFW_KEY_COMMA, XKeycode.KEY_COMMA);
        put(LwjglGlfwKeycode.GLFW_KEY_MINUS, XKeycode.KEY_MINUS);
        put(LwjglGlfwKeycode.GLFW_KEY_PERIOD, XKeycode.KEY_PERIOD);
        put(LwjglGlfwKeycode.GLFW_KEY_SLASH, XKeycode.KEY_SLASH);
        for (int i = 0; i <= 9; i++) {
            put(LwjglGlfwKeycode.GLFW_KEY_0 + i, XKeycode.valueOf("KEY_" + i));
        }
        put(LwjglGlfwKeycode.GLFW_KEY_SEMICOLON, XKeycode.KEY_SEMICOLON);
        put(LwjglGlfwKeycode.GLFW_KEY_EQUAL, XKeycode.KEY_EQUAL);
        for (int i = 0; i < 26; i++) {
            put(LwjglGlfwKeycode.GLFW_KEY_A + i, XKeycode.valueOf("KEY_" + (char) ('A' + i)));
        }
        put(LwjglGlfwKeycode.GLFW_KEY_LEFT_BRACKET, XKeycode.KEY_BRACKET_LEFT);
        put(LwjglGlfwKeycode.GLFW_KEY_BACKSLASH, XKeycode.KEY_BACKSLASH);
        put(LwjglGlfwKeycode.GLFW_KEY_RIGHT_BRACKET, XKeycode.KEY_BRACKET_RIGHT);
        put(LwjglGlfwKeycode.GLFW_KEY_GRAVE_ACCENT, XKeycode.KEY_GRAVE);

        // Control keys
        put(LwjglGlfwKeycode.GLFW_KEY_ESCAPE, XKeycode.KEY_ESC);
        put(LwjglGlfwKeycode.GLFW_KEY_ENTER, XKeycode.KEY_ENTER);
        put(LwjglGlfwKeycode.GLFW_KEY_TAB, XKeycode.KEY_TAB);
        put(LwjglGlfwKeycode.GLFW_KEY_BACKSPACE, XKeycode.KEY_BKSP);
        put(LwjglGlfwKeycode.GLFW_KEY_INSERT, XKeycode.KEY_INSERT);
        put(LwjglGlfwKeycode.GLFW_KEY_DELETE, XKeycode.KEY_DEL);
        put(LwjglGlfwKeycode.GLFW_KEY_RIGHT, XKeycode.KEY_RIGHT);
        put(LwjglGlfwKeycode.GLFW_KEY_LEFT, XKeycode.KEY_LEFT);
        put(LwjglGlfwKeycode.GLFW_KEY_DOWN, XKeycode.KEY_DOWN);
        put(LwjglGlfwKeycode.GLFW_KEY_UP, XKeycode.KEY_UP);
        put(LwjglGlfwKeycode.GLFW_KEY_PAGE_UP, XKeycode.KEY_PRIOR);
        put(LwjglGlfwKeycode.GLFW_KEY_PAGE_DOWN, XKeycode.KEY_NEXT);
        put(LwjglGlfwKeycode.GLFW_KEY_HOME, XKeycode.KEY_HOME);
        put(LwjglGlfwKeycode.GLFW_KEY_END, XKeycode.KEY_END);
        put(LwjglGlfwKeycode.GLFW_KEY_CAPS_LOCK, XKeycode.KEY_CAPS_LOCK);
        put(LwjglGlfwKeycode.GLFW_KEY_SCROLL_LOCK, XKeycode.KEY_SCROLL_LOCK);
        put(LwjglGlfwKeycode.GLFW_KEY_NUM_LOCK, XKeycode.KEY_NUM_LOCK);
        put(LwjglGlfwKeycode.GLFW_KEY_PRINT_SCREEN, XKeycode.KEY_PRTSCN);

        // Function keys
        for (int i = 1; i <= 12; i++) {
            put(LwjglGlfwKeycode.GLFW_KEY_F1 + (i - 1), XKeycode.valueOf("KEY_F" + i));
        }

        // Keypad
        for (int i = 0; i <= 9; i++) {
            put(LwjglGlfwKeycode.GLFW_KEY_KP_0 + i, XKeycode.valueOf("KEY_KP_" + i));
        }
        put(LwjglGlfwKeycode.GLFW_KEY_KP_DECIMAL, XKeycode.KEY_KP_DEL);
        put(LwjglGlfwKeycode.GLFW_KEY_KP_DIVIDE, XKeycode.KEY_KP_DIVIDE);
        put(LwjglGlfwKeycode.GLFW_KEY_KP_MULTIPLY, XKeycode.KEY_KP_MULTIPLY);
        put(LwjglGlfwKeycode.GLFW_KEY_KP_SUBTRACT, XKeycode.KEY_KP_SUBTRACT);
        put(LwjglGlfwKeycode.GLFW_KEY_KP_ADD, XKeycode.KEY_KP_ADD);
        put(LwjglGlfwKeycode.GLFW_KEY_KP_ENTER, XKeycode.KEY_KP_ENTER);

        // Modifiers
        put(LwjglGlfwKeycode.GLFW_KEY_LEFT_SHIFT, XKeycode.KEY_SHIFT_L);
        put(LwjglGlfwKeycode.GLFW_KEY_LEFT_CONTROL, XKeycode.KEY_CTRL_L);
        put(LwjglGlfwKeycode.GLFW_KEY_LEFT_ALT, XKeycode.KEY_ALT_L);
        put(LwjglGlfwKeycode.GLFW_KEY_RIGHT_SHIFT, XKeycode.KEY_SHIFT_R);
        put(LwjglGlfwKeycode.GLFW_KEY_RIGHT_CONTROL, XKeycode.KEY_CTRL_R);
        put(LwjglGlfwKeycode.GLFW_KEY_RIGHT_ALT, XKeycode.KEY_ALT_R);
    }

    private static void put(int glfwKeycode, XKeycode xKeycode) {
        if (xKeycode != null) GLFW_TO_X.put(glfwKeycode, xKeycode);
    }

    private final XServer xServer;

    public WinlatorInputBridge(XServer xServer) {
        this.xServer = xServer;
    }

    @Override
    public void sendKeyPress(int keycode, int mods, boolean isDown) {
        XKeycode xKeycode = GLFW_TO_X.get(keycode);
        if (xKeycode == null || xKeycode == XKeycode.KEY_NONE) return;

        if (isDown) xServer.injectKeyPress(xKeycode);
        else xServer.injectKeyRelease(xKeycode);
    }

    @Override
    public void sendMouseButton(int button, boolean isDown) {
        Pointer.Button pointerButton = mapMouseButton(button);
        if (pointerButton == null) return;

        if (xServer.isRelativeMouseMovement()) {
            WinHandler winHandler = xServer.getWinHandler();
            if (winHandler != null) {
                winHandler.mouseEvent(MouseEventFlags.getFlagFor(pointerButton, isDown), 0, 0, 0);
            }
        } else if (isDown) {
            xServer.injectPointerButtonPress(pointerButton);
        } else {
            xServer.injectPointerButtonRelease(pointerButton);
        }
    }

    @Override
    public void sendScroll(double xoffset, double yoffset) {
        Pointer.Button pointerButton = yoffset > 0
                ? Pointer.Button.BUTTON_SCROLL_DOWN
                : Pointer.Button.BUTTON_SCROLL_UP;

        if (xServer.isRelativeMouseMovement()) {
            WinHandler winHandler = xServer.getWinHandler();
            if (winHandler != null) {
                int delta = pointerButton == Pointer.Button.BUTTON_SCROLL_UP ? MOUSE_WHEEL_DELTA : -MOUSE_WHEEL_DELTA;
                winHandler.mouseEvent(MouseEventFlags.WHEEL, 0, 0, delta);
            }
        } else {
            xServer.injectPointerButtonPress(pointerButton);
            xServer.injectPointerButtonRelease(pointerButton);
        }
    }

    @Override
    public void setModifiers(int keycode, boolean isDown) {
        // Modifier state is tracked by CallbackBridge itself.
    }

    private static Pointer.Button mapMouseButton(int button) {
        switch (button) {
            case LwjglGlfwKeycode.GLFW_MOUSE_BUTTON_LEFT:
                return Pointer.Button.BUTTON_LEFT;
            case LwjglGlfwKeycode.GLFW_MOUSE_BUTTON_RIGHT:
                return Pointer.Button.BUTTON_RIGHT;
            case LwjglGlfwKeycode.GLFW_MOUSE_BUTTON_MIDDLE:
                return Pointer.Button.BUTTON_MIDDLE;
            default:
                return null;
        }
    }
}
