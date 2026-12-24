package dev.cluster;

import java.nio.file.OpenOption;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Path;

final class Config
{
    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("cluster-visuals.txt");
    }
    
    static void load() {
        try {
            if (!Files.exists(file(), new LinkOption[0])) {
                return;
            }
            final List<String> lines = Files.readAllLines(file());
            final Module[] values = Module.values();
            for (int length = values.length, i = 0; i < length; ++i) {
                final Module m = values[i];
                m.enabled = lines.contains(m.name());
                final Setting[] settings = m.settings;
                for (int length2 = settings.length, j = 0; j < length2; ++j) {
                    final Setting s = settings[j];
                    final String prefix = m.name() + "." + s.name + "=";
                    for (final String line : lines) {
                        if (!line.startsWith(prefix)) {
                            continue;
                        }
                        try {
                            s.set(Float.parseFloat(line.substring(prefix.length())));
                        }
                        catch (final NumberFormatException ex) {}
                    }
                }
            }
        }
        catch (final IOException e) {
            System.err.println("[Cluster] config load: " + String.valueOf(e));
        }
    }
    
    static void save() {
        final ArrayList<String> lines = new ArrayList<String>();
        final Module[] values = Module.values();
        for (int length = values.length, i = 0; i < length; ++i) {
            final Module m = values[i];
            if (m.enabled) {
                lines.add(m.name());
            }
            final Setting[] settings = m.settings;
            for (int length2 = settings.length, j = 0; j < length2; ++j) {
                final Setting s = settings[j];
                lines.add(m.name() + "." + s.name + "=" + s.value);
            }
        }
        try {
            Files.write(file(), lines, new OpenOption[0]);
        }
        catch (final IOException e) {
            System.err.println("[Cluster] config save: " + String.valueOf(e));
        }
    }
}
