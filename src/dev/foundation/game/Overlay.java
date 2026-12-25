/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_2338
 *  net.minecraft.class_2374
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_3532
 *  net.minecraft.class_4184
 *  org.joml.Matrix3x2fStack
 */
package dev.foundation.game;

import dev.foundation.game.EntityEsp;
import dev.foundation.game.FarSignals;
import dev.foundation.game.FieldTools;
import dev.foundation.game.Fx;
import dev.foundation.game.Hud;
import dev.foundation.game.HudEditor;
import dev.foundation.game.Notifications;
import dev.foundation.game.PlayerDetector;
import dev.foundation.game.SpawnerEsp;
import dev.foundation.game.StructureDetector;
import dev.foundation.game.Theme;
import dev.foundation.game.ToolScreen;
import dev.foundation.game.Ui;
import dev.foundation.game.VanishDetector;
import dev.foundation.game.Waypoints;
import java.util.List;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_2374;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import org.joml.Matrix3x2fStack;

final class Overlay {
    static boolean preview = true;

    Overlay() {
    }

    static void render(class_310 c, class_332 g) {
        boolean own;
        if (c.field_1687 == null || c.field_1724 == null || c.field_1690.field_1842) {
            return;
        }
        Theme.frame();
        int w = g.method_51421();
        int h = g.method_51443();
        boolean bl = own = c.field_1755 instanceof ToolScreen || c.field_1755 instanceof HudEditor;
        if (c.field_1755 == null) {
            Fx.overlay(c, g, w, h);
            if (FieldTools.settings.structures && FieldTools.settings.structureNames) {
                Overlay.structures(c, g, w, h);
            }
            if (FieldTools.settings.waypoints && FieldTools.settings.wayNames) {
                Overlay.labels(c, g, w, h);
            }
            if (FieldTools.settings.entityEsp && FieldTools.settings.entityNames) {
                Overlay.entities(c, g, w, h);
            }
            Hud.render(c, g, w, h, false);
            FieldTools.kuro.renderHud(c, g, w, h);
            FieldTools.kuro.renderLabels(c, g, w, h, FieldTools.settings);
            if (FieldTools.settings.spawnerEsp) {
                Overlay.spawners(c, g, w, h);
            }
            if (FieldTools.settings.playerDetector) {
                Overlay.players(c, g, w, h);
                Overlay.farSignals(c, g, w, h);
            }
            if (FieldTools.settings.vanishDetector && FieldTools.settings.vanishList) {
                Overlay.vanished(c, g, w, h);
            }
        }
        if (!own) {
            Notifications.render(c, g, w, h);
        }
    }

    static int[] onScreen(class_310 c, class_243 at, int w, int h) {
        class_4184 cam = c.field_1773.method_19418();
        class_243 to = at.method_1020(cam.method_71156());
        if (to.method_1026(class_243.method_1030((float)cam.method_19329(), (float)cam.method_19330())) < 0.05) {
            return null;
        }
        class_243 v = c.field_1773.method_70778(at);
        if (!(Math.abs(v.field_1352) < 1.3) || !(Math.abs(v.field_1351) < 1.3)) {
            return null;
        }
        return new int[]{(int)Math.round((v.field_1352 * 0.5 + 0.5) * (double)w), (int)Math.round((0.5 - v.field_1351 * 0.5) * (double)h)};
    }

    private static void labels(class_310 c, class_332 g, int w, int h) {
        List<Waypoints.Point> list = FieldTools.waypoints.drawn(c.field_1724.method_24515(), Waypoints.dimension(c), FieldTools.settings);
        for (int i = Math.min(list.size(), 32) - 1; i >= 0; --i) {
            double d;
            Waypoints.Point p = list.get(i);
            if (!Fx.seen((double)p.x + 0.5, (double)p.y + 2.3, (double)p.z + 0.5, 1.0) || !((d = c.field_1724.method_73189().method_1022(class_243.method_24955((class_2382)p.pos()))) >= 2.5)) continue;
            Overlay.tag(c, g, new class_243((double)p.x + 0.5, (double)p.y + 2.3, (double)p.z + 0.5), w, h, p.name, Waypoints.length(d), p.color);
        }
    }

    private static void entities(class_310 c, class_332 g, int w, int h) {
        List<EntityEsp.Seen> list = EntityEsp.list(c, FieldTools.settings);
        float delta = c.method_61966().method_60637(false);
        for (int i = Math.min(list.size(), 48) - 1; i >= 0; --i) {
            EntityEsp.Seen seen = list.get(i);
            class_1297 e = seen.entity();
            class_243 at = e.method_30950(delta).method_1031(0.0, (double)e.method_17682() + 0.35, 0.0);
            Overlay.tag(c, g, at, w, h, EntityEsp.name(e), EntityEsp.detail(seen), EntityEsp.color(FieldTools.settings, seen.kind()));
        }
    }

    private static void spawners(class_310 c, class_332 g, int w, int h) {
        List<SpawnerEsp.Mark> list = FieldTools.spawnerEsp.marks;
        for (int i = Math.min(list.size(), 12) - 1; i >= 0; --i) {
            SpawnerEsp.Mark mark = list.get(i);
            class_243 at = class_243.method_24953((class_2382)mark.pos());
            Overlay.tag(c, g, at.method_1031(0.0, 0.9, 0.0), w, h, mark.name(), Waypoints.length(c.field_1724.method_73189().method_1022(at)), FieldTools.settings.spawnerColor);
        }
    }

    private static void players(class_310 c, class_332 g, int w, int h) {
        int i;
        class_327 tr = c.field_1772;
        class_243 here = c.field_1724.method_73189();
        class_4184 camera = c.field_1773.method_19418();
        List<PlayerDetector.Track> list = FieldTools.detector.list;
        int color = FieldTools.settings.detectorColor;
        for (int i2 = Math.min(list.size(), 24) - 1; i2 >= 0; --i2) {
            int row;
            PlayerDetector.Track t = list.get(i2);
            class_243 at = t.pos == null ? null : new class_243(t.pos.field_1352, t.height ? t.pos.field_1351 + 2.4 : camera.method_71156().field_1351, t.pos.field_1350);
            if (at != null && Overlay.onScreen(c, at, w, h) != null) {
                Overlay.tag(c, g, at, w, h, t.name, PlayerDetector.where(t, here), color);
                continue;
            }
            if (!FieldTools.settings.detectorArrows) continue;
            double turn = Math.toRadians(class_3532.method_15393((float)(t.yaw - camera.method_19330())));
            int ring = 0;
            for (int j = 0; j < i2 && ring < 3; ++j) {
                PlayerDetector.Track o = list.get(j);
                if (!(Math.abs(class_3532.method_15393((float)(o.yaw - t.yaw))) < 25.0f)) continue;
                ++ring;
            }
            float out = 58 + ring * 28;
            float x = (float)w / 2.0f + (float)Math.sin(turn) * out;
            float y = (float)h / 2.0f - (float)Math.cos(turn) * out;
            Matrix3x2fStack pose = g.method_51448();
            pose.pushMatrix();
            pose.translate(x, y);
            pose.rotate((float)turn);
            int shade = t.live() ? color : Ui.alpha(color, 130);
            for (row = 0; row < 11; ++row) {
                g.method_25294(-row - 2, row - 9, row + 3, row - 6, -805306368);
            }
            for (row = 0; row < 11; ++row) {
                g.method_25294(-row, row - 8, row + 1, row - 7, shade);
            }
            pose.popMatrix();
            Ui.text(g, tr, t.name, Ui.STRONG, (int)x - Ui.width(tr, t.name, Ui.STRONG) / 2, (int)y + 8, Ui.TEXT);
        }
        if (!FieldTools.settings.detectorList) {
            return;
        }
        int shown = Math.min(list.size(), 8);
        int x = 6;
        int y = 34;
        String head = "PLAYERS " + list.size() + (String)(FieldTools.detector.hidden > 0 ? " \u00b7 " + FieldTools.detector.hidden + " online not located" : "");
        int bw = Ui.width(tr, head, Ui.MONO);
        String[] lines = new String[shown];
        for (i = 0; i < shown; ++i) {
            PlayerDetector.Track t = list.get(i);
            lines[i] = PlayerDetector.where(t, here) + (String)(t.fix.note.isEmpty() ? "" : " \u00b7 " + t.fix.note);
            bw = Math.max(bw, Ui.width(tr, list.get((int)i).name, Ui.STRONG) + 8 + Ui.width(tr, lines[i], Ui.MONO));
        }
        Ui.panel(g, x, y, bw + 14, 18 + shown * 12, 7, Ui.alpha(Ui.PANEL, 215));
        Ui.stroke(g, x, y, bw + 14, 18 + shown * 12, 7, Ui.alpha(color, shown > 0 ? 210 : 90));
        Ui.text(g, tr, head, Ui.MONO, x + 7, y + 6, color);
        for (i = 0; i < shown; ++i) {
            PlayerDetector.Track t = list.get(i);
            Ui.text(g, tr, t.name, Ui.STRONG, x + 7, y + 18 + i * 12, t.live() ? Ui.TEXT : Ui.mix(Ui.TEXT, -8355712, 0.6f));
            Ui.text(g, tr, lines[i], Ui.MONO, x + 15 + Ui.width(tr, t.name, Ui.STRONG), y + 18 + i * 12, Ui.mix(Ui.TEXT, color, 0.45f));
        }
    }

    static String heading(float yaw) {
        return Overlay.compass(0.0, 0.0, class_2338.method_49637((double)(-Math.sin(Math.toRadians(yaw)) * 1000.0), (double)0.0, (double)(Math.cos(Math.toRadians(yaw)) * 1000.0)));
    }

    private static void farSignals(class_310 c, class_332 g, int w, int h) {
        List<FarSignals.Mark> marks = FieldTools.signals.marks;
        if (marks.isEmpty()) {
            return;
        }
        class_327 tr = c.field_1772;
        class_243 here = c.field_1724.method_73189();
        int color = -16262;
        int shown = Math.min(marks.size(), 6);
        int x = 6;
        String[] names = new String[shown];
        String[] lines = new String[shown];
        String head = "FAR SIGNALS " + marks.size();
        int bw = Ui.width(tr, head, Ui.MONO);
        for (int i = 0; i < shown; ++i) {
            class_243 at;
            FarSignals.Mark m = marks.get(marks.size() - 1 - i);
            names[i] = m.kind.label + (String)(m.count > 1 ? " x" + m.count : "");
            lines[i] = m.pos != null ? Waypoints.length(Math.hypot(m.pos.field_1352 - here.field_1352, m.pos.field_1350 - here.field_1350)) + " " + Overlay.heading(PlayerDetector.yaw(here.field_1352, here.field_1350, m.pos.field_1352, m.pos.field_1350)) + " \u00b7 " + (int)Math.floor(m.pos.field_1352) + " " + (int)Math.floor(m.pos.field_1350) : Overlay.heading(m.yaw) + " from " + (int)Math.floor(m.from.field_1352) + " " + (int)Math.floor(m.from.field_1350);
            bw = Math.max(bw, Ui.width(tr, names[i], Ui.STRONG) + 8 + Ui.width(tr, lines[i], Ui.MONO));
            if (m.pos == null || Overlay.onScreen(c, at = new class_243(m.pos.field_1352, c.field_1773.method_19418().method_71156().field_1351, m.pos.field_1350), w, h) == null) continue;
            Overlay.tag(c, g, at, w, h, names[i], Waypoints.length(Math.hypot(m.pos.field_1352 - here.field_1352, m.pos.field_1350 - here.field_1350)), color);
        }
        if (!FieldTools.settings.detectorList) {
            return;
        }
        int y = 52 + Math.min(FieldTools.detector.list.size(), 8) * 12 + 4;
        Ui.panel(g, x, y, bw + 14, 18 + shown * 12, 7, Ui.alpha(Ui.PANEL, 215));
        Ui.stroke(g, x, y, bw + 14, 18 + shown * 12, 7, Ui.alpha(color, 190));
        Ui.text(g, tr, head, Ui.MONO, x + 7, y + 6, color);
        for (int i = 0; i < shown; ++i) {
            Ui.text(g, tr, names[i], Ui.STRONG, x + 7, y + 18 + i * 12, Ui.TEXT);
            Ui.text(g, tr, lines[i], Ui.MONO, x + 15 + Ui.width(tr, names[i], Ui.STRONG), y + 18 + i * 12, Ui.mix(Ui.TEXT, color, 0.45f));
        }
    }

    private static void vanished(class_310 c, class_332 g, int w, int h) {
        List<VanishDetector.Found> list = FieldTools.vanish.list;
        if (list.isEmpty()) {
            return;
        }
        class_327 tr = c.field_1772;
        int shown = Math.min(list.size(), 8);
        int color = -20434;
        String[] lines = new String[shown];
        String head = "VANISH " + list.size();
        int bw = Ui.width(tr, head, Ui.MONO);
        for (int i = 0; i < shown; ++i) {
            VanishDetector.Found f = list.get(i);
            class_1657 seen = c.field_1687.method_18470(f.id());
            class_243 at = seen != null ? seen.method_73189() : FieldTools.vanish.last(f.id());
            lines[i] = f.why().note + (String)(at == null ? "" : (seen != null ? " \u00b7 " : " \u00b7 was ") + Waypoints.length(c.field_1724.method_73189().method_1022(at)) + " \u00b7 Y " + (int)Math.floor(at.field_1351));
            bw = Math.max(bw, Ui.width(tr, f.name(), Ui.STRONG) + 8 + Ui.width(tr, lines[i], Ui.MONO));
        }
        int x = w - bw - 20;
        int y = h / 2 - 40;
        Ui.panel(g, x, y, bw + 14, 18 + shown * 12, 7, Ui.alpha(Ui.PANEL, 215));
        Ui.stroke(g, x, y, bw + 14, 18 + shown * 12, 7, Ui.alpha(color, 210));
        Ui.text(g, tr, head, Ui.MONO, x + 7, y + 6, color);
        for (int i = 0; i < shown; ++i) {
            VanishDetector.Found f = list.get(i);
            Ui.text(g, tr, f.name(), Ui.STRONG, x + 7, y + 18 + i * 12, Ui.TEXT);
            Ui.text(g, tr, lines[i], Ui.MONO, x + 15 + Ui.width(tr, f.name(), Ui.STRONG), y + 18 + i * 12, Ui.mix(Ui.TEXT, color, 0.45f));
        }
    }

    private static void structures(class_310 c, class_332 g, int w, int h) {
        List<StructureDetector.Site> list = FieldTools.structures.sites;
        for (int i = Math.min(list.size(), 12) - 1; i >= 0; --i) {
            double d;
            StructureDetector.Site site = list.get(i);
            class_2338 p = site.center();
            if (site.status() == StructureDetector.Status.POSSIBLE || !Fx.seen(p.method_10263(), p.method_10264(), p.method_10260(), 1.0) || !((d = Math.sqrt(p.method_19770((class_2374)c.field_1724.method_73189()))) > 8.0)) continue;
            Overlay.tag(c, g, class_243.method_24953((class_2382)p), w, h, site.name(), Waypoints.length(d), FieldTools.settings.structureColor);
        }
    }

    static void tag(class_310 c, class_332 g, class_243 at, int w, int h, String name, String far, int color) {
        class_327 tr = c.field_1772;
        int[] s = Overlay.onScreen(c, at, w, h);
        if (s == null) {
            return;
        }
        float look = 1.0f - Math.clamp((float)Math.hypot((float)s[0] - (float)w / 2.0f, (float)s[1] - (float)h / 2.0f) / 70.0f, 0.0f, 1.0f);
        int nw = Ui.width(tr, name, Ui.STRONG);
        int fw = Ui.width(tr, far, Ui.MONO);
        int bw = nw + fw + 24;
        int x = s[0] - bw / 2;
        int y = s[1] - 8;
        Ui.opacity = 0.85f + 0.15f * look;
        Ui.shadow(g, x, y + 1, bw, 15, 5, 0.4f * Ui.SHADOW);
        Ui.panel(g, x, y, bw, 15, 7, Ui.alpha(Ui.PANEL, (int)(185.0f + 50.0f * look)));
        Ui.stroke(g, x, y, bw, 15, 7, Ui.alpha(color, (int)(90.0f + 150.0f * look)));
        Ui.panel(g, x + 6, y + 5, 5, 5, 2, color);
        Ui.text(g, tr, name, Ui.STRONG, x + 15, y + 4, Ui.TEXT);
        Ui.text(g, tr, far, Ui.MONO, x + 18 + nw, y + 4, Ui.mix(Ui.TEXT, color, 0.45f));
        Ui.opacity = 1.0f;
    }

    static String compass(double fromX, double fromZ, class_2338 to) {
        double dz;
        double dx = (double)to.method_10263() + 0.5 - fromX;
        if (dx * dx + (dz = (double)to.method_10260() + 0.5 - fromZ) * dz < 4.0) {
            return "here";
        }
        String[] names = new String[]{"E", "SE", "S", "SW", "W", "NW", "N", "NE"};
        int index = (int)Math.round(Math.toDegrees(Math.atan2(dz, dx)) / 45.0);
        return names[Math.floorMod(index, 8)];
    }
}

