package dev.cluster;

import java.nio.file.OpenOption;
import java.util.List;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Path;

final class CrosshairGrid
{
    private static boolean[] cells;
    
    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("cluster-crosshair.txt");
    }
    
    static boolean[] cells() {
        if (CrosshairGrid.cells == null) {
            CrosshairGrid.cells = new boolean[225];
            for (int i = 3; i < 12; ++i) {
                if (Math.abs(i - 7) > 1) {
                    CrosshairGrid.cells[105 + i] = true;
                    CrosshairGrid.cells[i * 15 + 7] = true;
                }
            }
            try {
                if (Files.exists(file(), new LinkOption[0])) {
                    final String join = String.join("", Files.readAllLines(file()));
                    for (int index = 0; index < 225 && index < join.length(); ++index) {
                        CrosshairGrid.cells[index] = (join.charAt(index) == '1');
                    }
                }
            }
            catch (final IOException obj) {
                System.err.println("[Cluster] crosshair load: " + String.valueOf(obj));
            }
        }
        return CrosshairGrid.cells;
    }
    
    static void save() {
        final StringBuilder sb = new StringBuilder();
        final boolean[] cells = cells();
        for (int length = cells.length, i = 0; i < length; ++i) {
            sb.append((char)(cells[i] ? 49 : 48));
        }
        try {
            Files.write(file(), List.of(sb.toString()), new OpenOption[0]);
        }
        catch (final IOException obj) {
            System.err.println("[Cluster] crosshair save: " + String.valueOf(obj));
        }
    }
}
