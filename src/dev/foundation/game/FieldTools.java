/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
 *  net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
 *  net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.fabricmc.fabric.api.event.player.AttackEntityCallback
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1269
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1309
 *  net.minecraft.class_1802
 *  net.minecraft.class_2338
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_2604
 *  net.minecraft.class_2673
 *  net.minecraft.class_2680
 *  net.minecraft.class_2960
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_3675$class_307
 *  net.minecraft.class_3965
 *  net.minecraft.class_433
 *  net.minecraft.class_437
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 *  org.lwjgl.glfw.GLFW
 */
package dev.foundation.game;

import dev.foundation.game.AnchorMacro;
import dev.foundation.game.AutoBuild;
import dev.foundation.game.AutoCrystal;
import dev.foundation.game.AutoDig;
import dev.foundation.game.AutoEat;
import dev.foundation.game.AutoTotem;
import dev.foundation.game.BaseEsp;
import dev.foundation.game.BaseHunt;
import dev.foundation.game.BlockEsp;
import dev.foundation.game.CombatController;
import dev.foundation.game.FarSignals;
import dev.foundation.game.FastExp;
import dev.foundation.game.Finder;
import dev.foundation.game.FreeCamera;
import dev.foundation.game.FreeLook;
import dev.foundation.game.Fx;
import dev.foundation.game.Live;
import dev.foundation.game.Melee;
import dev.foundation.game.Modules;
import dev.foundation.game.Navigator;
import dev.foundation.game.Notifications;
import dev.foundation.game.Overlay;
import dev.foundation.game.PacketClues;
import dev.foundation.game.PlayerDetector;
import dev.foundation.game.Scout;
import dev.foundation.game.Settings;
import dev.foundation.game.Shortcuts;
import dev.foundation.game.SpawnerEsp;
import dev.foundation.game.StorageEsp;
import dev.foundation.game.StructureDetector;
import dev.foundation.game.TaskQueue;
import dev.foundation.game.Theme;
import dev.foundation.game.ToolCare;
import dev.foundation.game.ToolScreen;
import dev.foundation.game.VanishDetector;
import dev.foundation.game.Waypoints;
import dev.foundation.game.WorldFx;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2604;
import net.minecraft.class_2673;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import net.minecraft.class_3965;
import net.minecraft.class_433;
import net.minecraft.class_437;
import net.minecraft.class_638;
import net.minecraft.class_746;
import org.lwjgl.glfw.GLFW;

public final class FieldTools
implements ClientModInitializer {
    private static final boolean ON_DEMAND;
    static volatile boolean sessionStopped;
    private static boolean initialized;
    public static final FreeCamera camera;
    public static final FreeLook freeLook;
    static final FarSignals signals;
    static final PacketClues clues;
    static final AutoBuild builder;
    static final Navigator navigator;
    static final AutoDig digger;
    static final BaseEsp baseEsp;
    static final StorageEsp storageEsp;
    static final SpawnerEsp spawnerEsp;
    static final PlayerDetector detector;
    static final VanishDetector vanish;
    static final BaseHunt hunt;
    static final AutoEat eater;
    static final ToolCare tools;
    static final TaskQueue.Modules work;
    static final TaskQueue queue;
    static final AutoTotem totem;
    static final CombatController controller;
    static final Melee melee;
    static final AutoCrystal combat;
    static final AnchorMacro anchor;
    static final FastExp exp;
    private static RmbOwner rmbOwner;
    private static boolean captureAnchorUse;
    private static boolean captureExpUse;
    private static boolean rightPress;
    private static boolean pressDuringCycle;
    private static class_3965 pressedBlock;
    private static class_746 owner;
    private static class_638 level;
    static Settings settings;
    static final Finder finder;
    static final StructureDetector structures;
    static Path folder;
    static Waypoints waypoints;
    private static boolean worldFxFailed;
    static final BlockEsp esp;
    static final Scout scout;
    static final KuroBase kuro;
    private static TaskQueue.State queueWas;

    private static void initializeSettings() {
        if (initialized) {
            return;
        }
        waypoints = new Waypoints(folder.resolve("waypoints"));
        settings = Settings.read(folder.resolve("settings.json"));
        settings.launch();
        FieldTools.queue.folder = folder.resolve("queues");
        Theme.frame();
        initialized = true;
    }

    public static void update(class_638 world, class_2338 pos, class_2680 state) {
        if (sessionStopped) {
            return;
        }
        builder.received(world, pos, state);
        if (!sessionStopped) {
            anchor.received(world, pos, state);
        }
        finder.dirty(world, pos);
        if (FieldTools.settings.baseEsp) {
            baseEsp.changed(world, pos);
        }
        if (FieldTools.settings.blockEsp) {
            esp.changed(world, pos, state);
        }
        class_746 player = class_310.method_1551().field_1724;
        if (FieldTools.settings.bases) {
            clues.blockUpdate(world, pos, state, player == null ? null : player.method_24515());
        }
        kuro.update(world, pos, state);
    }

    public static void sound(class_2960 id, double x, double y, double z) {
        class_310 c = class_310.method_1551();
        if (!sessionStopped && FieldTools.settings.bases && c.field_1687 != null && c.field_1724 != null) {
            clues.sound(c.field_1687, id, x, y, z, c.field_1724.method_24515());
        }
        if (FieldTools.signalling(c, FieldTools.settings.detectorThunder) && id.method_12832().equals("entity.lightning_bolt.thunder") && signals.thunder(x, z, c.field_1724.method_73189())) {
            FieldTools.signalNotice("Thunder heard far off");
        }
        kuro.sound(id, x, y, z);
    }

    public static void primeLight(class_638 world, net.minecraft.class_2672 packet) {
        if (!sessionStopped) kuro.primeLight(world, packet);
    }

    public static void primeLight(class_638 world, net.minecraft.class_2676 packet) {
        if (!sessionStopped) kuro.primeLight(world, packet);
    }

    public static void spawned(class_2604 packet) {
        class_310 c = class_310.method_1551();
        if (packet.method_11169() != class_1299.field_6112 || !FieldTools.signalling(c, FieldTools.settings.detectorThunder)) {
            return;
        }
        class_243 at = new class_243(packet.method_11175(), packet.method_11174(), packet.method_11176());
        if (signals.lightning(at, c.field_1724.method_73189())) {
            FieldTools.signalNotice("Lightning at " + (int)Math.floor(at.field_1352) + " " + (int)Math.floor(at.field_1350));
        }
    }

    public static void worldEvent(class_2673 packet) {
        class_310 c = class_310.method_1551();
        if (!packet.method_11533() || !FieldTools.signalling(c, FieldTools.settings.detectorEvents)) {
            return;
        }
        class_2338 pos = packet.method_11531();
        FarSignals.Mark mark = signals.event(packet.method_11532(), (double)pos.method_10263() + 0.5, (double)pos.method_10260() + 0.5, c.field_1724.method_73189());
        if (mark != null) {
            FieldTools.signalNotice(mark.kind.label + " to the " + Overlay.heading(mark.yaw));
        }
    }

    private static boolean signalling(class_310 c, boolean wanted) {
        if (sessionStopped || !initialized || !FieldTools.settings.playerDetector || !wanted || c.field_1687 == null || c.field_1724 == null) {
            return false;
        }
        signals.in(c.field_1687);
        return true;
    }

    private static void signalNotice(String text) {
        if (FieldTools.settings.detectorAlerts) {
            Notifications.post(Notifications.Kind.WARNING, "Far signal", text);
        }
    }

    public static boolean builderMining() {
        return builder.mining() || navigator.mining() || digger.mining() || hunt.mining();
    }

    public static boolean manualStrike() {
        return !sessionStopped && controller.manual(class_310.method_1551(), settings);
    }

    public static void aimFrame(float progress) {
        if (!sessionStopped) {
            melee.frame(class_310.method_1551(), settings, progress);
        }
    }

    public static int forwardOverride() {
        if (sessionStopped || !FieldTools.settings.tap || class_310.method_1551().field_1755 != null) {
            return 0;
        }
        return FieldTools.melee.interrupt ? -1 : (FieldTools.melee.walking ? 1 : 0);
    }

    public static void anchorAcknowledged(class_638 world, class_2338 pos, class_2680 state) {
        if (!sessionStopped) {
            anchor.received(world, pos, state);
        }
    }

    public static void totemUsed(class_310 c) {
        if (!sessionStopped) {
            totem.pop(c.field_1724, settings);
        }
    }

    public static void totemSeen(class_1297 e) {
        if (!sessionStopped) {
            Fx.popped(e);
        }
    }

    public static float zoom(float fov) {
        return Fx.fov(fov);
    }

    public static double steady() {
        return Fx.steady();
    }

    public static float crystalScale() {
        return Fx.crystalScale();
    }

    public static float crystalTurn() {
        return Fx.crystalTurn();
    }

    public static boolean scrolled(long window, double amount) {
        class_310 c = class_310.method_1551();
        if (sessionStopped || amount == 0.0 || c.field_1755 != null || c.method_18506() != null || c.field_1724 == null || c.method_22683().method_4490() != window) {
            return false;
        }
        if (camera.active()) {
            return FieldTools.settings.camScroll && camera.scroll(amount);
        }
        return Fx.wheel(amount);
    }

    static boolean worldFxWorks() {
        return !worldFxFailed;
    }

    public static double cameraBob() {
        return sessionStopped ? 0.0 : combat.bob(settings);
    }

    public static void rightPressed(long window) {
        class_3965 hit;
        if (sessionStopped) {
            return;
        }
        class_310 c = class_310.method_1551();
        if (c.field_1755 != null || !c.method_1569() || c.method_22683().method_4490() != window || !c.field_1729.method_1613() || c.method_1493() || c.field_1724 == null) {
            return;
        }
        if (!(FieldTools.settings.anchorMacro && FieldTools.settings.anchorClickRmb && (anchor.cycling() || c.field_1724.method_6047().method_31574(class_1802.field_23141)) || FieldTools.settings.fastExp && c.field_1724.method_6047().method_31574(class_1802.field_8287))) {
            return;
        }
        rightPress = true;
        pressDuringCycle = anchor.cycling();
        class_239 class_2392 = c.field_1765;
        pressedBlock = class_2392 instanceof class_3965 ? (hit = (class_3965)class_2392) : null;
    }

    public static boolean combatUsesRightClick() {
        return captureExpUse || captureAnchorUse || FieldTools.combat.capturing;
    }

    static void stopTools(class_310 c, boolean preserve) {
        FieldTools.resetCombat(preserve);
        eater.stop(c);
        tools.reset();
        queue.stop("Add steps, then press Start");
        esp.clear();
        hunt.stop("Ready");
        baseEsp.clear();
        storageEsp.clear();
        spawnerEsp.clear();
        detector.clear();
        signals.clear();
        vanish.clear();
        finder.clear();
        structures.clear();
        clues.clear();
        kuro.clear();
        camera.stop();
        freeLook.stop();
        builder.disconnect();
        navigator.stop("Choose a destination");
        digger.cancel("Set two corners");
        Overlay.preview = false;
        waypoints.close();
    }

    private static void clearCombat() {
        FieldTools.resetCombat(false);
    }

    private static void resetCombat(boolean preserve) {
        pressedBlock = null;
        pressDuringCycle = false;
        rightPress = false;
        rmbOwner = RmbOwner.NONE;
        captureAnchorUse = false;
        captureExpUse = false;
        if (!preserve) {
            FieldTools.settings.fastExp = false;
            FieldTools.settings.anchorMacro = false;
            FieldTools.settings.autoTotem = false;
            FieldTools.settings.autoCrystal = false;
        }
        if (!preserve) {
            FieldTools.settings.tap = false;
            FieldTools.settings.aim = false;
            FieldTools.settings.trigger = false;
        }
        melee.stop();
        FieldTools.melee.taps = 0;
        if (!preserve) {
            FieldTools.settings.refill = false;
            FieldTools.settings.targetHud = false;
            FieldTools.settings.hitSelect = false;
            FieldTools.settings.breaker = false;
        }
        controller.reset();
        anchor.reset();
        combat.reset();
        totem.reset();
        owner = null;
        level = null;
    }

    private static void combatTick(class_310 c) {
        boolean useIsRight;
        boolean blocked;
        if (owner != c.field_1724 || level != c.field_1687) {
            FieldTools.clearCombat();
            owner = c.field_1724;
            level = c.field_1687;
        }
        if (owner == null || level == null) {
            return;
        }
        if (!owner.method_5805() || owner.method_31481()) {
            FieldTools.clearCombat();
            return;
        }
        boolean totemBlocked = blocked = c.field_1755 != null || c.field_1761 == null || c.method_1493() || !c.method_1569() || camera.active() || builder.running() || digger.running() || owner.method_7325() || FieldTools.owner.field_7512 != FieldTools.owner.field_7498 || !FieldTools.owner.field_7498.method_34255().method_7960();
        controller.begin(c, settings, (blocked |= owner.method_6115()) || navigator.active() || hunt.active() || eater.active());
        boolean refilling = totem.tick(c, settings, totemBlocked);
        boolean busy = blocked || refilling || c.field_1690.field_1886.method_1434();
        boolean use = c.field_1690.field_1904.method_1434();
        boolean wantAnchor = FieldTools.settings.anchorMacro && FieldTools.settings.anchorClickRmb && (anchor.cycling() || owner.method_6047().method_31574(class_1802.field_23141));
        boolean wantCrystal = FieldTools.settings.autoCrystal && FieldTools.settings.crystalHoldRmb && owner.method_6047().method_31574(class_1802.field_8301);
        boolean wantExp = FieldTools.settings.fastExp && owner.method_6047().method_31574(class_1802.field_8287);
        boolean pressed = rightPress && (wantAnchor || wantExp) && !blocked && c.field_1729.method_1613();
        boolean alreadyRunning = pressed && pressDuringCycle;
        class_3965 click = pressed ? pressedBlock : null;
        pressedBlock = null;
        pressDuringCycle = false;
        rightPress = false;
        boolean right = (wantAnchor || wantCrystal || wantExp || rmbOwner == RmbOwner.EXP) && c.field_1729.method_1613() && !blocked && GLFW.glfwGetMouseButton((long)c.method_22683().method_4490(), (int)1) == 1;
        boolean bl = useIsRight = (pressed || right) && KeyBindingHelper.getBoundKeyOf((class_304)c.field_1690.field_1904).equals((Object)class_3675.class_307.field_1672.method_1447(1));
        if (!right && !pressed) {
            rmbOwner = RmbOwner.NONE;
            captureAnchorUse = false;
        } else if (pressed || rmbOwner == RmbOwner.NONE) {
            boolean preferCrystal;
            captureAnchorUse = alreadyRunning && useIsRight;
            boolean bl2 = preferCrystal = wantCrystal && !anchor.cycling() && !alreadyRunning;
            if (wantExp && !alreadyRunning && !anchor.cycling()) {
                rmbOwner = RmbOwner.EXP;
                exp.begin(owner.method_31548().method_67532());
            } else {
                rmbOwner = preferCrystal ? RmbOwner.CRYSTAL : RmbOwner.ANCHOR;
            }
        }
        boolean anchorRight = rmbOwner == RmbOwner.ANCHOR;
        boolean crystalRight = rmbOwner == RmbOwner.CRYSTAL;
        boolean manualUse = use && !useIsRight;
        boolean bl3 = captureExpUse = rmbOwner == RmbOwner.EXP && useIsRight;
        if (rmbOwner == RmbOwner.EXP) {
            controller.reserve(c, settings, true, false);
            melee.stop();
            if (!busy && !manualUse) {
                exp.tick(c, settings);
            }
            anchor.tick(c, settings, true, false, null);
            combat.tick(c, settings, true, false, false);
            return;
        }
        boolean anchoring = anchor.tick(c, settings, busy || manualUse || crystalRight, anchorRight && pressed && !alreadyRunning, click);
        if (anchorRight && anchoring && useIsRight) {
            captureAnchorUse = true;
        }
        controller.reserve(c, settings, refilling || anchoring || right || FieldTools.settings.autoCrystal && !FieldTools.settings.crystalHoldRmb && owner.method_6047().method_31574(class_1802.field_8301), use);
        melee.tick(c, settings, blocked || anchoring || use || right || navigator.active() || hunt.active() || eater.active() || FieldTools.settings.autoCrystal && owner.method_6047().method_31574(class_1802.field_8301), refilling);
        combat.tick(c, settings, busy || anchoring || manualUse || anchorRight, crystalRight && right, crystalRight && useIsRight);
        if (!FieldTools.settings.autoCrystal || FieldTools.settings.crystalHoldRmb || !owner.method_6047().method_31574(class_1802.field_8301)) {
            controller.refill(c, settings);
        }
    }

    static class_2338 looked(class_310 c) {
        class_3965 hit;
        class_239 class_2392;
        return c.field_1724 != null && (class_2392 = c.field_1724.method_5745(160.0, 1.0f, false)) instanceof class_3965 && (hit = (class_3965)class_2392).method_17783() == class_239.class_240.field_1332 ? hit.method_17777() : null;
    }

    private static void queueNews() {
        TaskQueue.State now = queue.state();
        if (now != queueWas && queueWas == TaskQueue.State.RUNNING) {
            if (now == TaskQueue.State.DONE) {
                Notifications.post(Notifications.Kind.SUCCESS, "Task Queue", queue.status());
            } else if (now == TaskQueue.State.PAUSED && !queue.status().equals("Paused")) {
                Notifications.post(Notifications.Kind.WARNING, "Task Queue", queue.status());
            }
        }
        queueWas = now;
    }

    static CompletableFuture<String> openMenu(boolean resume) {
        CompletableFuture<String> reply = new CompletableFuture<String>();
        class_310 c = class_310.method_1551();
        c.execute(() -> {
            if (reply.isDone()) {
                return;
            }
            if (sessionStopped && !resume) {
                reply.complete("STOPPED");
                return;
            }
            try {
                if (c.field_1724 == null || c.field_1687 == null) {
                    reply.complete("JOIN");
                } else if (c.field_1755 instanceof ToolScreen) {
                    reply.complete(sessionStopped ? "BUSY" : "OPEN");
                } else if (!(c.field_1724.method_5805() && c.method_18506() == null && (c.field_1755 == null || resume && c.field_1755 instanceof class_433))) {
                    reply.complete("BUSY");
                } else {
                    FieldTools.initializeSettings();
                    c.method_1507((class_437)new ToolScreen());
                    if (c.field_1755 instanceof ToolScreen && sessionStopped && resume) {
                        owner = c.field_1724;
                        level = c.field_1687;
                        sessionStopped = false;
                    }
                    reply.complete(c.field_1755 instanceof ToolScreen ? "OPEN" : "BUSY");
                }
            }
            catch (RuntimeException ex) {
                reply.completeExceptionally(ex);
            }
        });
        return reply;
    }

    public void onInitializeClient() {
        folder = FabricLoader.getInstance().getConfigDir().resolve("foundation-game");
        ClientReceiveMessageEvents.GAME.register((text, overlay) -> {
            if (!overlay) {
                vanish.message(text.getString());
            }
        });
        if (!ON_DEMAND) {
            FieldTools.initializeSettings();
        }
        FabricLoader.getInstance().getObjectShare().put("foundation_game:open_menu", (java.util.function.Supplier<CompletableFuture<String>>)() -> FieldTools.openMenu(false));
        FabricLoader.getInstance().getObjectShare().put("foundation_game:resume", (java.util.function.Supplier<CompletableFuture<String>>)() -> FieldTools.openMenu(true));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!sessionStopped && world.method_8608() && player == class_310.method_1551().field_1724 && entity instanceof class_1309 && !player.method_7325() && player.method_24828() && (FieldTools.settings.tapWalk || class_310.method_1551().field_1690.field_1894.method_1434())) {
                melee.hit(settings);
            }
            return class_1269.field_5811;
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!sessionStopped && world.method_8608() && player == class_310.method_1551().field_1724 && !player.method_7325()) {
                Fx.struck((class_746)player, entity);
            }
            return class_1269.field_5811;
        });
        ClientPlayConnectionEvents.DISCONNECT.register((connection, c) -> {
            if (initialized && !sessionStopped) {
                FieldTools.stopTools(c, false);
            }
            if (ON_DEMAND) {
                sessionStopped = true;
            }
        });
        HudElementRegistry.addLast((class_2960)class_2960.method_60655((String)"foundation_game", (String)"survey"), (g, time) -> {
            if (!sessionStopped) {
                Overlay.render(class_310.method_1551(), g);
            }
        });
        HudElementRegistry.replaceElement((class_2960)VanillaHudElements.CROSSHAIR, old -> (g, time) -> {
            if (!Fx.crosshair(class_310.method_1551(), g)) {
                old.render(g, time);
            }
        });
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outline) -> !Fx.highlighting());
        WorldRenderEvents.END_MAIN.register(context -> {
            if (sessionStopped) {
                return;
            }
            FieldTools.navigator.rotator.frame();
            FieldTools.digger.rotator.frame();
            FieldTools.hunt.rotator.frame();
            if (worldFxFailed) {
                FieldTools.builder.rotator.frame();
                return;
            }
            try {
                WorldFx.render(context);
            }
            catch (RuntimeException ex) {
                worldFxFailed = true;
                System.err.println("[Foundation] World effects disabled after an error: " + String.valueOf(ex));
                ex.printStackTrace();
            }
        });
        ClientTickEvents.START_CLIENT_TICK.register(c -> {
            if (sessionStopped) {
                return;
            }
            Shortcuts.poll(c, settings);
            freeLook.tick(c, FieldTools.settings.freelook && !camera.active() && Shortcuts.held(10));
            Modules.tick(c);
            esp.tick(c, settings);
            if (!c.method_1493()) {
                baseEsp.tick(c, settings);
                storageEsp.tick(c, settings);
                spawnerEsp.tick(c, settings);
                detector.tick(c, settings);
                if (FieldTools.settings.playerDetector && c.field_1687 != null) {
                    signals.tick(c.field_1687, (long)FieldTools.settings.detectorSignalMinutes * 1200L);
                } else {
                    signals.clear();
                }
                vanish.tick(c, settings);
                kuro.tick(c, settings);
            }
            if (Shortcuts.pressed(0) && c.field_1724 != null && c.field_1755 == null) {
                c.method_1507((class_437)new ToolScreen());
            }
            if (Shortcuts.pressed(2)) {
                builder.pause("Paused by key");
            }
            if (Shortcuts.pressed(3) && c.field_1755 == null) {
                navigator.toggle(c);
                if (c.field_1724 != null) {
                    Notifications.info("Path Finder", navigator.status());
                }
            }
            if (Shortcuts.pressed(4) && c.field_1755 == null) {
                digger.toggle(c);
                if (c.field_1724 != null) {
                    Notifications.info("Auto Dig", digger.status());
                }
            }
            if (Shortcuts.pressed(5) && c.field_1755 == null && c.field_1724 != null) {
                Notifications.info("Auto Dig", settings.digCorner(FieldTools.looked(c), !FieldTools.settings.digASet || FieldTools.settings.digBSet));
            }
            if (Shortcuts.pressed(1) && c.field_1755 == null) {
                camera.toggle(c);
            }
            waypoints.tick(c);
            if (Shortcuts.pressed(6) && c.field_1755 == null && c.field_1724 != null) {
                int had = waypoints.points().size();
                String said = waypoints.add(null, c.field_1724.method_24515(), Waypoints.dimension(c));
                if (waypoints.points().size() > had) {
                    FieldTools.settings.waypoints = true;
                }
                Notifications.post(waypoints.points().size() > had ? Notifications.Kind.SUCCESS : Notifications.Kind.WARNING, "Waypoints", said);
            }
            if (Shortcuts.pressed(7) && c.field_1755 == null && c.field_1724 != null) {
                if (queue.running()) {
                    queue.pause("Paused");
                } else {
                    queue.start();
                }
                Notifications.info("Task Queue", queue.status());
            }
            queue.world(waypoints.world());
            camera.tick(c);
            Fx.tick(c, settings);
            if (!navigator.flying() && eater.tick(c, settings, FieldTools.builder.boxes.active() || camera.active())) {
                builder.idle();
                navigator.idle();
                digger.idle();
                hunt.idle();
            } else {
                builder.tick(c);
                navigator.tick(c);
                digger.tick(c);
                hunt.tick(c);
                queue.tick(FieldTools.settings.queueRepeat);
            }
            FieldTools.queueNews();
            tools.tick(c, settings, eater.active() || camera.active() || builder.running() || digger.running() || navigator.active() || hunt.active());
            if (!Live.on) {
                FieldTools.combatTick(c);
            }
            if (!c.method_1493()) {
                structures.tick(c, settings);
            }
            if (c.field_1755 == null && !c.method_1493()) {
                finder.tick(c, settings);
            }
            scout.tick(c, settings);
        });
    }

    static {
        sessionStopped = ON_DEMAND = Boolean.getBoolean("foundation.onDemand");
        camera = new FreeCamera();
        freeLook = new FreeLook();
        signals = new FarSignals();
        clues = new PacketClues();
        builder = new AutoBuild();
        navigator = new Navigator();
        digger = new AutoDig();
        baseEsp = new BaseEsp();
        storageEsp = new StorageEsp();
        spawnerEsp = new SpawnerEsp();
        detector = new PlayerDetector();
        vanish = new VanishDetector();
        hunt = new BaseHunt();
        eater = new AutoEat();
        tools = new ToolCare();
        work = new TaskQueue.Modules();
        queue = new TaskQueue(work);
        totem = new AutoTotem();
        controller = new CombatController();
        melee = new Melee();
        combat = new AutoCrystal();
        anchor = new AnchorMacro();
        exp = new FastExp();
        rmbOwner = RmbOwner.NONE;
        settings = new Settings();
        finder = new Finder();
        structures = new StructureDetector();
        esp = new BlockEsp();
        scout = new Scout();
        kuro = new KuroBase();
        queueWas = TaskQueue.State.IDLE;
    }

    private static enum RmbOwner {
        NONE,
        ANCHOR,
        CRYSTAL,
        EXP;

    }
}

