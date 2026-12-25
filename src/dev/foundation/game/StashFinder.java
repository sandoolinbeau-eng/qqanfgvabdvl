package dev.foundation.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_4587;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2769;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3830;
import net.minecraft.class_4481;
import net.minecraft.class_5689;
import net.minecraft.class_638;

final class StashFinder {
    static final String[] NAMES = {"Deepslate", "Rotated Deepslate", "Cobbled Deepslate", "Pistons", "Piston Heads", "Beehives", "Sweet Berries", "Dripstone", "Light Sources", "Vines", "1x1 Shafts", "Covered Shafts", "Dig Downs", "Veins"};
    static final int[] COLORS = {-7693400, -10040065, -5723968, -4944672, -8363840, -9882, -25432, -3358808, -120, -11154347, -43708, -21948, -50340, -2968436};

    private final Map<Long, Mark> marks = new LinkedHashMap<Long, Mark>();
    private class_638 world;
    private long cursor;
    private int ticks;
    private int side = -1;
    private int radius = -1;
    private int minY = -64;
    private int maxY = 128;
    private long lastNotify;
    private int addedSinceNotify;
    private int lastWorldId = -1;
    private int cleanupAge;
    private boolean dirty;

    static final class Mark {
        final class_2338 pos;
        final int type;
        final long seen;

        Mark(class_2338 pos, int type, long seen) {
            this.pos = pos;
            this.type = type;
            this.seen = seen;
        }
    }

    void clear() {
        this.marks.clear();
        this.cursor = 0L;
        this.ticks = 0;
        this.side = -1;
        this.radius = -1;
        this.addedSinceNotify = 0;
        this.lastNotify = 0L;
    }

    void tick(class_310 c, Settings s) {
        if (c.field_1687 == null || c.field_1724 == null) {
            return;
        }
        class_638 level = c.field_1687;
        if (this.world != level) {
            this.clear();
            this.world = level;
        }
        ++this.ticks;
        int r = Math.max(1, Math.min(8, s.sfRadius));
        int my = Math.max(-64, Math.min(320, s.sfMinY));
        int xy = Math.max(my + 1, Math.min(320, s.sfMaxY));
        if (r != this.radius || my != this.minY || xy != this.maxY) {
            this.radius = r;
            this.minY = my;
            this.maxY = xy;
            this.side = r * 2 + 1;
            this.cursor = 0L;
        }
        int pcx = c.field_1724.method_24515().method_10263() >> 4;
        int pcz = c.field_1724.method_24515().method_10260() >> 4;
        int height = this.maxY - this.minY + 1;
        long perChunk = 256L * (long)height;
        long total = (long)this.side * (long)this.side * perChunk;
        int budget = 6000;
        long now = System.currentTimeMillis();
        class_2338.class_2339 mut = new class_2338.class_2339();
        for (int step = 0; step < budget && !this.marksFull(); ++step) {
            long index = this.cursor % total;
            int chunkIndex = (int)(index / perChunk);
            long inside = index % perChunk;
            int cx = pcx + chunkIndex % this.side - r;
            int cz = pcz + chunkIndex / this.side - r;
            int y = this.minY + (int)(inside / 256L);
            int bx = (int)(inside % 16L);
            int bz = (int)((inside / 16L) % 16L);
            this.cursor++;
            class_2818 chunk = level.method_2935().method_2857(cx, cz, class_2806.field_12803, false);
            if (chunk == null) {
                continue;
            }
            int wx = cx * 16 + bx;
            int wz = cz * 16 + bz;
            class_2338 pos = mut.method_10103(wx, y, wz);
            if (y == this.minY) {
                this.scanShafts(level, chunk, wx, wz, s, now);
            }
            class_2680 st = chunk.method_8320(pos);
            if (st.method_26215()) {
                continue;
            }
            this.classify(level, mut, st, s, now);
        }
        // drop stale markers every 40 ticks
        if (++this.cleanupAge >= 40) {
            this.cleanupAge = 0;
            long cutoff = now - 2000L;
            Iterator<Map.Entry<Long, Mark>> it = this.marks.entrySet().iterator();
            while (it.hasNext()) {
                if (it.next().getValue().seen >= cutoff) {
                    continue;
                }
                it.remove();
                this.dirty = true;
            }
        }
        if (this.addedSinceNotify > 0 && now - this.lastNotify >= 6000L) {
            this.lastNotify = now;
            if (s.sfNotify) {
                Notifications.post(Notifications.Kind.INFO, "Stash Finder", this.addedSinceNotify + (this.addedSinceNotify == 1 ? " suspicious block" : " suspicious blocks"));
            }
            this.addedSinceNotify = 0;
        }
    }

    private boolean marksFull() {
        if (this.marks.size() < 150) {
            return false;
        }
        // prune expired early if full
        long cutoff = System.currentTimeMillis() - 2000L;
        this.marks.entrySet().removeIf(e -> e.getValue().seen < cutoff);
        return this.marks.size() >= 150;
    }

    private void scanShafts(class_638 level, class_2818 chunk, int wx, int wz, Settings s, long now) {
        if (!s.sfTypes[10] && !s.sfTypes[11] && !s.sfTypes[12]) {
            return;
        }
        class_2338.class_2339 mut = new class_2338.class_2339();
        int top = Math.min(this.maxY, level.method_31600() - 1);
        int y = top;
        // find the first solid block from the top
        while (y > this.minY) {
            class_2680 st = chunk.method_8320(mut.method_10103(wx, y, wz));
            if (!st.method_26215() && st.method_26227().method_15769()) {
                break;
            }
            --y;
        }
        if (y <= this.minY + 1) {
            return;
        }
        int run = 0;
        int yy = y - 1;
        while (yy > this.minY) {
            class_2680 st = chunk.method_8320(mut.method_10103(wx, yy, wz));
            boolean water = s.sfCountWater && st.method_26227().method_15769() && !KuroBase.blockId(st).contains("lava");
            boolean open = st.method_26215() || water || st.method_27852(net.minecraft.class_2246.field_9993) || st.method_27852(net.minecraft.class_2246.field_10463);
            if (!open) {
                break;
            }
            ++run;
            --yy;
        }
        if (run < Math.max(2, s.sfMinShaft)) {
            return;
        }
        boolean openSky = true;
        for (int k = 1; k <= 4 && y + k <= top; ++k) {
            if (!chunk.method_8320(mut.method_10103(wx, y + k, wz)).method_26215()) {
                openSky = false;
                break;
            }
        }
        int[] dx = {1, -1, 0, 0};
        int[] dz = {0, 0, 1, -1};
        int solidSides = 0;
        int checkY = y - 1;
        for (int k = 0; k < 4; ++k) {
            class_2680 side = chunk.method_8320(mut.method_10103(wx + dx[k], checkY, wz + dz[k]));
            if (!side.method_26215()) {
                ++solidSides;
            }
        }
        class_2338 at = new class_2338(wx, y - 1, wz);
        if (openSky && run >= s.sfDigDepth && s.sfTypes[12]) {
            this.add(at, 12, now);
        } else if (!openSky && solidSides >= 3) {
            if (s.sfTypes[11]) {
                this.add(at, 11, now);
            }
            if (s.sfTypes[10]) {
                this.add(at, 10, now);
            }
        } else if (solidSides >= 4 && s.sfTypes[10]) {
            this.add(at, 10, now);
        }
    }

    private void classify(class_638 level, class_2338.class_2339 mut, class_2680 st, Settings s, long now) {
        String id = KuroBase.blockId(st);
        int x = mut.method_10263();
        int y = mut.method_10264();
        int z = mut.method_10260();
        class_2338 at = new class_2338(x, y, z);
        if (id.equals("minecraft:deepslate")) {
            if (s.sfTypes[0]) {
                this.add(at, 0, now);
            }
            if (s.sfTypes[1]) {
                try {
                    if (st.method_28498((class_2769)class_2741.field_12496)) {
                        Object axis = st.method_11654((class_2769)class_2741.field_12496);
                        if (!String.valueOf(axis).equalsIgnoreCase("y")) {
                            this.add(at, 1, now);
                        }
                    }
                }
                catch (RuntimeException ignored) {
                }
            }
        } else if (id.equals("minecraft:cobbled_deepslate") && s.sfTypes[2]) {
            this.add(at, 2, now);
        } else if ((id.equals("minecraft:piston") || id.equals("minecraft:sticky_piston")) && s.sfTypes[3]) {
            this.add(at, 3, now);
        } else if (id.equals("minecraft:piston_head") && s.sfTypes[4]) {
            this.add(at, 4, now);
        } else if ((id.equals("minecraft:beehive") || id.equals("minecraft:bee_nest")) && s.sfTypes[5]) {
            try {
                if (st.method_28498((class_2769)class_4481.field_20420) && ((Integer)st.method_11654((class_2769)class_4481.field_20420)).intValue() >= Math.max(1, s.sfMinHoney)) {
                    this.add(at, 5, now);
                }
            }
            catch (RuntimeException ignored) {
            }
        } else if (id.equals("minecraft:sweet_berry_bush") && s.sfTypes[6]) {
            try {
                if (st.method_28498((class_2769)class_3830.field_17000) && ((Integer)st.method_11654((class_2769)class_3830.field_17000)).intValue() >= s.sfMinBerry) {
                    this.add(at, 6, now);
                }
            }
            catch (RuntimeException ignored) {
            }
        } else if (id.equals("minecraft:pointed_dripstone") && s.sfTypes[7]) {
            this.dripstone(level, at, st, s, now);
        } else if (s.sfTypes[8] && st.method_26213() >= Math.max(1, s.sfMinLight) && (!s.sfExcludeNatural || !this.naturalLight(id))) {
            this.add(at, 8, now);
        } else if (id.equals("minecraft:vine") && s.sfTypes[9]) {
            this.add(at, 9, now);
        } else if (s.sfTypes[13] && (id.equals("minecraft:dirt") || id.equals("minecraft:sand") || id.equals("minecraft:gravel"))) {
            this.vein(level, at, id, s, now);
        }
    }

    private boolean naturalLight(String id) {
        return id.equals("minecraft:lava") || id.equals("minecraft:fire") || id.equals("minecraft:soul_fire") || id.equals("minecraft:magma_block") || id.equals("minecraft:glowstone") || id.equals("minecraft:shroomlight") || id.equals("minecraft:sea_lantern") || id.equals("minecraft:amethyst_cluster") || id.equals("minecraft:amethyst_block") || id.equals("minecraft:budding_amethyst") || id.equals("minecraft:small_amethyst_bud") || id.equals("minecraft:medium_amethyst_bud") || id.equals("minecraft:large_amethyst_bud") || id.equals("minecraft:glow_lichen") || id.equals("minecraft:sculk_catalyst") || id.equals("minecraft:ochre_froglight") || id.equals("minecraft:verdant_froglight") || id.equals("minecraft:pearlescent_froglight") || id.equals("minecraft:crying_obsidian") || id.equals("minecraft:torchflower") || id.equals("minecraft:open_eyeblossom");
    }

    private void dripstone(class_638 level, class_2338 at, class_2680 st, Settings s, long now) {
        try {
            if (!st.method_28498((class_2769)class_5689.field_28050)) {
                return;
            }
            Object dir = st.method_11654((class_2769)class_5689.field_28050);
            if (dir == class_2350.field_11033) {
                if (!s.sfStalactites) return;
                int n = 1;
                for (int k = 1; k < 32; ++k) {
                    class_2680 below = level.method_8320(at.method_10069(0, -k, 0));
                    if (!KuroBase.blockId(below).equals("minecraft:pointed_dripstone")) break;
                    if (below.method_11654((class_2769)class_5689.field_28050) != class_2350.field_11033) break;
                    ++n;
                }
                if (n >= s.sfMinStalactite) this.add(at, 7, now);
            } else if (dir == class_2350.field_11036) {
                if (!s.sfStalagmites) return;
                int n = 1;
                for (int k = 1; k < 32; ++k) {
                    class_2680 above = level.method_8320(at.method_10069(0, k, 0));
                    if (!KuroBase.blockId(above).equals("minecraft:pointed_dripstone")) break;
                    if (above.method_11654((class_2769)class_5689.field_28050) != class_2350.field_11036) break;
                    ++n;
                }
                if (n >= s.sfMinStalagmite) this.add(at, 7, now);
            }
        }
        catch (RuntimeException ignored) {
        }
    }

    private void vein(class_638 level, class_2338 at, String id, Settings s, long now) {
        int max = 21;
        int min = Math.max(2, s.sfMinVein);
        if (at.method_10264() > level.method_31600() - max) {
            // still measure only within the column; no need to clamp
        }
        int down = 0;
        for (int k = 1; k <= max; ++k) {
            if (!KuroBase.blockId(level.method_8320(at.method_10069(0, -k, 0))).equals(id)) break;
            ++down;
        }
        int up = 0;
        for (int k = 1; k <= max; ++k) {
            if (!KuroBase.blockId(level.method_8320(at.method_10069(0, k, 0))).equals(id)) break;
            ++up;
        }
        int len = down + up + 1;
        if (len >= min && len <= max && down == 0) {
            this.add(at, 13, now);
        }
    }

    private void add(class_2338 pos, int type, long now) {
        long key = class_2338.method_10064(pos.method_10263(), pos.method_10264(), pos.method_10260());
        Mark old = this.marks.get(key);
        if (old != null) {
            if (old.type != type) {
                this.marks.put(key, new Mark(pos, type, now));
            } else {
                // refresh timestamp without replacing the object
                this.marks.put(key, new Mark(pos, type, now));
            }
            return;
        }
        if (this.marks.size() >= 150) {
            return;
        }
        this.marks.put(key, new Mark(pos, type, now));
        ++this.addedSinceNotify;
    }

    void render(class_310 c, class_4587 m, class_243 cam, double t, Settings s) {
        if (this.marks.isEmpty()) {
            return;
        }
        double maxDist = (double)(s.sfRadius * 16 + 40);
        for (Mark mark : this.marks.values()) {
            class_2338 pos = mark.pos;
            double x = (double)pos.method_10263() + 0.5;
            double y = (double)pos.method_10264() + 0.5;
            double z = (double)pos.method_10260() + 0.5;
            if (Math.abs(x - c.field_1724.method_23317()) > maxDist || Math.abs(z - c.field_1724.method_23321()) > maxDist) {
                continue;
            }
            if (!Fx.seen(x, y, z, 1.2)) {
                continue;
            }
            int color = COLORS[Math.min(mark.type, COLORS.length - 1)];
            class_238 box = new class_238(pos).method_1014(0.03);
            if (s.sfFilled) {
                WorldFx.cube(m, cam, box, Ui.alpha(color, 48), WorldFx.xrayFill);
            }
            if (s.sfOutline) {
                WorldFx.box(m, cam, box, color, 2.0f, WorldFx.xrayLines);
            }
            if (s.sfDigTracers && mark.type >= 10 && mark.type <= 13) {
                WorldFx.line(m, cam, cam.field_1352, cam.field_1351, cam.field_1350, x, y, z, Ui.alpha(color, 150), Ui.alpha(color, 45), 1.8f, WorldFx.xrayLines);
            }
        }
    }

    void labels(class_310 c, class_332 g, int w, int h, Settings s) {
        if (this.marks.isEmpty()) {
            return;
        }
        int shown = 0;
        double maxDist = (double)(s.sfRadius * 16 + 40);
        for (Mark mark : this.marks.values()) {
            if (shown >= 4) break;
            class_2338 pos = mark.pos;
            double x = (double)pos.method_10263() + 0.5;
            double z = (double)pos.method_10260() + 0.5;
            if (Math.abs(x - c.field_1724.method_23317()) > maxDist || Math.abs(z - c.field_1724.method_23321()) > maxDist) continue;
            if (!Fx.seen(x, (double)pos.method_10264() + 0.5, z, 1.5)) continue;
            Overlay.tag(c, g, new class_243(x, (double)pos.method_10264() + 1.4, z), w, h, "Stash Finder", NAMES[mark.type], COLORS[mark.type]);
            ++shown;
        }
    }
}
