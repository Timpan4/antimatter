package ee.vance.antimatter.bench;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/** A picture on the clipboard, with what every system brings along for that. The game itself can only copy text. */
final class Clip {
    private Clip() {
    }

    /** How this computer does it, best first. {@code file} is a PNG. */
    static List<ProcessBuilder> ways(String os, String wayland, String x11, Path file) {
        String s = os.toLowerCase(Locale.ROOT), p = file.toAbsolutePath().toString();
        if (s.contains("win")) {
            var b = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-STA", "-WindowStyle", "Hidden", "-Command",
                    "Add-Type -AssemblyName System.Windows.Forms,System.Drawing; $i=[System.Drawing.Image]::FromFile($env:AM_PICTURE); [System.Windows.Forms.Clipboard]::SetImage($i); $i.Dispose()");
            b.environment().put("AM_PICTURE", p);   // a path is never part of a command
            return List.of(b);
        }
        if (s.contains("mac")) {
            var b = new ProcessBuilder("osascript", "-e", "set the clipboard to (read (POSIX file (system attribute \"AM_PICTURE\")) as \u00abclass PNGf\u00bb)");
            b.environment().put("AM_PICTURE", p);
            return List.of(b);
        }
        var out = new java.util.ArrayList<ProcessBuilder>();
        if (wayland != null && !wayland.isBlank()) out.add(new ProcessBuilder("wl-copy", "--type", "image/png").redirectInput(file.toFile()));
        if (x11 != null && !x11.isBlank()) out.add(new ProcessBuilder("xclip", "-selection", "clipboard", "-t", "image/png", "-i", p));
        return out;
    }

    /** Not on the render thread. True: the picture is on the clipboard. */
    static boolean put(Path file) {
        for (ProcessBuilder b : ways(System.getProperty("os.name", ""), System.getenv("WAYLAND_DISPLAY"), System.getenv("DISPLAY"), file)) {
            Process p = null;
            try {
                // The helpers for Linux stay alive as long as the picture is offered. They must not hold a pipe of the game.
                p = b.redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(ProcessBuilder.Redirect.DISCARD).start();
                if (p.waitFor(12, TimeUnit.SECONDS) && p.exitValue() == 0) return true;
                p.destroy();
            } catch (IOException e) {
                // not installed: the next way
            } catch (InterruptedException e) {
                if (p != null) p.destroy();
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }
}
