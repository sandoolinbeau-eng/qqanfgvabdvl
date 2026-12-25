package dev.foundation.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_4587;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_638;
import net.minecraft.class_7923;

/** Detects simulated players/mobs and base clues, then pinpoints the area. */
final class PlayerBypass {
    private static final Set<String> IGNORED = Set.of(
        "item", "experience_orb", "arrow", "spectral_arrow", "snowball", "egg", "ender_pearl", "eye_of_ender",
        "firework_rocket", "experience_bottle", "potion", "area_effect_cloud", "lightning_bolt", "falling_block",
        "tnt", "fishing_bobber", "llama_spit", "shulker_bullet", "wither_skull", "dragon_fireball", "fireball",
        "small_fireball", "trident", "wind_charge", "breeze_wind_charge", "oak_boat", "spruce_boat", "birch_boat",
        "jungle_boat", "acacia_boat", "dark_oak_boat", "mangrove_boat", "cherry_boat", "pale_oak_boat", "bamboo_raft",
        "oak_chest_boat", "spruce_chest_boat", "birch_chest_boat", "jungle_chest_boat", "acacia_chest_boat",
        "dark_oak_chest_boat", "mangrove_chest_boat", "cherry_chest_boat", "pale_oak_chest_boat", "bamboo_chest_raft"
    );

    private final LinkedHashMap<Long, Track> tracks = new LinkedHashMap<Long, Track>();
    private final Map<Long, Long> lastSighting = new HashMap<Long, Long>();
    private final LinkedHashMap<Long, Clue> clues = new LinkedHashMap<Long, Clue>();
    private class_638 world;
    private long lastAlert;
    private int tpCount;
    private long nextTpAt;
    private long tpPendingSince;
    private boolean tpPending;
    private long nextWaypointAt;
    private long tickCounter;
    private class_2338 lastTpTarget;

    static final class Track {
        final int cx;
        final int cz;
        String kind;
        final long firstSeen;
        long lastSeen;
        int signs;
        String name = "";
        double x;
        double y;
        double z;
        boolean announced;
        boolean waypoint;
        boolean player;

        Track(int cx, int cz, String kind, long firstSeen, String name, double x, double y, double z, boolean player) {
            this.cx = cx;
            this.cz = cz;
            this.kind = kind;
            this.firstSeen = firstSeen;
            this.lastSeen = firstSeen;
            this.name = name;
            this.x = x;
            this.y = y;
            this.z = z;
            this.player = player;
        }

        long key() {
            return KuroBase.chunkKey(this.cx, this.cz);
        }
    }

    static final class Clue {
        final class_2338 pos;
        final String label;
        final long seen;
        final boolean sound;

        Clue(class_2338 pos, String label, long seen, boolean sound) {
            this.pos = pos;
            this.label = label;
            this.seen = seen;
            this.sound = sound;
        }
    }

    void clear() {
        this.tracks.clear();
        this.lastSighting.clear();
        this.clues.clear();
        this.lastAlert = 0L;
        this.tpCount = 0;
        this.tpPending = false;
        this.tpPendingSince = 0L;
        this.nextTpAt = 0L;
        this.nextWaypointAt = 0L;
        this.lastTpTarget = null;
    }

    void idle() {
        this.tpPending = false;
    }

    void tick(class_310 c, Settings s) {
        if (c.field_1687 == null || c.field_1724 == null) {
            return;
        }
        if (this.world != c.field_1687) {
            this.clear();
            this.world = c.field_1687;
        }
        ++this.tickCounter;
        long now = System.currentTimeMillis();
        long memory = Math.max(1, s.pbMemory) * 60000L;
        int sim = Math.max(1, Math.min(16, s.pbSimDist));
        int range = sim * 16;
        int pcx = c.field_1724.method_24515().method_10263() >> 4;
        int pcz = c.field_1724.method_24515().method_10260() >> 4;
        double px = c.field_1724.method_23317();
        double py = c.field_1724.method_23318();
        double pz = c.field_1724.method_23321();
        class_2338.class_2339 mut = new class_2338.class_2339();

        // Track entities
        for (class_1297 e : c.field_1687.method_18112()) {
            if (e == null || e == c.field_1724 || !e.method_31481()) {
                continue;
            }
            double ex = e.method_23317();
            double ey = e.method_23318();
            double ez = e.method_23321();
            if (Math.abs(ex - px) > (double)range || Math.abs(ez - pz) > (double)range) {
                continue;
            }
            class_1299<?> type = e.method_5864();
            String id = "";
            try {
                id = class_7923.field_41177.method_10221(type).method_12832();
            }
            catch (RuntimeException ignored) {
            }
            if (id.startsWith("minecraft:")) {
                id = id.substring(10);
            }
            if (IGNORED.contains(id)) {
                continue;
            }
            boolean player = e instanceof class_1657;
            boolean villager = id.equals("villager") || id.equals("wandering_trader");
            boolean passive = id.equals("zombified_piglin") || id.equals("piglin") || id.equals("piglin_brute") || id.equals("hoglin") || id.equals("zoglin") || id.equals("enderman") || id.equals("iron_golem") || id.equals("snow_golem") || id.equals("wolf") || id.equals("cat") || id.equals("parrot") || id.equals("allay") || id.equals("vex") || id.equals("warden") || id.equals("wither") || id.equals("ender_dragon") || id.equals("elder_guardian") || id.equals("guardian") || id.equals("shulker") || id.equals("ghast") || id.equals("blaze") || id.equals("magma_cube") || id.equals("slime") || id.equals("phantom") || id.equals("evoker") || id.equals("vindicator") || id.equals("pillager") || id.equals("ravager") || id.equals("illusioner") || id.equals("witch");
            if (!(player || villager || passive)) {
                continue;
            }
            int cx = (int)Math.floor(ex) >> 4;
            int cz = (int)Math.floor(ez) >> 4;
            if (Math.abs(cx - pcx) > sim || Math.abs(cz - pcz) > sim) {
                continue;
            }
            if (player && e.method_5628() == c.field_1724.method_5628()) {
                continue;
            }
            long key = KuroBase.chunkKey(cx, cz);
            String kind = player ? "Player" : villager ? "Villager" : "Mob";
            Track tr = this.tracks.get(key);
            String name = player ? e.method_5477().getString() : kind;
            if (e instanceof class_1657 && name.isEmpty()) {
                name = "Player";
            }
            if (tr == null) {
                tr = new Track(cx, cz, kind, now, name, ex, ey, ez, player);
                this.tracks.put(key, tr);
            } else {
                tr.lastSeen = now;
                tr.x = ex;
                tr.y = ey;
                tr.z = ez;
                tr.name = name;
                tr.kind = kind;
                tr.player = player;
            }
            // count signs once per second
            Long last = this.lastSighting.get(key);
            if (last == null || now - last >= 500L) {
                this.lastSighting.put(key, now);
                ++tr.signs;
            }
            long age = now - tr.firstSeen;
            if (!tr.announced && age >= (long)Math.max(3, s.pbMinAge) * 1000L && tr.signs >= Math.max(1, s.pbMinSigns)) {
                tr.announced = true;
                this.announce(c, s, tr, now);
            }
        }

        // Expire tracks/clues
        Iterator<Map.Entry<Long, Track>> ti = this.tracks.entrySet().iterator();
        while (ti.hasNext()) {
            Track tr = ti.next().getValue();
            if (now - tr.lastSeen > memory) {
                ti.remove();
                this.lastSighting.remove(tr.key());
            }
        }
        Iterator<Map.Entry<Long, Clue>> ci = this.clues.entrySet().iterator();
        while (ci.hasNext()) {
            Clue clue = ci.next().getValue();
            if (now - clue.seen > 300000L) {
                ci.remove();
            }
        }

        // Auto waypoints for newly announced areas
        if (s.pbAutoWaypoints && now >= this.nextWaypointAt) {
            for (Track tr : this.tracks.values()) {
                if (!tr.announced || tr.waypoint) {
                    continue;
                }
                tr.waypoint = true;
                if (this.tracks.size() <= 64) {
                    class_2338 at = new class_2338((int)Math.floor(tr.x), (int)Math.floor(tr.y), (int)Math.floor(tr.z));
                    String name = "PB " + tr.name;
                    if (name.length() > 24) {
                        name = name.substring(0, 24);
                    }
                    try {
                        FieldTools.waypoints.add(name, at, Waypoints.dimension(c));
                    }
                    catch (RuntimeException ignored) {
                    }
                }
                this.nextWaypointAt = now + 1500L;
                break;
            }
        }

        // Auto teleport on nearest target (optional, off by default)
        if (s.pbAutoTp) {
            Track target = this.nearest(c, s);
            if (target != null) {
                double d = Math.hypot(target.x - px, target.z - pz);
                if (d > 96.0 && (s.pbMaxTp == 0 || this.tpCount < s.pbMaxTp)) {
                    if (!this.tpPending && now >= this.nextTpAt) {
                        this.tpPending = true;
                        this.tpPendingSince = now;
                        this.lastTpTarget = new class_2338((int)Math.floor(target.x), (int)Math.floor(target.y), (int)Math.floor(target.z));
                    }
                }
            }
            if (this.tpPending) {
                if (now - this.tpPendingSince >= (long)Math.max(1, s.pbTpDelay) * 1000L) {
                    this.tpPending = false;
                    this.nextTpAt = now + (long)Math.max(1, s.pbTpTimeout) * 1000L;
                    String cmd = s.pbTpCommand == null ? "" : s.pbTpCommand.trim();
                    if (cmd.isEmpty()) {
                        cmd = "/rtp";
                    }
                    if (!cmd.startsWith("/")) {
                        cmd = "/" + cmd;
                    }
                    ++this.tpCount;
                    try {
                        c.method_1562().method_45729(cmd);
                    }
                    catch (RuntimeException ignored) {
                    }
                    KuroBase.chat(c, "\u00a7b[PlayerBypass] \u00a7fAuto teleport: " + cmd);
                }
            }
        } else {
            this.tpPending = false;
        }

        // Prime light/block update clue expiry done
    }

    private void announce(class_310 c, Settings s, Track tr, long now) {
        int color = s.pbColor;
        String where = "X: " + (tr.cx * 16 + 8) + " Z: " + (tr.cz * 16 + 8);
        String detail = tr.kind + (tr.player ? " " + tr.name : "") + " \u00b7 chunk " + where;
        if (s.pbPopup) {
            Notifications.post(Notifications.Kind.WARNING, "Player Bypass", detail);
        }
        if (s.pbChat && now - this.lastAlert >= 3000L) {
            this.lastAlert = now;
            KuroBase.chat(c, "\u00a7b[PlayerBypass] \u00a76" + detail);
        }
        if (s.pbSound && now - this.lastAlert <= 3000L) {
            KuroBase.ding(c, tr.player ? 1.4f : 1.0f);
        }
    }

    Track nearest(class_310 c, Settings s) {
        if (c.field_1724 == null) {
            return null;
        }
        double px = c.field_1724.method_23317();
        double pz = c.field_1724.method_23321();
        Track best = null;
        double bd = Double.MAX_VALUE;
        for (Track tr : this.tracks.values()) {
            if (!tr.announced) {
                continue;
            }
            double d = Math.hypot(tr.x - px, tr.z - pz);
            if (d < bd) {
                bd = d;
                best = tr;
            }
        }
        return best;
    }

    private class_2338 targetPos(class_310 c, Settings s, Track tr) {
        // If clues exist in the same chunk, pinpoint their centroid.
        double sx = 0.0;
        double sy = 0.0;
        double sz = 0.0;
        int n = 0;
        for (Clue clue : this.clues.values()) {
            if ((clue.pos.method_10263() >> 4) == tr.cx && (clue.pos.method_10260() >> 4) == tr.cz) {
                sx += (double)clue.pos.method_10263() + 0.5;
                sy += (double)clue.pos.method_10264() + 0.5;
                sz += (double)clue.pos.method_10260() + 0.5;
                ++n;
            }
        }
        if (n >= 2) {
            return new class_2338((int)Math.floor(sx / (double)n), (int)Math.floor(sy / (double)n), (int)Math.floor(sz / (double)n));
        }
        return new class_2338((int)Math.floor(tr.x), (int)Math.floor(tr.y), (int)Math.floor(tr.z));
    }

    void blockUpdate(class_638 world, class_2338 pos, class_2680 state, class_1657 player) {
        if (world == null || pos == null || state == null || player == null) {
            return;
        }
        if (Math.abs(pos.method_10263() - player.method_24515().method_10263()) > 160 || Math.abs(pos.method_10260() - player.method_24515().method_10260()) > 160) {
            return;
        }
        String id = KuroBase.blockId(state);
        String label = clueLabel(id);
        if (label == null) {
            return;
        }
        if (state.method_26215()) {
            return;
        }
        long key = class_2338.method_10064(pos.method_10263(), pos.method_10264(), pos.method_10260());
        long now = System.currentTimeMillis();
        this.clues.put(key, new Clue(pos.method_10062(), label, now, false));
        if (this.clues.size() > 2000) {
            Iterator<Map.Entry<Long, Clue>> it = this.clues.entrySet().iterator();
            if (it.hasNext()) {
                it.next();
                it.remove();
            }
        }
    }

    void sound(class_638 world, String path, double x, double y, double z, class_1657 player) {
        if (player == null) {
            return;
        }
        String label = null;
        if (path.startsWith("block.chest.open") || path.equals("block.chest.open")) label = "Chest";
        else if (path.startsWith("block.barrel.open")) label = "Barrel";
        else if (path.startsWith("block.shulker_box.open")) label = "Shulker";
        else if (path.startsWith("block.ender_chest.open")) label = "Ender Chest";
        else if (path.startsWith("block.stonecutter.use")) label = "Stonecutter";
        else if (path.startsWith("block.grindstone.use")) label = "Grindstone";
        else if (path.startsWith("block.beacon.activate") || path.startsWith("block.beacon.ambient")) label = "Beacon";
        else if (path.startsWith("block.anvil.use") || path.startsWith("block.anvil.land")) label = "Anvil";
        else if (path.startsWith("block.enchantment_table.use")) label = "Enchanting Table";
        else if (path.startsWith("block.smithing_table.use")) label = "Smithing Table";
        else if (path.startsWith("block.cartography_table.use")) label = "Cartography Table";
        else if (path.startsWith("block.loom.use")) label = "Loom";
        if (label == null) {
            return;
        }
        class_2338 pos = new class_2338((int)Math.floor(x), (int)Math.floor(y), (int)Math.floor(z));
        if (Math.abs(x - player.method_23317()) > 128.0 || Math.abs(z - player.method_23321()) > 128.0) {
            return;
        }
        long key = class_2338.method_10064(pos.method_10263(), pos.method_10264(), pos.method_10260());
        this.clues.put(key, new Clue(pos, label, System.currentTimeMillis(), true));
    }

    private static String clueLabel(String id) {
        return switch (id) {
            case "minecraft:chest", "minecraft:trapped_chest" -> "Chest";
            case "minecraft:barrel" -> "Barrel";
            case "minecraft:hopper" -> "Hopper";
            case "minecraft:furnace", "minecraft:blast_furnace", "minecraft:smoker" -> "Furnace";
            case "minecraft:crafting_table" -> "Crafting Table";
            case "minecraft:enchanting_table" -> "Enchanting Table";
            case "minecraft:anvil", "minecraft:chipped_anvil", "minecraft:damaged_anvil" -> "Anvil";
            case "minecraft:ender_chest" -> "Ender Chest";
            case "minecraft:beacon" -> "Beacon";
            case "minecraft:respawn_anchor" -> "Respawn Anchor";
            case "minecraft:lodestone" -> "Lodestone";
            case "minecraft:shulker_box", "minecraft:white_shulker_box", "minecraft:orange_shulker_box", "minecraft:magenta_shulker_box", "minecraft:light_blue_shulker_box", "minecraft:yellow_shulker_box", "minecraft:lime_shulker_box", "minecraft:pink_shulker_box", "minecraft:gray_shulker_box", "minecraft:light_gray_shulker_box", "minecraft:cyan_shulker_box", "minecraft:purple_shulker_box", "minecraft:blue_shulker_box", "minecraft:brown_shulker_box", "minecraft:green_shulker_box", "minecraft:red_shulker_box", "minecraft:black_shulker_box" -> "Shulker";
            case "minecraft:dispenser", "minecraft:dropper" -> "Dispenser";
            case "minecraft:observer" -> "Observer";
            case "minecraft:piston", "minecraft:sticky_piston" -> "Piston";
            case "minecraft:redstone_block" -> "Redstone Block";
            default -> null;
        };
    }

    void render(class_310 c, class_4587 m, class_243 cam, double t, Settings s) {
        if (this.tracks.isEmpty() && this.clues.isEmpty()) {
            return;
        }
        int color = s.pbColor;
        int y = s.pbHeight;
        double px = c.field_1724.method_23317();
        double pz = c.field_1724.method_23321();
        for (Track tr : this.tracks.values()) {
            if (!tr.announced) {
                continue;
            }
            double x0 = (double)(tr.cx * 16);
            double z0 = (double)(tr.cz * 16);
            double bx = x0 + 8.0;
            double bz = z0 + 8.0;
            if (Math.hypot(bx - px, bz - pz) > 600.0) {
                continue;
            }
            if (!Fx.seen(bx, (double)y, bz, 8.0)) {
                continue;
            }
            double y0 = s.pbChunk3d ? Math.max(-64.0, (double)y - 64.0) : (double)y;
            double y1 = s.pbChunk3d ? (double)y : (double)y + 1.0;
            class_238 box = new class_238(x0, y0, z0, x0 + 16.0, y1, z0 + 16.0);
            if (s.pbChunkArea) {
                WorldFx.cube(m, cam, box, Ui.alpha(color, 46), WorldFx.xrayFill);
            }
            if (s.pbEspStyle == 0) {
                WorldFx.box(m, cam, box, color, 2.0f, WorldFx.xrayLines);
            } else {
                WorldFx.box(m, cam, new class_238(x0 + 0.05, y0 + 0.05, z0 + 0.05, x0 + 15.95, y1 + 0.05, z0 + 15.95), Ui.alpha(color, 200), 1.2f, WorldFx.xrayLines);
            }
            if (s.pbBeam) {
                WorldFx.line(m, cam, bx, 63.0, bz, bx, 63.0 + 96.0, bz, Ui.alpha(color, 20), Ui.alpha(color, 200), 2.0f, WorldFx.xrayLines);
            }
            if (s.pbTracers) {
                WorldFx.line(m, cam, cam.field_1352, cam.field_1351, cam.field_1350, bx, (double)y, bz, Ui.alpha(color, 180), Ui.alpha(color, 40), 1.8f, WorldFx.xrayLines);
            }
            if (s.pbPinpoint) {
                class_2338 target = this.targetPos(c, s, tr);
                if (s.pbFlightCircle) {
                    double tx = (double)target.method_10263() + 0.5;
                    double ty = (double)target.method_10264() + 0.2;
                    double tz = (double)target.method_10260() + 0.5;
                    double r = 12.0;
                    int seg = 32;
                    for (int i = 0; i < seg; ++i) {
                        double a0 = Math.PI * 2.0 * (double)i / (double)seg;
                        double a1 = Math.PI * 2.0 * (double)(i + 1) / (double)seg;
                        WorldFx.line(m, cam, tx + Math.cos(a0) * r, ty, tz + Math.sin(a0) * r, tx + Math.cos(a1) * r, ty, tz + Math.sin(a1) * r, Ui.alpha(-16262, 150), Ui.alpha(-16262, 150), 1.6f, WorldFx.xrayLines);
                    }
                    WorldFx.box(m, cam, new class_238((double)target.method_10263(), (double)target.method_10264(), (double)target.method_10260(), (double)target.method_10263() + 1.0, (double)target.method_10264() + 2.0, (double)target.method_10260() + 1.0), -16262, 2.0f, WorldFx.xrayLines);
                }
            }
        }
        if (s.pbMarkClues) {
            for (Clue clue : this.clues.values()) {
                double x = (double)clue.pos.method_10263() + 0.5;
                double cy = (double)clue.pos.method_10264() + 0.5;
                double z = (double)clue.pos.method_10260() + 0.5;
                if (Math.abs(x - px) > 200.0 || Math.abs(z - pz) > 200.0 || !Fx.seen(x, cy, z, 0.8)) {
                    continue;
                }
                WorldFx.box(m, cam, new class_238(clue.pos).method_1014(0.02), -2061057, 1.6f, WorldFx.xrayLines);
            }
        }
    }

    void labels(class_310 c, class_332 g, int w, int h, Settings s) {
        int shown = 0;
        for (Track tr : this.tracks.values()) {
            if (shown >= 4) break;
            if (!tr.announced) continue;
            double x = tr.x;
            double z = tr.z;
            class_2338 target = this.targetPos(c, s, tr);
            double tx = (double)target.method_10263() + 0.5;
            double tz = (double)target.method_10260() + 0.5;
            if (!Fx.seen(tx, (double)s.pbHeight + 0.5, tz, 8.0)) continue;
            int color = s.pbColor;
            Overlay.tag(c, g, new class_243(tx, (double)s.pbHeight + 2.2, tz), w, h, "Player Bypass", tr.kind + " \u00b7 X " + (tr.cx * 16 + 8) + " Z " + (tr.cz * 16 + 8), color);
            ++shown;
        }
    }

    void renderHud(class_310 c, class_332 g, int w, int h, Settings s) {
        if (c.field_1724 == null) {
            return;
        }
        class_327 tr = c.field_1772;
        int color = s.pbColor;
        int x = 8;
        int y = 8;
        int pw = 176;
        int announced = 0;
        for (Track t : this.tracks.values()) {
            if (t.announced) ++announced;
        }
        int lines = s.pbStatusHud ? (s.pbPinpointHud ? 5 : 3) : (s.pbPinpointHud ? 2 : 0);
        if (lines == 0) {
            return;
        }
        int height = 14 + lines * 12;
        Ui.panel(g, x, y, pw, height, 6, Ui.alpha(Ui.PANEL, 205));
        Ui.stroke(g, x, y, pw, height, 6, Ui.alpha(color, 120));
        Ui.fill(g, x + 5, y + 5, x + 8, y + 11, color);
        Ui.text(g, tr, "Player Bypass", Ui.STRONG, x + 13, y + 4, Ui.TEXT);
        Ui.right(g, tr, String.valueOf(announced), Ui.MONO, x + pw - 6, y + 4, color);
        int ly = y + 17;
        Track near = this.nearest(c, s);
        if (s.pbStatusHud) {
            Ui.text(g, tr, "Targets: " + announced + "   Clues: " + this.clues.size(), Ui.MONO, x + 6, ly, -3881780);
            ly += 12;
            String nearText = "None";
            if (near != null) {
                double d = Math.hypot(near.x - c.field_1724.method_23317(), near.z - c.field_1724.method_23321());
                nearText = near.kind + " " + Math.round(d) + "m";
            }
            Ui.text(g, tr, "Nearest: " + nearText, Ui.MONO, x + 6, ly, -3881780);
            ly += 12;
            Ui.text(g, tr, "Auto TP: " + (s.pbAutoTp ? "ON (" + this.tpCount + ")" : "off"), Ui.MONO, x + 6, ly, s.pbAutoTp ? -16262 : -3881780);
            ly += 12;
        }
        if (s.pbPinpointHud) {
            String p = "Pinpoint: -";
            if (near != null) {
                class_2338 target = this.targetPos(c, s, near);
                p = "Pinpoint: " + target.method_10263() + ", " + target.method_10264() + ", " + target.method_10260();
            }
            Ui.text(g, tr, p, Ui.MONO, x + 6, ly, -3881780);
            ly += 12;
        }
        if (s.pbGuideArrow && near != null) {
            double dx = near.x - c.field_1724.method_23317();
            double dz = near.z - c.field_1724.method_23321();
            double yaw = Math.toRadians(c.field_1724.method_36454());
            // rotate world delta into player view space (forward = -Z in Minecraft yaw)
            double fx = -Math.sin(yaw);
            double fz = Math.cos(yaw);
            double rx = Math.cos(yaw);
            double rz = Math.sin(yaw);
            double forward = dx * fx + dz * fz;
            double right = dx * rx + dz * rz;
            double ang = Math.atan2(right, forward);
            int ax = x + pw - 22;
            int ay = y + 7;
            int len = s.pbFlightCircle ? 9 : 8;
            int ex = ax + (int)Math.round(Math.sin(ang) * len);
            int ey = ay + (int)Math.round(-Math.cos(ang) * len);
            Ui.fill(g, Math.min(ax, ex), Math.min(ay, ey) - 1, Math.max(ax, ex) + 1, Math.max(ay, ey) + 1, Ui.alpha(color, 180));
            Ui.fill(g, ex - 2, ey - 2, ex + 3, ey + 3, color);
            if (s.pbFlightCircle) {
                Ui.stroke(g, ax - 11, ay - 11, 22, 22, 11, Ui.alpha(color, 70));
            }
        }
    }
}
