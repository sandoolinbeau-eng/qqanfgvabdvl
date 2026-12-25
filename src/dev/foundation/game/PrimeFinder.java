package dev.foundation.game;

import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3568;
import net.minecraft.class_4587;
import net.minecraft.class_2672;
import net.minecraft.class_2676;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_6606;
import net.minecraft.class_638;

/** Flags chunks where redstone or light blocks change below Y 0. */
final class PrimeFinder {
    private static final int COLOR = -4574209;
    private static final int COLOR_NEIGHBOUR = 1505375231;

    private final LinkedHashMap<Long, Flag> flags = new LinkedHashMap<Long, Flag>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Flag> eldest) {
            return this.size() > 256;
        }
    };
    private final Map<Long, Boolean> previous = new HashMap<Long, Boolean>();
    private final Map<Long, Long> lightHash = new HashMap<Long, Long>();
    private final Map<Long, Long> blockLightHash = new HashMap<Long, Long>();
    private Flag pending;
    private class_638 world;
    private long lastAlert;

    static final class Flag {
        final int cx;
        final int cz;
        final int x;
        final int y;
        final int z;
        final String kind;
        final long at;
        boolean alertPending = true;

        Flag(int cx, int cz, int x, int y, int z, String kind, long at) {
            this.cx = cx;
            this.cz = cz;
            this.x = x;
            this.y = y;
            this.z = z;
            this.kind = kind;
            this.at = at;
        }
    }

    void clear() {
        this.flags.clear();
        this.previous.clear();
        this.lightHash.clear();
        this.blockLightHash.clear();
        this.pending = null;
        this.lastAlert = 0L;
    }

    void tick(class_310 c, Settings s) {
        if (c.field_1687 == null || c.field_1724 == null) {
            return;
        }
        if (this.world != c.field_1687) {
            this.flags.clear();
            this.lightHash.clear();
            this.blockLightHash.clear();
            this.world = c.field_1687;
        }
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<Long, Flag>> it = this.flags.entrySet().iterator();
        while (it.hasNext()) {
            Flag f = it.next().getValue();
            if (now - f.at > 180000L) {
                it.remove();
            }
        }
        if (this.pending != null) {
            Flag f = this.pending;
            this.pending = null;
            if (f.alertPending && now - this.lastAlert >= 5000L) {
                f.alertPending = false;
                this.lastAlert = now;
                if (s.pcfSound) {
                    KuroBase.ding(c, 1.2f);
                }
                if (s.pcfChat) {
                    double d = Math.sqrt(c.field_1724.method_5649((double)f.x, (double)f.y, (double)f.z));
                    KuroBase.chat(c, "\u00a75[PrimeChunk] \u00a76" + f.kind + " at \u00a7fX: " + f.x + ", Y: " + f.y + ", Z: " + f.z + " \u00a77(" + Math.round(d) + "m away)");
                }
            }
        }
    }

    void blockUpdate(class_638 world, class_2338 pos, class_2680 state, net.minecraft.class_1657 player) {
        if (pos.method_10264() >= 0) {
            return;
        }
        long pk = class_2338.method_10064(pos.method_10263(), pos.method_10264(), pos.method_10260());
        boolean interesting = KuroBase.redstoneBlock(state) || KuroBase.lightBlock(state);
        Boolean old = this.previous.put(pk, interesting);
        if (interesting || Boolean.TRUE.equals(old)) {
            this.flag(world, pos.method_10263() >> 4, pos.method_10260() >> 4, pos.method_10263(), pos.method_10264(), pos.method_10260(), "Block change");
        }
        if (this.previous.size() > 40000) {
            this.previous.clear();
        }
    }

    void light(class_638 world, int cx, int cz, class_6606 data, boolean blockLight) {
        this.world = world;
        if (data == null) {
            return;
        }
        long key = KuroBase.chunkKey(cx, cz);
        long hash = this.lightBelowHash(world, data);
        if (hash == Long.MIN_VALUE) {
            return;
        }
        Long old = this.lightHash.put(key, hash);
        if (old != null && old.longValue() != hash && !this.nearAmethyst(world, cx * 16 + 8, -4, cz * 16 + 8)) {
            this.flag(world, cx, cz, cx * 16 + 8, 0, cz * 16 + 8, "Unnatural light");
        }
    }

    private long lightBelowHash(class_638 world, class_6606 data) {
        class_3568 light = world.method_22336();
        if (light == null) {
            return Long.MIN_VALUE;
        }
        int bottom = light.method_31929();
        int count = light.method_31928();
        boolean any = false;
        long hash = 1125899906842597L;
        boolean sky = true;
        for (int pass = 0; pass < 2; ++pass) {
            BitSet present = pass == 0 ? data.method_38608() : data.method_38601();
            java.util.List<byte[]> arrays = pass == 0 ? data.method_38610() : data.method_38606();
            int arrayIndex = 0;
            for (int sec = 0; sec < count; ++sec) {
                boolean has = present.get(sec);
                if (has) {
                    if (arrayIndex < arrays.size()) {
                        byte[] arr = arrays.get(arrayIndex);
                        if (bottom + sec < 0) {
                            hash = 31L * hash + (long)Arrays.hashCode(arr) + (long)(bottom + sec);
                            any = true;
                        }
                    }
                    ++arrayIndex;
                }
                if (bottom + sec < 0) {
                    hash = 31L * hash + (has ? 1L : 0L) + (pass == 0 ? 17L : 53L);
                    any = true;
                }
            }
        }
        return any ? hash : Long.MIN_VALUE;
    }

    private boolean nearAmethyst(class_638 world, int x, int y, int z) {
        for (int dx = -3; dx <= 3; ++dx) {
            for (int dy = -3; dy <= 3; ++dy) {
                for (int dz = -3; dz <= 3; ++dz) {
                    String id = KuroBase.blockId(world.method_8320(new class_2338(x + dx, y + dy, z + dz)));
                    if (id.equals("minecraft:amethyst_block") || id.equals("minecraft:budding_amethyst") || id.equals("minecraft:amethyst_cluster") || id.equals("minecraft:small_amethyst_bud") || id.equals("minecraft:medium_amethyst_bud") || id.equals("minecraft:large_amethyst_bud")) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void flag(class_638 world, int cx, int cz, int x, int y, int z, String kind) {
        long key = KuroBase.chunkKey(cx, cz);
        Flag f = this.flags.get(key);
        if (f == null) {
            f = new Flag(cx, cz, x, y, z, kind, System.currentTimeMillis());
            this.flags.put(key, f);
        } else {
            // refresh LRU order
            this.flags.get(key);
            f = new Flag(cx, cz, x, y, z, kind, f.at);
            this.flags.put(key, f);
        }
        if (this.pending == null || f.alertPending) {
            this.pending = f;
        }
    }

    void render(class_310 c, class_4587 m, class_243 cam, double t, Settings s) {
        if (this.flags.isEmpty()) {
            return;
        }
        for (Map.Entry<Long, Flag> e : this.flags.entrySet()) {
            Flag f = e.getValue();
            double minX = (double)(f.cx * 16);
            double minZ = (double)(f.cz * 16);
            double x = minX + 8.0;
            double z = minZ + 8.0;
            if (!Fx.seen(x, 63.02, z, 12.0)) {
                continue;
            }
            boolean neighbour = this.flags.containsKey(KuroBase.chunkKey(f.cx - 1, f.cz)) || this.flags.containsKey(KuroBase.chunkKey(f.cx, f.cz + 1)) || this.flags.containsKey(KuroBase.chunkKey(f.cx + 1, f.cz)) || this.flags.containsKey(KuroBase.chunkKey(f.cx, f.cz - 1));
            int color = neighbour ? COLOR_NEIGHBOUR : COLOR;
            class_238 quad = new class_238(minX, 63.02, minZ, minX + 16.0, 63.07, minZ + 16.0);
            WorldFx.cube(m, cam, quad, Ui.alpha(color, 52), WorldFx.xrayFill);
            WorldFx.box(m, cam, quad, color, 1.6f, WorldFx.xrayLines);
            if (s.pcfTracers) {
                WorldFx.line(m, cam, cam.field_1352, cam.field_1351, cam.field_1350, x, 63.02, z, Ui.alpha(-860212225, 70), Ui.alpha(-860212225, 210), 1.5f, WorldFx.xrayLines);
            }
        }
    }
}
