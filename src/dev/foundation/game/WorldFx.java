/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext
 *  net.minecraft.class_1059
 *  net.minecraft.class_10889
 *  net.minecraft.class_12245
 *  net.minecraft.class_12247
 *  net.minecraft.class_12249
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1920
 *  net.minecraft.class_1921
 *  net.minecraft.class_1922
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2374
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_2682
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3341
 *  net.minecraft.class_4184
 *  net.minecraft.class_4587
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4588
 *  net.minecraft.class_4597
 *  net.minecraft.class_4597$class_4598
 *  net.minecraft.class_4608
 *  net.minecraft.class_5819
 *  net.minecraft.class_776
 *  net.minecraft.class_777
 *  net.minecraft.class_9799
 */
package dev.foundation.game;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.foundation.game.AutoBuild;
import dev.foundation.game.AutoDig;
import dev.foundation.game.BaseEsp;
import dev.foundation.game.BlockEsp;
import dev.foundation.game.EntityEsp;
import dev.foundation.game.FarSignals;
import dev.foundation.game.FieldTools;
import dev.foundation.game.Finder;
import dev.foundation.game.Flair;
import dev.foundation.game.Fx;
import dev.foundation.game.Live;
import dev.foundation.game.Overlay;
import dev.foundation.game.PlayerDetector;
import dev.foundation.game.RouteSearch;
import dev.foundation.game.Schematic;
import dev.foundation.game.Settings;
import dev.foundation.game.SpawnerEsp;
import dev.foundation.game.StorageEsp;
import dev.foundation.game.StructureDetector;
import dev.foundation.game.Ui;
import dev.foundation.game.VanishDetector;
import dev.foundation.game.Waypoints;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.class_1059;
import net.minecraft.class_10889;
import net.minecraft.class_12245;
import net.minecraft.class_12247;
import net.minecraft.class_12249;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1920;
import net.minecraft.class_1921;
import net.minecraft.class_1922;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2374;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2682;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3341;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_5819;
import net.minecraft.class_776;
import net.minecraft.class_777;
import net.minecraft.class_9799;

final class WorldFx {
    static class_1921 lines;
    static class_1921 xrayLines;
    static class_1921 fill;
    static class_1921 shine;
    static class_1921 xrayFill;
    static class_1921 glow;
    static class_1921 ghostBlock;
    static class_1921 xrayBlock;
    static class_4597.class_4598 buffers;
    private static final Map<class_2680, List<class_777>> QUADS;
    private static Object models;
    private static long quadsAt;
    private static final ArrayDeque<Burst> BURSTS;
    private static double sonarAt;
    private static int lastSweeps;
    private static final int LIGHT = 0xF000F0;
    private static final int VIOLET = -5931521;
    private static final int AMBER = -16262;

    WorldFx() {
    }

    private static class_2960 id(String path) {
        return class_2960.method_60655((String)"foundation_game", (String)path);
    }

    private static void init() {
        if (buffers != null) {
            return;
        }
        RenderPipeline linePipe = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{Live.lines()}).withLocation(WorldFx.id("pipeline/xray_lines")).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).build();
        RenderPipeline fillPipe = WorldFx.fillPipeline("pipeline/ghost_fill", BlendFunction.TRANSLUCENT, false);
        RenderPipeline xrayFillPipe = WorldFx.fillPipeline("pipeline/xray_fill", BlendFunction.TRANSLUCENT, true);
        RenderPipeline glowPipe = WorldFx.fillPipeline("pipeline/glow", BlendFunction.LIGHTNING, true);
        RenderPipeline shinePipe = WorldFx.fillPipeline("pipeline/shine", BlendFunction.LIGHTNING, false);
        RenderPipeline blockPipe = WorldFx.blockPipeline("pipeline/ghost_block", false);
        RenderPipeline xrayBlockPipe = WorldFx.blockPipeline("pipeline/xray_block", true);
        lines = class_12249.method_76015();
        xrayLines = Live.layer("foundation_xray_lines", class_12247.method_75927((RenderPipeline)linePipe).method_75930(class_12245.field_63976).method_75938());
        fill = Live.layer("foundation_fill", class_12247.method_75927((RenderPipeline)fillPipe).method_75937().method_75938());
        xrayFill = Live.layer("foundation_xray_fill", class_12247.method_75927((RenderPipeline)xrayFillPipe).method_75937().method_75938());
        glow = Live.layer("foundation_glow", class_12247.method_75927((RenderPipeline)glowPipe).method_75937().method_75938());
        shine = Live.layer("foundation_shine", class_12247.method_75927((RenderPipeline)shinePipe).method_75937().method_75938());
        ghostBlock = WorldFx.blockLayer("foundation_ghost_block", blockPipe);
        xrayBlock = WorldFx.blockLayer("foundation_xray_block", xrayBlockPipe);
        LinkedHashMap<class_1921, class_9799> map = new LinkedHashMap<class_1921, class_9799>();
        for (class_1921 layer : List.of(ghostBlock, fill, shine, lines, xrayBlock, xrayFill, glow, xrayLines)) {
            map.put(layer, new class_9799(Math.max(65536, layer.method_22722())));
        }
        buffers = class_4597.method_22992(map, (class_9799)new class_9799(65536));
    }

    private static RenderPipeline fillPipeline(String name, BlendFunction blend, boolean xray) {
        RenderPipeline.Builder b = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{Live.positionColor()}).withLocation(WorldFx.id(name)).withVertexFormat(class_290.field_1576, VertexFormat.class_5596.field_27382).withBlend(blend).withCull(false).withDepthWrite(false);
        if (xray) {
            b.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST);
        }
        return b.build();
    }

    private static RenderPipeline blockPipeline(String name, boolean xray) {
        RenderPipeline.Builder b = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{Live.transforms()}).withLocation(WorldFx.id(name)).withVertexShader("core/rendertype_translucent_moving_block").withFragmentShader("core/rendertype_translucent_moving_block").withSampler("Sampler0").withSampler("Sampler2").withBlend(BlendFunction.TRANSLUCENT).withVertexFormat(class_290.field_1590, VertexFormat.class_5596.field_27382).withDepthWrite(false);
        if (xray) {
            b.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST);
        }
        return b.build();
    }

    private static class_1921 blockLayer(String name, RenderPipeline pipe) {
        return Live.layer(name, class_12247.method_75927((RenderPipeline)pipe).method_75928().method_76560("Sampler0", class_1059.field_5275, class_12249.field_64462).method_75937().method_75938());
    }

    static void burst(class_2338 pos, class_2680 state) {
        int rgb = state.method_26205((class_1922)class_2682.field_12294, (class_2338)class_2338.field_10980).field_16011;
        int color = 0xFF000000 | Ui.mix(0xFF000000 | rgb, -5931521, 0.45f);
        BURSTS.addLast(new Burst(pos, color, WorldFx.now()));
        while (BURSTS.size() > 64) {
            BURSTS.removeFirst();
        }
    }

    private static double now() {
        return (double)System.nanoTime() / 1.0E9;
    }

    /*
     * WARNING - void declaration
     */
    static void render(WorldRenderContext context) {
        boolean scanning;
        FieldTools.builder.rotator.frame();
        class_310 c = class_310.method_1551();
        if (c.field_1687 == null || c.field_1724 == null) {
            return;
        }
        WorldFx.init();
        long began = System.nanoTime();
        Settings s = FieldTools.settings;
        class_4184 camera = c.field_1773.method_19418();
        class_243 cam = camera.method_71156();
        class_4587 m = context.matrices();
        double t = WorldFx.now();
        float strength = (float)s.ghostOpacity / 100.0f;
        Fx.begin(c, camera, m, t);
        class_2338 feet = c.field_1724.method_24515();
        if (Overlay.preview && FieldTools.builder.plan() != null && FieldTools.builder.phase() != AutoBuild.Phase.COMPLETE) {
            for (Schematic.Cell cell : FieldTools.builder.ghost(feet, 40, 1200)) {
                class_2338 at = cell.pos();
                if (!Fx.seen((double)at.method_10263() + 0.5, (double)at.method_10264() + 0.5, (double)at.method_10260() + 0.5, 1.0)) continue;
                float wave = 0.82f + 0.18f * (float)Math.sin(t * 2.6 - (double)cell.pos().method_10264() * 0.55);
                WorldFx.mark(c, m, cam, cell.pos(), cell.state(), -4611073, strength * wave, false);
            }
            class_2338 focus = FieldTools.builder.focus();
            if (focus != null) {
                float f = 0.6f + 0.4f * (float)Math.sin(t * 6.0);
                WorldFx.box(m, cam, new class_238(focus).method_1014(0.02), Ui.alpha(-16262, (int)(255.0f * f)), 2.5f, xrayLines);
            }
            List<class_2338> list = FieldTools.builder.route();
            int i = 0;
            while (i + 1 < list.size()) {
                class_2338 a = list.get(i);
                class_2338 b = list.get(i + 1);
                float fade = 1.0f - (float)i / (float)Math.max(1, list.size());
                WorldFx.line(m, cam, (double)a.method_10263() + 0.5, (double)a.method_10264() + 0.06, (double)a.method_10260() + 0.5, (double)b.method_10263() + 0.5, (double)b.method_10264() + 0.06, (double)b.method_10260() + 0.5, Ui.alpha(-5931521, (int)(200.0f * fade)), Ui.alpha(-5931521, (int)(200.0f * fade)), 2.0f, lines);
                ++i;
            }
        }
        if (s.blockEsp) {
            for (BlockEsp.Mark mark : FieldTools.esp.marks) {
                class_2338 pos = mark.pos();
                if (pos.method_10262((class_2382)feet) > (double)(s.espRange * s.espRange)) continue;
                if (s.espTracers) {
                    WorldFx.tracer(m, cam, camera, pos, mark.color());
                }
                if (!Fx.seen((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 0.5, (double)pos.method_10260() + 0.5, 0.9)) continue;
                if (s.espFill) {
                    WorldFx.sides(m, cam, pos, mark.faces(), Ui.alpha(mark.color(), 44));
                }
                WorldFx.edges(m, cam, pos, mark.edges(), mark.color());
            }
        }
        if (s.storageEsp) {
            for (StorageEsp.Mark mark : FieldTools.storageEsp.marks) {
                class_243 at = mark.box().method_1005();
                if (s.storageTracers) {
                    WorldFx.tracer(m, cam, camera, at, mark.type().color);
                }
                if (!Fx.seen(at.field_1352, at.field_1351, at.field_1350, 1.0)) continue;
                if (s.storageFill) {
                    WorldFx.cube(m, cam, mark.box(), Ui.alpha(mark.type().color, 40), xrayFill);
                }
                WorldFx.box(m, cam, mark.box(), mark.type().color, 1.8f, xrayLines);
            }
        }
        if (s.spawnerEsp) {
            for (SpawnerEsp.Mark mark : FieldTools.spawnerEsp.marks) {
                class_243 at = class_243.method_24953((class_2382)mark.pos());
                if (s.spawnerTracers) {
                    WorldFx.tracer(m, cam, camera, at, s.spawnerColor);
                }
                if (!Fx.seen(at.field_1352, at.field_1351, at.field_1350, 1.5)) continue;
                WorldFx.cube(m, cam, new class_238(mark.pos()), Ui.alpha(s.spawnerColor, 60), xrayFill);
                WorldFx.box(m, cam, new class_238(mark.pos()).method_1014(0.02), s.spawnerColor, 2.5f, xrayLines);
            }
        }
        if (s.playerDetector) {
            WorldFx.players(c, m, cam, camera, t, s);
        }
        if (s.playerDetector) {
            for (FarSignals.Mark mark : FieldTools.signals.marks) {
                if (mark.pos != null) {
                    double d = Math.hypot(mark.pos.field_1352 - cam.field_1352, mark.pos.field_1350 - cam.field_1350);
                    WorldFx.pillar(m, cam, class_2338.method_49638((class_2374)mark.pos), -16262, t, d, (double)c.field_1773.method_32796() * 0.6);
                    continue;
                }
                double r = Math.toRadians(mark.yaw);
                double x = mark.from.field_1352;
                double y = mark.from.field_1351 + 0.2;
                double z = mark.from.field_1350;
                WorldFx.line(m, cam, x, y, z, x - Math.sin(r) * 256.0, y, z + Math.cos(r) * 256.0, Ui.alpha(-16262, 220), Ui.alpha(-16262, 30), 2.5f, xrayLines);
            }
        }
        if (s.vanishDetector && s.vanishBoxes) {
            WorldFx.vanished(c, m, cam);
        }
        if (s.entityEsp) {
            float delta = c.method_61966().method_60637(false);
            for (EntityEsp.Seen seen : EntityEsp.list(c, s)) {
                boolean living;
                class_1297 e = seen.entity();
                class_238 shape = e.method_5829().method_997(e.method_30950(delta).method_1020(e.method_73189()));
                class_243 mid = shape.method_1005();
                int color = EntityEsp.color(s, seen.kind());
                boolean bl = living = seen.kind() != EntityEsp.Kind.ITEM && seen.kind() != EntityEsp.Kind.OTHER;
                if (s.entityTracers && living) {
                    WorldFx.tracer(m, cam, camera, mid, color);
                }
                if (!Fx.seen(mid.field_1352, mid.field_1351, mid.field_1350, shape.method_995() + 0.5)) continue;
                WorldFx.box(m, cam, shape, color, 1.8f, xrayLines);
                if (!living) continue;
                WorldFx.cube(m, cam, shape, Ui.alpha(color, 36), xrayFill);
            }
        }
        if (s.baseEsp) {
            for (BaseEsp.Mark mark : FieldTools.baseEsp.marks) {
                class_2338 pos = mark.pos();
                if (!Fx.seen((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 0.5, (double)pos.method_10260() + 0.5, 0.9)) continue;
                int color = mark.storage() ? s.baseEspStorage : s.baseEspWire;
                WorldFx.sides(m, cam, pos, mark.faces(), Ui.alpha(color, 44));
                WorldFx.edges(m, cam, pos, mark.edges(), color);
            }
            int shown = 0;
            for (BaseEsp.Cluster k : FieldTools.baseEsp.clusters) {
                if (shown++ >= 48) break;
                class_3341 b = k.box();
                int color = k.storage() >= k.redstone() ? s.baseEspStorage : s.baseEspWire;
                WorldFx.box(m, cam, new class_238((double)b.method_35415(), (double)b.method_35416(), (double)b.method_35417(), (double)(b.method_35418() + 1), (double)(b.method_35419() + 1), (double)(b.method_35420() + 1)).method_1014(0.3), Ui.alpha(color, 190), 1.5f, xrayLines);
                if (!s.baseEspTracers) continue;
                WorldFx.tracer(m, cam, camera, k.center(), color);
            }
        }
        if (s.navShow && FieldTools.hunt.active()) {
            List<RouteSearch.Step> way = FieldTools.hunt.walker.remaining();
            for (int i = 0; i + 1 < Math.min(way.size(), 120); ++i) {
                RouteSearch.Step a = way.get(i);
                RouteSearch.Step b = way.get(i + 1);
                WorldFx.line(m, cam, (double)a.pos().method_10263() + 0.5, a.y() + 0.08, (double)a.pos().method_10260() + 0.5, (double)b.pos().method_10263() + 0.5, b.y() + 0.08, (double)b.pos().method_10260() + 0.5, Ui.alpha(-16262, 200), Ui.alpha(-16262, 200), 3.0f, xrayLines);
            }
        }
        boolean bl = scanning = s.bases || s.crystals;
        if (scanning && s.sonar && FieldTools.finder.sweeps != lastSweeps) {
            if (lastSweeps >= 0 && t - sonarAt > 6.0) {
                sonarAt = t;
            }
            lastSweeps = FieldTools.finder.sweeps;
        }
        double d = -1.0;
        if (t - sonarAt < 1.8) {
            double p = (t - sonarAt) / 1.8;
            d = (double)Math.max(s.bases ? s.range : 0, s.crystals ? s.crystalRange : 0) * (1.0 - Math.pow(1.0 - p, 3.0));
            float a = (float)Math.pow(1.0 - p, 1.4);
            WorldFx.ring(m, cam, c.field_1724.method_23317(), c.field_1724.method_23318() + 0.08, c.field_1724.method_23321(), d, Ui.alpha(-5931521, (int)(230.0f * a)));
            WorldFx.ring(m, cam, c.field_1724.method_23317(), c.field_1724.method_23318() + 0.08, c.field_1724.method_23321(), d * 0.86, Ui.alpha(-5931521, (int)(90.0f * a)));
        }
        for (Finder.Discovery d2 : FieldTools.finder.visible) {
            boolean pinged;
            int color = d2.crystal() ? s.crystalColor : s.baseColor;
            class_2338 pos = d2.pos();
            boolean bl2 = pinged = d > 0.0 && Math.abs(Math.hypot((double)pos.method_10263() + 0.5 - c.field_1724.method_23317(), (double)pos.method_10260() + 0.5 - c.field_1724.method_23321()) - d) < 2.5;
            if (s.outlines && Fx.seen((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 0.5, (double)pos.method_10260() + 0.5, 1.0)) {
                WorldFx.mark(c, m, cam, pos, c.field_1687.method_8320(pos), color, Math.min(1.0f, strength + (pinged ? 0.45f : 0.15f)), true);
            }
            if (s.outlines && !d2.crystal() && s.mode == Settings.Mode.CHUNK) {
                int x = pos.method_10263() & 0xFFFFFFF0;
                int z = pos.method_10260() & 0xFFFFFFF0;
                WorldFx.box(m, cam, new class_238((double)x, (double)pos.method_10264(), (double)z, (double)(x + 16), (double)(pos.method_10264() + 1), (double)(z + 16)), Ui.alpha(color, 175), 1.5f, xrayLines);
            }
            if (d2.crystal() ? s.tracers : s.baseTracers) {
                WorldFx.tracer(m, cam, camera, pos, color);
            }
            if (!s.beams) continue;
            WorldFx.beam(m, cam, pos, color, t, pinged);
        }
        if (s.structures && s.structureMarks) {
            int shown = 0;
            for (StructureDetector.Site site : FieldTools.structures.sites) {
                if (shown++ >= 24) break;
                class_3341 b = site.box();
                double wx = (double)(b.method_35418() - b.method_35415() + 1) / 2.0;
                double wy = (double)(b.method_35419() - b.method_35416() + 1) / 2.0;
                double wz = (double)(b.method_35420() - b.method_35417() + 1) / 2.0;
                if (!Fx.seen((double)b.method_35415() + wx, (double)b.method_35416() + wy, (double)b.method_35417() + wz, Math.sqrt(wx * wx + wy * wy + wz * wz))) continue;
                int a = switch (site.status()) {
                    default -> throw new MatchException(null, null);
                    case StructureDetector.Status.EXACT, StructureDetector.Status.SEEN -> 220;
                    case StructureDetector.Status.LIKELY -> 150;
                    case StructureDetector.Status.POSSIBLE -> 70;
                };
                WorldFx.box(m, cam, new class_238((double)b.method_35415(), (double)b.method_35416(), (double)b.method_35417(), (double)(b.method_35418() + 1), (double)(b.method_35419() + 1), (double)(b.method_35420() + 1)), Ui.alpha(s.structureColor, a), site.status() == StructureDetector.Status.POSSIBLE ? 1.5f : 2.5f, xrayLines);
            }
        }
        if (s.digShow && FieldTools.digger.phase() != AutoDig.Phase.DONE) {
            class_238 area = AutoDig.area(s);
            if (area != null) {
                WorldFx.box(m, cam, area.method_1014(0.01), Ui.alpha(Ui.ACCENT_HI, FieldTools.digger.running() ? 130 : 220), 2.0f, xrayLines);
            }
            if (s.digASet) {
                WorldFx.box(m, cam, new class_238(new class_2338(s.digAX, s.digAY, s.digAZ)).method_1014(0.02), Ui.alpha(-16262, 230), 2.5f, xrayLines);
            }
            if (s.digBSet) {
                WorldFx.box(m, cam, new class_238(new class_2338(s.digBX, s.digBY, s.digBZ)).method_1014(0.02), Ui.alpha(-8461640, 230), 2.5f, xrayLines);
            }
            if (FieldTools.digger.focus() != null) {
                WorldFx.box(m, cam, new class_238(FieldTools.digger.focus()).method_1014(0.01), Ui.alpha(-16262, 255), 2.5f, xrayLines);
            }
        }
        if (s.navShow && FieldTools.navigator.active()) {
            List<RouteSearch.Step> way = FieldTools.navigator.remaining();
            int i = 0;
            while (i + 1 < Math.min(way.size(), 240)) {
                RouteSearch.Step a = way.get(i);
                RouteSearch.Step b = way.get(i + 1);
                if (Fx.seen((double)a.pos().method_10263() + 0.5, a.y(), (double)a.pos().method_10260() + 0.5, 2.5)) {
                    boolean places = b.kind().places();
                    boolean digs = b.kind() == RouteSearch.Kind.MINE || b.kind() == RouteSearch.Kind.DIG;
                    int color = Ui.alpha(places || digs ? -16262 : Ui.ACCENT_HI, (int)(235.0f - 150.0f * (float)i / 240.0f));
                    WorldFx.line(m, cam, (double)a.pos().method_10263() + 0.5, a.y() + 0.08, (double)a.pos().method_10260() + 0.5, (double)b.pos().method_10263() + 0.5, b.y() + 0.08, (double)b.pos().method_10260() + 0.5, color, color, 3.0f, xrayLines);
                    if (places) {
                        WorldFx.box(m, cam, new class_238(b.pos().method_10074()).method_1014(0.002), Ui.alpha(-16262, 150), 2.0f, xrayLines);
                    }
                }
                ++i;
            }
        }
        if (s.waypoints) {
            double far = (double)c.field_1773.method_32796() * 0.6;
            for (Waypoints.Point p : FieldTools.waypoints.drawn(feet, Waypoints.dimension(c), s)) {
                double d3 = Math.hypot((double)p.x + 0.5 - cam.field_1352, (double)p.z + 0.5 - cam.field_1350);
                if (s.wayBeams) {
                    WorldFx.pillar(m, cam, p.pos(), p.color, t, d3, far);
                }
                if (!(d3 < 96.0)) continue;
                WorldFx.box(m, cam, new class_238(p.pos()).method_1014(0.01), Ui.alpha(p.color, 190), 2.0f, xrayLines);
            }
        }
        Flair.render(c, m, cam, t);
        Fx.render(c, m, cam, t);
        Iterator<Burst> it = BURSTS.iterator();
        while (it.hasNext()) {
            Burst b = it.next();
            double p = (t - b.start()) / 0.5;
            if (p >= 1.0) {
                it.remove();
                continue;
            }
            float a = (float)(1.0 - p);
            double grow = 0.02 + 0.32 * (1.0 - Math.pow(1.0 - p, 3.0));
            WorldFx.box(m, cam, new class_238(b.pos()).method_1014(grow), Ui.alpha(b.color(), (int)(255.0f * a)), 2.0f, xrayLines);
            WorldFx.cube(m, cam, new class_238(b.pos()).method_1014(grow * 0.5), Ui.alpha(b.color(), (int)(120.0f * a * a)), glow);
        }
        FieldTools.kuro.renderWorld(c, m, cam, camera, t, s);
        buffers.method_22993();
        Fx.took(System.nanoTime() - began);
    }

    private static void players(class_310 c, class_4587 m, class_243 cam, class_4184 camera, double t, Settings s) {
        double far = (double)c.field_1773.method_32796() * 0.6;
        for (PlayerDetector.Track track : FieldTools.detector.list) {
            double k;
            int color;
            int n = color = track.live() ? s.detectorColor : Ui.alpha(s.detectorColor, 120);
            if (track.pos == null) {
                double r = Math.toRadians(track.yaw);
                if (!s.detectorTracers) continue;
                WorldFx.tracer(m, cam, camera, cam.method_1031(-Math.sin(r) * 64.0, 0.0, Math.cos(r) * 64.0), color);
                continue;
            }
            class_243 at = track.pos;
            double d = Math.hypot(at.field_1352 - cam.field_1352, at.field_1350 - cam.field_1350);
            double d2 = k = d > far ? far / d : 1.0;
            if (s.detectorBeams) {
                double x = (at.field_1352 - cam.field_1352) * k;
                double z = (at.field_1350 - cam.field_1350) * k;
                double low = ((track.height ? at.field_1351 : (double)c.field_1687.method_31607()) - cam.field_1351) * k;
                double high = (Math.max((double)c.field_1687.method_31600(), cam.field_1351 + 60.0) - cam.field_1351) * k;
                double w = Math.max(0.25, d * 0.004) * k;
                class_238 column = new class_238(cam.field_1352 + x - w, cam.field_1351 + low, cam.field_1350 + z - w, cam.field_1352 + x + w, cam.field_1351 + high, cam.field_1350 + z + w);
                WorldFx.cube(m, cam, column, Ui.alpha(color, track.live() ? 95 : 45), xrayFill);
                WorldFx.box(m, cam, column, Ui.alpha(color, track.live() ? 230 : 110), 2.0f, xrayLines);
            }
            if (track.height && d <= far) {
                class_238 body = new class_238(at.field_1352 - 0.4, at.field_1351, at.field_1350 - 0.4, at.field_1352 + 0.4, at.field_1351 + 1.9, at.field_1350 + 0.4);
                WorldFx.cube(m, cam, body, Ui.alpha(color, 110), xrayFill);
                WorldFx.box(m, cam, body, color, 3.0f, xrayLines);
            }
            if (!s.detectorTracers) continue;
            class_243 to = new class_243(cam.field_1352 + (at.field_1352 - cam.field_1352) * k, track.height ? cam.field_1351 + (at.field_1351 + 1.0 - cam.field_1351) * k : cam.field_1351, cam.field_1350 + (at.field_1350 - cam.field_1350) * k);
            WorldFx.tracer(m, cam, camera, to, color);
        }
    }

    private static void vanished(class_310 c, class_4587 m, class_243 cam) {
        float delta = c.method_61966().method_60637(false);
        for (VanishDetector.Found found : FieldTools.vanish.list) {
            class_243 at;
            class_1657 seen = c.field_1687.method_18470(found.id());
            class_243 class_2432 = at = seen != null ? seen.method_30950(delta) : FieldTools.vanish.last(found.id());
            if (at == null) continue;
            class_238 body = new class_238(at.field_1352 - 0.4, at.field_1351, at.field_1350 - 0.4, at.field_1352 + 0.4, at.field_1351 + 1.9, at.field_1350 + 0.4);
            WorldFx.cube(m, cam, body, Ui.alpha(-20434, seen != null ? 90 : 30), xrayFill);
            WorldFx.box(m, cam, body, Ui.alpha(-20434, seen != null ? 255 : 150), 3.0f, xrayLines);
        }
    }

    private static void mark(class_310 c, class_4587 m, class_243 cam, class_2338 pos, class_2680 state, int color, float strength, boolean xray) {
        class_265 shape = state.method_26218((class_1922)class_2682.field_12294, class_2338.field_10980);
        class_238 bounds = (shape.method_1110() ? new class_238(0.0, 0.0, 0.0, 1.0, 1.0, 1.0) : shape.method_1107()).method_996(pos);
        int edge = Ui.alpha(color, (int)Math.min(255.0f, 140.0f + 170.0f * strength));
        switch (FieldTools.settings.boxStyle) {
            case GHOST: {
                if (!WorldFx.model(c, m, cam, pos, state, color, strength, xray ? xrayBlock : ghostBlock)) {
                    WorldFx.cube(m, cam, bounds, Ui.alpha(color, (int)(200.0f * strength)), xray ? xrayFill : fill);
                }
                WorldFx.box(m, cam, bounds.method_1014(0.002), Ui.alpha(color, (int)(90.0f * strength + 30.0f)), 1.5f, xray ? xrayLines : lines);
                break;
            }
            case HIGHLIGHT: {
                WorldFx.cube(m, cam, bounds.method_1014(0.003), Ui.alpha(color, (int)(150.0f * strength)), xray ? xrayFill : fill);
                WorldFx.box(m, cam, bounds.method_1014(0.004), edge, 2.5f, xray ? xrayLines : lines);
                break;
            }
            case OUTLINE: {
                WorldFx.box(m, cam, bounds.method_1014(0.002), edge, 2.0f, xray ? xrayLines : lines);
            }
        }
    }

    private static boolean model(class_310 c, class_4587 m, class_243 cam, class_2338 pos, class_2680 state, int tint, float alpha, class_1921 layer) {
        List<class_777> quads = WorldFx.quads(c, state);
        if (quads.isEmpty()) {
            return false;
        }
        class_4588 buffer = buffers.method_73477(layer);
        m.method_22903();
        m.method_22904((double)pos.method_10263() - cam.field_1352, (double)pos.method_10264() - cam.field_1351, (double)pos.method_10260() - cam.field_1350);
        class_4587.class_4665 entry = m.method_23760();
        float tr = (float)(tint >> 16 & 0xFF) / 255.0f;
        float tg = (float)(tint >> 8 & 0xFF) / 255.0f;
        float tb = (float)(tint & 0xFF) / 255.0f;
        for (class_777 quad : quads) {
            int col;
            float r = 1.0f;
            float g = 1.0f;
            float b = 1.0f;
            if (quad.method_3360() && (col = c.method_1505().method_1697(state, (class_1920)c.field_1687, pos, quad.comp_3722())) != -1) {
                r = (float)(col >> 16 & 0xFF) / 255.0f;
                g = (float)(col >> 8 & 0xFF) / 255.0f;
                b = (float)(col & 0xFF) / 255.0f;
            }
            float shade = switch (quad.comp_3723()) {
                case class_2350.field_11036 -> 1.0f;
                case class_2350.field_11033 -> 0.55f;
                case class_2350.field_11043, class_2350.field_11035 -> 0.82f;
                default -> 0.68f;
            };
            r = shade * (r * 0.75f + tr * 0.25f);
            g = shade * (g * 0.75f + tg * 0.25f);
            b = shade * (b * 0.75f + tb * 0.25f);
            buffer.method_22919(entry, quad, r, g, b, Math.clamp(alpha, 0.0f, 1.0f), 0xF000F0, class_4608.field_21444);
        }
        m.method_22909();
        return true;
    }

    private static List<class_777> quads(class_310 c, class_2680 state) {
        class_776 manager = c.method_1541();
        long now = System.nanoTime();
        if (manager.method_3351() != models || now - quadsAt > 30000000000L) {
            QUADS.clear();
            models = manager.method_3351();
            quadsAt = now;
        }
        return QUADS.computeIfAbsent(state, st -> {
            if (st.method_26215() || st.method_27852(class_2246.field_10382) || st.method_27852(class_2246.field_10164)) {
                return List.of();
            }
            ArrayList out = new ArrayList();
            for (class_10889 part : manager.method_3349(st).method_68512(class_5819.method_43049((long)42L))) {
                for (class_2350 dir : class_2350.values()) {
                    out.addAll(part.method_68509(dir));
                }
                out.addAll(part.method_68509(null));
            }
            return out;
        });
    }

    private static void tracer(class_4587 m, class_243 cam, class_4184 camera, class_2338 pos, int color) {
        WorldFx.tracer(m, cam, camera, class_243.method_24953((class_2382)pos), color);
    }

    private static void tracer(class_4587 m, class_243 cam, class_4184 camera, class_243 to, int color) {
        class_243 forward = class_243.method_1030((float)camera.method_19329(), (float)camera.method_19330()).method_1021(1.5);
        WorldFx.line(m, cam, cam.field_1352 + forward.field_1352, cam.field_1351 + forward.field_1351, cam.field_1350 + forward.field_1350, to.field_1352, to.field_1351, to.field_1350, Ui.alpha(color, 70), Ui.alpha(color, 255), 2.5f, xrayLines);
    }

    private static void beam(class_4587 m, class_243 cam, class_2338 pos, int color, double t, boolean pinged) {
        class_4588 buffer = buffers.method_73477(glow);
        class_4587.class_4665 e = m.method_23760();
        double x = (double)pos.method_10263() + 0.5 - cam.field_1352;
        double z = (double)pos.method_10260() + 0.5 - cam.field_1350;
        double y0 = (double)pos.method_10264() + 0.5 - cam.field_1351;
        double y1 = y0 + 90.0;
        float boost = pinged ? 1.8f : 1.0f;
        for (int layer = 0; layer < 2; ++layer) {
            double w = layer == 0 ? 0.09 : 0.38;
            int a = (int)Math.min(255.0f, (float)(layer == 0 ? 150 : 46) * boost);
            int bottom = Ui.alpha(color, a);
            int top = Ui.alpha(color, 0);
            double spin = t * (layer == 0 ? 0.7 : -0.4);
            for (int k = 0; k < 4; ++k) {
                double a0 = spin + (double)k * Math.PI / 2.0;
                double a1 = a0 + 1.5707963267948966;
                float x0 = (float)(x + Math.cos(a0) * w);
                float z0 = (float)(z + Math.sin(a0) * w);
                float x1 = (float)(x + Math.cos(a1) * w);
                float z1 = (float)(z + Math.sin(a1) * w);
                buffer.method_56824(e, x0, (float)y0, z0).method_39415(bottom);
                buffer.method_56824(e, x1, (float)y0, z1).method_39415(bottom);
                buffer.method_56824(e, x1, (float)y1, z1).method_39415(top);
                buffer.method_56824(e, x0, (float)y1, z0).method_39415(top);
            }
        }
    }

    private static void pillar(class_4587 m, class_243 cam, class_2338 pos, int color, double t, double d, double far) {
        class_4588 buffer = buffers.method_73477(xrayFill);
        class_4587.class_4665 e = m.method_23760();
        double k = d > far ? far / d : 1.0;
        double x = ((double)pos.method_10263() + 0.5 - cam.field_1352) * k;
        double z = ((double)pos.method_10260() + 0.5 - cam.field_1350) * k;
        double y0 = ((double)pos.method_10264() - cam.field_1351) * k;
        double y1 = y0 + Math.max(96.0, d * 0.7) * k;
        float near = (float)Math.clamp((d - 1.2) / 5.0, 0.0, 1.0);
        if (near <= 0.0f) {
            return;
        }
        for (int layer = 0; layer < 2; ++layer) {
            double w = (layer == 0 ? Math.max(0.1, d * 0.0012) : Math.max(0.34, d * 0.0042)) * k;
            int bottom = Ui.alpha(color, (int)((float)(layer == 0 ? 225 : 95) * near));
            int top = Ui.alpha(color, 0);
            double spin = t * (layer == 0 ? 0.5 : -0.3);
            for (int q = 0; q < 4; ++q) {
                double a0 = spin + (double)q * Math.PI / 2.0;
                double a1 = a0 + 1.5707963267948966;
                float x0 = (float)(x + Math.cos(a0) * w);
                float z0 = (float)(z + Math.sin(a0) * w);
                float x1 = (float)(x + Math.cos(a1) * w);
                float z1 = (float)(z + Math.sin(a1) * w);
                buffer.method_56824(e, x0, (float)y0, z0).method_39415(bottom);
                buffer.method_56824(e, x1, (float)y0, z1).method_39415(bottom);
                buffer.method_56824(e, x1, (float)y1, z1).method_39415(top);
                buffer.method_56824(e, x0, (float)y1, z0).method_39415(top);
            }
        }
    }

    private static void ring(class_4587 m, class_243 cam, double cx, double y, double cz, double radius, int color) {
        int segments = Math.clamp((long)((int)(radius * 3.0)), 24, 160);
        for (int i = 0; i < segments; ++i) {
            double a0 = Math.PI * 2 * (double)i / (double)segments;
            double a1 = Math.PI * 2 * (double)(i + 1) / (double)segments;
            WorldFx.line(m, cam, cx + Math.cos(a0) * radius, y, cz + Math.sin(a0) * radius, cx + Math.cos(a1) * radius, y, cz + Math.sin(a1) * radius, color, color, 2.0f, xrayLines);
        }
    }

    static void box(class_4587 m, class_243 cam, class_238 b, int color, float width, class_1921 layer) {
        class_4588 buffer = buffers.method_73477(layer);
        class_4587.class_4665 e = m.method_23760();
        float x0 = (float)(b.field_1323 - cam.field_1352);
        float y0 = (float)(b.field_1322 - cam.field_1351);
        float z0 = (float)(b.field_1321 - cam.field_1350);
        float x1 = (float)(b.field_1320 - cam.field_1352);
        float y1 = (float)(b.field_1325 - cam.field_1351);
        float z1 = (float)(b.field_1324 - cam.field_1350);
        for (int i = 0; i < 12; ++i) {
            WorldFx.edge(buffer, e, i, x0, y0, z0, x1, y1, z1, color, width);
        }
    }

    private static void edge(class_4588 buffer, class_4587.class_4665 e, int i, float x0, float y0, float z0, float x1, float y1, float z1, int color, float width) {
        boolean a = (i & 2) != 0;
        boolean b = (i & 1) != 0;
        switch (i >> 2) {
            case 0: {
                float y = a ? y1 : y0;
                float z = b ? z1 : z0;
                WorldFx.segment(buffer, e, x0, y, z, x1, y, z, 1.0f, 0.0f, 0.0f, color, width);
                break;
            }
            case 1: {
                float x = a ? x1 : x0;
                float z = b ? z1 : z0;
                WorldFx.segment(buffer, e, x, y0, z, x, y1, z, 0.0f, 1.0f, 0.0f, color, width);
                break;
            }
            default: {
                float x = a ? x1 : x0;
                float y = b ? y1 : y0;
                WorldFx.segment(buffer, e, x, y, z0, x, y, z1, 0.0f, 0.0f, 1.0f, color, width);
            }
        }
    }

    private static void segment(class_4588 buffer, class_4587.class_4665 e, float ax, float ay, float az, float bx, float by, float bz, float nx, float ny, float nz, int color, float width) {
        buffer.method_56824(e, ax, ay, az).method_39415(color).method_60831(e, nx, ny, nz).method_75298(width);
        buffer.method_56824(e, bx, by, bz).method_39415(color).method_60831(e, nx, ny, nz).method_75298(width);
    }

    private static void edges(class_4587 m, class_243 cam, class_2338 p, int mask, int color) {
        if (mask == 0) {
            return;
        }
        class_4588 buffer = buffers.method_73477(xrayLines);
        class_4587.class_4665 e = m.method_23760();
        float x = (float)((double)p.method_10263() - cam.field_1352);
        float y = (float)((double)p.method_10264() - cam.field_1351);
        float z = (float)((double)p.method_10260() - cam.field_1350);
        float o = 0.003f;
        for (int i = 0; i < 12; ++i) {
            if ((mask >> i & 1) == 0) continue;
            WorldFx.edge(buffer, e, i, x - o, y - o, z - o, x + 1.0f + o, y + 1.0f + o, z + 1.0f + o, color, 1.8f);
        }
    }

    private static void sides(class_4587 m, class_243 cam, class_2338 p, int mask, int color) {
        if (mask == 0) {
            return;
        }
        class_4588 buffer = buffers.method_73477(xrayFill);
        class_4587.class_4665 e = m.method_23760();
        float x = (float)((double)p.method_10263() - cam.field_1352);
        float y = (float)((double)p.method_10264() - cam.field_1351);
        float z = (float)((double)p.method_10260() - cam.field_1350);
        for (int i = 0; i < 6; ++i) {
            if ((mask >> i & 1) == 0) continue;
            WorldFx.side(buffer, e, i, x, y, z, x + 1.0f, y + 1.0f, z + 1.0f, color);
        }
    }

    static void line(class_4587 m, class_243 cam, double x1, double y1, double z1, double x2, double y2, double z2, int c1, int c2, float width, class_1921 layer) {
        class_4588 buffer = buffers.method_73477(layer);
        class_4587.class_4665 e = m.method_23760();
        float bx = (float)(x2 - cam.field_1352);
        float ax = (float)(x1 - cam.field_1352);
        float nx = bx - ax;
        float by = (float)(y2 - cam.field_1351);
        float ay = (float)(y1 - cam.field_1351);
        float ny = by - ay;
        float bz = (float)(z2 - cam.field_1350);
        float az = (float)(z1 - cam.field_1350);
        float nz = bz - az;
        float len = (float)Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1.0E-5f) {
            return;
        }
        buffer.method_56824(e, ax, ay, az).method_39415(c1).method_60831(e, nx /= len, ny /= len, nz /= len).method_75298(width);
        buffer.method_56824(e, bx, by, bz).method_39415(c2).method_60831(e, nx, ny, nz).method_75298(width);
    }

    static void cube(class_4587 m, class_243 cam, class_238 b, int color, class_1921 layer) {
        class_4588 buffer = buffers.method_73477(layer);
        class_4587.class_4665 e = m.method_23760();
        float x0 = (float)(b.field_1323 - cam.field_1352);
        float y0 = (float)(b.field_1322 - cam.field_1351);
        float z0 = (float)(b.field_1321 - cam.field_1350);
        float x1 = (float)(b.field_1320 - cam.field_1352);
        float y1 = (float)(b.field_1325 - cam.field_1351);
        float z1 = (float)(b.field_1324 - cam.field_1350);
        for (int i = 0; i < 6; ++i) {
            WorldFx.side(buffer, e, i, x0, y0, z0, x1, y1, z1, color);
        }
    }

    private static void side(class_4588 b, class_4587.class_4665 e, int i, float x0, float y0, float z0, float x1, float y1, float z1, int color) {
        switch (i) {
            case 0: 
            case 1: {
                float x = i == 0 ? x0 : x1;
                b.method_56824(e, x, y0, z0).method_39415(color);
                b.method_56824(e, x, y0, z1).method_39415(color);
                b.method_56824(e, x, y1, z1).method_39415(color);
                b.method_56824(e, x, y1, z0).method_39415(color);
                break;
            }
            case 2: 
            case 3: {
                float y = i == 2 ? y0 : y1;
                b.method_56824(e, x0, y, z0).method_39415(color);
                b.method_56824(e, x1, y, z0).method_39415(color);
                b.method_56824(e, x1, y, z1).method_39415(color);
                b.method_56824(e, x0, y, z1).method_39415(color);
                break;
            }
            default: {
                float z = i == 4 ? z0 : z1;
                b.method_56824(e, x0, y0, z).method_39415(color);
                b.method_56824(e, x0, y1, z).method_39415(color);
                b.method_56824(e, x1, y1, z).method_39415(color);
                b.method_56824(e, x1, y0, z).method_39415(color);
            }
        }
    }

    static {
        QUADS = new IdentityHashMap<class_2680, List<class_777>>();
        BURSTS = new ArrayDeque();
        sonarAt = -99.0;
        lastSweeps = -1;
    }

    private record Burst(class_2338 pos, int color, double start) {
    }
}

