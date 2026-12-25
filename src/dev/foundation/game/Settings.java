/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.class_2338
 */
package dev.foundation.game;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import dev.foundation.game.AutoDig;
import dev.foundation.game.Hud;
import dev.foundation.game.Shortcuts;
import dev.foundation.game.StorageEsp;
import dev.foundation.game.Theme;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.class_2338;

final class Settings {
    static final int VERSION = 5;
    static final EnumSet<Kind> SINCE_5 = EnumSet.of(Kind.Markers, Kind.Mobs, Kind.Activity, Kind.Sounds);
    int version = 5;
    AnchorMode anchorMode = AnchorMode.CLASSIC;
    transient boolean breaker;
    transient boolean hitSelect;
    transient boolean targetHud;
    transient boolean refill;
    boolean restoreAxe = true;
    boolean showEffects = true;
    int hitWindow = 0;
    int hitCharge = 99;
    int hudHold = 30;
    int targetTint = -8201020;
    int refillDelay = 2;
    transient boolean trigger;
    // Kuro base-finding modules ported into Foundation
    boolean chunkFinder;
    int cfRadius = 8;
    int cfMerge = 4;
    int cfY = 55;
    int cfColor = -12392193;
    boolean cfNotify = true;
    int cfStyle = 0;
    boolean cfTracers = true;
    boolean cfKelp = true;
    boolean cfVines = true;
    boolean cfBamboo = true;
    boolean cfGeode = true;
    int cfGeodeSens = 4;
    boolean cfSound = true;
    int cfSoundHits = 4;
    int cfSoundWindow = 60;
    int cfSoundY = 40;
    boolean stashFinder;
    boolean sfNotify = true;
    int sfRadius = 3;
    int sfMinY = -64;
    int sfMaxY = 128;
    int sfStyle = 0;
    boolean sfDigTracers = true;
    int sfDigDepth = 10;
    boolean sfFilled = true;
    boolean sfOutline = true;
    boolean sfStalactites = true;
    int sfMinStalactite = 4;
    boolean sfStalagmites = false;
    int sfMinStalagmite = 8;
    int sfMinHoney = 5;
    int sfMinBerry = 2;
    int sfMinLight = 8;
    boolean sfExcludeNatural = true;
    boolean sfCountWater = true;
    int sfMinShaft = 4;
    int sfMinVein = 5;
    boolean[] sfTypes = new boolean[]{false, true, false, true, false, true, true, true, false, false, true, true, true, true};
    boolean primeChunkFinder;
    boolean pcfTracers = true;
    boolean pcfSound = true;
    boolean pcfChat = true;
    boolean regionMap;
    int rmPos = 0;
    int rmScale = 100;
    int rmSize = 144;
    int rmMarginX = 8;
    int rmMarginY = 8;
    int rmOpacity = 100;
    boolean rmNumbers = true;
    boolean rmCoords = true;
    boolean rmLegend = true;
    boolean rmAlerts = false;
    boolean playerBypass;
    int pbMinAge = 10;
    int pbMinSigns = 2;
    int pbMemory = 15;
    boolean pbChat = true;
    boolean pbPopup = true;
    boolean pbSound = true;
    boolean pbAutoWaypoints = true;
    int pbEspStyle = 0;
    boolean pbChunk3d = false;
    boolean pbChunkArea = true;
    boolean pbBeam = true;
    boolean pbTracers = true;
    boolean pbLabels = true;
    boolean pbMarkClues = false;
    boolean pbPacketClues = true;
    boolean pbReturnSurvey = true;
    int pbSurveyAway = 20;
    int pbSimDist = 4;
    boolean pbStatusHud = true;
    boolean pbPinpoint = true;
    boolean pbGuideArrow = true;
    boolean pbFlightCircle = true;
    boolean pbPinpointHud = true;
    boolean pbAutoTp = false;
    boolean pbFlyMode = true;
    boolean pbStopOnFind = true;
    String pbTpCommand = "/rtp";
    int pbTpDelay = 3;
    int pbTpTimeout = 8;
    int pbMaxTp = 0;
    String pbMenuItem = "";
    boolean pbThemeColor = true;
    boolean pbDebug = false;
    int pbColor = 1174361514;
    int pbHeight = 64;
    boolean caveAnalyzer;
    String caSeed = "6608149111735331168";
    int caDimension = 0;
    int caStyle = 0;
    int caMinY = -60;
    int caMaxY = 48;
    int caRes = 2;
    int caRange = 0;
    boolean caGradient = true;
    int caColor = -2859265;
    int caOpacity = 22;
    int caMaxQuads = 24000;
    static final String[] triggerModes = new String[]{"Classic", "Silent", "Reactive"};
    int triggerMode = 0;
    int sensitivity = 4;
    int reaction = 3;
    int variation = 1;
    boolean triggerWeak = false;
    boolean triggerMobs = false;
    boolean triggerHud = true;
    int triggerColor = -3367937;
    transient boolean aim;
    static final String[] aimModes = new String[]{"Classic", "Silent", "Smooth"};
    int aimMode = 0;
    int aimRange = 5;
    int aimSpeed = 6;
    int aimSmooth = 55;
    int aimFov = 60;
    int aimVar = 5;
    boolean aimWeak = false;
    boolean aimMobs = false;
    boolean aimHud = true;
    int aimColor = -8659241;
    transient boolean tap;
    static final String[] tapModes = new String[]{"Classic", "Random"};
    int tapMode = 0;
    int tapMin = 1;
    int tapMax = 3;
    int tapLength = 1;
    boolean tapWalk = false;
    boolean tapHud = true;
    int tapColor = -18825;
    transient boolean anchorMacro;
    transient boolean fastExp;
    int expRate = 20;
    int expLimit = 0;
    boolean expSwing = true;
    boolean anchorClickRmb = true;
    int anchorTint = -3628545;
    int anchorReach = 5;
    int explodeSlot = 0;
    boolean anchorSwing = true;
    int anchorTurn = 45;
    boolean anchorInstant = true;
    boolean safeAnchor = false;
    int anchorSwitchDelay = 1;
    int anchorDelay = 2;
    int anchorJitter = 1;
    boolean anchorDeflect = true;
    boolean anchorPlayers = true;
    boolean anchorHostiles = false;
    boolean anchorDamage = true;
    int anchorMin = 5;
    int anchorMax = 40;
    boolean anchorHud = true;
    CrystalMode crystalMode = CrystalMode.CLASSIC;
    TotemMode totemMode = TotemMode.CLASSIC;
    transient boolean autoCrystal;
    transient boolean autoTotem;
    boolean autoPlace = true;
    boolean autoHit = true;
    boolean doubleTap;
    boolean syncDamage = true;
    boolean headBob;
    boolean pauseKill = true;
    boolean crystalHoldRmb = true;
    boolean targetPlayers = true;
    boolean targetHostiles;
    boolean crystalHud = true;
    boolean totemHud = true;
    int hoverSlot = 1;
    boolean hotbarFirst = true;
    boolean hoverTotem = true;
    boolean alerts = true;
    int placeDelay = 4;
    int hitDelay = 3;
    int jitter = 2;
    int combatRange = 6;
    int killDelay = 40;
    int totemHealth = 20;
    int totemDelay = 2;
    int attackTint = -3304449;
    int totemTint = -16272;
    int speed = 12;
    int range = 64;
    int crystalRange = 64;
    int threshold = 8;
    int variety = 2;
    int minimumCells = 2;
    int maxCards = 4;
    int mergeRadius = 32;
    int rescan = 3;
    int buildSpeed = 3;
    boolean blockEsp;
    boolean espTracers;
    int espRange = 32;
    int espColor = -12392979;
    boolean espOres = true;
    boolean espFill = true;
    boolean findAlerts = true;
    boolean findSave;
    boolean structureNames = true;
    int cardSort = 0;
    boolean cardHeight = true;
    int workHealth = 14;
    int[] shortcuts = (int[])Shortcuts.DEFAULTS.clone();
    Set<String> espBlocks = new LinkedHashSet<String>(List.of("minecraft:diamond_ore", "minecraft:deepslate_diamond_ore"));
    int baseColor = -6456321;
    int crystalColor = -2061057;
    int cardColor = -15133911;
    int textColor = -1053953;
    boolean bases;
    boolean crystals;
    boolean tracers;
    boolean cards = true;
    boolean outlines = true;
    boolean distance = true;
    boolean baseTracers;
    int baseBand;
    boolean baseEsp;
    boolean baseEspTracers = true;
    boolean baseEspSkip = true;
    boolean baseEspAlerts = true;
    int baseEspRange = 8;
    int baseEspY = 0;
    int baseEspMin = 6;
    int baseEspStorage = -19372;
    int baseEspWire = -45233;
    int huntY = -40;
    int huntReact = 0;
    int huntStop = 8;
    boolean huntMine = true;
    boolean huntSave = true;
    boolean storageEsp;
    boolean storageTracers;
    boolean storageFill = true;
    boolean spawnerEsp;
    boolean spawnerTracers = true;
    boolean spawnerTrials = true;
    boolean spawnerAlerts = true;
    int storageRange = 16;
    int storageShow = StorageEsp.ALL;
    int spawnerRange = 16;
    int spawnerColor = -45190;
    boolean playerDetector;
    boolean detectorBeams = true;
    boolean detectorTracers = true;
    boolean detectorArrows = true;
    boolean detectorList = true;
    boolean detectorAlerts = true;
    int detectorKeep = 60;
    int detectorColor = -53931;
    boolean detectorThunder = true;
    boolean detectorEvents = true;
    int detectorSignalMinutes = 10;
    boolean vanishDetector;
    boolean vanishBoxes = true;
    boolean vanishList = true;
    boolean vanishAlerts = true;
    boolean entityEsp;
    boolean entityPlayers = true;
    boolean entityHostiles = true;
    boolean entityCreatures = true;
    boolean entityItems = true;
    boolean entityOther = true;
    boolean entityTracers = true;
    boolean entityNames = true;
    int entityPlayerColor = -41551;
    int entityHostileColor = -38070;
    int entityCreatureColor = -9446260;
    int entityItemColor = -10565377;
    boolean autoWalk = true;
    boolean strictAim = true;
    boolean buildRestock = true;
    boolean buildBoxes = true;
    boolean natural = true;
    BoxStyle boxStyle = BoxStyle.GHOST;
    int ghostOpacity = 45;
    boolean beams = true;
    boolean sonar = true;
    boolean buildFx = true;
    boolean compass = true;
    boolean trail = true;
    boolean halo = true;
    boolean ripples = true;
    boolean fireflies = true;
    boolean infoStrip = true;
    boolean rainbow;
    int flairColor = -5931521;
    boolean wings;
    boolean shards;
    boolean footprints;
    boolean elytraFx;
    boolean tips = true;
    boolean speedLines = true;
    boolean landing = true;
    boolean flightHud = true;
    boolean hitFx;
    boolean sparks = true;
    boolean damage = true;
    boolean killFx = true;
    boolean popFx = true;
    static final String[] KILLS = new String[]{"Souls", "Burst", "Lightning"};
    int killStyle = 0;
    boolean crystalFx;
    int crystalSize = 100;
    int crystalSpin = 100;
    int crystalTint = -3830529;
    boolean ambience;
    boolean aurora = true;
    boolean skyTint;
    int weather = 1;
    int weatherAmount = 50;
    int skyColor = -8692481;
    int skyStrength = 35;
    boolean blockGlide;
    int highlightColor = -3757057;
    boolean crosshair;
    boolean crossMoves = true;
    int crossStyle = 0;
    int crossSize = 4;
    int crossGap = 2;
    int crossColor = -1;
    boolean zoom;
    boolean freelook;
    int zoomLevel = 4;
    boolean pulse;
    int pulseAt = 8;
    int fxQuality = 2;
    int fxGuard = 45;
    Mode mode = Mode.CLASSIC;
    Method method = Method.BYPASS;
    Load load = Load.BALANCED;
    EnumSet<Kind> filters = EnumSet.allOf(Kind.class);
    boolean structures;
    boolean exactStructures = true;
    boolean ignoreStructures = true;
    boolean structureMarks = true;
    int structureRange = 256;
    int structureColor = -9443903;
    String seed = "";
    String lastFolder = "";
    int navX;
    int navY;
    int navZ;
    int navDrop = 3;
    boolean navSet;
    boolean navSprint = true;
    boolean navDoors = true;
    boolean navSwim = true;
    boolean navLeap;
    boolean navBridge = true;
    boolean navMine = true;
    boolean navShow = true;
    boolean navElytra = true;
    boolean navElytraSwap = true;
    int navElytraFrom = 300;
    int navElytraHeight = 32;
    int digAX;
    int digAY;
    int digAZ;
    int digBX;
    int digBY;
    int digBZ;
    boolean digASet;
    boolean digBSet;
    boolean digKeep = true;
    boolean digStopFull;
    boolean digShow = true;
    boolean autoEat;
    boolean eatHurt = true;
    boolean eatGolden;
    int eatAt = 14;
    boolean eatRescue;
    boolean eatWarn = true;
    int eatRescueAt = 8;
    boolean camScroll = true;
    boolean camStay;
    boolean autoTool;
    boolean toolBag = true;
    boolean toolBack = true;
    boolean toolSaver;
    int toolMin = 10;
    static final String[] PREFER = new String[]{"Fastest", "Smart", "Silk Touch", "Fortune"};
    int toolPrefer = 1;
    boolean gearWarn = true;
    boolean queueRepeat;
    boolean waypoints;
    boolean wayBeams = true;
    boolean wayNames = true;
    int wayRange = 0;
    boolean wayDeath = true;
    boolean wayLink;
    static final List<String> PANELS = List.of("PvP", "Finders", "Automation", "Upkeep", "Visuals", "Configs", "Settings", "Appearance", "Pinned");
    boolean menuCompact = true;
    Accent menuAccent = Accent.VIOLET;
    TreeSet<String> menuPinned = new TreeSet();
    TreeMap<String, int[]> menuSpots = new TreeMap();
    transient Set<String> menuOpen = new HashSet<String>();
    String theme = "Midnight";
    Theme.Palette palette = new Theme.Palette();
    int menuWidth = 100;
    int menuOpacity = 100;
    boolean keybindLabels = true;
    boolean hoverDescriptions = true;
    boolean reducedMotion;
    boolean performanceMode;
    TreeSet<String> menuFavorites = new TreeSet();
    ArrayList<String> menuRecent = new ArrayList();
    TreeMap<String, Integer> moduleKeys = new TreeMap();
    boolean notify = true;
    boolean notifyModules = true;
    boolean notifySound;
    int notifyTime = 3;
    int notifyMax = 4;
    int notifyOpacity = 94;
    int notifyCorner = 3;
    TreeMap<String, Hud.Spot> hud = new TreeMap();
    boolean hudGrid;
    boolean hudPreview = true;
    boolean wmFps = true;
    boolean wmPing = true;
    boolean wmTime = true;
    boolean wmName;
    int listAlign = 0;
    int listSpacing = 1;
    boolean listBackground = true;
    boolean listBars = true;
    boolean listModes = true;
    boolean listGradient = true;

    Settings() {
    }

    String digCorner(class_2338 p, boolean first) {
        if (p == null) {
            return "Look at a block first";
        }
        if (first) {
            this.digAX = p.method_10263();
            this.digAY = p.method_10264();
            this.digAZ = p.method_10260();
            this.digASet = true;
        } else {
            this.digBX = p.method_10263();
            this.digBY = p.method_10264();
            this.digBZ = p.method_10260();
            this.digBSet = true;
        }
        return "Corner " + (first ? 1 : 2) + " at " + p.method_23854() + (String)(this.digASet && this.digBSet ? " \u00b7 " + AutoDig.size(this) : "");
    }

    static String panelOf(String module) {
        return switch (module) {
            case "Shield Breaker", "Hit Select", "Target HUD", "Auto Refill", "TriggerBot", "AimAssist", "WTap", "Auto Crystal", "Anchor Macro", "Auto Totem", "Fast EXP" -> "PvP";
            case "Block ESP", "Player Detector", "Vanish Detector", "Storage ESP", "Spawner ESP", "Entity ESP", "Base ESP", "Base Finder", "Structures", "Amethyst", "Waypoints", "Scan Display", "Chunk Finder", "Stash Finder", "Prime Chunk Finder", "Region Map", "Player Bypass", "Cave Analyzer" -> "Finders";
            case "AutoBuild", "Auto Dig", "Path Finder", "Base Hunt", "Task Queue" -> "Automation";
            case "Auto Eat", "Auto Tool", "Tool Saver" -> "Upkeep";
            case "World Effects", "Flair", "Elytra FX", "Hit FX", "Crystal FX", "Ambience", "Block Highlight", "Crosshair", "Zoom", "Low Health", "FreeCam", "Freelook" -> "Visuals";
            case "Config Center" -> "Configs";
            case "Theme", "Interface", "Notifications", "HUD" -> "Appearance";
            default -> "Settings";
        };
    }

    private static TreeMap<String, Hud.Spot> spotsCopy(Map<String, Hud.Spot> from) {
        TreeMap<String, Hud.Spot> out = new TreeMap<String, Hud.Spot>();
        from.forEach((k, v) -> out.put((String)k, v.copy()));
        return out;
    }

    void lookFrom(Settings o) {
        this.theme = o.theme;
        this.palette = o.palette.copy();
        this.menuWidth = o.menuWidth;
        this.menuOpacity = o.menuOpacity;
        this.keybindLabels = o.keybindLabels;
        this.hoverDescriptions = o.hoverDescriptions;
        this.reducedMotion = o.reducedMotion;
        this.performanceMode = o.performanceMode;
        this.menuFavorites = new TreeSet<String>((SortedSet<String>)o.menuFavorites);
        this.menuRecent = new ArrayList<String>(o.menuRecent);
        this.notify = o.notify;
        this.notifyModules = o.notifyModules;
        this.notifySound = o.notifySound;
        this.notifyTime = o.notifyTime;
        this.notifyMax = o.notifyMax;
        this.notifyOpacity = o.notifyOpacity;
        this.notifyCorner = o.notifyCorner;
        this.hud = Settings.spotsCopy(o.hud);
        this.hudGrid = o.hudGrid;
        this.hudPreview = o.hudPreview;
        this.wmFps = o.wmFps;
        this.wmPing = o.wmPing;
        this.wmTime = o.wmTime;
        this.wmName = o.wmName;
        this.listAlign = o.listAlign;
        this.listSpacing = o.listSpacing;
        this.listBackground = o.listBackground;
        this.listBars = o.listBars;
        this.listModes = o.listModes;
        this.listGradient = o.listGradient;
    }

    void used(String module) {
        this.menuRecent.remove(module);
        this.menuRecent.addFirst(module);
        while (this.menuRecent.size() > 8) {
            this.menuRecent.removeLast();
        }
    }

    private static TreeMap<String, int[]> spots(Map<String, int[]> from) {
        TreeMap<String, int[]> out = new TreeMap<String, int[]>();
        from.forEach((k, v) -> out.put((String)k, (int[])v.clone()));
        return out;
    }

    Preset preset() {
        for (Preset p : Preset.values()) {
            if (p.threshold != this.threshold || p.variety != this.variety) continue;
            return p;
        }
        return null;
    }

    void nextPreset() {
        this.cyclePreset(1);
    }

    void cyclePreset(int direction) {
        Preset now = this.preset();
        Preset[] all = Preset.values();
        Preset next = now == null ? Preset.BALANCED : all[Math.floorMod(now.ordinal() + direction, all.length)];
        this.threshold = next.threshold;
        this.variety = next.variety;
    }

    void pvpOff() {
        this.fastExp = false;
        this.anchorMacro = false;
        this.autoTotem = false;
        this.autoCrystal = false;
        this.tap = false;
        this.aim = false;
        this.trigger = false;
        this.refill = false;
        this.targetHud = false;
        this.hitSelect = false;
        this.breaker = false;
    }

    void allOff() {
        this.refill = false;
        this.targetHud = false;
        this.hitSelect = false;
        this.breaker = false;
        this.tap = false;
        this.aim = false;
        this.trigger = false;
        this.fastExp = false;
        this.anchorMacro = false;
        this.autoTotem = false;
        this.autoCrystal = false;
        this.waypoints = false;
        this.structures = false;
        this.crystals = false;
        this.baseEsp = false;
        this.bases = false;
        this.chunkFinder = false;
        this.stashFinder = false;
        this.primeChunkFinder = false;
        this.regionMap = false;
        this.playerBypass = false;
        this.caveAnalyzer = false;
        this.entityEsp = false;
        this.vanishDetector = false;
        this.playerDetector = false;
        this.spawnerEsp = false;
        this.storageEsp = false;
        this.blockEsp = false;
        this.toolSaver = false;
        this.autoTool = false;
        this.autoEat = false;
        this.compass = false;
        this.buildFx = false;
        this.sonar = false;
        this.beams = false;
        this.footprints = false;
        this.shards = false;
        this.wings = false;
        this.infoStrip = false;
        this.fireflies = false;
        this.ripples = false;
        this.halo = false;
        this.trail = false;
        this.pulse = false;
        this.freelook = false;
        this.zoom = false;
        this.crosshair = false;
        this.blockGlide = false;
        this.ambience = false;
        this.crystalFx = false;
        this.hitFx = false;
        this.elytraFx = false;
    }

    void launch() {
        boolean keptZoom = this.zoom;
        boolean keptLook = this.freelook;
        this.allOff();
        this.zoom = keptZoom;
        this.freelook = keptLook;
        this.menuOpen.clear();
    }

    List<String> enabled() {
        ArrayList<String> on = new ArrayList<String>();
        if (this.blockEsp) {
            on.add("Block ESP");
        }
        if (this.bases) {
            on.add("Base Finder");
        }
        if (this.baseEsp) {
            on.add("Base ESP");
        }
        if (this.entityEsp) {
            on.add("Entity ESP");
        }
        if (this.storageEsp) {
            on.add("Storage ESP");
        }
        if (this.spawnerEsp) {
            on.add("Spawner ESP");
        }
        if (this.playerDetector) {
            on.add("Player Detector");
        }
        if (this.vanishDetector) {
            on.add("Vanish Detector");
        }
        if (this.structures) {
            on.add("Structures");
        }
        if (this.crystals) {
            on.add("Amethyst");
        }
        if (this.waypoints) {
            on.add("Waypoints");
        }
        if (this.autoEat) {
            on.add("Auto Eat");
        }
        if (this.autoTool) {
            on.add("Auto Tool");
        }
        if (this.toolSaver) {
            on.add("Tool Saver");
        }
        if (this.beams || this.sonar || this.buildFx || this.compass) {
            on.add("World Effects");
        }
        if (this.trail || this.halo || this.ripples || this.fireflies || this.infoStrip || this.wings || this.shards || this.footprints) {
            on.add("Flair");
        }
        if (this.elytraFx) {
            on.add("Elytra FX");
        }
        if (this.hitFx) {
            on.add("Hit FX");
        }
        if (this.crystalFx) {
            on.add("Crystal FX");
        }
        if (this.ambience) {
            on.add("Ambience");
        }
        if (this.blockGlide) {
            on.add("Block Highlight");
        }
        if (this.crosshair) {
            on.add("Crosshair");
        }
        if (this.zoom) {
            on.add("Zoom");
        }
        if (this.freelook) {
            on.add("Freelook");
        }
        if (this.pulse) {
            on.add("Low Health");
        }
        return on;
    }

    void keepPersonal(Settings o) {
        this.menuCompact = o.menuCompact;
        this.menuAccent = o.menuAccent;
        this.menuPinned = new TreeSet<String>((SortedSet<String>)o.menuPinned);
        this.menuSpots = Settings.spots(o.menuSpots);
        this.seed = o.seed;
        this.lastFolder = o.lastFolder;
        this.lookFrom(o);
        this.placesFrom(o);
    }

    void placesFrom(Settings o) {
        this.navX = o.navX;
        this.navY = o.navY;
        this.navZ = o.navZ;
        this.navSet = o.navSet;
        this.corners(o);
    }

    private void corners(Settings o) {
        this.digAX = o.digAX;
        this.digAY = o.digAY;
        this.digAZ = o.digAZ;
        this.digASet = o.digASet;
        this.digBX = o.digBX;
        this.digBY = o.digBY;
        this.digBZ = o.digBZ;
        this.digBSet = o.digBSet;
    }

    void copyFrom(Settings o) {
        this.autoCrystal = o.autoCrystal;
        this.autoTotem = o.autoTotem;
        this.breaker = o.breaker;
        this.hitSelect = o.hitSelect;
        this.targetHud = o.targetHud;
        this.refill = o.refill;
        this.restoreAxe = o.restoreAxe;
        this.showEffects = o.showEffects;
        this.hitWindow = o.hitWindow;
        this.hitCharge = o.hitCharge;
        this.hudHold = o.hudHold;
        this.targetTint = o.targetTint;
        this.refillDelay = o.refillDelay;
        this.trigger = o.trigger;
        this.triggerMode = o.triggerMode;
        this.sensitivity = o.sensitivity;
        this.reaction = o.reaction;
        this.variation = o.variation;
        this.triggerWeak = o.triggerWeak;
        this.triggerMobs = o.triggerMobs;
        this.triggerHud = o.triggerHud;
        this.triggerColor = o.triggerColor;
        this.aim = o.aim;
        this.aimMode = o.aimMode;
        this.aimRange = o.aimRange;
        this.aimSpeed = o.aimSpeed;
        this.aimSmooth = o.aimSmooth;
        this.aimFov = o.aimFov;
        this.aimVar = o.aimVar;
        this.aimWeak = o.aimWeak;
        this.aimMobs = o.aimMobs;
        this.aimHud = o.aimHud;
        this.aimColor = o.aimColor;
        this.tap = o.tap;
        this.tapMode = o.tapMode;
        this.tapMin = o.tapMin;
        this.tapMax = o.tapMax;
        this.tapLength = o.tapLength;
        this.tapWalk = o.tapWalk;
        this.tapHud = o.tapHud;
        this.tapColor = o.tapColor;
        this.anchorMacro = o.anchorMacro;
        this.fastExp = o.fastExp;
        this.expRate = o.expRate;
        this.expLimit = o.expLimit;
        this.expSwing = o.expSwing;
        this.anchorClickRmb = o.anchorClickRmb;
        this.anchorMode = o.anchorMode;
        this.anchorTint = o.anchorTint;
        this.anchorReach = o.anchorReach;
        this.explodeSlot = o.explodeSlot;
        this.anchorSwing = o.anchorSwing;
        this.anchorTurn = o.anchorTurn;
        this.anchorInstant = o.anchorInstant;
        this.safeAnchor = o.safeAnchor;
        this.anchorSwitchDelay = o.anchorSwitchDelay;
        this.anchorDelay = o.anchorDelay;
        this.anchorJitter = o.anchorJitter;
        this.anchorDeflect = o.anchorDeflect;
        this.anchorPlayers = o.anchorPlayers;
        this.anchorHostiles = o.anchorHostiles;
        this.anchorDamage = o.anchorDamage;
        this.anchorMin = o.anchorMin;
        this.anchorMax = o.anchorMax;
        this.anchorHud = o.anchorHud;
        this.crystalMode = o.crystalMode;
        this.totemMode = o.totemMode;
        this.autoPlace = o.autoPlace;
        this.autoHit = o.autoHit;
        this.doubleTap = o.doubleTap;
        this.syncDamage = o.syncDamage;
        this.crystalHoldRmb = o.crystalHoldRmb;
        this.headBob = o.headBob;
        this.pauseKill = o.pauseKill;
        this.targetPlayers = o.targetPlayers;
        this.targetHostiles = o.targetHostiles;
        this.crystalHud = o.crystalHud;
        this.totemHud = o.totemHud;
        this.hotbarFirst = o.hotbarFirst;
        this.hoverTotem = o.hoverTotem;
        this.hoverSlot = o.hoverSlot;
        this.alerts = o.alerts;
        this.placeDelay = o.placeDelay;
        this.hitDelay = o.hitDelay;
        this.jitter = o.jitter;
        this.combatRange = o.combatRange;
        this.killDelay = o.killDelay;
        this.totemHealth = o.totemHealth;
        this.totemDelay = o.totemDelay;
        this.attackTint = o.attackTint;
        this.totemTint = o.totemTint;
        this.version = o.version;
        this.speed = o.speed;
        this.range = o.range;
        this.crystalRange = o.crystalRange;
        this.threshold = o.threshold;
        this.variety = o.variety;
        this.minimumCells = o.minimumCells;
        this.maxCards = o.maxCards;
        this.mergeRadius = o.mergeRadius;
        this.blockEsp = o.blockEsp;
        this.espTracers = o.espTracers;
        this.espRange = o.espRange;
        this.espColor = o.espColor;
        this.espBlocks = new LinkedHashSet<String>(o.espBlocks);
        this.shortcuts = (int[])o.shortcuts.clone();
        this.rescan = o.rescan;
        this.baseColor = o.baseColor;
        this.crystalColor = o.crystalColor;
        this.cardColor = o.cardColor;
        this.textColor = o.textColor;
        this.baseBand = o.baseBand;
        this.baseEsp = o.baseEsp;
        this.baseEspTracers = o.baseEspTracers;
        this.baseEspSkip = o.baseEspSkip;
        this.baseEspAlerts = o.baseEspAlerts;
        this.baseEspRange = o.baseEspRange;
        this.baseEspY = o.baseEspY;
        this.baseEspMin = o.baseEspMin;
        this.baseEspStorage = o.baseEspStorage;
        this.baseEspWire = o.baseEspWire;
        this.huntY = o.huntY;
        this.huntReact = o.huntReact;
        this.huntStop = o.huntStop;
        this.huntMine = o.huntMine;
        this.huntSave = o.huntSave;
        this.storageEsp = o.storageEsp;
        this.storageTracers = o.storageTracers;
        this.storageFill = o.storageFill;
        this.spawnerEsp = o.spawnerEsp;
        this.spawnerTracers = o.spawnerTracers;
        this.spawnerTrials = o.spawnerTrials;
        this.spawnerAlerts = o.spawnerAlerts;
        this.storageRange = o.storageRange;
        this.storageShow = o.storageShow;
        this.spawnerRange = o.spawnerRange;
        this.spawnerColor = o.spawnerColor;
        this.playerDetector = o.playerDetector;
        this.detectorBeams = o.detectorBeams;
        this.detectorTracers = o.detectorTracers;
        this.detectorArrows = o.detectorArrows;
        this.detectorList = o.detectorList;
        this.detectorAlerts = o.detectorAlerts;
        this.detectorKeep = o.detectorKeep;
        this.detectorColor = o.detectorColor;
        this.detectorThunder = o.detectorThunder;
        this.detectorEvents = o.detectorEvents;
        this.detectorSignalMinutes = o.detectorSignalMinutes;
        this.vanishDetector = o.vanishDetector;
        this.vanishBoxes = o.vanishBoxes;
        this.vanishList = o.vanishList;
        this.vanishAlerts = o.vanishAlerts;
        this.entityEsp = o.entityEsp;
        this.entityPlayers = o.entityPlayers;
        this.entityHostiles = o.entityHostiles;
        this.entityCreatures = o.entityCreatures;
        this.entityItems = o.entityItems;
        this.entityOther = o.entityOther;
        this.entityTracers = o.entityTracers;
        this.entityNames = o.entityNames;
        this.entityPlayerColor = o.entityPlayerColor;
        this.entityHostileColor = o.entityHostileColor;
        this.entityCreatureColor = o.entityCreatureColor;
        this.entityItemColor = o.entityItemColor;
        this.bases = o.bases;
        this.crystals = o.crystals;
        this.tracers = o.tracers;
        this.cards = o.cards;
        this.outlines = o.outlines;
        this.distance = o.distance;
        this.baseTracers = o.baseTracers;
        this.mode = o.mode;
        this.method = o.method;
        this.load = o.load;
        this.buildSpeed = o.buildSpeed;
        this.autoWalk = o.autoWalk;
        this.buildRestock = o.buildRestock;
        this.buildBoxes = o.buildBoxes;
        this.strictAim = o.strictAim;
        this.natural = o.natural;
        this.boxStyle = o.boxStyle;
        this.ghostOpacity = o.ghostOpacity;
        this.beams = o.beams;
        this.sonar = o.sonar;
        this.buildFx = o.buildFx;
        this.compass = o.compass;
        this.trail = o.trail;
        this.halo = o.halo;
        this.ripples = o.ripples;
        this.fireflies = o.fireflies;
        this.infoStrip = o.infoStrip;
        this.rainbow = o.rainbow;
        this.flairColor = o.flairColor;
        this.wings = o.wings;
        this.shards = o.shards;
        this.footprints = o.footprints;
        this.elytraFx = o.elytraFx;
        this.tips = o.tips;
        this.speedLines = o.speedLines;
        this.landing = o.landing;
        this.flightHud = o.flightHud;
        this.hitFx = o.hitFx;
        this.sparks = o.sparks;
        this.damage = o.damage;
        this.killFx = o.killFx;
        this.popFx = o.popFx;
        this.crystalFx = o.crystalFx;
        this.ambience = o.ambience;
        this.aurora = o.aurora;
        this.skyTint = o.skyTint;
        this.blockGlide = o.blockGlide;
        this.crosshair = o.crosshair;
        this.crossMoves = o.crossMoves;
        this.zoom = o.zoom;
        this.freelook = o.freelook;
        this.pulse = o.pulse;
        this.espOres = o.espOres;
        this.espFill = o.espFill;
        this.findAlerts = o.findAlerts;
        this.findSave = o.findSave;
        this.structureNames = o.structureNames;
        this.cardHeight = o.cardHeight;
        this.eatRescue = o.eatRescue;
        this.eatWarn = o.eatWarn;
        this.camScroll = o.camScroll;
        this.camStay = o.camStay;
        this.gearWarn = o.gearWarn;
        this.wayDeath = o.wayDeath;
        this.wayLink = o.wayLink;
        this.killStyle = o.killStyle;
        this.crystalSize = o.crystalSize;
        this.crystalSpin = o.crystalSpin;
        this.weather = o.weather;
        this.weatherAmount = o.weatherAmount;
        this.skyStrength = o.skyStrength;
        this.crossStyle = o.crossStyle;
        this.crossSize = o.crossSize;
        this.crossGap = o.crossGap;
        this.zoomLevel = o.zoomLevel;
        this.pulseAt = o.pulseAt;
        this.fxQuality = o.fxQuality;
        this.fxGuard = o.fxGuard;
        this.cardSort = o.cardSort;
        this.workHealth = o.workHealth;
        this.eatRescueAt = o.eatRescueAt;
        this.toolPrefer = o.toolPrefer;
        this.crystalTint = o.crystalTint;
        this.skyColor = o.skyColor;
        this.highlightColor = o.highlightColor;
        this.crossColor = o.crossColor;
        this.filters = EnumSet.noneOf(Kind.class);
        this.filters.addAll(o.filters);
        this.lastFolder = o.lastFolder;
        this.navX = o.navX;
        this.navY = o.navY;
        this.navZ = o.navZ;
        this.navSet = o.navSet;
        this.navDrop = o.navDrop;
        this.corners(o);
        this.digKeep = o.digKeep;
        this.digStopFull = o.digStopFull;
        this.digShow = o.digShow;
        this.navSprint = o.navSprint;
        this.navDoors = o.navDoors;
        this.navSwim = o.navSwim;
        this.navLeap = o.navLeap;
        this.navBridge = o.navBridge;
        this.navMine = o.navMine;
        this.navShow = o.navShow;
        this.navElytra = o.navElytra;
        this.navElytraSwap = o.navElytraSwap;
        this.navElytraFrom = o.navElytraFrom;
        this.navElytraHeight = o.navElytraHeight;
        this.menuCompact = o.menuCompact;
        this.menuAccent = o.menuAccent;
        this.menuPinned = new TreeSet<String>((SortedSet<String>)o.menuPinned);
        this.menuSpots = Settings.spots(o.menuSpots);
        this.autoEat = o.autoEat;
        this.eatHurt = o.eatHurt;
        this.eatGolden = o.eatGolden;
        this.eatAt = o.eatAt;
        this.autoTool = o.autoTool;
        this.toolBag = o.toolBag;
        this.toolBack = o.toolBack;
        this.toolSaver = o.toolSaver;
        this.toolMin = o.toolMin;
        this.queueRepeat = o.queueRepeat;
        this.waypoints = o.waypoints;
        this.wayBeams = o.wayBeams;
        this.wayNames = o.wayNames;
        this.wayRange = o.wayRange;
        this.structures = o.structures;
        this.exactStructures = o.exactStructures;
        this.ignoreStructures = o.ignoreStructures;
        this.structureMarks = o.structureMarks;
        this.structureRange = o.structureRange;
        this.structureColor = o.structureColor;
        this.seed = o.seed;
        this.chunkFinder = o.chunkFinder;
        this.stashFinder = o.stashFinder;
        this.primeChunkFinder = o.primeChunkFinder;
        this.regionMap = o.regionMap;
        this.playerBypass = o.playerBypass;
        this.caveAnalyzer = o.caveAnalyzer;
        this.cfRadius = o.cfRadius;
        this.cfMerge = o.cfMerge;
        this.cfY = o.cfY;
        this.cfColor = o.cfColor;
        this.cfNotify = o.cfNotify;
        this.cfStyle = o.cfStyle;
        this.cfTracers = o.cfTracers;
        this.cfKelp = o.cfKelp;
        this.cfVines = o.cfVines;
        this.cfBamboo = o.cfBamboo;
        this.cfGeode = o.cfGeode;
        this.cfGeodeSens = o.cfGeodeSens;
        this.cfSound = o.cfSound;
        this.cfSoundHits = o.cfSoundHits;
        this.cfSoundWindow = o.cfSoundWindow;
        this.cfSoundY = o.cfSoundY;
        this.sfNotify = o.sfNotify;
        this.sfRadius = o.sfRadius;
        this.sfMinY = o.sfMinY;
        this.sfMaxY = o.sfMaxY;
        this.sfStyle = o.sfStyle;
        this.sfDigTracers = o.sfDigTracers;
        this.sfDigDepth = o.sfDigDepth;
        this.sfFilled = o.sfFilled;
        this.sfOutline = o.sfOutline;
        this.sfStalactites = o.sfStalactites;
        this.sfMinStalactite = o.sfMinStalactite;
        this.sfStalagmites = o.sfStalagmites;
        this.sfMinStalagmite = o.sfMinStalagmite;
        this.sfMinHoney = o.sfMinHoney;
        this.sfMinBerry = o.sfMinBerry;
        this.sfMinLight = o.sfMinLight;
        this.sfExcludeNatural = o.sfExcludeNatural;
        this.sfCountWater = o.sfCountWater;
        this.sfMinShaft = o.sfMinShaft;
        this.sfMinVein = o.sfMinVein;
        this.sfTypes = o.sfTypes == null ? this.sfTypes : (boolean[])o.sfTypes.clone();
        this.pcfTracers = o.pcfTracers;
        this.pcfSound = o.pcfSound;
        this.pcfChat = o.pcfChat;
        this.rmPos = o.rmPos;
        this.rmScale = o.rmScale;
        this.rmSize = o.rmSize;
        this.rmMarginX = o.rmMarginX;
        this.rmMarginY = o.rmMarginY;
        this.rmOpacity = o.rmOpacity;
        this.rmNumbers = o.rmNumbers;
        this.rmCoords = o.rmCoords;
        this.rmLegend = o.rmLegend;
        this.rmAlerts = o.rmAlerts;
        this.pbMinAge = o.pbMinAge;
        this.pbMinSigns = o.pbMinSigns;
        this.pbMemory = o.pbMemory;
        this.pbChat = o.pbChat;
        this.pbPopup = o.pbPopup;
        this.pbSound = o.pbSound;
        this.pbAutoWaypoints = o.pbAutoWaypoints;
        this.pbEspStyle = o.pbEspStyle;
        this.pbChunk3d = o.pbChunk3d;
        this.pbChunkArea = o.pbChunkArea;
        this.pbBeam = o.pbBeam;
        this.pbTracers = o.pbTracers;
        this.pbLabels = o.pbLabels;
        this.pbMarkClues = o.pbMarkClues;
        this.pbPacketClues = o.pbPacketClues;
        this.pbReturnSurvey = o.pbReturnSurvey;
        this.pbSurveyAway = o.pbSurveyAway;
        this.pbSimDist = o.pbSimDist;
        this.pbStatusHud = o.pbStatusHud;
        this.pbPinpoint = o.pbPinpoint;
        this.pbGuideArrow = o.pbGuideArrow;
        this.pbFlightCircle = o.pbFlightCircle;
        this.pbPinpointHud = o.pbPinpointHud;
        this.pbAutoTp = o.pbAutoTp;
        this.pbFlyMode = o.pbFlyMode;
        this.pbStopOnFind = o.pbStopOnFind;
        this.pbTpCommand = o.pbTpCommand;
        this.pbTpDelay = o.pbTpDelay;
        this.pbTpTimeout = o.pbTpTimeout;
        this.pbMaxTp = o.pbMaxTp;
        this.pbMenuItem = o.pbMenuItem;
        this.pbThemeColor = o.pbThemeColor;
        this.pbDebug = o.pbDebug;
        this.pbColor = o.pbColor;
        this.pbHeight = o.pbHeight;
        this.caSeed = o.caSeed;
        this.caDimension = o.caDimension;
        this.caStyle = o.caStyle;
        this.caMinY = o.caMinY;
        this.caMaxY = o.caMaxY;
        this.caRes = o.caRes;
        this.caRange = o.caRange;
        this.caGradient = o.caGradient;
        this.caColor = o.caColor;
        this.caOpacity = o.caOpacity;
        this.caMaxQuads = o.caMaxQuads;
        this.moduleKeys = new TreeMap<String, Integer>((SortedMap<String, Integer>)o.moduleKeys);
        this.lookFrom(o);
    }

    private static int integer(JsonObject o, String key, int fallback, int min, int max) {
        try {
            JsonElement e = o.get(key);
            if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) {
                return fallback;
            }
            return Math.clamp(e.getAsLong(), min, max);
        }
        catch (RuntimeException ex) {
            return fallback;
        }
    }

    private static boolean bool(JsonObject o, String key, boolean fallback) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean() ? e.getAsBoolean() : fallback;
    }

    private static boolean[] bools(JsonObject o, String key, boolean[] fallback) {
        try {
            JsonElement e = o.get(key);
            if (e == null || !e.isJsonArray()) {
                return fallback;
            }
            JsonArray arr = e.getAsJsonArray();
            boolean[] out = fallback.clone();
            for (int i = 0; i < out.length && i < arr.size(); ++i) {
                JsonElement v = arr.get(i);
                if (v != null && v.isJsonPrimitive() && v.getAsJsonPrimitive().isBoolean()) out[i] = v.getAsBoolean();
            }
            return out;
        }
        catch (RuntimeException ex) {
            return fallback;
        }
    }

    private static int color(JsonObject o, String key, int fallback) {
        try {
            JsonElement e = o.get(key);
            if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) {
                return fallback;
            }
            return 0xFF000000 | (int)e.getAsLong() & 0xFFFFFF;
        }
        catch (RuntimeException ex) {
            return fallback;
        }
    }

    private static <E extends Enum<E>> E choice(JsonObject o, String key, Class<E> type, E fallback) {
        try {
            JsonElement e = o.get(key);
            if (e == null || !e.isJsonPrimitive()) {
                return fallback;
            }
            return Enum.valueOf(type, e.getAsString());
        }
        catch (RuntimeException ex) {
            return fallback;
        }
    }

    private static void names(JsonObject o, String key, Set<String> into) {
        JsonElement e = o.get(key);
        if (e == null || !e.isJsonArray()) {
            return;
        }
        for (JsonElement item : e.getAsJsonArray()) {
            if (!item.isJsonPrimitive() || item.getAsString().length() > 40 || into.size() >= 64) continue;
            into.add(item.getAsString());
        }
    }

    static Settings read(Path file) {
        Settings s = new Settings();
        try {
            JsonPrimitive th;
            Object item2;
            JsonElement jsonElement;
            if (!Files.isRegularFile(file, new LinkOption[0]) || Files.size(file) >= 262144L) {
                return s;
            }
            JsonElement root = JsonParser.parseString((String)Files.readString(file));
            if (!root.isJsonObject()) {
                return s;
            }
            JsonObject o = root.getAsJsonObject();
            s.restoreAxe = Settings.bool(o, "restoreAxe", s.restoreAxe);
            s.showEffects = Settings.bool(o, "showEffects", s.showEffects);
            s.hitWindow = Settings.integer(o, "hitWindow", s.hitWindow, 0, 10);
            s.hitCharge = Settings.integer(o, "hitCharge", s.hitCharge, 1, 100);
            s.hudHold = Settings.integer(o, "hudHold", s.hudHold, 0, 100);
            s.refillDelay = Settings.integer(o, "refillDelay", s.refillDelay, 0, 20);
            s.targetTint = Settings.color(o, "targetTint", s.targetTint);
            s.triggerMode = Settings.integer(o, "triggerMode", s.triggerMode, 0, 2);
            s.sensitivity = Settings.integer(o, "sensitivity", s.sensitivity, 1, 25);
            s.reaction = Settings.integer(o, "reaction", s.reaction, 0, 20);
            s.variation = Settings.integer(o, "variation", s.variation, 0, 10);
            s.triggerWeak = Settings.bool(o, "triggerWeak", s.triggerWeak);
            s.triggerMobs = Settings.bool(o, "triggerMobs", s.triggerMobs);
            s.triggerHud = Settings.bool(o, "triggerHud", s.triggerHud);
            s.triggerColor = Settings.color(o, "triggerColor", s.triggerColor);
            s.aimMode = Settings.integer(o, "aimMode", s.aimMode, 0, 2);
            s.aimRange = Settings.integer(o, "aimRange", s.aimRange, 1, 10);
            s.aimSmooth = Settings.integer(o, "aimSmooth", s.aimSmooth, 0, 100);
            s.aimSpeed = Settings.integer(o, "aimSpeed", s.aimSpeed, 1, 45);
            s.aimFov = Settings.integer(o, "aimFov", s.aimFov, 5, 180);
            s.aimVar = Settings.integer(o, "aimVar", s.aimVar, 0, 40);
            s.aimWeak = Settings.bool(o, "aimWeak", s.aimWeak);
            s.aimMobs = Settings.bool(o, "aimMobs", s.aimMobs);
            s.aimHud = Settings.bool(o, "aimHud", s.aimHud);
            s.aimColor = Settings.color(o, "aimColor", s.aimColor);
            s.tapMode = Settings.integer(o, "tapMode", s.tapMode, 0, 1);
            s.tapMin = Settings.integer(o, "tapMin", s.tapMin, 0, 10);
            s.tapMax = Settings.integer(o, "tapMax", s.tapMax, 0, 15);
            s.tapLength = Settings.integer(o, "tapLength", s.tapLength, 1, 6);
            s.tapWalk = Settings.bool(o, "tapWalk", s.tapWalk);
            s.tapHud = Settings.bool(o, "tapHud", s.tapHud);
            s.tapColor = Settings.color(o, "tapColor", s.tapColor);
            s.anchorMode = Settings.choice(o, "anchorMode", AnchorMode.class, s.anchorMode);
            s.anchorTint = Settings.color(o, "anchorTint", s.anchorTint);
            s.explodeSlot = Settings.integer(o, "explodeSlot", 0, 0, 9);
            s.anchorReach = Settings.integer(o, "anchorReach", s.anchorReach, 1, 6);
            s.expRate = Settings.integer(o, "expRate", s.expRate, 1, 20);
            s.expLimit = Settings.integer(o, "expLimit", s.expLimit, 0, 64);
            s.expSwing = Settings.bool(o, "expSwing", s.expSwing);
            s.anchorSwing = Settings.bool(o, "anchorSwing", s.anchorSwing);
            s.anchorClickRmb = Settings.bool(o, "anchorClickRmb", Settings.bool(o, "anchorHoldRmb", s.anchorClickRmb));
            s.anchorTurn = Settings.integer(o, "anchorTurn", s.anchorTurn, 5, 180);
            s.anchorInstant = Settings.bool(o, "anchorInstant", s.anchorInstant);
            s.safeAnchor = Settings.bool(o, "safeAnchor", false);
            s.anchorSwitchDelay = Settings.integer(o, "anchorSwitchDelay", 1, 0, 5);
            s.anchorDelay = Settings.integer(o, "anchorDelay", s.anchorDelay, 0, 20);
            s.anchorJitter = Settings.integer(o, "anchorJitter", s.anchorJitter, 0, 10);
            s.anchorDeflect = Settings.bool(o, "anchorDeflect", s.anchorDeflect);
            s.anchorPlayers = Settings.bool(o, "anchorPlayers", s.anchorPlayers);
            s.anchorHostiles = Settings.bool(o, "anchorHostiles", s.anchorHostiles);
            s.anchorDamage = Settings.bool(o, "anchorDamage", s.anchorDamage);
            s.anchorMin = Settings.integer(o, "anchorMin", s.anchorMin, 1, 70);
            s.anchorMax = Settings.integer(o, "anchorMax", s.anchorMax, 0, 71);
            s.anchorHud = Settings.bool(o, "anchorHud", s.anchorHud);
            s.crystalMode = Settings.choice(o, "crystalMode", CrystalMode.class, s.crystalMode);
            s.totemMode = Settings.choice(o, "totemMode", TotemMode.class, s.totemMode);
            s.autoPlace = Settings.bool(o, "autoPlace", s.autoPlace);
            s.crystalHoldRmb = Settings.bool(o, "crystalHoldRmb", s.crystalHoldRmb);
            s.autoHit = Settings.bool(o, "autoHit", s.autoHit);
            s.doubleTap = Settings.bool(o, "doubleTap", s.doubleTap);
            s.syncDamage = Settings.bool(o, "syncDamage", s.syncDamage);
            s.headBob = Settings.bool(o, "headBob", s.headBob);
            s.pauseKill = Settings.bool(o, "pauseKill", s.pauseKill);
            s.targetPlayers = Settings.bool(o, "targetPlayers", s.targetPlayers);
            s.targetHostiles = Settings.bool(o, "targetHostiles", s.targetHostiles);
            s.crystalHud = Settings.bool(o, "crystalHud", s.crystalHud);
            s.totemHud = Settings.bool(o, "totemHud", s.totemHud);
            s.hotbarFirst = Settings.bool(o, "hotbarFirst", s.hotbarFirst);
            s.hoverSlot = Settings.integer(o, "hoverSlot", s.hoverSlot, 1, 9);
            s.hoverTotem = Settings.bool(o, "hoverTotem", s.hoverTotem);
            s.alerts = Settings.bool(o, "alerts", s.alerts);
            s.placeDelay = Settings.integer(o, "placeDelay", s.placeDelay, 1, 40);
            s.hitDelay = Settings.integer(o, "hitDelay", s.hitDelay, 1, 40);
            s.jitter = Settings.integer(o, "jitter", s.jitter, 0, 20);
            s.combatRange = Settings.integer(o, "combatRange", s.combatRange, 2, 10);
            s.killDelay = Settings.integer(o, "killDelay", s.killDelay, 1, 200);
            s.totemHealth = Settings.integer(o, "totemHealth", s.totemHealth, 1, 40);
            s.totemDelay = Settings.integer(o, "totemDelay", s.totemDelay, 0, 40);
            s.attackTint = Settings.color(o, "attackTint", s.attackTint);
            s.totemTint = Settings.color(o, "totemTint", s.totemTint);
            s.speed = Settings.integer(o, "speed", s.speed, 1, 50);
            s.range = Settings.integer(o, "range", s.range, 16, 128);
            s.crystalRange = Settings.integer(o, "crystalRange", s.crystalRange, 16, 128);
            s.threshold = Settings.integer(o, "threshold", s.threshold, 1, 80);
            s.variety = Settings.integer(o, "variety", s.variety, 1, Kind.values().length);
            s.minimumCells = Settings.integer(o, "minimumCells", s.minimumCells, 1, 64);
            s.maxCards = Settings.integer(o, "maxCards", s.maxCards, 1, 8);
            s.mergeRadius = Settings.integer(o, "mergeRadius", s.mergeRadius, 0, 64);
            s.rescan = Settings.integer(o, "rescan", s.rescan, 1, 30);
            s.blockEsp = Settings.bool(o, "blockEsp", false);
            s.espTracers = Settings.bool(o, "espTracers", false);
            s.espRange = Settings.integer(o, "espRange", 32, 8, 64);
            s.espColor = Settings.color(o, "espColor", s.espColor);
            if (o.get("espBlocks") instanceof JsonArray) {
                s.espBlocks.clear();
                Settings.names(o, "espBlocks", s.espBlocks);
            }
            if ((jsonElement = o.get("shortcuts")) instanceof JsonArray) {
                JsonArray keys = (JsonArray)jsonElement;
                for (int i = 0; i < Math.min(s.shortcuts.length, keys.size()); ++i) {
                    try {
                        int k = keys.get(i).getAsInt();
                        if ((i == 0 || k != -1) && (k < 32 || k > 348 || k == 256)) continue;
                        s.shortcuts[i] = k;
                        continue;
                    }
                    catch (RuntimeException k) {
                        // empty catch block
                    }
                }
            }
            s.baseColor = Settings.color(o, "baseColor", s.baseColor);
            s.crystalColor = Settings.color(o, "crystalColor", s.crystalColor);
            s.cardColor = Settings.color(o, "cardColor", s.cardColor);
            s.textColor = Settings.color(o, "textColor", s.textColor);
            s.bases = Settings.bool(o, "bases", s.bases);
            s.crystals = Settings.bool(o, "crystals", s.crystals);
            s.tracers = Settings.bool(o, "tracers", s.tracers);
            s.cards = Settings.bool(o, "cards", s.cards);
            s.outlines = Settings.bool(o, "outlines", s.outlines);
            s.distance = Settings.bool(o, "distance", s.distance);
            s.baseTracers = Settings.bool(o, "baseTracers", s.baseTracers);
            s.baseBand = Settings.integer(o, "baseBand", s.baseBand, 0, 256);
            s.storageEsp = Settings.bool(o, "storageEsp", false);
            s.storageTracers = Settings.bool(o, "storageTracers", false);
            s.storageFill = Settings.bool(o, "storageFill", true);
            s.spawnerEsp = Settings.bool(o, "spawnerEsp", false);
            s.spawnerTracers = Settings.bool(o, "spawnerTracers", true);
            s.spawnerTrials = Settings.bool(o, "spawnerTrials", true);
            s.spawnerAlerts = Settings.bool(o, "spawnerAlerts", true);
            s.storageRange = Settings.integer(o, "storageRange", 16, 2, 32);
            s.storageShow = Settings.integer(o, "storageShow", StorageEsp.ALL, 0, StorageEsp.ALL);
            s.spawnerRange = Settings.integer(o, "spawnerRange", 16, 2, 32);
            s.spawnerColor = Settings.color(o, "spawnerColor", s.spawnerColor);
            s.playerDetector = Settings.bool(o, "playerDetector", false);
            s.detectorBeams = Settings.bool(o, "detectorBeams", true);
            s.detectorTracers = Settings.bool(o, "detectorTracers", true);
            s.detectorArrows = Settings.bool(o, "detectorArrows", true);
            s.detectorList = Settings.bool(o, "detectorList", true);
            s.detectorAlerts = Settings.bool(o, "detectorAlerts", true);
            s.detectorKeep = Settings.integer(o, "detectorKeep", 60, 0, 600);
            s.detectorColor = Settings.color(o, "detectorColor", s.detectorColor);
            s.detectorThunder = Settings.bool(o, "detectorThunder", true);
            s.detectorEvents = Settings.bool(o, "detectorEvents", true);
            s.detectorSignalMinutes = Settings.integer(o, "detectorSignalMinutes", 10, 1, 60);
            s.vanishDetector = Settings.bool(o, "vanishDetector", false);
            s.vanishBoxes = Settings.bool(o, "vanishBoxes", true);
            s.vanishList = Settings.bool(o, "vanishList", true);
            s.vanishAlerts = Settings.bool(o, "vanishAlerts", true);
            s.entityEsp = Settings.bool(o, "entityEsp", false);
            s.entityPlayers = Settings.bool(o, "entityPlayers", true);
            s.entityHostiles = Settings.bool(o, "entityHostiles", true);
            s.entityCreatures = Settings.bool(o, "entityCreatures", true);
            s.entityItems = Settings.bool(o, "entityItems", true);
            s.entityOther = Settings.bool(o, "entityOther", true);
            s.entityTracers = Settings.bool(o, "entityTracers", true);
            s.entityNames = Settings.bool(o, "entityNames", true);
            s.entityPlayerColor = Settings.color(o, "entityPlayerColor", s.entityPlayerColor);
            s.entityHostileColor = Settings.color(o, "entityHostileColor", s.entityHostileColor);
            s.entityCreatureColor = Settings.color(o, "entityCreatureColor", s.entityCreatureColor);
            s.entityItemColor = Settings.color(o, "entityItemColor", s.entityItemColor);
            s.baseEsp = Settings.bool(o, "baseEsp", false);
            s.baseEspTracers = Settings.bool(o, "baseEspTracers", true);
            s.baseEspSkip = Settings.bool(o, "baseEspSkip", true);
            s.baseEspAlerts = Settings.bool(o, "baseEspAlerts", true);
            s.baseEspRange = Settings.integer(o, "baseEspRange", 8, 2, 16);
            s.baseEspY = Settings.integer(o, "baseEspY", 0, -56, 320);
            s.baseEspMin = Settings.integer(o, "baseEspMin", 6, 1, 60);
            s.baseEspStorage = Settings.color(o, "baseEspStorage", s.baseEspStorage);
            s.baseEspWire = Settings.color(o, "baseEspWire", s.baseEspWire);
            s.huntY = Settings.integer(o, "huntY", -40, -59, 0);
            s.huntReact = Settings.integer(o, "huntReact", 0, 0, 2);
            s.huntStop = Settings.integer(o, "huntStop", 8, 4, 32);
            s.huntMine = Settings.bool(o, "huntMine", true);
            s.huntSave = Settings.bool(o, "huntSave", true);
            s.buildSpeed = Settings.integer(o, "buildSpeed", s.buildSpeed, 1, 8);
            s.autoWalk = Settings.bool(o, "autoWalk", s.autoWalk);
            s.buildRestock = Settings.bool(o, "buildRestock", s.buildRestock);
            s.buildBoxes = Settings.bool(o, "buildBoxes", s.buildBoxes);
            s.strictAim = Settings.bool(o, "strictAim", s.strictAim);
            s.natural = Settings.bool(o, "natural", s.natural);
            s.boxStyle = Settings.choice(o, "boxStyle", BoxStyle.class, s.boxStyle);
            s.ghostOpacity = Settings.integer(o, "ghostOpacity", s.ghostOpacity, 10, 90);
            s.beams = Settings.bool(o, "beams", s.beams);
            s.sonar = Settings.bool(o, "sonar", s.sonar);
            s.buildFx = Settings.bool(o, "buildFx", s.buildFx);
            s.compass = Settings.bool(o, "compass", s.compass);
            s.trail = Settings.bool(o, "trail", s.trail);
            s.halo = Settings.bool(o, "halo", s.halo);
            s.ripples = Settings.bool(o, "ripples", s.ripples);
            s.fireflies = Settings.bool(o, "fireflies", s.fireflies);
            s.infoStrip = Settings.bool(o, "infoStrip", s.infoStrip);
            s.rainbow = Settings.bool(o, "rainbow", s.rainbow);
            s.flairColor = Settings.color(o, "flairColor", s.flairColor);
            s.wings = Settings.bool(o, "wings", s.wings);
            s.shards = Settings.bool(o, "shards", s.shards);
            s.footprints = Settings.bool(o, "footprints", s.footprints);
            s.elytraFx = Settings.bool(o, "elytraFx", s.elytraFx);
            s.tips = Settings.bool(o, "tips", s.tips);
            s.speedLines = Settings.bool(o, "speedLines", s.speedLines);
            s.landing = Settings.bool(o, "landing", s.landing);
            s.flightHud = Settings.bool(o, "flightHud", s.flightHud);
            s.hitFx = Settings.bool(o, "hitFx", s.hitFx);
            s.sparks = Settings.bool(o, "sparks", s.sparks);
            s.damage = Settings.bool(o, "damage", s.damage);
            s.killFx = Settings.bool(o, "killFx", s.killFx);
            s.popFx = Settings.bool(o, "popFx", s.popFx);
            s.crystalFx = Settings.bool(o, "crystalFx", s.crystalFx);
            s.ambience = Settings.bool(o, "ambience", s.ambience);
            s.aurora = Settings.bool(o, "aurora", s.aurora);
            s.skyTint = Settings.bool(o, "skyTint", s.skyTint);
            s.blockGlide = Settings.bool(o, "blockGlide", s.blockGlide);
            s.crosshair = Settings.bool(o, "crosshair", s.crosshair);
            s.crossMoves = Settings.bool(o, "crossMoves", s.crossMoves);
            s.zoom = Settings.bool(o, "zoom", s.zoom);
            s.freelook = Settings.bool(o, "freelook", s.freelook);
            s.pulse = Settings.bool(o, "pulse", s.pulse);
            s.espOres = Settings.bool(o, "espOres", s.espOres);
            s.espFill = Settings.bool(o, "espFill", s.espFill);
            s.findAlerts = Settings.bool(o, "findAlerts", s.findAlerts);
            s.findSave = Settings.bool(o, "findSave", s.findSave);
            s.structureNames = Settings.bool(o, "structureNames", s.structureNames);
            s.cardHeight = Settings.bool(o, "cardHeight", s.cardHeight);
            s.eatRescue = Settings.bool(o, "eatRescue", s.eatRescue);
            s.eatWarn = Settings.bool(o, "eatWarn", s.eatWarn);
            s.camScroll = Settings.bool(o, "camScroll", s.camScroll);
            s.camStay = Settings.bool(o, "camStay", s.camStay);
            s.gearWarn = Settings.bool(o, "gearWarn", s.gearWarn);
            s.wayDeath = Settings.bool(o, "wayDeath", s.wayDeath);
            s.wayLink = Settings.bool(o, "wayLink", s.wayLink);
            s.killStyle = Settings.integer(o, "killStyle", s.killStyle, 0, 2);
            s.crystalSize = Settings.integer(o, "crystalSize", s.crystalSize, 50, 200);
            s.crystalSpin = Settings.integer(o, "crystalSpin", s.crystalSpin, 0, 300);
            s.weather = Settings.integer(o, "weather", s.weather, 0, 4);
            s.weatherAmount = Settings.integer(o, "weatherAmount", s.weatherAmount, 10, 100);
            s.skyStrength = Settings.integer(o, "skyStrength", s.skyStrength, 5, 100);
            s.crossStyle = Settings.integer(o, "crossStyle", s.crossStyle, 0, 3);
            s.crossSize = Settings.integer(o, "crossSize", s.crossSize, 1, 12);
            s.crossGap = Settings.integer(o, "crossGap", s.crossGap, 0, 10);
            s.zoomLevel = Settings.integer(o, "zoomLevel", s.zoomLevel, 2, 10);
            s.pulseAt = Settings.integer(o, "pulseAt", s.pulseAt, 1, 20);
            s.fxQuality = Settings.integer(o, "fxQuality", s.fxQuality, 0, 2);
            s.fxGuard = Settings.integer(o, "fxGuard", s.fxGuard, 0, 120);
            s.cardSort = Settings.integer(o, "cardSort", s.cardSort, 0, 1);
            s.workHealth = Settings.integer(o, "workHealth", s.workHealth, 2, 20);
            s.eatRescueAt = Settings.integer(o, "eatRescueAt", s.eatRescueAt, 2, 18);
            s.toolPrefer = Settings.integer(o, "toolPrefer", s.toolPrefer, 0, 3);
            s.crystalTint = Settings.color(o, "crystalTint", s.crystalTint);
            s.skyColor = Settings.color(o, "skyColor", s.skyColor);
            s.highlightColor = Settings.color(o, "highlightColor", s.highlightColor);
            s.crossColor = Settings.color(o, "crossColor", s.crossColor);
            s.mode = Settings.choice(o, "mode", Mode.class, s.mode);
            s.method = Settings.choice(o, "method", Method.class, s.method);
            s.load = Settings.choice(o, "load", Load.class, s.load);
            JsonElement list = o.get("filters");
            if (list != null && list.isJsonArray()) {
                EnumSet<Kind> kinds = EnumSet.noneOf(Kind.class);
                for (JsonElement item : list.getAsJsonArray()) {
                    try {
                        kinds.add(Kind.valueOf(item.getAsString()));
                    }
                    catch (RuntimeException runtimeException) {}
                }
                if (Settings.integer(o, "version", 1, 1, 5) < 5) {
                    kinds.addAll(SINCE_5);
                }
                s.filters = kinds;
            }
            s.structures = Settings.bool(o, "structures", s.structures);
            s.exactStructures = Settings.bool(o, "exactStructures", s.exactStructures);
            s.ignoreStructures = Settings.bool(o, "ignoreStructures", s.ignoreStructures);
            s.structureMarks = Settings.bool(o, "structureMarks", s.structureMarks);
            s.structureRange = Settings.integer(o, "structureRange", s.structureRange, 64, 1024);
            s.structureColor = Settings.color(o, "structureColor", s.structureColor);
            JsonElement typed = o.get("seed");
            if (typed != null && typed.isJsonPrimitive() && typed.getAsString().length() <= 64) {
                s.seed = typed.getAsString();
            }
            s.navX = Settings.integer(o, "navX", 0, -30000000, 30000000);
            s.navY = Settings.integer(o, "navY", 0, Integer.MIN_VALUE, 4096);
            s.navZ = Settings.integer(o, "navZ", 0, -30000000, 30000000);
            s.navDrop = Settings.integer(o, "navDrop", s.navDrop, 1, 3);
            s.navSet = Settings.bool(o, "navSet", false);
            s.navSprint = Settings.bool(o, "navSprint", s.navSprint);
            s.navDoors = Settings.bool(o, "navDoors", s.navDoors);
            s.navSwim = Settings.bool(o, "navSwim", s.navSwim);
            s.navLeap = Settings.bool(o, "navLeap", s.navLeap);
            s.navBridge = Settings.bool(o, "navBridge", s.navBridge);
            s.navMine = Settings.bool(o, "navMine", s.navMine);
            s.navShow = Settings.bool(o, "navShow", s.navShow);
            s.navElytra = Settings.bool(o, "navElytra", s.navElytra);
            s.navElytraSwap = Settings.bool(o, "navElytraSwap", s.navElytraSwap);
            s.navElytraFrom = Settings.integer(o, "navElytraFrom", s.navElytraFrom, 64, 5000);
            s.navElytraHeight = Settings.integer(o, "navElytraHeight", s.navElytraHeight, 12, 128);
            s.digAX = Settings.integer(o, "digAX", 0, -30000000, 30000000);
            s.digAY = Settings.integer(o, "digAY", 0, -4096, 4096);
            s.digAZ = Settings.integer(o, "digAZ", 0, -30000000, 30000000);
            s.digBX = Settings.integer(o, "digBX", 0, -30000000, 30000000);
            s.digBY = Settings.integer(o, "digBY", 0, -4096, 4096);
            s.digBZ = Settings.integer(o, "digBZ", 0, -30000000, 30000000);
            s.digASet = Settings.bool(o, "digASet", false);
            s.digBSet = Settings.bool(o, "digBSet", false);
            s.digKeep = Settings.bool(o, "digKeep", s.digKeep);
            s.digStopFull = Settings.bool(o, "digStopFull", s.digStopFull);
            s.digShow = Settings.bool(o, "digShow", s.digShow);
            s.autoEat = Settings.bool(o, "autoEat", s.autoEat);
            s.eatHurt = Settings.bool(o, "eatHurt", s.eatHurt);
            s.eatGolden = Settings.bool(o, "eatGolden", s.eatGolden);
            s.eatAt = Settings.integer(o, "eatAt", s.eatAt, 1, 19);
            s.autoTool = Settings.bool(o, "autoTool", s.autoTool);
            s.toolBag = Settings.bool(o, "toolBag", s.toolBag);
            s.toolBack = Settings.bool(o, "toolBack", s.toolBack);
            s.toolSaver = Settings.bool(o, "toolSaver", s.toolSaver);
            s.toolMin = Settings.integer(o, "toolMin", s.toolMin, 2, 200);
            s.queueRepeat = Settings.bool(o, "queueRepeat", s.queueRepeat);
            s.waypoints = Settings.bool(o, "waypoints", s.waypoints);
            s.wayBeams = Settings.bool(o, "wayBeams", s.wayBeams);
            s.wayNames = Settings.bool(o, "wayNames", s.wayNames);
            s.wayRange = Settings.integer(o, "wayRange", s.wayRange, 0, 10000);
            s.menuCompact = Settings.bool(o, "menuCompact", s.menuCompact);
            s.menuAccent = Settings.choice(o, "menuAccent", Accent.class, s.menuAccent);
            Settings.names(o, "menuPinned", s.menuPinned);
            JsonElement spotsEl = o.get("menuSpots");
            if (spotsEl instanceof JsonObject) {
                JsonObject all = (JsonObject)spotsEl;
                java.util.Iterator<String> panelIt = PANELS.iterator();
                while (panelIt.hasNext()) {
                    String name = panelIt.next();
                    try {
                        JsonArray at = all.getAsJsonArray(name);
                        if (at == null || at.size() != 2) continue;
                        s.menuSpots.put(name, new int[]{Math.clamp((long)at.get(0).getAsInt(), 0, 10000), Math.clamp((long)at.get(1).getAsInt(), 0, 10000)});
                    }
                    catch (RuntimeException at) {}
                }
            }
            JsonElement themeEl = o.get("theme");
            if (themeEl instanceof JsonPrimitive && ((JsonPrimitive)themeEl).getAsString().length() <= 24) {
                s.theme = ((JsonPrimitive)themeEl).getAsString();
            }
            JsonElement palEl = o.get("palette");
            if (palEl instanceof JsonObject) {
                JsonObject pal = (JsonObject)palEl;
                try {
                    s.palette = Theme.read(pal, new Theme.Palette());
                }
                catch (RuntimeException ex2) {}
            } else if (o.has("menuAccent")) {
                s.palette.accent = s.menuAccent.color;
                s.palette.accent2 = s.menuAccent.deep;
                if (s.menuAccent != Accent.VIOLET) {
                    s.theme = "Custom";
                }
            }
            s.menuWidth = Settings.integer(o, "menuWidth", s.menuWidth, 80, 140);
            s.menuOpacity = Settings.integer(o, "menuOpacity", s.menuOpacity, 40, 100);
            s.keybindLabels = Settings.bool(o, "keybindLabels", s.keybindLabels);
            s.hoverDescriptions = Settings.bool(o, "hoverDescriptions", s.hoverDescriptions);
            s.reducedMotion = Settings.bool(o, "reducedMotion", s.reducedMotion);
            s.performanceMode = Settings.bool(o, "performanceMode", s.performanceMode);
            Settings.names(o, "menuFavorites", s.menuFavorites);
            LinkedHashSet<String> recent = new LinkedHashSet<String>();
            Settings.names(o, "menuRecent", recent);
            s.menuRecent.addAll(recent.stream().limit(8L).toList());
            Object object = o.get("moduleKeys");
            if (object instanceof JsonObject) {
                JsonObject keys = (JsonObject)object;
                for (Map.Entry e : keys.entrySet()) {
                    try {
                        int k = ((JsonElement)e.getValue()).getAsInt();
                        if (((String)e.getKey()).length() > 40 || k < 32 || k > 348 || k == 256 || s.moduleKeys.size() >= 64) continue;
                        s.moduleKeys.put((String)e.getKey(), k);
                    }
                    catch (RuntimeException k) {}
                }
            }
            s.notify = Settings.bool(o, "notify", s.notify);
            s.notifyModules = Settings.bool(o, "notifyModules", s.notifyModules);
            s.notifySound = Settings.bool(o, "notifySound", s.notifySound);
            s.notifyTime = Settings.integer(o, "notifyTime", s.notifyTime, 1, 10);
            s.notifyMax = Settings.integer(o, "notifyMax", s.notifyMax, 1, 8);
            s.notifyOpacity = Settings.integer(o, "notifyOpacity", s.notifyOpacity, 30, 100);
            s.notifyCorner = Settings.integer(o, "notifyCorner", s.notifyCorner, 0, 3);
            object = o.get("hud");
            if (object instanceof JsonObject) {
                JsonObject spots = (JsonObject)object;
                for (Map.Entry e : spots.entrySet()) {
                    Object v;
                    if (!Hud.known((String)e.getKey()) || !((v = e.getValue()) instanceof JsonObject)) continue;
                    JsonObject spot = (JsonObject)v;
                    s.hud.put((String)e.getKey(), Hud.Spot.read(spot));
                }
            }
            s.hudGrid = Settings.bool(o, "hudGrid", s.hudGrid);
            s.hudPreview = Settings.bool(o, "hudPreview", s.hudPreview);
            s.wmFps = Settings.bool(o, "wmFps", s.wmFps);
            s.wmPing = Settings.bool(o, "wmPing", s.wmPing);
            s.wmTime = Settings.bool(o, "wmTime", s.wmTime);
            s.wmName = Settings.bool(o, "wmName", s.wmName);
            s.listAlign = Settings.integer(o, "listAlign", s.listAlign, 0, 2);
            s.listSpacing = Settings.integer(o, "listSpacing", s.listSpacing, 0, 6);
            s.listBackground = Settings.bool(o, "listBackground", s.listBackground);
            s.listBars = Settings.bool(o, "listBars", s.listBars);
            s.listModes = Settings.bool(o, "listModes", s.listModes);
            s.listGradient = Settings.bool(o, "listGradient", s.listGradient);
            JsonElement folder = o.get("lastFolder");
            if (folder != null && folder.isJsonPrimitive() && folder.getAsString().length() < 1024) {
                s.lastFolder = folder.getAsString();
            }
            s.chunkFinder = Settings.bool(o, "chunkFinder", s.chunkFinder);
            s.cfRadius = Settings.integer(o, "cfRadius", s.cfRadius, 2, 16);
            s.cfMerge = Settings.integer(o, "cfMerge", s.cfMerge, 1, 8);
            s.cfY = Settings.integer(o, "cfY", s.cfY, -64, 319);
            s.cfColor = Settings.color(o, "cfColor", s.cfColor);
            s.cfNotify = Settings.bool(o, "cfNotify", s.cfNotify);
            s.cfStyle = Settings.integer(o, "cfStyle", s.cfStyle, 0, 1);
            s.cfTracers = Settings.bool(o, "cfTracers", s.cfTracers);
            s.cfKelp = Settings.bool(o, "cfKelp", s.cfKelp);
            s.cfVines = Settings.bool(o, "cfVines", s.cfVines);
            s.cfBamboo = Settings.bool(o, "cfBamboo", s.cfBamboo);
            s.cfGeode = Settings.bool(o, "cfGeode", s.cfGeode);
            s.cfGeodeSens = Settings.integer(o, "cfGeodeSens", s.cfGeodeSens, 1, 20);
            s.cfSound = Settings.bool(o, "cfSound", s.cfSound);
            s.cfSoundHits = Settings.integer(o, "cfSoundHits", s.cfSoundHits, 2, 20);
            s.cfSoundWindow = Settings.integer(o, "cfSoundWindow", s.cfSoundWindow, 10, 300);
            s.cfSoundY = Settings.integer(o, "cfSoundY", s.cfSoundY, -64, 128);
            s.stashFinder = Settings.bool(o, "stashFinder", s.stashFinder);
            s.sfNotify = Settings.bool(o, "sfNotify", s.sfNotify);
            s.sfRadius = Settings.integer(o, "sfRadius", s.sfRadius, 1, 8);
            s.sfMinY = Settings.integer(o, "sfMinY", s.sfMinY, -64, 320);
            s.sfMaxY = Settings.integer(o, "sfMaxY", s.sfMaxY, -64, 320);
            s.sfStyle = Settings.integer(o, "sfStyle", s.sfStyle, 0, 1);
            s.sfDigTracers = Settings.bool(o, "sfDigTracers", s.sfDigTracers);
            s.sfDigDepth = Settings.integer(o, "sfDigDepth", s.sfDigDepth, 4, 64);
            s.sfFilled = Settings.bool(o, "sfFilled", s.sfFilled);
            s.sfOutline = Settings.bool(o, "sfOutline", s.sfOutline);
            s.sfStalactites = Settings.bool(o, "sfStalactites", s.sfStalactites);
            s.sfMinStalactite = Settings.integer(o, "sfMinStalactite", s.sfMinStalactite, 2, 16);
            s.sfStalagmites = Settings.bool(o, "sfStalagmites", s.sfStalagmites);
            s.sfMinStalagmite = Settings.integer(o, "sfMinStalagmite", s.sfMinStalagmite, 2, 16);
            s.sfMinHoney = Settings.integer(o, "sfMinHoney", s.sfMinHoney, 0, 5);
            s.sfMinBerry = Settings.integer(o, "sfMinBerry", s.sfMinBerry, 0, 3);
            s.sfMinLight = Settings.integer(o, "sfMinLight", s.sfMinLight, 1, 15);
            s.sfExcludeNatural = Settings.bool(o, "sfExcludeNatural", s.sfExcludeNatural);
            s.sfCountWater = Settings.bool(o, "sfCountWater", s.sfCountWater);
            s.sfMinShaft = Settings.integer(o, "sfMinShaft", s.sfMinShaft, 2, 32);
            s.sfMinVein = Settings.integer(o, "sfMinVein", s.sfMinVein, 2, 21);
            s.sfTypes = Settings.bools(o, "sfTypes", s.sfTypes);
            s.primeChunkFinder = Settings.bool(o, "primeChunkFinder", s.primeChunkFinder);
            s.pcfTracers = Settings.bool(o, "pcfTracers", s.pcfTracers);
            s.pcfSound = Settings.bool(o, "pcfSound", s.pcfSound);
            s.pcfChat = Settings.bool(o, "pcfChat", s.pcfChat);
            s.regionMap = Settings.bool(o, "regionMap", s.regionMap);
            s.rmPos = Settings.integer(o, "rmPos", s.rmPos, 0, 3);
            s.rmScale = Settings.integer(o, "rmScale", s.rmScale, 50, 250);
            s.rmSize = Settings.integer(o, "rmSize", s.rmSize, 90, 252);
            s.rmMarginX = Settings.integer(o, "rmMarginX", s.rmMarginX, 0, 200);
            s.rmMarginY = Settings.integer(o, "rmMarginY", s.rmMarginY, 0, 200);
            s.rmOpacity = Settings.integer(o, "rmOpacity", s.rmOpacity, 50, 100);
            s.rmNumbers = Settings.bool(o, "rmNumbers", s.rmNumbers);
            s.rmCoords = Settings.bool(o, "rmCoords", s.rmCoords);
            s.rmLegend = Settings.bool(o, "rmLegend", s.rmLegend);
            s.rmAlerts = Settings.bool(o, "rmAlerts", s.rmAlerts);
            s.playerBypass = Settings.bool(o, "playerBypass", s.playerBypass);
            s.pbMinAge = Settings.integer(o, "pbMinAge", s.pbMinAge, 3, 600);
            s.pbMinSigns = Settings.integer(o, "pbMinSigns", s.pbMinSigns, 1, 10);
            s.pbMemory = Settings.integer(o, "pbMemory", s.pbMemory, 1, 120);
            s.pbChat = Settings.bool(o, "pbChat", s.pbChat);
            s.pbPopup = Settings.bool(o, "pbPopup", s.pbPopup);
            s.pbSound = Settings.bool(o, "pbSound", s.pbSound);
            s.pbAutoWaypoints = Settings.bool(o, "pbAutoWaypoints", s.pbAutoWaypoints);
            s.pbEspStyle = Settings.integer(o, "pbEspStyle", s.pbEspStyle, 0, 1);
            s.pbChunk3d = Settings.bool(o, "pbChunk3d", s.pbChunk3d);
            s.pbChunkArea = Settings.bool(o, "pbChunkArea", s.pbChunkArea);
            s.pbBeam = Settings.bool(o, "pbBeam", s.pbBeam);
            s.pbTracers = Settings.bool(o, "pbTracers", s.pbTracers);
            s.pbLabels = Settings.bool(o, "pbLabels", s.pbLabels);
            s.pbMarkClues = Settings.bool(o, "pbMarkClues", s.pbMarkClues);
            s.pbPacketClues = Settings.bool(o, "pbPacketClues", s.pbPacketClues);
            s.pbReturnSurvey = Settings.bool(o, "pbReturnSurvey", s.pbReturnSurvey);
            s.pbSurveyAway = Settings.integer(o, "pbSurveyAway", s.pbSurveyAway, 10, 60);
            s.pbSimDist = Settings.integer(o, "pbSimDist", s.pbSimDist, 3, 16);
            s.pbStatusHud = Settings.bool(o, "pbStatusHud", s.pbStatusHud);
            s.pbPinpoint = Settings.bool(o, "pbPinpoint", s.pbPinpoint);
            s.pbGuideArrow = Settings.bool(o, "pbGuideArrow", s.pbGuideArrow);
            s.pbFlightCircle = Settings.bool(o, "pbFlightCircle", s.pbFlightCircle);
            s.pbPinpointHud = Settings.bool(o, "pbPinpointHud", s.pbPinpointHud);
            s.pbAutoTp = Settings.bool(o, "pbAutoTp", s.pbAutoTp);
            s.pbFlyMode = Settings.bool(o, "pbFlyMode", s.pbFlyMode);
            s.pbStopOnFind = Settings.bool(o, "pbStopOnFind", s.pbStopOnFind);
            if (o.get("pbTpCommand") instanceof JsonPrimitive) s.pbTpCommand = o.get("pbTpCommand").getAsString();
            s.pbTpDelay = Settings.integer(o, "pbTpDelay", s.pbTpDelay, 1, 30);
            s.pbTpTimeout = Settings.integer(o, "pbTpTimeout", s.pbTpTimeout, 2, 30);
            s.pbMaxTp = Settings.integer(o, "pbMaxTp", s.pbMaxTp, 0, 500);
            if (o.get("pbMenuItem") instanceof JsonPrimitive) s.pbMenuItem = o.get("pbMenuItem").getAsString();
            s.pbThemeColor = Settings.bool(o, "pbThemeColor", s.pbThemeColor);
            s.pbDebug = Settings.bool(o, "pbDebug", s.pbDebug);
            s.pbColor = Settings.color(o, "pbColor", s.pbColor);
            s.pbHeight = Settings.integer(o, "pbHeight", s.pbHeight, -64, 320);
            s.caveAnalyzer = Settings.bool(o, "caveAnalyzer", s.caveAnalyzer);
            if (o.get("caSeed") instanceof JsonPrimitive) s.caSeed = o.get("caSeed").getAsString();
            s.caDimension = Settings.integer(o, "caDimension", s.caDimension, 0, 1);
            s.caStyle = Settings.integer(o, "caStyle", s.caStyle, 0, 2);
            s.caMinY = Settings.integer(o, "caMinY", s.caMinY, -64, 64);
            s.caMaxY = Settings.integer(o, "caMaxY", s.caMaxY, -32, 128);
            s.caRes = Settings.integer(o, "caRes", s.caRes, 1, 4);
            s.caRange = Settings.integer(o, "caRange", s.caRange, 0, 16);
            s.caGradient = Settings.bool(o, "caGradient", s.caGradient);
            s.caColor = Settings.color(o, "caColor", s.caColor);
            s.caOpacity = Settings.integer(o, "caOpacity", s.caOpacity, 5, 70);
            s.caMaxQuads = Settings.integer(o, "caMaxQuads", s.caMaxQuads, 4000, 60000);
            s.version = 5;
        }
        catch (IOException | RuntimeException ex) {
            System.err.println("[Foundation] Could not read field settings: " + ex.getMessage());
            return new Settings();
        }
        return s;
    }

    void switchesFrom(JsonObject o) {
        this.breaker = Settings.bool(o, "breaker", false);
        this.hitSelect = Settings.bool(o, "hitSelect", false);
        this.targetHud = Settings.bool(o, "targetHud", false);
        this.refill = Settings.bool(o, "refill", false);
        this.trigger = Settings.bool(o, "trigger", false);
        this.aim = Settings.bool(o, "aim", false);
        this.tap = Settings.bool(o, "tap", false);
        this.autoCrystal = Settings.bool(o, "autoCrystal", false);
        this.autoTotem = Settings.bool(o, "autoTotem", false);
        this.anchorMacro = Settings.bool(o, "anchorMacro", false);
        this.fastExp = Settings.bool(o, "fastExp", false);
    }

    void save(Path file) throws IOException {
        this.save(file, false);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void save(Path file, boolean switches) throws IOException {
        Files.createDirectories(file.getParent(), new FileAttribute[0]);
        Path tmp = Files.createTempFile(file.getParent(), "settings", ".tmp", new FileAttribute[0]);
        try {
            this.version = 5;
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            JsonObject tree = gson.toJsonTree((Object)this).getAsJsonObject();
            if (switches) {
                tree.addProperty("breaker", Boolean.valueOf(this.breaker));
                tree.addProperty("hitSelect", Boolean.valueOf(this.hitSelect));
                tree.addProperty("targetHud", Boolean.valueOf(this.targetHud));
                tree.addProperty("refill", Boolean.valueOf(this.refill));
                tree.addProperty("trigger", Boolean.valueOf(this.trigger));
                tree.addProperty("aim", Boolean.valueOf(this.aim));
                tree.addProperty("tap", Boolean.valueOf(this.tap));
                tree.addProperty("autoCrystal", Boolean.valueOf(this.autoCrystal));
                tree.addProperty("autoTotem", Boolean.valueOf(this.autoTotem));
                tree.addProperty("anchorMacro", Boolean.valueOf(this.anchorMacro));
                tree.addProperty("fastExp", Boolean.valueOf(this.fastExp));
            }
            Files.writeString(tmp, (CharSequence)gson.toJson((JsonElement)tree), new OpenOption[0]);
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            Files.deleteIfExists(tmp);
        }
    }

    static enum AnchorMode {
        CLASSIC,
        SILENT;

    }

    static enum CrystalMode {
        CLASSIC,
        ANBS,
        SILENT;

    }

    static enum TotemMode {
        CLASSIC,
        SILENT;

    }

    static enum BoxStyle {
        GHOST("Ghost"),
        HIGHLIGHT("Highlight"),
        OUTLINE("Outline");

        final String title;

        private BoxStyle(String title) {
            this.title = title;
        }
    }

    static enum Mode {
        CLASSIC("Classic"),
        SUS("Sus Chunk Finder"),
        ANBS("ANBS+ Scan"),
        ACTIVE("Activity Clues"),
        CHUNK("Chunk Finder");

        final String title;

        private Mode(String title) {
            this.title = title;
        }
    }

    static enum Method {
        BYPASS("Bypass"),
        LIGHT("Light"),
        ANBS("ANBS+ Scan");

        final String title;

        private Method(String title) {
            this.title = title;
        }
    }

    static enum Load {
        LIGHT("Light", 600000L),
        BALANCED("Balanced", 1500000L),
        FAST("Fast", 3500000L);

        final String title;
        final long nanos;

        private Load(String title, long nanos) {
            this.title = title;
            this.nanos = nanos;
        }
    }

    static enum Kind {
        Containers,
        Machinery,
        Redstone,
        Geode,
        Growth,
        Workstations,
        Lights,
        Markers,
        Mobs,
        Activity,
        Sounds;

    }

    static enum Accent {
        VIOLET("Violet", -5931521, -3757057, -8630785),
        PINK("Pink", -2061057, -1131265, -4698656),
        BLUE("Blue", -8407041, -5188609, -12613912),
        MINT("Mint", -9443903, -5836070, -13649776),
        AMBER("Amber", -16272, -9304, -2059730),
        ROSE("Rose", -34150, -21569, -2079381);

        final String title;
        final int color;
        final int bright;
        final int deep;

        private Accent(String title, int color, int bright, int deep) {
            this.title = title;
            this.color = color;
            this.bright = bright;
            this.deep = deep;
        }
    }

    static enum Preset {
        STRICT("Strict", 14, 3),
        BALANCED("Balanced", 8, 2),
        SENSITIVE("Sensitive", 4, 1);

        final String title;
        final int threshold;
        final int variety;

        private Preset(String title, int threshold, int variety) {
            this.title = title;
            this.threshold = threshold;
            this.variety = variety;
        }
    }
}

