package de.soulzmc.cpucustomizer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;

/** Liest und schreibt die C2ME-Config und die eigene kleine Einstellungsdatei. */
final class Settings {
    private static final Pattern WORKERS =
            Pattern.compile("(?m)^([ \\t]*globalExecutorParallelism[ \\t]*=[ \\t]*)([^\\r\\n#]*)");

    static volatile boolean priorities;
    static int workers; // 0 = C2ME-Standard
    static int core = 0; // Kern fuer den Haupt-Thread, 0 = alle

    static Path c2me() { return FabricLoader.getInstance().getConfigDir().resolve("c2me.toml"); }
    private static Path own() { return FabricLoader.getInstance().getConfigDir().resolve("cpu-customizer.txt"); }

    static boolean hasWorkerSetting() {
        try {
            return WORKERS.matcher(Files.readString(c2me())).find();
        } catch (IOException e) {
            return false;
        }
    }

    static void load() {
        try {
            if (Files.exists(own())) {
                for (String line : Files.readAllLines(own())) {
                    if (line.startsWith("priorities=")) priorities = line.equals("priorities=true");
                    if (line.startsWith("core=")) core = Integer.parseInt(line.substring(5).trim());
                }
            }
            Matcher m = WORKERS.matcher(Files.readString(c2me()));
            if (m.find()) workers = Integer.parseInt(m.group(2).trim());
        } catch (IOException | NumberFormatException e) {
            workers = 0; // Datei fehlt oder Wert ist "default"
        }
    }

    static void save() {
        try {
            Files.writeString(own(), "priorities=" + priorities + "\ncore=" + core);
            if (!Files.exists(c2me())) return;
            String text = Files.readString(c2me());
            String value = workers == 0 ? "\"default\"" : Integer.toString(workers);
            String changed = WORKERS.matcher(text).replaceFirst("$1" + Matcher.quoteReplacement(value));
            if (!changed.equals(text)) Files.writeString(c2me(), changed);
        } catch (IOException e) {
            System.out.println("[CPU-Customizer] Speichern fehlgeschlagen: " + e);
        }
    }
}
