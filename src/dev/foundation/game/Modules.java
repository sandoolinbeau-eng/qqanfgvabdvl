/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1041
 *  net.minecraft.class_310
 *  net.minecraft.class_3675
 */
package dev.foundation.game;

import dev.foundation.game.FieldTools;
import dev.foundation.game.Fx;
import dev.foundation.game.Live;
import dev.foundation.game.Notifications;
import dev.foundation.game.Settings;
import dev.foundation.game.Shortcuts;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.class_1041;
import net.minecraft.class_310;
import net.minecraft.class_3675;

final class Modules {
    private static final Supplier<String> NONE = () -> "";
    static final List<Module> ALL;
    private static final Map<String, Module> BY_NAME;
    private static final boolean[] last;
    private static final boolean[] keyDown;
    private static boolean primed;

    Modules() {
    }

    private static Settings s() {
        return FieldTools.settings;
    }

    static Module get(String name) {
        return BY_NAME.get(name);
    }

    static boolean available(Module m) {
        return !Live.on || !m.icon().equals("pvp");
    }

    static void tick(class_310 c) {
        Module m;
        int i;
        Settings s = FieldTools.settings;
        boolean playing = c.field_1724 != null && c.field_1687 != null;
        for (i = 0; i < ALL.size(); ++i) {
            boolean down;
            m = ALL.get(i);
            Integer key = s.moduleKeys.get(m.name());
            boolean bl = down = key != null && key >= 32 && class_3675.method_15987((class_1041)c.method_22683(), (int)key);
            if (down && !keyDown[i] && playing && c.field_1755 == null && c.method_1569() && m.switchable() && Modules.available(m)) {
                m.flip().run();
            }
            Modules.keyDown[i] = down;
        }
        for (i = 0; i < ALL.size(); ++i) {
            m = ALL.get(i);
            boolean on = m.on().getAsBoolean();
            if (primed && playing && on != last[i] && s.notifyModules && (m.switchable() || m.name().equals("AutoBuild") || m.name().equals("Auto Dig"))) {
                Notifications.post(on ? Notifications.Kind.MODULE_ON : Notifications.Kind.MODULE_OFF, m.name(), on ? "Enabled" : "Disabled");
            }
            Modules.last[i] = on;
        }
        primed = playing;
    }

    static String keyLabel(String module) {
        Integer k = FieldTools.settings.moduleKeys.get(module);
        return k == null ? "" : Shortcuts.label(k);
    }

    static {
        Module[] moduleArray = new Module[48];
        moduleArray[0] = new Module("Shield Breaker", "pvp", () -> Modules.s().breaker, () -> {
            Modules.s().breaker = !Modules.s().breaker;
        }, NONE);
        moduleArray[1] = new Module("Hit Select", "pvp", () -> Modules.s().hitSelect, () -> {
            Modules.s().hitSelect = !Modules.s().hitSelect;
        }, () -> Modules.s().hitCharge + "%");
        moduleArray[2] = new Module("Target HUD", "pvp", () -> Modules.s().targetHud, () -> {
            Modules.s().targetHud = !Modules.s().targetHud;
        }, NONE);
        moduleArray[3] = new Module("Auto Refill", "pvp", () -> Modules.s().refill, () -> {
            Modules.s().refill = !Modules.s().refill;
        }, () -> Modules.s().refillDelay + "t");
        moduleArray[4] = new Module("TriggerBot", "pvp", () -> Modules.s().trigger, () -> {
            Modules.s().trigger = !Modules.s().trigger;
        }, () -> Settings.triggerModes[Modules.s().triggerMode]);
        moduleArray[5] = new Module("AimAssist", "pvp", () -> Modules.s().aim, () -> {
            Modules.s().aim = !Modules.s().aim;
        }, () -> Settings.aimModes[Modules.s().aimMode]);
        moduleArray[6] = new Module("WTap", "pvp", () -> Modules.s().tap, () -> {
            Modules.s().tap = !Modules.s().tap;
        }, () -> Settings.tapModes[Modules.s().tapMode]);
        moduleArray[7] = new Module("Auto Crystal", "pvp", () -> Modules.s().autoCrystal, () -> {
            Modules.s().autoCrystal = !Modules.s().autoCrystal;
        }, () -> switch (Modules.s().crystalMode) {
            default -> throw new MatchException(null, null);
            case Settings.CrystalMode.CLASSIC -> "Classic";
            case Settings.CrystalMode.ANBS -> "ANBS+";
            case Settings.CrystalMode.SILENT -> "Silent";
        });
        moduleArray[8] = new Module("Anchor Macro", "pvp", () -> Modules.s().anchorMacro, () -> {
            Modules.s().anchorMacro = !Modules.s().anchorMacro;
        }, NONE);
        moduleArray[9] = new Module("Auto Totem", "pvp", () -> Modules.s().autoTotem, () -> {
            Modules.s().autoTotem = !Modules.s().autoTotem;
        }, () -> Modules.s().totemMode == Settings.TotemMode.CLASSIC ? "Classic" : "Silent");
        moduleArray[10] = new Module("Fast EXP", "pvp", () -> Modules.s().fastExp, () -> {
            Modules.s().fastExp = !Modules.s().fastExp;
        }, () -> Modules.s().expRate + "/s");
        moduleArray[11] = new Module("Block ESP", "finders", () -> Modules.s().blockEsp, () -> {
            Modules.s().blockEsp = !Modules.s().blockEsp;
        }, () -> Modules.s().espBlocks.size() + " blocks");
        moduleArray[12] = new Module("Player Detector", "finders", () -> Modules.s().playerDetector, () -> {
            Modules.s().playerDetector = !Modules.s().playerDetector;
        }, () -> FieldTools.detector.list.size() + " found");
        moduleArray[13] = new Module("Vanish Detector", "finders", () -> Modules.s().vanishDetector, () -> {
            Modules.s().vanishDetector = !Modules.s().vanishDetector;
        }, () -> FieldTools.vanish.list.size() + " found");
        moduleArray[14] = new Module("Storage ESP", "finders", () -> Modules.s().storageEsp, () -> {
            Modules.s().storageEsp = !Modules.s().storageEsp;
        }, NONE);
        moduleArray[15] = new Module("Spawner ESP", "finders", () -> Modules.s().spawnerEsp, () -> {
            Modules.s().spawnerEsp = !Modules.s().spawnerEsp;
        }, NONE);
        moduleArray[16] = new Module("Entity ESP", "finders", () -> Modules.s().entityEsp, () -> {
            Modules.s().entityEsp = !Modules.s().entityEsp;
        }, NONE);
        moduleArray[17] = new Module("Base Finder", "finders", () -> Modules.s().bases, () -> {
            Modules.s().bases = !Modules.s().bases;
        }, () -> Modules.s().mode.title);
        moduleArray[18] = new Module("Base ESP", "finders", () -> Modules.s().baseEsp, () -> {
            Modules.s().baseEsp = !Modules.s().baseEsp;
        }, () -> "Y < " + Modules.s().baseEspY);
        moduleArray[19] = new Module("Structures", "finders", () -> Modules.s().structures, () -> {
            Modules.s().structures = !Modules.s().structures;
        }, NONE);
        moduleArray[20] = new Module("Amethyst", "finders", () -> Modules.s().crystals, () -> {
            Modules.s().crystals = !Modules.s().crystals;
        }, () -> Modules.s().method.title);
        moduleArray[21] = new Module("Waypoints", "finders", () -> Modules.s().waypoints, () -> {
            Modules.s().waypoints = !Modules.s().waypoints;
        }, NONE);
        moduleArray[22] = new Module("AutoBuild", "automation", FieldTools.builder::busy, null, () -> FieldTools.builder.running() ? FieldTools.builder.percent() + "%" : "Paused");
        moduleArray[23] = new Module("Auto Dig", "automation", FieldTools.digger::busy, null, () -> FieldTools.digger.running() ? FieldTools.digger.percent() + "%" : "Paused");
        moduleArray[24] = new Module("Path Finder", "automation", FieldTools.navigator::active, () -> FieldTools.navigator.toggle(class_310.method_1551()), NONE);
        moduleArray[25] = new Module("Base Hunt", "automation", FieldTools.hunt::active, () -> FieldTools.hunt.toggle(class_310.method_1551()), () -> "Y " + Modules.s().huntY);
        moduleArray[26] = new Module("Task Queue", "automation", FieldTools.queue::busy, null, () -> FieldTools.queue.at() + 1 + "/" + FieldTools.queue.steps().size());
        moduleArray[27] = new Module("Auto Eat", "upkeep", () -> Modules.s().autoEat, () -> {
            Modules.s().autoEat = !Modules.s().autoEat;
        }, () -> "" + Modules.s().eatAt);
        moduleArray[28] = new Module("Auto Tool", "upkeep", () -> Modules.s().autoTool, () -> {
            Modules.s().autoTool = !Modules.s().autoTool;
        }, NONE);
        moduleArray[29] = new Module("Tool Saver", "upkeep", () -> Modules.s().toolSaver, () -> {
            Modules.s().toolSaver = !Modules.s().toolSaver;
        }, () -> "" + Modules.s().toolMin);
        moduleArray[30] = new Module("World Effects", "visuals", () -> Modules.s().beams || Modules.s().sonar || Modules.s().buildFx || Modules.s().compass, null, NONE);
        moduleArray[31] = new Module("Flair", "visuals", () -> Modules.s().trail || Modules.s().halo || Modules.s().ripples || Modules.s().fireflies || Modules.s().infoStrip || Modules.s().wings || Modules.s().shards || Modules.s().footprints, null, () -> Modules.s().rainbow ? "Rainbow" : "");
        moduleArray[32] = new Module("Elytra FX", "visuals", () -> Modules.s().elytraFx, () -> {
            Modules.s().elytraFx = !Modules.s().elytraFx;
        }, NONE);
        moduleArray[33] = new Module("Hit FX", "visuals", () -> Modules.s().hitFx, () -> {
            Modules.s().hitFx = !Modules.s().hitFx;
        }, () -> Modules.s().killFx ? Settings.KILLS[Modules.s().killStyle] : "");
        moduleArray[34] = new Module("Crystal FX", "visuals", () -> Modules.s().crystalFx, () -> {
            Modules.s().crystalFx = !Modules.s().crystalFx;
        }, NONE);
        moduleArray[35] = new Module("Ambience", "visuals", () -> Modules.s().ambience, () -> {
            Modules.s().ambience = !Modules.s().ambience;
        }, () -> Modules.s().weather > 0 ? Fx.WEATHER[Modules.s().weather] : "");
        moduleArray[36] = new Module("Block Highlight", "visuals", () -> Modules.s().blockGlide, () -> {
            Modules.s().blockGlide = !Modules.s().blockGlide;
        }, NONE);
        moduleArray[37] = new Module("Crosshair", "visuals", () -> Modules.s().crosshair, () -> {
            Modules.s().crosshair = !Modules.s().crosshair;
        }, () -> Fx.CROSSES[Modules.s().crossStyle]);
        moduleArray[38] = new Module("Zoom", "visuals", () -> Modules.s().zoom, () -> {
            Modules.s().zoom = !Modules.s().zoom;
        }, () -> Modules.s().zoomLevel + "x");
        moduleArray[39] = new Module("Freelook", "visuals", () -> Modules.s().freelook, () -> {
            Modules.s().freelook = !Modules.s().freelook;
        }, NONE);
        moduleArray[40] = new Module("Low Health", "visuals", () -> Modules.s().pulse, () -> {
            Modules.s().pulse = !Modules.s().pulse;
        }, NONE);
        moduleArray[41] = new Module("FreeCam", "visuals", FieldTools.camera::active, () -> FieldTools.camera.toggle(class_310.method_1551()), NONE);
        moduleArray[42] = new Module("Chunk Finder", "finders", () -> Modules.s().chunkFinder, () -> {
            Modules.s().chunkFinder = !Modules.s().chunkFinder;
        }, () -> "R " + Modules.s().cfRadius);
        moduleArray[43] = new Module("Stash Finder", "finders", () -> Modules.s().stashFinder, () -> {
            Modules.s().stashFinder = !Modules.s().stashFinder;
        }, () -> "R " + Modules.s().sfRadius);
        moduleArray[44] = new Module("Prime Chunk Finder", "finders", () -> Modules.s().primeChunkFinder, () -> {
            Modules.s().primeChunkFinder = !Modules.s().primeChunkFinder;
        }, NONE);
        moduleArray[45] = new Module("Region Map", "finders", () -> Modules.s().regionMap, () -> {
            Modules.s().regionMap = !Modules.s().regionMap;
        }, NONE);
        moduleArray[46] = new Module("Player Bypass", "finders", () -> Modules.s().playerBypass, () -> {
            Modules.s().playerBypass = !Modules.s().playerBypass;
        }, NONE);
        moduleArray[47] = new Module("Cave Analyzer", "finders", () -> Modules.s().caveAnalyzer, () -> {
            Modules.s().caveAnalyzer = !Modules.s().caveAnalyzer;
        }, () -> "Y " + Modules.s().caMinY + ".." + Modules.s().caMaxY);
        ALL = List.of(moduleArray);
        BY_NAME = new HashMap<String, Module>();
        for (Module m : ALL) {
            BY_NAME.put(m.name(), m);
        }
        last = new boolean[ALL.size()];
        keyDown = new boolean[ALL.size()];
    }

    record Module(String name, String icon, BooleanSupplier on, Runnable flip, Supplier<String> mode) {
        boolean switchable() {
            return this.flip != null;
        }
    }
}

