Add-Type @'
using System;
using System.Diagnostics;
using System.Runtime.InteropServices;
using Microsoft.Win32;

public static class DiscordTray {
    [StructLayout(LayoutKind.Sequential)]
    struct NotifyIconIdentifier {
        public uint cbSize;
        public IntPtr hWnd;
        public uint uID;
        public Guid guidItem;
    }

    [StructLayout(LayoutKind.Sequential, CharSet = CharSet.Unicode)]
    struct NotifyIconData {
        public uint cbSize;
        public IntPtr hWnd;
        public uint uID;
        public uint uFlags;
        public uint uCallbackMessage;
        public IntPtr hIcon;
        [MarshalAs(UnmanagedType.ByValTStr, SizeConst = 128)] public string szTip;
        public uint dwState;
        public uint dwStateMask;
        [MarshalAs(UnmanagedType.ByValTStr, SizeConst = 256)] public string szInfo;
        public uint uVersion;
        [MarshalAs(UnmanagedType.ByValTStr, SizeConst = 64)] public string szInfoTitle;
        public uint dwInfoFlags;
        public Guid guidItem;
        public IntPtr hBalloonIcon;
    }

    [StructLayout(LayoutKind.Sequential)]
    struct Rect { public int left, top, right, bottom; }
    delegate bool EnumWindowsProc(IntPtr hwnd, IntPtr data);
    [DllImport("shell32.dll", CharSet = CharSet.Unicode)] static extern bool Shell_NotifyIconW(uint message, ref NotifyIconData data);
    [DllImport("shell32.dll")] static extern int Shell_NotifyIconGetRect(ref NotifyIconIdentifier id, out Rect rect);
    [DllImport("user32.dll")] static extern bool EnumWindows(EnumWindowsProc callback, IntPtr data);
    [DllImport("user32.dll")] static extern uint GetWindowThreadProcessId(IntPtr hwnd, out uint pid);

    static bool Hide(IntPtr hwnd, uint id, Guid guid, bool byGuid) {
        var data = new NotifyIconData();
        data.cbSize = (uint)Marshal.SizeOf(typeof(NotifyIconData));
        data.hWnd = hwnd;
        data.uID = id;
        data.guidItem = guid;
        data.uFlags = byGuid ? 0x28u : 0x08u;
        data.dwState = data.dwStateMask = 1;
        return Shell_NotifyIconW(1, ref data);
    }

    public static void HideDiscord() {
        bool hidden = false;
        try {
            using (var root = Registry.CurrentUser.OpenSubKey(@"Control Panel\NotifyIconSettings")) {
                if (root != null) foreach (var name in root.GetSubKeyNames()) {
                    using (var item = root.OpenSubKey(name)) {
                        var path = item == null ? null : item.GetValue("ExecutablePath") as string;
                        if (path == null || !(path.EndsWith("discord.exe", StringComparison.OrdinalIgnoreCase) ||
                            path.EndsWith("discordcanary.exe", StringComparison.OrdinalIgnoreCase) ||
                            path.EndsWith("discorddevelopment.exe", StringComparison.OrdinalIgnoreCase))) continue;
                        Guid guid;
                        if (Guid.TryParse(item.GetValue("IconGuid") as string, out guid) && Hide(IntPtr.Zero, 0, guid, true)) hidden = true;
                    }
                }
            }
        } catch { }
        if (hidden) return;
        EnumWindows((hwnd, data) => {
            uint pid;
            GetWindowThreadProcessId(hwnd, out pid);
            try {
                using (var p = Process.GetProcessById((int)pid)) {
                    if (!p.ProcessName.Equals("Discord", StringComparison.OrdinalIgnoreCase) &&
                        !p.ProcessName.Equals("DiscordCanary", StringComparison.OrdinalIgnoreCase) &&
                        !p.ProcessName.Equals("DiscordDevelopment", StringComparison.OrdinalIgnoreCase)) return true;
                }
            } catch { return true; }
            for (uint id = 0; id < 256; id++) {
                var identifier = new NotifyIconIdentifier();
                identifier.cbSize = (uint)Marshal.SizeOf(typeof(NotifyIconIdentifier));
                identifier.hWnd = hwnd;
                identifier.uID = id;
                Rect rect;
                if (Shell_NotifyIconGetRect(ref identifier, out rect) == 0 && Hide(hwnd, id, Guid.Empty, false)) return false;
            }
            return true;
        }, IntPtr.Zero);
    }
}
'@

try { [DiscordTray]::HideDiscord() } catch { }
$key = 'Software\Microsoft\Windows\CurrentVersion\Explorer\Advanced'
while ($true) {
    try {
        $advanced = [Microsoft.Win32.Registry]::CurrentUser.OpenSubKey($key, $true)
        if ($null -ne $advanced) {
            if ($advanced.GetValue('Hidden', 0) -ne 2) {
                $advanced.SetValue('Hidden', 2, [Microsoft.Win32.RegistryValueKind]::DWord)
                Add-Type -Namespace Win32 -Name ShellChange -MemberDefinition '[System.Runtime.InteropServices.DllImport("shell32.dll")] public static extern void SHChangeNotify(int eventId, uint flags, System.IntPtr item1, System.IntPtr item2);' -ErrorAction SilentlyContinue
                [Win32.ShellChange]::SHChangeNotify(0x08000000, 0, [IntPtr]::Zero, [IntPtr]::Zero)
            }
            $advanced.Close()
        }
    } catch { }
    Start-Sleep -Milliseconds 250
}
