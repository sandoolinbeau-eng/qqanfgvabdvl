package dev.foundation.game;

import java.util.Locale;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;

/** DonutSMP 9x9 region minimap. */
final class RegionMap {
    private static final String[] GRID = {"OWWWEEEEE", "OWWWEEEEE", "OWWWEEEEE", "OOOWEEEEE", "AAAAEEEEE", "AUUCCCCCE", "AUUCCCCCE", "CUCCCCCCC", "CUUUUUUCC"};
    private static final char[] LEGEND_CHARS = {'O', 'W', 'E', 'A', 'U', 'C'};
    private static final String[] LEGEND_NAMES = {"Oceania", "NA West", "NA East", "Asia", "EU West", "EU Central"};
    private int lastRegion = Integer.MIN_VALUE;

    void clear() {
        this.lastRegion = Integer.MIN_VALUE;
    }

    void tick(class_310 c, Settings s) {
        if (c.field_1724 == null) {
            return;
        }
        int cx = cell(c.field_1724.method_23317());
        int cz = cell(c.field_1724.method_23321());
        int idx = cz * 9 + cx;
        if (idx != this.lastRegion) {
            this.lastRegion = idx;
            if (s.rmAlerts) {
                char ch = GRID[cz].charAt(cx);
                String text = "Region: " + regionName(ch) + " #" + (idx + 1);
                Notifications.post(Notifications.Kind.INFO, "Region Map", text);
                KuroBase.chat(c, "\u00a7b[Region] \u00a7f" + text);
            }
        }
    }

    private static int cell(double coord) {
        int n = (int)Math.floor((coord + 225000.0) / 50000.0);
        return Math.max(0, Math.min(8, n));
    }

    private static char letter(int cx, int cz) {
        return GRID[Math.max(0, Math.min(8, cz))].charAt(Math.max(0, Math.min(8, cx)));
    }

    private static int color(char ch) {
        return switch (ch) {
            case 'O' -> 13394523;
            case 'W' -> 14526770;
            case 'E' -> 14179108;
            case 'A' -> 7686104;
            case 'U' -> 4171341;
            case 'C' -> 3438804;
            default -> 0x666666;
        };
    }

    private static String regionName(char ch) {
        return switch (ch) {
            case 'O' -> "Oceania";
            case 'W' -> "NA West";
            case 'E' -> "NA East";
            case 'A' -> "Asia";
            case 'U' -> "EU West";
            case 'C' -> "EU Central";
            default -> "Unknown";
        };
    }

    private static String shortCoord(double d) {
        if (Math.abs(d) >= 1000.0) {
            long n = Math.round(Math.abs(d) / 100.0);
            return (d < 0.0 ? "-" : "") + n / 10L + "." + n % 10L + "k";
        }
        return String.valueOf(Math.round(d));
    }

    void render(class_310 c, class_332 g, int width, int height, Settings s) {
        if (c.field_1724 == null) {
            return;
        }
        class_327 tr = c.field_1772;
        int size = Math.max(45, Math.min(400, Math.round((float)s.rmSize * (float)s.rmScale / 100.0f)));
        int marginX = s.rmMarginX;
        int marginY = s.rmMarginY;
        int x = switch (s.rmPos) {
            case 1 -> marginX;
            case 2 -> width - marginX - size;
            case 3 -> marginX;
            default -> width - marginX - size;
        };
        int y = s.rmPos >= 2 ? height - marginY - size - 52 : marginY + 20;
        int alpha = Math.round(255.0f * Math.max(0.2f, Math.min(1.0f, (float)s.rmOpacity / 100.0f)));
        int panel = Ui.alpha(986898, Math.round(255.0f * (float)s.rmOpacity / 100.0f * 0.93f));
        Ui.panel(g, x - 3, y - 3, size + 6, size + 6, 6, panel);
        Ui.stroke(g, x - 3, y - 3, size + 6, size + 6, 6, Ui.alpha(0x9090B, alpha));
        int cellSize = Math.max(1, size / 9);
        int used = cellSize * 9;
        int ox = x + (size - used) / 2;
        int oy = y + (size - used) / 2;
        double px = c.field_1724.method_23317();
        double pz = c.field_1724.method_23321();
        int pcx = cell(px);
        int pcz = cell(pz);
        for (int cz = 0; cz < 9; ++cz) {
            for (int cx = 0; cx < 9; ++cx) {
                int col = color(GRID[cz].charAt(cx));
                boolean here = cx == pcx && cz == pcz;
                int cellColor = Ui.alpha(col, here ? Math.min(255, alpha + 20) : Math.max(24, alpha - 24));
                Ui.fill(g, ox + cx * cellSize, oy + cz * cellSize, ox + (cx + 1) * cellSize, oy + (cz + 1) * cellSize, cellColor);
                if (cellSize >= 14) {
                    Ui.stroke(g, ox + cx * cellSize, oy + cz * cellSize, cellSize, cellSize, 0, Ui.alpha(0xFFFFFF, 22));
                    if (s.rmNumbers) {
                        String num = String.valueOf(cz * 9 + cx + 1);
                        Ui.centered(g, tr, num, Ui.MONO, ox + cx * cellSize + cellSize / 2, oy + cz * cellSize + cellSize / 2 - 3, Ui.alpha(here ? -1 : 0xFFFFFF, here ? 255 : 150));
                    }
                }
            }
        }
        // current cell marker
        Ui.stroke(g, ox + pcx * cellSize, oy + pcz * cellSize, cellSize, cellSize, 0, 0xFFFFFFFF);
        // player dot
        int dotX = ox + (int)Math.round(Math.clamp((px + 225000.0) / 450000.0, 0.0, 1.0) * (double)used);
        int dotY = oy + (int)Math.round(Math.clamp((pz + 225000.0) / 450000.0, 0.0, 1.0) * (double)used);
        Ui.fill(g, dotX - 2, dotY - 2, dotX + 3, dotY + 3, -16777216);
        Ui.fill(g, dotX - 1, dotY - 1, dotX + 2, dotY + 2, -1);
        // header
        int idx = pcz * 9 + pcx;
        String title = "Region";
        String region = regionName(letter(pcx, pcz)) + " #" + (idx + 1);
        Ui.text(g, tr, title, Ui.MONO, x + 5, y + 5, -5066053);
        int tw = Ui.width(tr, title, Ui.MONO);
        Ui.right(g, tr, region, Ui.STRONG, x + size - 5, y + 5, color(letter(pcx, pcz)));
        int below = y + size + 6;
        if (s.rmCoords) {
            boolean oob = px < -225000.0 || px > 225000.0 || pz < -225000.0 || pz > 225000.0;
            String coords = "X: " + shortCoord(px) + "  Z: " + shortCoord(pz) + (oob ? " (OOB)" : "");
            Ui.text(g, tr, coords, Ui.MONO, x, below, -3881780);
            below += 14;
        }
        if (s.rmLegend) {
            int sw = Math.max(18, size / LEGEND_CHARS.length);
            for (int i = 0; i < LEGEND_CHARS.length; ++i) {
                int lx = x + i * sw;
                Ui.fill(g, lx, below + 2, lx + 5, below + 7, color(LEGEND_CHARS[i]));
                if (sw >= 30) {
                    Ui.text(g, tr, String.valueOf(LEGEND_CHARS[i]), Ui.MONO, lx + 7, below, -5066053);
                }
            }
        }
    }
}
