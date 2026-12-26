package ru.veylance.client.util;

import com.sun.jna.platform.win32.User32;
import com.sun.jna.ptr.IntByReference;

/** Hides only this process's visible windows so a relay can keep the session alive. */
public final class WindowHider {
    private WindowHider() {}

    public static boolean hideOwnWindows() {
        try {
            User32 user32 = User32.INSTANCE;
            int pid = (int)ProcessHandle.current().pid();
            boolean[] hidden = {false};
            user32.EnumWindows((hwnd, data) -> {
                IntByReference owner = new IntByReference();
                user32.GetWindowThreadProcessId(hwnd, owner);
                if (owner.getValue() == pid && user32.IsWindowVisible(hwnd)) {
                    user32.ShowWindow(hwnd, 0);
                    hidden[0] = true;
                }
                return true;
            }, null);
            return hidden[0];
        } catch (Throwable ignored) {
            return false;
        }
    }
}
