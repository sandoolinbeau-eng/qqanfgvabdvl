package dev.foundation.game;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1109;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2453;
import net.minecraft.class_2457;
import net.minecraft.class_2459;
import net.minecraft.class_2464;
import net.minecraft.class_2561;
import net.minecraft.class_2586;
import net.minecraft.class_2626;
import net.minecraft.class_2637;
import net.minecraft.class_2672;
import net.minecraft.class_2676;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2769;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2902;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3417;
import net.minecraft.class_3568;
import net.minecraft.class_3611;
import net.minecraft.class_3830;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_5284;
import net.minecraft.class_5285;
import net.minecraft.class_5321;
import net.minecraft.class_5689;
import net.minecraft.class_638;
import net.minecraft.class_6606;
import net.minecraft.class_6880;
import net.minecraft.class_6910;
import net.minecraft.class_7138;
import net.minecraft.class_7225;
import net.minecraft.class_7887;
import net.minecraft.class_7923;
import net.minecraft.class_7924;

/**
 * Port of Kuro's base-finding modules (Chunk Finder, Stash Finder, Prime Chunk
 * Finder, Region Map, Player Bypass and Cave Analyzer) into Foundation's
 * settings, rendering and notification framework.
 */
final class KuroBase {
    private static final int CF_RECHECK = 200;
    private final ChunkFinder chunkFinder = new ChunkFinder();
    private final StashFinder stashFinder = new StashFinder();
    private final PrimeFinder primeFinder = new PrimeFinder();
    private final RegionMap regionMap = new RegionMap();
    private final PlayerBypass playerBypass = new PlayerBypass();
    private final CaveAnalyzer caveAnalyzer = new CaveAnalyzer();

    void clear() {
        this.chunkFinder.clear();
        this.stashFinder.clear();
        this.primeFinder.clear();
        this.regionMap.clear();
        this.playerBypass.clear();
        this.caveAnalyzer.clear();
    }

    void tick(class_310 c, Settings s) {
        if (c.field_1687 == null || c.field_1724 == null) {
            return;
        }
        if (s.chunkFinder) this.chunkFinder.tick(c, s); else this.chunkFinder.idle();
        if (s.stashFinder) this.stashFinder.tick(c, s);
        if (s.primeChunkFinder) this.primeFinder.tick(c, s);
        if (s.regionMap) this.regionMap.tick(c, s);
        if (s.playerBypass) this.playerBypass.tick(c, s); else this.playerBypass.idle();
        if (s.caveAnalyzer) this.caveAnalyzer.tick(c, s); else this.caveAnalyzer.idle();
    }

    void update(class_638 world, class_2338 pos, class_2680 state) {
        class_310 c = class_310.method_1551();
        Settings s = FieldTools.settings;
        if (s == null || c.field_1724 == null) {
            return;
        }
        if (s.primeChunkFinder) {
            this.primeFinder.blockUpdate(world, pos, state, c.field_1724);
        }
        if (s.playerBypass) {
            this.playerBypass.blockUpdate(world, pos, state, c.field_1724);
        }
    }

    void sound(class_2960 id, double x, double y, double z) {
        class_310 c = class_310.method_1551();
        Settings s = FieldTools.settings;
        if (s == null || c.field_1724 == null || c.field_1687 == null) {
            return;
        }
        String path = id.method_12832();
        if (path.startsWith("minecraft:")) {
            path = path.substring("minecraft:".length());
        }
        if (s.chunkFinder && s.cfSound) {
            this.chunkFinder.sound(c.field_1687, path, x, y, z, s);
        }
        if (s.playerBypass) {
            this.playerBypass.sound(c.field_1687, path, x, y, z, c.field_1724);
        }
    }

    void primeLight(class_638 world, class_2672 packet) {
        if (FieldTools.settings != null && FieldTools.settings.primeChunkFinder) {
            this.primeFinder.light(world, packet.method_11523(), packet.method_11524(), packet.method_38599(), true);
        }
    }

    void primeLight(class_638 world, class_2676 packet) {
        if (FieldTools.settings != null && FieldTools.settings.primeChunkFinder) {
            this.primeFinder.light(world, packet.method_11558(), packet.method_11554(), packet.method_38600(), false);
        }
    }

    void renderWorld(class_310 c, class_4587 m, class_243 cam, class_4184 camera, double t, Settings s) {
        if (c.field_1687 == null || c.field_1724 == null) {
            return;
        }
        if (s.chunkFinder) this.chunkFinder.render(c, m, cam, t, s);
        if (s.stashFinder) this.stashFinder.render(c, m, cam, t, s);
        if (s.primeChunkFinder) this.primeFinder.render(c, m, cam, t, s);
        if (s.playerBypass) this.playerBypass.render(c, m, cam, t, s);
        if (s.caveAnalyzer) this.caveAnalyzer.render(c, m, cam, t, s);
    }

    void renderHud(class_310 c, class_332 g, int w, int h) {
        if (c.field_1687 == null || c.field_1724 == null) {
            return;
        }
        Settings s = FieldTools.settings;
        if (s.regionMap) {
            this.regionMap.render(c, g, w, h, s);
        }
        if (s.playerBypass) {
            this.playerBypass.renderHud(c, g, w, h, s);
        }
    }

    void renderLabels(class_310 c, class_332 g, int w, int h, Settings s) {
        if (c.field_1687 == null || c.field_1724 == null) {
            return;
        }
        if (s.playerBypass && s.pbLabels) {
            this.playerBypass.labels(c, g, w, h, s);
        }
        if (s.chunkFinder && s.cfStyle == 0) {
            this.chunkFinder.labels(c, g, w, h, s);
        }
        if (s.stashFinder && s.sfStyle == 0) {
            this.stashFinder.labels(c, g, w, h, s);
        }
    }

    static long chunkKey(int cx, int cz) {
        return (long)cx << 32 | (long)cz & 0xFFFFFFFFL;
    }

    static int keyX(long key) {
        return (int)(key >> 32);
    }

    static int keyZ(long key) {
        return (int)key;
    }

    static class_2338 unpackPos(long key) {
        return class_2338.method_10092(key);
    }

    static double dist2(double x, double y, double z, double ox, double oy, double oz) {
        double dx = x - ox;
        double dy = y - oy;
        double dz = z - oz;
        return dx * dx + dy * dy + dz * dz;
    }

    static String blockId(class_2680 st) {
        try {
            return class_7923.field_41175.method_10221(st.method_26204()).method_12832();
        }
        catch (RuntimeException runtimeException) {
            return "";
        }
    }

    static void chat(class_310 c, String text) {
        if (c.field_1724 != null) {
            c.field_1724.method_7353((class_2561)class_2561.method_43470((String)text), false);
        }
    }

    static void ding(class_310 c, float pitch) {
        if (c.method_1483() != null) {
            c.method_1483().method_4873((net.minecraft.class_1113)class_1109.method_4757((net.minecraft.class_3414)class_3417.field_14793.comp_349(), (float)pitch, (float)1.0f));
        }
    }

    static boolean loaded(class_638 world, int cx, int cz) {
        try {
            return world.method_2935().method_2857(cx, cz, class_2806.field_12803, false) != null;
        }
        catch (RuntimeException runtimeException) {
            return world.method_2935().method_2857(cx, cz, class_2806.field_12803, false) != null;
        }
    }

    static boolean lightBlock(class_2680 st) {
        if (st.method_26213() > 0) {
            return true;
        }
        String id = blockId(st);
        return id.equals("minecraft:amethyst_cluster") || id.equals("minecraft:budding_amethyst") || id.equals("minecraft:amethyst_block") || id.equals("minecraft:small_amethyst_bud") || id.equals("minecraft:medium_amethyst_bud") || id.equals("minecraft:large_amethyst_bud");
    }

    static boolean redstoneBlock(class_2680 st) {
        String id = blockId(st);
        return id.equals("minecraft:piston") || id.equals("minecraft:sticky_piston") || id.equals("minecraft:piston_head") || id.equals("minecraft:redstone_block") || id.equals("minecraft:redstone_wire") || id.equals("minecraft:redstone_torch") || id.equals("minecraft:redstone_wall_torch") || id.equals("minecraft:repeater") || id.equals("minecraft:comparator") || id.equals("minecraft:observer") || id.equals("minecraft:dispenser") || id.equals("minecraft:dropper") || id.equals("minecraft:hopper") || id.equals("minecraft:lever") || id.equals("minecraft:redstone_lamp") || id.equals("minecraft:daylight_detector") || id.equals("minecraft:target") || id.equals("minecraft:sculk_sensor") || id.equals("minecraft:calibrated_sculk_sensor") || id.equals("minecraft:crafter") || id.equals("minecraft:tripwire_hook") || id.equals("minecraft:tripwire") || id.equals("minecraft:note_block") || id.equals("minecraft:powered_rail") || id.equals("minecraft:detector_rail") || id.equals("minecraft:activator_rail") || id.equals("minecraft:lightning_rod");
    }

    // ------------------------------------------------------------------
    // Chunk Finder
    // ------------------------------------------------------------------
    static final class ChunkFinder {
        private static final Set<String> SOUNDS = Set.of("block.piston.extend", "block.piston.contract", "block.chest.open", "block.barrel.open", "block.shulker_box.open", "block.dispenser.dispense", "block.dispenser.launch");
        private final Map<Long, String> flagged = new LinkedHashMap<Long, String>();
        private final Map<Long, Integer> lastScan = new HashMap<Long, Integer>();
        private final Map<Long, ArrayDeque<Long>> soundTimes = new HashMap<Long, ArrayDeque<Long>>();
        private final ArrayDeque<SoundEv> pendingSound = new ArrayDeque<SoundEv>();
        private volatile Set<Long> markers = Set.of();
        private volatile Map<Long, String[]> markerInfo = Map.of();
        private class_638 world;
        private int cursor;
        private int ticks;
        private int lastMerge = -1;
        private long lastNotify;
        private int scannedThisTick;
        private boolean dirty;

        void clear() {
            this.flagged.clear();
            this.lastScan.clear();
            this.soundTimes.clear();
            this.pendingSound.clear();
            this.markers = Set.of();
            this.markerInfo = Map.of();
            this.cursor = 0;
            this.ticks = 0;
            this.lastMerge = -1;
            this.lastNotify = 0L;
            this.dirty = false;
        }

        void idle() {
        }

        void sound(class_638 w, String path, double x, double y, double z, Settings s) {
            if (!SOUNDS.contains(path) || y > (double)s.cfSoundY) {
                return;
            }
            if (this.pendingSound.size() > 256) {
                this.pendingSound.removeFirst();
            }
            this.pendingSound.addLast(new SoundEv(w, (int)Math.floor(x) >> 4, (int)Math.floor(z) >> 4));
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
            long nowSec = System.nanoTime() / 1000000000L;
            while (!this.pendingSound.isEmpty()) {
                SoundEv ev = this.pendingSound.removeFirst();
                if (ev.world != level || !s.cfSound) {
                    continue;
                }
                long key = KuroBase.chunkKey(ev.cx, ev.cz);
                ArrayDeque<Long> q = this.soundTimes.computeIfAbsent(key, k -> new ArrayDeque<Long>());
                if (q.isEmpty() || q.peekLast() != nowSec) {
                    q.addLast(nowSec);
                }
                while (q.size() > 64) {
                    q.removeFirst();
                }
            }
            int window = Math.max(10, s.cfSoundWindow);
            for (Iterator<Map.Entry<Long, ArrayDeque<Long>>> it = this.soundTimes.entrySet().iterator(); it.hasNext();) {
                ArrayDeque<Long> q = it.next().getValue();
                while (!q.isEmpty() && nowSec - q.peekFirst() > (long)window) {
                    q.removeFirst();
                }
                if (q.isEmpty()) {
                    it.remove();
                }
            }
            int radius = Math.max(2, Math.min(16, s.cfRadius));
            int side = radius * 2 + 1;
            int total = side * side;
            int pcx = c.field_1724.method_24515().method_10263() >> 4;
            int pcz = c.field_1724.method_24515().method_10260() >> 4;
            if (this.ticks % 100 == 0) {
                int before = this.flagged.size();
                this.flagged.keySet().removeIf(k -> Math.abs(keyX(k) - pcx) > radius || Math.abs(keyZ(k) - pcz) > radius);
                this.lastScan.keySet().removeIf(k -> Math.abs(keyX(k) - pcx) > radius || Math.abs(keyZ(k) - pcz) > radius);
                if (this.flagged.size() != before) {
                    this.dirty = true;
                }
            }
            this.scannedThisTick = 0;
            int attempts = 0;
            while (this.scannedThisTick < 8 && attempts < total) {
                ++attempts;
                int idx = this.cursor;
                this.cursor = (this.cursor + 1) % total;
                int cx = pcx + idx % side - radius;
                int cz = pcz + idx / side - radius;
                long key = KuroBase.chunkKey(cx, cz);
                class_2818 chunk = level.method_2935().method_2857(cx, cz, class_2806.field_12803, false);
                if (chunk == null) {
                    continue;
                }
                int last = this.lastScan.getOrDefault(key, -1000000);
                int activity = this.soundCount(key, nowSec, window);
                boolean soundReady = s.cfSound && activity >= s.cfSoundHits;
                if (this.ticks - last < CF_RECHECK && !soundReady) {
                    continue;
                }
                ++this.scannedThisTick;
                this.lastScan.put(key, this.ticks);
                boolean patternAllowed = s.cfKelp || s.cfVines || s.cfBamboo || s.cfGeode;
                String kind = null;
                boolean hive = this.hasFullHive(chunk);
                if (hive) {
                    kind = "Hives";
                } else if (patternAllowed) {
                    kind = this.scanChunk(level, chunk, s);
                }
                if (kind != null || soundReady) {
                    String name = kind != null ? kind : "Sound activity (unconfirmed)";
                    String old = this.flagged.put(key, name);
                    if (old == null || !name.equals(old)) {
                        this.dirty = true;
                        this.notifyFind(c, s, cx, cz, name);
                    }
                } else {
                    String old = this.flagged.get(key);
                    if (("Hives".equals(old) || "Sound activity (unconfirmed)".equals(old)) && this.flagged.remove(key) != null) {
                        this.dirty = true;
                    }
                }
            }
            if (this.dirty || s.cfMerge != this.lastMerge) {
                this.lastMerge = s.cfMerge;
                this.rebuild(s.cfMerge);
                this.dirty = false;
            }
        }

        private int soundCount(long key, long nowSec, int window) {
            ArrayDeque<Long> q = this.soundTimes.get(key);
            if (q == null) {
                return 0;
            }
            int n = 0;
            for (long t : q) {
                if (nowSec - t <= (long)window) {
                    ++n;
                }
            }
            return n;
        }

        private void notifyFind(class_310 c, Settings s, int cx, int cz, String kind) {
            if (!s.cfNotify) {
                return;
            }
            long now = System.currentTimeMillis();
            if (now - this.lastNotify < 8000L) {
                return;
            }
            this.lastNotify = now;
            String text = kind + " chunk at X " + (cx * 16 + 8) + " Z " + (cz * 16 + 8);
            Notifications.post(Notifications.Kind.INFO, "Chunk Finder", text);
            KuroBase.chat(c, "\u00a7e[ChunkFinder] \u00a7f" + text);
        }

        private boolean hasFullHive(class_2818 chunk) {
            for (class_2586 be : chunk.method_12214().values()) {
                if (!(be instanceof net.minecraft.class_4482)) {
                    continue;
                }
                class_2680 st = chunk.method_8320(be.method_11016());
                if (st.method_28498((class_2769)net.minecraft.class_4481.field_20420) && ((Integer)st.method_11654((class_2769)net.minecraft.class_4481.field_20420)).intValue() == 5) {
                    return true;
                }
            }
            return false;
        }

        private String scanChunk(class_638 level, class_2818 chunk, Settings s) {
            try {
                if (s.cfKelp && this.hasKelp(chunk)) return "Kelp farm";
                if (s.cfVines && this.hasVines(chunk)) return "Vines";
                if (s.cfBamboo && this.hasBamboo(chunk)) return "Bamboo";
                if (s.cfGeode && this.hasGeode(level, chunk, s)) return "Geode";
            }
            catch (RuntimeException runtimeException) {
                // chunk can change mid scan; ignore this pass
            }
            return null;
        }

        private boolean hasKelp(class_2818 chunk) {
            int baseX = chunk.method_12004().field_9181 << 4;
            int baseZ = chunk.method_12004().field_9180 << 4;
            class_2338.class_2339 pos = new class_2338.class_2339();
            int cols = 0;
            int top62 = 0;
            for (int x = 0; x < 16; ++x) {
                for (int z = 0; z < 16; ++z) {
                    int min = Integer.MAX_VALUE;
                    int max = Integer.MIN_VALUE;
                    for (int y = 30; y <= 63; ++y) {
                        class_2680 st = chunk.method_8320(pos.method_10103(baseX + x, y, baseZ + z));
                        if (!st.method_27852(class_2246.field_9993) && !st.method_27852(class_2246.field_10463)) {
                            continue;
                        }
                        min = Math.min(min, y);
                        max = Math.max(max, y);
                    }
                    if (max - min + 1 < 8) {
                        continue;
                    }
                    ++cols;
                    if (max == 62) {
                        ++top62;
                    }
                    if (cols >= 10 && top62 >= 6) {
                        return true;
                    }
                }
            }
            return false;
        }

        private boolean hasVines(class_2818 chunk) {
            int baseX = chunk.method_12004().field_9181 << 4;
            int baseZ = chunk.method_12004().field_9180 << 4;
            class_2338.class_2339 pos = new class_2338.class_2339();
            for (int x = 0; x < 16; ++x) {
                for (int z = 0; z < 16; ++z) {
                    int run = 0;
                    for (int y = 60; y <= 110; ++y) {
                        if (chunk.method_8320(pos.method_10103(baseX + x, y, baseZ + z)).method_27852(class_2246.field_10597)) {
                            if (++run >= 30) {
                                return true;
                            }
                            continue;
                        }
                        run = 0;
                    }
                }
            }
            return false;
        }

        private boolean hasBamboo(class_2818 chunk) {
            int baseX = chunk.method_12004().field_9181 << 4;
            int baseZ = chunk.method_12004().field_9180 << 4;
            class_2338.class_2339 pos = new class_2338.class_2339();
            for (int x = 0; x < 16; ++x) {
                for (int z = 0; z < 16; ++z) {
                    int run = 0;
                    for (int y = 60; y <= 110; ++y) {
                        class_2680 st = chunk.method_8320(pos.method_10103(baseX + x, y, baseZ + z));
                        if (st.method_27852(class_2246.field_10211) || st.method_27852(class_2246.field_10108)) {
                            if (++run >= 15) {
                                return true;
                            }
                            continue;
                        }
                        run = 0;
                    }
                }
            }
            return false;
        }

        private boolean hasGeode(class_638 level, class_2818 chunk, Settings s) {
            int baseX = chunk.method_12004().field_9181 << 4;
            int baseZ = chunk.method_12004().field_9180 << 4;
            int need = Math.max(6, s.cfGeodeSens * 3);
            class_2338.class_2339 pos = new class_2338.class_2339();
            int hits = 0;
            ArrayList<class_2338> clusters = null;
            for (int x = 0; x < 16; ++x) {
                for (int z = 0; z < 16; ++z) {
                    for (int y = -58; y <= 30; ++y) {
                        class_2680 st = chunk.method_8320(pos.method_10103(baseX + x, y, baseZ + z));
                        if (st.method_27852(class_2246.field_10092) || st.method_27852(class_2246.field_22423)) {
                            return false;
                        }
                        if (st.method_27852(class_2246.field_27159) || st.method_27852(class_2246.field_27160)) {
                            if (++hits >= 5) {
                                return true;
                            }
                            continue;
                        }
                        if (!st.method_27852(class_2246.field_27161)) {
                            continue;
                        }
                        ++hits;
                        if (clusters == null) {
                            clusters = new ArrayList<class_2338>();
                        }
                        if (clusters.size() < 64) {
                            clusters.add(new class_2338(baseX + x, y, baseZ + z));
                        }
                        if (hits >= 5) {
                            return true;
                        }
                    }
                }
            }
            if (clusters == null || clusters.isEmpty()) {
                return false;
            }
            int halos = 0;
            for (class_2338 cluster : clusters) {
                for (class_2350 dir : class_2350.values()) {
                    class_2338 side = cluster.method_10093(dir);
                    class_2680 sideState = level.method_8320(side);
                    if (!sideState.method_26215() || level.method_22336().method_22363(side, 0) == 0) {
                        continue;
                    }
                    boolean open = false;
                    for (class_2350 d2 : class_2350.values()) {
                        class_2338 around = side.method_10093(d2);
                        if (around.equals(cluster)) {
                            continue;
                        }
                        class_2680 aroundState = level.method_8320(around);
                        if (aroundState.method_26215() && !aroundState.method_27852(class_2246.field_27161) && level.method_22336().method_22363(around, 0) == 4) {
                            open = true;
                            break;
                        }
                    }
                    if (open && ++halos >= need) {
                        return true;
                    }
                }
            }
            return false;
        }

        private void rebuild(int merge) {
            int r = Math.max(1, Math.min(8, merge));
            HashSet<Long> seen = new HashSet<Long>();
            HashSet<Long> centers = new HashSet<Long>();
            HashMap<Long, String[]> info = new HashMap<Long, String[]>();
            for (long start : this.flagged.keySet()) {
                if (!seen.add(start)) {
                    continue;
                }
                ArrayDeque<Long> queue = new ArrayDeque<Long>();
                queue.add(start);
                long sumX = keyX(start);
                long sumZ = keyZ(start);
                int count = 1;
                LinkedHashSet<String> types = new LinkedHashSet<String>();
                while (!queue.isEmpty()) {
                    long key = queue.poll();
                    String type = this.flagged.get(key);
                    if (type != null) {
                        types.add(type);
                    }
                    int cx = keyX(key);
                    int cz = keyZ(key);
                    for (int dx = -r; dx <= r; ++dx) {
                        for (int dz = -r; dz <= r; ++dz) {
                            if (dx == 0 && dz == 0) continue;
                            long other = KuroBase.chunkKey(cx + dx, cz + dz);
                            if (!this.flagged.containsKey(other) || !seen.add(other)) continue;
                            queue.add(other);
                            sumX += cx + dx;
                            sumZ += cz + dz;
                            ++count;
                        }
                    }
                }
                long center = KuroBase.chunkKey((int)Math.round((double)sumX / count), (int)Math.round((double)sumZ / count));
                centers.add(center);
                info.put(center, new String[]{String.valueOf(count), String.join(", ", types)});
            }
            this.markers = Set.copyOf(centers);
            this.markerInfo = Map.copyOf(info);
        }

        void render(class_310 c, class_4587 m, class_243 cam, double t, Settings s) {
            Set<Long> set = this.markers;
            if (set.isEmpty()) {
                return;
            }
            double maxDist = (double)(s.cfRadius * 16 + 48);
            int color = s.cfColor;
            for (long key : set) {
                int cx = keyX(key);
                int cz = keyZ(key);
                double x = (double)(cx * 16) + 8.0;
                double z = (double)(cz * 16) + 8.0;
                double y = s.cfY;
                if (Math.abs(x - c.field_1724.method_23317()) > maxDist || Math.abs(z - c.field_1724.method_23321()) > maxDist) {
                    continue;
                }
                if (!Fx.seen(x, y, z, 9.0)) {
                    continue;
                }
                class_238 box = new class_238((double)(cx * 16), y, (double)(cz * 16), (double)(cx * 16 + 16), y + 1.0, (double)(cz * 16 + 16));
                WorldFx.cube(m, cam, box, Ui.alpha(color, s.cfStyle == 0 ? 42 : 55), WorldFx.xrayFill);
                WorldFx.box(m, cam, box.method_1014(0.02), color, s.cfStyle == 0 ? 2.2f : 2.0f, WorldFx.xrayLines);
                if (s.cfStyle == 0) {
                    WorldFx.box(m, cam, new class_238((double)(cx * 16 + 2), y + 0.02, (double)(cz * 16 + 2), (double)(cx * 16 + 14), y + 1.02, (double)(cz * 16 + 14)), Ui.alpha(color, 120), 1.0f, WorldFx.xrayLines);
                }
                if (s.cfTracers) {
                    WorldFx.line(m, cam, cam.field_1352, cam.field_1351, cam.field_1350, x, y + 0.5, z, Ui.alpha(color, 180), Ui.alpha(color, 40), 1.8f, WorldFx.xrayLines);
                }
            }
        }

        void labels(class_310 c, class_332 g, int w, int h, Settings s) {
            Map<Long, String[]> info = this.markerInfo;
            if (info.isEmpty()) {
                return;
            }
            double maxDist = (double)(s.cfRadius * 16 + 48);
            int shown = 0;
            for (Map.Entry<Long, String[]> e : info.entrySet()) {
                if (shown >= 2) break;
                long key = e.getKey();
                int cx = keyX(key);
                int cz = keyZ(key);
                double x = (double)(cx * 16) + 8.0;
                double z = (double)(cz * 16) + 8.0;
                if (Math.abs(x - c.field_1724.method_23317()) > maxDist || Math.abs(z - c.field_1724.method_23321()) > maxDist) {
                    continue;
                }
                if (!Fx.seen(x, s.cfY + 0.5, z, 4.0)) {
                    continue;
                }
                Overlay.tag(c, g, new class_243(x, s.cfY + 2.2, z), w, h, "Chunk Finder", e.getValue()[0] + " chunks \u00b7 " + e.getValue()[1], s.cfColor);
                ++shown;
            }
        }

        private static final class SoundEv {
            final class_638 world;
            final int cx;
            final int cz;

            SoundEv(class_638 world, int cx, int cz) {
                this.world = world;
                this.cx = cx;
                this.cz = cz;
            }
        }
    }
}
