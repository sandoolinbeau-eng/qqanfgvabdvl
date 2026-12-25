package dev.foundation.game;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_4587;
import net.minecraft.class_310;

/** Seed based cave overlay, rendered as floor/ceiling/full shell cells. */
final class CaveAnalyzer {
    private final ArrayList<Cell> cells = new ArrayList<Cell>();
    private final ArrayList<Cell> snapshot = new ArrayList<Cell>();
    private String key = "";
    private boolean scanning;
    private int minX;
    private int maxX;
    private int minZ;
    private int maxZ;
    private int minY;
    private int maxY;
    private int step;
    private int x;
    private int y;
    private int z;
    private boolean ceiling;
    private long seed;
    private int style;
    private boolean dirty;

    static final class Cell {
        final int x;
        final int y;
        final int z;
        final int layer;

        Cell(int x, int y, int z, int layer) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.layer = layer;
        }
    }

    void clear() {
        this.cells.clear();
        this.snapshot.clear();
        this.key = "";
        this.scanning = false;
        this.dirty = false;
    }

    void idle() {
        this.snapshot.clear();
        this.cells.clear();
        this.scanning = false;
        this.key = "";
    }

    void tick(class_310 c, Settings s) {
        if (c.field_1687 == null || c.field_1724 == null) {
            return;
        }
        int res = Math.max(1, Math.min(4, s.caRes));
        int rangeChunks = s.caRange <= 0 ? 4 : Math.min(8, s.caRange);
        int range = rangeChunks * 16;
        int range2 = (range + res - 1) / res * res;
        int minY = Math.max(-64, Math.min(64, s.caMinY));
        int maxY = Math.max(minY + res, Math.min(128, s.caMaxY));
        long seed = parseSeed(s.caSeed) ^ (s.caDimension == 1 ? 0x9E3779B97F4A7C15L : 0x243F6A8885A308D3L);
        int pcx = c.field_1724.method_24515().method_10263();
        int pcz = c.field_1724.method_24515().method_10260();
        String nowKey = s.caSeed + "|" + s.caDimension + "|" + s.caStyle + "|" + minY + "|" + maxY + "|" + res + "|" + rangeChunks + "|" + s.caMaxQuads + "|" + (Math.floorDiv(pcx, 16)) + "|" + (Math.floorDiv(pcz, 16));
        if (!nowKey.equals(this.key)) {
            this.key = nowKey;
            this.seed = seed;
            this.style = Math.max(0, Math.min(2, s.caStyle));
            this.step = res;
            this.minY = minY;
            this.maxY = maxY;
            this.minX = Math.floorDiv(pcx - range, res) * res;
            this.maxX = this.minX + range2;
            this.minZ = Math.floorDiv(pcz - range, res) * res;
            this.maxZ = this.minZ + range2;
            this.x = this.minX;
            this.y = minY;
            this.z = this.minZ;
            this.cells.clear();
            this.snapshot.clear();
            this.scanning = true;
            this.dirty = false;
            this.ceiling = false;
        }
        if (!this.scanning) {
            return;
        }
        int cap = Math.max(1000, Math.min(60000, s.caMaxQuads));
        int budget = 9000;
        while (budget > 0 && this.scanning) {
            --budget;
            if (this.caveAt(this.x, this.y, this.z)) {
                boolean floor = !this.caveAt(this.x, this.y - this.step, this.z);
                boolean roof = !floor && this.style >= 1 && !this.caveAt(this.x, this.y + this.step, this.z);
                boolean wanted = this.style == 2 ? (floor || roof || ((this.x + this.y + this.z) & 3) == 0) : floor || roof;
                if (wanted && (this.style == 2 || this.style == 1 || floor)) {
                    this.cells.add(new Cell(this.x, this.y, this.z, floor ? 0 : 1));
                    if (this.cells.size() >= cap) {
                        this.finishScan();
                        break;
                    }
                }
            }
            this.z += this.step;
            if (this.z > this.maxZ) {
                this.z = this.minZ;
                this.x += this.step;
                if (this.x > this.maxX) {
                    this.x = this.minX;
                    this.y += this.step;
                    if (this.y > this.maxY) {
                        this.finishScan();
                    }
                }
            }
        }
    }

    private void finishScan() {
        this.scanning = false;
        this.snapshot.clear();
        this.snapshot.addAll(this.cells);
        this.dirty = false;
    }

    private static long parseSeed(String text) {
        if (text != null) {
            String t = text.trim();
            try {
                return Long.parseLong(t);
            }
            catch (NumberFormatException ignored) {
                if (!t.isEmpty()) {
                    long h = 1125899906842597L;
                    for (int i = 0; i < t.length(); ++i) {
                        h = 31L * h + (long)t.charAt(i);
                    }
                    return h;
                }
            }
        }
        return 6608149111735331168L;
    }

    private boolean caveAt(int x, int y, int z) {
        if (y < this.minY - 32 || y > this.maxY + 32) {
            return false;
        }
        double sx = (double)x * 0.055 + (double)this.seed * 1.0E-9;
        double sy = (double)y * 0.075;
        double sz = (double)z * 0.055 - (double)this.seed * 2.0E-9;
        double n = this.noise(sx, sy, sz, this.seed);
        double m = this.noise(sx * 1.9 + 17.0, sy * 1.7, sz * 1.9 - 11.0, this.seed ^ 0x5DEECE66DL);
        double v = n * 0.68 + m * 0.32;
        double threshold = this.style == 2 ? 0.58 : 0.61;
        // keep a solid floor and roof band so cells form readable slabs
        if (y <= this.minY + 1 || y >= this.maxY - 1) {
            return false;
        }
        return v > threshold;
    }

    private double noise(double x, double y, double z, long seed) {
        int ix = (int)Math.floor(x);
        int iy = (int)Math.floor(y);
        int iz = (int)Math.floor(z);
        double fx = x - (double)ix;
        double fy = y - (double)iy;
        double fz = z - (double)iz;
        fx = fx * fx * (3.0 - 2.0 * fx);
        fy = fy * fy * (3.0 - 2.0 * fy);
        fz = fz * fz * (3.0 - 2.0 * fz);
        double c000 = hash01(ix, iy, iz, seed);
        double c100 = hash01(ix + 1, iy, iz, seed);
        double c010 = hash01(ix, iy + 1, iz, seed);
        double c110 = hash01(ix + 1, iy + 1, iz, seed);
        double c001 = hash01(ix, iy, iz + 1, seed);
        double c101 = hash01(ix + 1, iy, iz + 1, seed);
        double c011 = hash01(ix, iy + 1, iz + 1, seed);
        double c111 = hash01(ix + 1, iy + 1, iz + 1, seed);
        double x00 = c000 + (c100 - c000) * fx;
        double x10 = c010 + (c110 - c010) * fx;
        double x01 = c001 + (c101 - c001) * fx;
        double x11 = c011 + (c111 - c011) * fx;
        double y0 = x00 + (x10 - x00) * fy;
        double y1 = x01 + (x11 - x01) * fy;
        return y0 + (y1 - y0) * fz;
    }

    private static double hash01(int x, int y, int z, long seed) {
        long h = seed + (long)x * 0x9E3779B97F4A7C15L + (long)y * 0xC2B2AE3D27D4EB4FL + (long)z * 0x165667B19E3779F9L;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        h ^= h >>> 31;
        return (double)(h >>> 11) * (1.0 / 9007199254740992.0);
    }

    void render(class_310 c, class_4587 m, class_243 cam, double t, Settings s) {
        if (this.snapshot.isEmpty()) {
            return;
        }
        // limit cells to those actually nearby to keep frame cost predictable
        int max = Math.min(this.snapshot.size(), Math.max(1000, Math.min(60000, s.caMaxQuads)));
        int res = this.step;
        int baseAlpha = Math.max(10, Math.min(220, s.caOpacity * 4));
        double span = Math.max(1.0, (double)(this.maxY - this.minY));
        for (int i = 0; i < max; ++i) {
            Cell cell = this.snapshot.get(i);
            double x = cell.x - cam.field_1352;
            double y = cell.y - cam.field_1351;
            double z = cell.z - cam.field_1350;
            if (x * x + y * y + z * z > 180.0 * 180.0) {
                continue;
            }
            float f = (float)Math.clamp((double)(cell.y - this.minY) / span, 0.0, 1.0);
            int color = s.caGradient ? Ui.mix(s.caColor, -9448704, f * 0.7f) : s.caColor;
            int alpha = cell.layer == 0 ? baseAlpha : Math.max(8, baseAlpha * 2 / 3);
            class_238 box = new class_238((double)cell.x, (double)cell.y, (double)cell.z, (double)(cell.x + res), (double)(cell.y + Math.max(1, res / 2)), (double)(cell.z + res));
            WorldFx.cube(m, cam, box, Ui.alpha(color, alpha), WorldFx.xrayFill);
            if (this.style == 2) {
                WorldFx.box(m, cam, box, Ui.alpha(color, Math.min(255, alpha + 40)), 1.0f, WorldFx.xrayLines);
            }
        }
    }
}
