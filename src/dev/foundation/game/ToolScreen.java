package dev.foundation.game;

import dev.foundation.game.AutoDig.Phase;
import dev.foundation.game.Hud.Spot;
import dev.foundation.game.Motion.Ease;
import dev.foundation.game.Motion.Tweens;
import dev.foundation.game.Settings.BoxStyle;
import dev.foundation.game.Settings.CrystalMode;
import dev.foundation.game.Settings.Kind;
import dev.foundation.game.Settings.Load;
import dev.foundation.game.Settings.Method;
import dev.foundation.game.Settings.Mode;
import dev.foundation.game.Settings.Preset;
import dev.foundation.game.Settings.TotemMode;
import dev.foundation.game.StorageEsp.Type;
import dev.foundation.game.StructureDetector.Site;
import dev.foundation.game.StructureDetector.Status;
import dev.foundation.game.TaskQueue.Step;
import dev.foundation.game.Theme.Palette;
import dev.foundation.game.Waypoints.Point;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.class_1041;
import net.minecraft.class_10799;
import net.minecraft.class_11719;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2415;
import net.minecraft.class_2470;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_3675;
import net.minecraft.class_3965;
import net.minecraft.class_437;
import net.minecraft.class_638;
import net.minecraft.class_7923;
import net.minecraft.class_239.class_240;
import org.joml.Matrix3x2fStack;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

final class ToolScreen extends class_437 {
   private static final int[] COLORS = new int[]{
      -5796870, -8626948, -2061057, -415532, -8407041, -9967367, -9508937, -16272, -34150, -790533, -15133911, -14411203, -15791080
   };
   private static final int HEAD = 36;
   private static final int SLIM = 24;
   private static final int GAP = 10;
   private static boolean workspace;
   private static boolean loading;
   private static int slot = 1;
   private static int view;
   private static String message = "";
   private static String loaded = "";
   private final ModelView model = new ModelView();
   private final List<ToolScreen.Hit> hits = new ArrayList<>();
   private final List<ToolScreen.Hit> popupHits = new ArrayList<>();
   private final Tweens anim = new Tweens();
   private final long opened = System.nanoTime();
   private long switched = System.nanoTime() - 1000000000L;
   private long closingAt;
   private class_332 g;
   private int mx;
   private int my;
   private int vw;
   private int vh;
   private int clipTop;
   private int clipBottom;
   private int listMax;
   private int listScroll;
   private int sideMax;
   private float k = 1.0F;
   private float side;
   private float sideGoal;
   private ToolScreen.Hit viewport;
   private ToolScreen.Hit sideArea;
   private DoubleConsumer slider;
   private boolean dragging;
   private List<ToolScreen.Category> cachedCats;
   private int catFrames;
   private String hint = "";
   private String tipKey = "";
   private String tipText = "";
   private String lastTipKey = "";
   private long tipSince;
   private String presetName = "";
   private String confirm = "";
   private long confirmAt;
   private boolean typing;
   private int capturing = -1;
   private String binding = "";
   private String blockQuery = "";
   private boolean swallowChar;
   private String typingFor = "preset";
   private String wayName = "";
   private String themeName = "";
   private Point editing;
   private Map<String, String> presets;
   private Map<String, Object> defaults;
   private static ToolScreen.Filter filter = ToolScreen.Filter.ALL;
   private long armedAt;
   private long shuttingAt;
   private static final Set<String> SWITCHED = Set.of(
      "Block ESP",
      "Player Detector",
      "Vanish Detector",
      "Storage ESP",
      "Spawner ESP",
      "Entity ESP",
      "Base ESP",
      "Base Hunt",
      "Shield Breaker",
      "Hit Select",
      "Target HUD",
      "Auto Refill",
      "TriggerBot",
      "AimAssist",
      "WTap",
      "Auto Crystal",
      "Anchor Macro",
      "Auto Totem",
      "Fast EXP",
      "Base Finder",
      "Structures",
      "Amethyst",
      "Waypoints",
      "Auto Eat",
      "Auto Tool",
      "Tool Saver",
      "Elytra FX",
      "Hit FX",
      "Crystal FX",
      "Ambience",
      "Block Highlight",
      "Crosshair",
      "Zoom",
      "Freelook",
      "Low Health"
   );
   private static final Map<String, String> ABOUT = Map.ofEntries(
      Map.entry("Shield Breaker", "Strikes raised shields with a hotbar axe"),
      Map.entry("Hit Select", "Times hits by hurt ticks and attack charge"),
      Map.entry("Target HUD", "Health, armor, range and effects of your target"),
      Map.entry("Auto Refill", "Refills emptied hotbar stacks"),
      Map.entry("TriggerBot", "Attacks visible targets in reach"),
      Map.entry("AimAssist", "Eases your aim toward visible targets"),
      Map.entry("WTap", "Interrupts forward movement after a hit"),
      Map.entry("Auto Crystal", "Places and breaks end crystals near a target"),
      Map.entry("Anchor Macro", "Charges and detonates respawn anchors"),
      Map.entry("Auto Totem", "Keeps a totem in your offhand"),
      Map.entry("Fast EXP", "Throws experience bottles quickly while held"),
      Map.entry("Block ESP", "Outlines chosen blocks through walls"),
      Map.entry("Base Finder", "Scores loaded chunks for player builds"),
      Map.entry("Base ESP", "Highlights storage and redstone below Y 0"),
      Map.entry("Entity ESP", "Players, mobs and items through walls"),
      Map.entry("Player Detector", "Finds players far off, above or below"),
      Map.entry("Vanish Detector", "Spectators and vanished players"),
      Map.entry("Storage ESP", "Every container through walls"),
      Map.entry("Spawner ESP", "Spawners and what they spawn"),
      Map.entry("Base Hunt", "Explores deep tunnels and caves for bases"),
      Map.entry("Structures", "Finds villages, chambers and other structures"),
      Map.entry("Amethyst", "Finds geodes with crystal growth"),
      Map.entry("Waypoints", "Saved places with beams, names and compass marks"),
      Map.entry("Scan Display", "How finder results are shown"),
      Map.entry("AutoBuild", "Builds imported schematics block by block"),
      Map.entry("Auto Dig", "Digs out everything between two corners"),
      Map.entry("Path Finder", "Walks to a destination you choose"),
      Map.entry("Task Queue", "Runs walk, dig, build and wait steps in order"),
      Map.entry("Auto Eat", "Eats when hungry or hurt"),
      Map.entry("Auto Tool", "Takes the quickest tool when you mine"),
      Map.entry("Tool Saver", "Stops before a tool breaks"),
      Map.entry("World Effects", "Beams, sonar pulses, build bursts and the compass"),
      Map.entry("Flair", "Wings, trail, halo, shards, ripples, footprints and fireflies"),
      Map.entry("Elytra FX", "Wingtip trails, speed lines, a landing mark and a flight HUD"),
      Map.entry("Hit FX", "Sparks, damage numbers, kill and totem effects"),
      Map.entry("Crystal FX", "Color, size, spin and light of end crystals"),
      Map.entry("Ambience", "Petals, snow, embers, aurora and a tinted sky"),
      Map.entry("Block Highlight", "A colored outline that glides from block to block"),
      Map.entry("Crosshair", "Your own crosshair, opening while a hit recharges"),
      Map.entry("Zoom", "Hold a key to look closer, scroll to go further"),
      Map.entry("Freelook", "Hold a key to look around without turning"),
      Map.entry("Low Health", "The screen's edges pulse red when health runs low"),
      Map.entry("FreeCam", "Fly the view while your body stays put"),
      Map.entry("Keybinds", "Foundation's own shortcuts"),
      Map.entry("Menu", "Reset every setting"),
      Map.entry("Config Center", "Save and load presets"),
      Map.entry("Theme", "Colors, shadows, blur, corners, text size and speed"),
      Map.entry("Interface", "Menu size, labels, motion and performance"),
      Map.entry("Notifications", "Messages in a corner of the screen"),
      Map.entry("HUD", "On-screen elements and the HUD editor")
   );
   private static final Map<String, String> PANEL_ICONS = Map.of(
      "PvP",
      "pvp",
      "Finders",
      "finders",
      "Automation",
      "automation",
      "Upkeep",
      "upkeep",
      "Visuals",
      "visuals",
      "Configs",
      "configs",
      "Settings",
      "settings",
      "Appearance",
      "appearance",
      "Pinned",
      "pinned"
   );
   private static final int HEADER = 22;
   private static final int LINE_H = 20;
   private static final int SPACE = 6;
   private static final Runnable NOTHING = () -> {};
   private static final List<String> STACK = new ArrayList<>(Settings.PANELS);
   private final Map<String, ToolScreen.Panel> panels = new LinkedHashMap<>();
   private ToolScreen.Panel held;
   private ToolScreen.Panel scrolling;
   private double grabX;
   private double grabY;
   private double pressX;
   private double pressY;
   private boolean moved;
   private String query = "";
   private final Set<String> forced = new HashSet<>();
   private String follow = "";
   private long followAt;
   private final List<String> focusList = new ArrayList<>();
   private String focused = "";
   private boolean keyboardFocus;
   private final Map<String, Integer> widest = new HashMap<>();
   private String sliderKey = "";
   private String numKey = "";
   private String numText = "";
   private ToolScreen.Stepper numRow;
   private ToolScreen.Row dropRow;
   private String dropKey = "";
   private int dropX;
   private int dropY;
   private int dropW;
   private long dropAt;
   private long dropClosedAt;
   private float dropScroll;
   private ToolScreen.Swatch pickRow;
   private String pickKey = "";
   private int pickX;
   private int pickY;
   private long pickAt;
   private float hue;
   private float sat;
   private float val;
   private float alphaPick = 1.0F;
   private int pickDrag;
   private String hexText = "";
   private static final int PICK_W = 136;
   private static final int SQ = 120;
   private static final int SQH = 62;
   private static Point walkPoint;
   private static int waitFor = 10;

   ToolScreen() {
      super(class_2561.method_43470("Foundation Client 1.0"));
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25432() {
      if (this.shuttingAt == 0L) {
         this.saveBeforeExit();
      }
   }

   private void saveBeforeExit() {
      Ui.opacity = 1.0F;
      FieldTools.waypoints.save();

      try {
         FieldTools.settings.save(FieldTools.folder.resolve("settings.json"));
      } catch (Exception var2) {
         message = "Could not save settings";
      }
   }

   public void method_25419() {
      if (this.closingAt == 0L && !Motion.reduced && this.shuttingAt == 0L) {
         this.closingAt = System.nanoTime();
      } else {
         super.method_25419();
      }
   }

   private float since(long start) {
      return (float)(System.nanoTime() - start) / 1.0E9F;
   }

   private void page(boolean toWorkspace) {
      if (workspace != toWorkspace) {
         workspace = toWorkspace;
         this.switched = System.nanoTime();
         message = "";
      }
   }

   private List<ToolScreen.Row> shortcutRows(Settings s) {
      ArrayList<ToolScreen.Row> rows = new ArrayList<>();

      for (int i = 0; i < s.shortcuts.length; i++) {
         int index = i;
         rows.add(
            new ToolScreen.Action(
               Shortcuts.LABELS[i],
               "Press a key. Escape cancels, Delete clears.",
               this.capturing == i ? "Press key" : Shortcuts.label(s.shortcuts[i]),
               this.capturing == i,
               () -> {
                  this.capturing = index;
                  this.binding = "";
                  this.cachedCats = null;
               }
            )
         );
      }

      rows.add(new ToolScreen.Action("Defaults", "Restore Foundation shortcuts", "Reset", false, () -> {
         s.shortcuts = (int[])Shortcuts.DEFAULTS.clone();
         this.cachedCats = null;
      }));
      return rows;
   }

   private List<ToolScreen.Row> storageRows(Settings s) {
      ArrayList rows = new ArrayList<>(
         List.of(
            new ToolScreen.Toggle("Storage ESP", "Every container through walls", () -> s.storageEsp, () -> s.storageEsp = !s.storageEsp),
            new ToolScreen.Stepper("Range", "Chunks around you", () -> s.storageRange, 2, 32, 1, 4, n -> s.storageRange = n),
            new ToolScreen.Toggle("Fill", "See-through sides besides the outline", () -> s.storageFill, () -> s.storageFill = !s.storageFill),
            new ToolScreen.Toggle("Tracers", "Draw a line to each one", () -> s.storageTracers, () -> s.storageTracers = !s.storageTracers)
         )
      );

      for (Type type : Type.values()) {
         int bit = 1 << type.ordinal();
         rows.add(new ToolScreen.Toggle(type.title, "Show them", () -> (s.storageShow & bit) != 0, () -> s.storageShow ^= bit));
      }

      return List.copyOf(rows);
   }

   private List<ToolScreen.Row> espRows(Settings s) {
      ArrayList<ToolScreen.Row> rows = new ArrayList<>();
      rows.add(new ToolScreen.Toggle("Block ESP", "Outline selected blocks through walls", () -> s.blockEsp, () -> s.blockEsp = !s.blockEsp));
      rows.add(new ToolScreen.Stepper("Range", "Loaded blocks only, up to 512 marks", () -> s.espRange, 8, 64, 4, 16, n -> s.espRange = n));
      rows.add(new ToolScreen.Swatch("Color", "Outline and tracer color", () -> s.espColor, n -> s.espColor = n));
      rows.add(new ToolScreen.Toggle("Ore colors", "Each ore, chest and spawner in its own color", () -> s.espOres, () -> s.espOres = !s.espOres));
      rows.add(new ToolScreen.Toggle("Fill", "See-through sides besides the outline", () -> s.espFill, () -> s.espFill = !s.espFill));
      rows.add(new ToolScreen.Toggle("Tracers", "Draw a line to each result", () -> s.espTracers, () -> s.espTracers = !s.espTracers));
      if (s == FieldTools.settings && s.blockEsp && !s.espBlocks.isEmpty()) {
         rows.add(new ToolScreen.Choice("Found", "Blocks marked right now, 512 at most", () -> String.valueOf(FieldTools.esp.marks.size()), null, null));
      }

      rows.add(new ToolScreen.Field("Find block", "Type a block name, then click Add", "block"));
      if (!this.blockQuery.isBlank()) {
         String filterText = this.blockQuery.replace(' ', '_');
         List<class_2960> matches = class_7923.field_41175
            .method_10235()
            .stream()
            .filter(idx -> (filterText.contains(":") ? idx.toString() : idx.method_12832()).contains(filterText))
            .filter(idx -> !s.espBlocks.contains(idx.toString()) && idx.toString().length() <= 40)
            .filter(idx -> !((class_2248)class_7923.field_41175.method_63535(idx)).method_9564().method_26215())
            .sorted(Comparator.<class_2960>comparingInt(idx -> idx.method_12832().length()).thenComparing(class_2960::toString))
            .limit(6L)
            .toList();

         for (class_2960 id : matches) {
            rows.add(new ToolScreen.Action(id.method_12832(), id.toString(), "Add", true, () -> {
               if (s.espBlocks.size() >= 64) {
                  message = "64 blocks selected";
               } else {
                  s.espBlocks.add(id.toString());
                  this.blockQuery = "";
                  this.cachedCats = null;
               }
            }));
         }

         if (matches.isEmpty()) {
            rows.add(new ToolScreen.Action("No new matches", "Try a different name", "", false, null));
         }
      }

      for (String id : s.espBlocks) {
         rows.add(new ToolScreen.Action(id.replace("minecraft:", ""), id, "Remove", false, () -> {
            s.espBlocks.remove(id);
            this.cachedCats = null;
         }));
      }

      return rows;
   }

   public void method_25420(class_332 context, int mouseX, int mouseY, float delta) {
      Theme.frame();
      float open = this.openAmount();
      if (this.field_22787.field_1687 != null && Ui.FROST > 0.0F && !Ui.lite) {
         this.method_57734(context);
      }

      float frost = 0.55F + 0.45F * Ui.FROST;
      context.method_25296(
         0,
         0,
         this.field_22789,
         this.field_22790,
         Ui.alpha(Ui.BG, (int)(180.0F * open * frost)),
         Ui.alpha(Ui.mix(Ui.BG, Ui.ACCENT_DEEP, 0.08F), (int)(216.0F * open * frost))
      );
      if (!Ui.lite) {
         double t = Motion.reduced ? 0.0 : System.nanoTime() / 1.0E9;
         int size = (int)(Math.max(this.field_22789, this.field_22790) * 1.15);
         int dx = (int)(Math.sin(t * 0.21) * size * 0.03);
         int dy = (int)(Math.cos(t * 0.17) * size * 0.02);
         context.method_25293(
            class_10799.field_56883,
            Ui.BLOOM,
            this.field_22789 - size * 6 / 10 + dx,
            -size * 45 / 100 + dy,
            0.0F,
            0.0F,
            size,
            size,
            512,
            512,
            512,
            512,
            Ui.alpha(Ui.mix(Ui.ACCENT, -1, 0.2F), (int)(200.0F * open))
         );
         context.method_25293(
            class_10799.field_56883,
            Ui.BLOOM,
            -size * 55 / 100 - dx,
            this.field_22790 - size * 30 / 100 - dy,
            0.0F,
            0.0F,
            size,
            size,
            512,
            512,
            512,
            512,
            Ui.alpha(Ui.ACCENT_DEEP, (int)(96.0F * open))
         );
      }
   }

   private float openAmount() {
      float in = Motion.easeOutCubic(Motion.progress(this.opened, 250));
      return this.closingAt == 0L ? in : in * (1.0F - Motion.easeInCubic(Motion.progress(this.closingAt, 180)));
   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
      this.g = context;
      if (this.shuttingAt != 0L) {
         this.mx = mouseX;
         this.my = mouseY;
         this.vw = this.field_22789;
         this.vh = this.field_22790;
         this.shutdownFrame();
      } else if (this.closingAt == 0L || !(Motion.progress(this.closingAt, 180) >= 1.0F)) {
         if (this.defaults == null) {
            this.defaults = this.collectDefaults();
         }

         this.k = Math.clamp(FieldTools.settings.palette.fontSize / 100.0F, 0.8F, 1.3F);
         this.k = Math.min(this.k, Math.max(0.8F, Math.min(this.field_22789 / 330.0F, this.field_22790 / 240.0F)));
         this.vw = Math.round(this.field_22789 / this.k);
         this.vh = Math.round(this.field_22790 / this.k);
         this.mx = Math.round(mouseX / this.k);
         this.my = Math.round(mouseY / this.k);
         this.hits.clear();
         this.popupHits.clear();
         this.viewport = null;
         this.sideArea = null;
         this.clipTop = 0;
         this.clipBottom = this.vh;
         this.hint = "";
         this.tipKey = "";
         this.tipText = "";
         this.focusList.clear();
         float open = this.openAmount();
         float turn = Motion.easeOutCubic(Motion.progress(this.switched, 260));
         int pad = this.pad();
         Matrix3x2fStack m = this.g.method_51448();
         m.pushMatrix();
         m.scale(this.k, this.k);
         float grow = Motion.reduced ? 1.0F : 0.965F + 0.035F * open;
         m.translate(this.vw / 2.0F, this.vh / 2.0F);
         m.scale(grow, grow);
         m.translate(-this.vw / 2.0F, -this.vh / 2.0F);
         Ui.opacity = open;
         int top = this.header(pad);
         Ui.opacity = open * turn;
         m.pushMatrix();
         m.translate(Motion.slide((1.0F - turn) * (workspace ? 18 : -18)), 0.0F);
         if (workspace) {
            this.workspace(pad, top);
         } else {
            this.panels(pad, top);
         }

         m.popMatrix();
         Ui.opacity = open;
         this.popups();
         this.tooltip();
         m.popMatrix();
         Ui.opacity = 1.0F;
         if (this.field_22787 != null) {
            Notifications.render(this.field_22787, this.g, this.field_22789, this.field_22790);
         }
      }
   }

   private void tip(String key, String text) {
      if (FieldTools.settings.hoverDescriptions && text != null && !text.isEmpty()) {
         this.tipKey = key;
         this.tipText = text;
      }
   }

   private void tooltip() {
      if (!this.tipKey.equals(this.lastTipKey)) {
         this.lastTipKey = this.tipKey;
         this.tipSince = System.nanoTime();
      }

      if (!this.tipKey.isEmpty() && this.dropRow == null && this.pickRow == null && this.held == null) {
         float wait = this.since(this.tipSince) - 0.45F;
         if (!(wait <= 0.0F)) {
            this.g.method_71048();
            Ui.tooltip(
               this.g, this.field_22793, this.tipText, this.mx, this.my, this.vw, this.vh, Motion.easeOutCubic(Math.min(1.0F, wait / Motion.seconds(120)))
            );
         }
      }
   }

   private int header(int pad) {
      class_327 tr = this.field_22793;
      Ui.glow(this.g, pad + 7, pad + 8, 30, Ui.alpha(Ui.ACCENT, 70));
      Ui.icon(this.g, "logo", pad, pad + 1, 14, Ui.ACCENT);
      Ui.text(this.g, tr, "Foundation Client", Ui.STRONG, pad + 20, pad + 4, Ui.TEXT);
      int bx = pad + 24 + Ui.width(tr, "Foundation Client", Ui.STRONG);
      Ui.panel(this.g, bx, pad + 2, 26, 12, 6, Ui.alpha(Ui.ACCENT, 34));
      Ui.centered(this.g, tr, "1.0", Ui.MONO, bx + 13, pad + 5, Ui.ACCENT_HI);
      if (!workspace) {
         return this.tools(pad, pad, bx + 34);
      } else {
         boolean compact = this.vh < 330;
         int y = pad + (compact ? 24 : 30);
         if (!compact) {
            Ui.text(this.g, tr, "AUTOBUILD WORKSPACE", Ui.MONO, pad, y, Ui.MUTED);
            y += 13;
         }

         Ui.title(this.g, tr, "AutoBuild", pad, y, Ui.TEXT);
         String label = "All modules";
         int w = Ui.width(tr, label, Ui.STRONG) + 28;
         int h = 18;
         int x = this.vw - pad - w;
         int py = y + 3;
         float hv = this.anim.to("back", this.in(x, py, w, h) ? 1.0F : 0.0F, 120);
         Ui.pill(this.g, x, py, w, h, false, hv, true);
         Ui.icon(this.g, "chevron", x + 7, py + 5, 8, Ui.mix(Ui.SUB, Ui.TEXT, hv));
         Ui.text(this.g, tr, label, Ui.STRONG, x + 18, py + 5, Ui.TEXT);
         this.hit(x, py, w, h, () -> this.page(false), null);
         y += 24;
         label = this.planLine();
         Ui.text(this.g, tr, Ui.fit(tr, label, this.vw - 2 * pad, Ui.BODY), Ui.BODY, pad, y, Ui.SUB);
         return y + (compact ? 15 : 20);
      }
   }

   private int tools(int pad, int y, int leftEdge) {
      class_327 tr = this.field_22793;
      if (this.cachedCats == null || ++this.catFrames >= 12) {
         this.cachedCats = this.categories();
         this.catFrames = 0;
      }

      int x = this.vw - pad;
      x = this.tool("hud", "HUD Editor", x, y, () -> this.field_22787.method_1507(new HudEditor(this)));
      x = this.tool("close", "Close all", x, y, FieldTools.settings.menuOpen.isEmpty() && this.query.isEmpty() ? null : () -> {
         FieldTools.settings.menuOpen.clear();
         this.query = "";
      });
      if (!FieldTools.settings.menuSpots.isEmpty()) {
         x = this.tool("reset", "Reset layout", x, y, () -> {
            FieldTools.settings.menuSpots.clear();
            message = "Every category is back in place";
         });
      }

      int chipsW = 0;

      for (ToolScreen.Filter f : ToolScreen.Filter.values()) {
         chipsW += Ui.width(tr, f.title, Ui.STRONG) + 14;
      }

      boolean roomForChips = x - chipsW - 8 - leftEdge >= 120;
      if (roomForChips) {
         int cx = x - chipsW - 2;
         int cy = y;
         x = cx - 8;
         Ui.panel(this.g, cx - 2, y, chipsW + 4, 16, 8, Ui.alpha(Ui.ELEVATED, 208));
         Ui.stroke(this.g, cx - 2, y, chipsW + 4, 16, 8, Ui.BORDER);
         int at = cx;
         int selX = cx;
         int selW = 0;

         for (ToolScreen.Filter f : ToolScreen.Filter.values()) {
            int fw = Ui.width(tr, f.title, Ui.STRONG) + 14;
            if (f == filter) {
               selX = at;
               selW = fw;
            }

            at += fw;
         }

         float sx = this.anim.to("chipX", selX, 160, selX);
         float sw = this.anim.to("chipW", selW, 160, selW);
         Ui.panel(this.g, Math.round(sx), y + 2, Math.round(sw), 12, 6, Ui.alpha(Ui.ACCENT, 64));
         Ui.stroke(this.g, Math.round(sx), y + 2, Math.round(sw), 12, 6, Ui.alpha(Ui.ACCENT, 96));
         at = cx;

         for (ToolScreen.Filter f : ToolScreen.Filter.values()) {
            int fw = Ui.width(tr, f.title, Ui.STRONG) + 14;
            boolean over = this.in(at, cy, fw, 16);
            float hv = this.anim.to("chip" + f, over ? 1.0F : 0.0F, 120);
            Ui.centered(this.g, tr, f.title, Ui.STRONG, at + fw / 2, cy + 4, f == filter ? Ui.TEXT : Ui.mix(Ui.SUB, Ui.TEXT, hv));
            this.hit(at, cy, fw, 16, () -> {
               filter = f;
               this.cachedCats = null;
            }, null);
            if (over) {
               this.tip("filter" + f, switch (f) {
                  case ALL -> "Every module";
                  case ENABLED -> "Only modules that are on";
                  case FAVORITES -> "Starred modules · click the star on a module";
                  case RECENT -> "Modules you used last";
               });
            }

            at += fw;
         }
      }

      boolean here = this.typing && this.typingFor.equals("search");
      float focus = this.anim.to("searchFocus", !here && this.query.isEmpty() ? 0.0F : 1.0F, 160);
      int room = x - leftEdge - 6;
      int w = Math.min(room, Math.round(130.0F + 70.0F * focus));
      int px = x - w;
      if (w >= 70) {
         float hv = this.anim.to("searchHover", this.in(px, y, w, 16) ? 1.0F : 0.0F, 120);
         Ui.panel(this.g, px, y, w, 16, 8, Ui.mix(Ui.alpha(Ui.ELEVATED, 208), Ui.ELEVATED, focus));
         Ui.stroke(this.g, px, y, w, 16, 8, Ui.mix(Ui.mix(Ui.BORDER, 822083583, hv), Ui.ACCENT, focus * 0.8F));
         if (focus > 0.0F) {
            Ui.glow(this.g, px + w / 2, y + 8, w, Ui.alpha(Ui.ACCENT, Math.round(22.0F * focus)));
         }

         Ui.icon(this.g, "search", px + 6, y + 4, 8, Ui.mix(Ui.SUB, Ui.ACCENT_HI, focus));
         String shown = this.query;

         while (!shown.isEmpty() && Ui.width(tr, shown, Ui.STRONG) > w - 36) {
            shown = shown.substring(1);
         }

         Ui.text(
            this.g,
            tr,
            shown.isEmpty() && !here ? Ui.fit(tr, w >= 150 ? "Search modules and settings" : "Search", w - 26, Ui.STRONG) : shown,
            Ui.STRONG,
            px + 18,
            y + 4,
            shown.isEmpty() ? Ui.MUTED : Ui.TEXT
         );
         if (here && System.nanoTime() / 500000000L % 2L == 0L) {
            Ui.fill(this.g, px + 19 + Ui.width(tr, shown, Ui.STRONG), y + 4, px + 20 + Ui.width(tr, shown, Ui.STRONG), y + 12, Ui.ACCENT_HI);
         }

         if (!this.query.isEmpty()) {
            boolean over = this.in(px + w - 18, y, 18, 16);
            Ui.panel(this.g, px + w - 15, y + 3, 10, 10, 5, over ? Ui.PILL_HOVER : 0);
            Ui.icon(this.g, "close", px + w - 14, y + 4, 8, over ? Ui.TEXT : Ui.SUB);
            this.hit(px + w - 18, y, 18, 16, () -> {
               this.query = "";
               this.cachedCats = null;
            }, null);
         }

         this.hit(px, y, w, 16, () -> {
            this.typing = true;
            this.typingFor = "search";
         }, null);
      }

      return y + 26;
   }

   private int tool(String iconName, String label, int right, int y, Runnable run) {
      int w = 18;
      int x = right - w;
      boolean over = this.in(x, y - 1, w, 18);
      float hv = this.anim.to("tool" + label, over && run != null ? 1.0F : 0.0F, 120);
      Ui.panel(this.g, x, y, w, 16, 8, run == null ? Ui.alpha(Ui.ELEVATED, 128) : Ui.mix(Ui.alpha(Ui.ELEVATED, 208), Ui.PILL_HOVER, hv));
      Ui.stroke(this.g, x, y, w, 16, 8, Ui.mix(Ui.BORDER, 822083583, hv));
      Ui.icon(this.g, iconName, x + 5, y + 4, 8, run == null ? Ui.MUTED : Ui.mix(Ui.SUB, Ui.TEXT, hv));
      if (run != null) {
         this.hit(x, y, w, 16, run, null);
      }

      if (over) {
         this.tip("tool" + label, label);
      }

      return x - 5;
   }

   private static void flip(Set<String> set, String name) {
      if (!set.remove(name)) {
         set.add(name);
      }
   }

   private String planLine() {
      Plan p = FieldTools.builder.plan();
      return p == null
         ? "Import a .litematic, .schem or .nbt file to begin."
         : p.source().getFileName()
            + "  ·  "
            + p.size()
            + "  ·  "
            + String.format("%,d", p.cells().size())
            + " blocks  ·  "
            + p.packing().boxes()
            + (p.packing().boxes() == 1 ? " box" : " boxes");
   }

   private int destructWidth() {
      return 26 + Math.max(Ui.width(this.field_22793, "Self Destruct", Ui.STRONG), Ui.width(this.field_22793, "Confirm exit", Ui.STRONG));
   }

   private int pad() {
      return this.vw < 520 ? 10 : 16;
   }

   private boolean overDestruct(double x, double y) {
      int pad = this.pad();
      return !workspace && x >= pad && x < pad + this.destructWidth() && y >= this.vh - pad - 16 && y < this.vh - pad + 1;
   }

   public void method_25393() {
      if (this.shuttingAt != 0L && this.since(this.shuttingAt) >= 0.9F) {
         super.method_25419();
      }

      if (this.closingAt != 0L && Motion.progress(this.closingAt, 180) >= 1.0F && this.field_22787 != null && this.field_22787.field_1755 == this) {
         super.method_25419();
      }
   }

   private void shutdownFrame() {
      float t = Math.min(1.0F, this.since(this.shuttingAt) / 0.9F);
      float pull = Math.max(0.0F, 1.0F - 2.0F * t);
      float burst = Math.max(0.0F, 2.0F * t - 1.0F);
      int x = this.field_22789 / 2;
      int y = this.field_22790 / 2;
      Ui.opacity = 1.0F - burst;
      Ui.glow(this.g, x, y, 72, Ui.alpha(Ui.ERROR, (int)(220.0F * (1.0F - pull))));

      for (int i = 0; i < 52; i++) {
         double angle = i * 2.39996 + t * 3.0F;
         double radius = (pull * pull + burst * (2.0F - burst)) * (18 + i * 37 % 93);
         int px = x + (int)(radius * Math.cos(angle));
         int py = y + (int)(radius * Math.sin(angle));
         Ui.fill(this.g, px, py, px + 2, py + 2, i % 3 == 0 ? Ui.ACCENT_HI : Ui.mix(Ui.ERROR, -1, 0.25F));
      }

      Ui.icon(this.g, "logo", x - 9, y - 9, 18, -1);
      Ui.opacity = 1.0F;
   }

   private void footer(int pad) {
      class_327 tr = this.field_22793;
      int fy = this.vh - pad - 12;
      boolean armed = this.armedAt != 0L && this.since(this.armedAt) < 3.0F;
      int edge = pad + this.destructWidth();
      boolean hover = this.overDestruct(this.mx, this.my);
      float hv = this.anim.to("destruct", hover ? 1.0F : 0.0F, 120);
      int tint = armed ? Ui.ERROR : Ui.mix(Ui.ERROR, -1, 0.35F);
      Ui.panel(this.g, pad, fy - 4, edge - pad, 17, 8, Ui.mix(Ui.alpha(Ui.ERROR, 28), Ui.alpha(Ui.ERROR, 64), hv));
      Ui.stroke(this.g, pad, fy - 4, edge - pad, 17, 8, Ui.alpha(tint, Math.round(110.0F + 120.0F * hv)));
      Ui.icon(this.g, "power", pad + 7, fy, 8, tint);
      Ui.text(this.g, tr, armed ? "Confirm exit" : "Self Destruct", Ui.STRONG, pad + 19, fy, tint);
      if (hover || armed) {
         this.hint = "Click twice to pause. Click Activate in the app to return.";
      }

      int color = Ui.MUTED;
      class_11719 font = Ui.MONO;
      String right;
      if (!message.isEmpty()) {
         right = message;
         color = -16262;
         font = Ui.BODY;
      } else if (FieldTools.digger.busy()) {
         right = "Auto Dig  " + FieldTools.digger.progressText();
         color = Ui.ACCENT_HI;
         font = Ui.BODY;
      } else if (FieldTools.builder.busy()) {
         right = "AutoBuild  " + FieldTools.builder.progressText();
         color = Ui.ACCENT_HI;
         font = Ui.BODY;
      } else if (!this.hint.isEmpty()) {
         right = this.hint;
         color = Ui.SUB;
         font = Ui.BODY;
      } else {
         right = "CLICK TO SWITCH  ·  RIGHT-CLICK FOR SETTINGS  ·  TYPE TO SEARCH  ·  ARROWS TO MOVE";
      }

      right = Ui.fit(tr, right, Math.max(1, this.vw - pad - edge - 8), font);
      Ui.text(this.g, tr, right, font, this.vw - pad - Ui.width(tr, right, font), fy, color);
   }

   private void unfold(String name) {
      Set<String> open = FieldTools.settings.menuOpen;
      FieldTools.settings.used(name);
      if (!open.remove(name)) {
         open.removeIf(o -> !o.startsWith("panel:") && Settings.panelOf(o).equals(Settings.panelOf(name)));
         open.add(name);
         this.follow = name;
         this.followAt = System.nanoTime();
      }
   }

   private static String nameOf(ToolScreen.Row r) {
      return switch (r) {
         case ToolScreen.Toggle o -> o.name();
         case ToolScreen.Stepper ox -> ox.name();
         case ToolScreen.Choice oxx -> oxx.name();
         case ToolScreen.Swatch oxxx -> oxxx.name();
         case ToolScreen.Action oxxxx -> oxxxx.name();
         case ToolScreen.Pills oxxxxx -> oxxxxx.name();
         case ToolScreen.Field oxxxxxx -> oxxxxxx.name();
         case ToolScreen.Multi oxxxxxxx -> oxxxxxxx.name();
         case ToolScreen.Bind oxxxxxxxx -> oxxxxxxxx.name();
         default -> throw new MatchException(null, null);
      };
   }

   private static String descOf(ToolScreen.Row r) {
      return switch (r) {
         case ToolScreen.Toggle o -> o.desc();
         case ToolScreen.Stepper ox -> ox.desc();
         case ToolScreen.Choice oxx -> oxx.desc();
         case ToolScreen.Swatch oxxx -> oxxx.desc();
         case ToolScreen.Action oxxxx -> oxxxx.desc();
         case ToolScreen.Pills oxxxxx -> oxxxxx.desc();
         case ToolScreen.Field oxxxxxx -> oxxxxxx.desc();
         case ToolScreen.Multi oxxxxxxx -> oxxxxxxx.desc();
         case ToolScreen.Bind oxxxxxxxx -> oxxxxxxxx.desc();
         default -> throw new MatchException(null, null);
      };
   }

   private static boolean matches(ToolScreen.Row r, String q) {
      if (nameOf(r).toLowerCase(Locale.ROOT).contains(q)) {
         return true;
      } else {
         if (r instanceof ToolScreen.Multi mu) {
            for (String o : mu.options()) {
               if (o.toLowerCase(Locale.ROOT).contains(q)) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   private boolean passes(ToolScreen.Category c) {
      return switch (filter) {
         case ALL -> true;
         case ENABLED -> c.active().getAsBoolean();
         case FAVORITES -> FieldTools.settings.menuFavorites.contains(c.name());
         case RECENT -> FieldTools.settings.menuRecent.contains(c.name());
      };
   }

   private List<ToolScreen.Category> contents(String panel) {
      ArrayList<ToolScreen.Category> all = new ArrayList<>();

      for (ToolScreen.Category c : this.cachedCats) {
         boolean here = panel.equals("Pinned") ? FieldTools.settings.menuPinned.contains(c.name()) : Settings.panelOf(c.name()).equals(panel);
         if (here && this.passes(c)) {
            all.add(this.trimmed(c));
         }
      }

      all.sort(Comparator.comparingInt(cx -> FieldTools.settings.menuFavorites.contains(cx.name()) ? 0 : 1));
      if (filter == ToolScreen.Filter.RECENT) {
         all.sort(Comparator.comparingInt(cx -> FieldTools.settings.menuRecent.indexOf(cx.name())));
      }

      String q = this.query.strip().toLowerCase(Locale.ROOT);
      if (q.isEmpty()) {
         return all;
      } else {
         ArrayList<ToolScreen.Category> found = new ArrayList<>();

         for (ToolScreen.Category cx : all) {
            if (!cx.name().toLowerCase(Locale.ROOT).contains(q)
               && !panel.toLowerCase(Locale.ROOT).contains(q)
               && !ABOUT.getOrDefault(cx.name(), "").toLowerCase(Locale.ROOT).contains(q)) {
               List<ToolScreen.Row> rows = cx.rows().stream().filter(r -> matches(r, q)).toList();
               if (!rows.isEmpty()) {
                  this.forced.add(cx.name());
                  found.add(new ToolScreen.Category(cx.name(), cx.icon(), cx.active(), rows));
               }
            } else {
               found.add(cx);
            }
         }

         return found;
      }
   }

   private ToolScreen.Category trimmed(ToolScreen.Category c) {
      if (this.master(c.name()) == null) {
         return c;
      } else {
         ArrayList<ToolScreen.Row> rows = new ArrayList<>(c.rows().subList(1, c.rows().size()));
         if (Modules.get(c.name()) != null) {
            rows.add(new ToolScreen.Bind("Keybind", "Key that switches " + c.name() + " on and off", c.name()));
         }

         return new ToolScreen.Category(c.name(), c.icon(), c.active(), rows);
      }
   }

   private float opened(ToolScreen.Category cat) {
      boolean open = this.forced.contains(cat.name()) || FieldTools.settings.menuOpen.contains(cat.name());
      return Motion.easeInOutQuint(this.anim.to("cat" + cat.name(), open ? 1.0F : 0.0F, 220, Ease.OUT_CUBIC, 0.0F));
   }

   private int bodyHeight(ToolScreen.Category cat, int w) {
      int h = 4;

      for (ToolScreen.Row r : cat.rows()) {
         h += this.lineHeight(r, w - 2);
      }

      return h;
   }

   static int[] share(int[] want, int room, int least) {
      int[] out = new int[want.length];
      ArrayList<Integer> left = new ArrayList<>();

      for (int i = 0; i < want.length; i++) {
         left.add(i);
      }

      left.sort(Comparator.comparingInt(ix -> want[ix]));

      for (int k = 0; k < left.size(); k++) {
         int i = left.get(k);
         out[i] = Math.max(least, Math.min(want[i], room / (left.size() - k)));
         room -= out[i];
      }

      return out;
   }

   private ToolScreen.Panel under(double x, double y) {
      for (int i = STACK.size() - 1; i >= 0; i--) {
         ToolScreen.Panel p = this.panels.get(STACK.get(i));
         if (p != null && p.includes(x, y)) {
            return p;
         }
      }

      return null;
   }

   private void panels(int pad, int top) {
      int bottom = this.vh - pad - 20;
      int avail = this.vw - 2 * pad;
      int least = (FieldTools.settings.menuCompact ? 146 : 200) * FieldTools.settings.menuWidth / 100;
      int most = (FieldTools.settings.menuCompact ? 170 : 230) * FieldTools.settings.menuWidth / 100;
      least = Math.min(least, avail);
      most = Math.max(least, most);
      boolean searching = !this.query.isBlank() || filter != ToolScreen.Filter.ALL;
      this.forced.clear();

      for (String name : Settings.PANELS) {
         this.panels.computeIfAbsent(name, ToolScreen.Panel::new).cats = this.contents(name);
      }

      if (!STACK.containsAll(Settings.PANELS)) {
         for (String n : Settings.PANELS) {
            if (!STACK.contains(n)) {
               STACK.addFirst(n);
            }
         }
      }

      int slots = Settings.PANELS.size() - (FieldTools.settings.menuPinned.isEmpty() ? 1 : 0);
      int cols = Math.clamp((long)((avail + 6) / (least + 6)), 1, slots);
      int w = Math.min(most, (avail - 6 * (cols - 1)) / cols);
      int left = (this.vw - cols * w - 6 * (cols - 1)) / 2;

      for (ToolScreen.Panel p : this.panels.values()) {
         p.w = w;
         boolean open = searching || FieldTools.settings.menuOpen.contains("panel:" + p.name);
         p.open = Motion.easeOutCubic(this.anim.to("panel" + p.name, open ? 1.0F : 0.0F, 220, 0.0F));
         int body = 4;

         for (ToolScreen.Category cat : p.cats) {
            body += p.direct() ? this.bodyHeight(cat, w) + (p.cats.size() > 1 ? 14 : 0) : 20 + Math.round(this.bodyHeight(cat, w) * this.opened(cat));
         }

         p.want = 22 + Math.round(body * p.open);
         p.max = body;
      }

      ArrayList<ToolScreen.Panel> all = new ArrayList<>(this.panels.values());
      ArrayList<ToolScreen.Panel> visible = new ArrayList<>();

      for (ToolScreen.Panel p : all) {
         if (!p.cats.isEmpty()) {
            visible.add(p);
         } else {
            p.x = p.y = 0;
            p.h = 22;
         }
      }

      for (int c = 0; c < cols; c++) {
         ArrayList<ToolScreen.Panel> column = new ArrayList<>();

         for (int i = c; i < visible.size(); i += cols) {
            column.add(visible.get(i));
         }

         int[] heights = share(
            column.stream().mapToInt(px -> FieldTools.settings.menuSpots.containsKey(px.name) ? 22 : px.want).toArray(),
            bottom - top - 6 * (column.size() - 1),
            22
         );
         int y = top;

         for (int k = 0; k < heights.length; k++) {
            ToolScreen.Panel px = column.get(k);
            px.x = left + c * (w + 6);
            px.y = y;
            px.h = heights[k];
            y += heights[k] + 6;
         }
      }

      FieldTools.settings.menuSpots.forEach((name, at) -> {
         ToolScreen.Panel px = this.panels.get(name);
         if (px != null) {
            px.x = Math.clamp((long)Math.round(at[0] / 10000.0F * this.vw), 2, Math.max(2, this.vw - w - 2));
            int y = Math.clamp((long)Math.round(at[1] / 10000.0F * this.vh), top, Math.max(top, bottom - 22));
            px.y = Math.max(top, Math.min(y, bottom - Math.min(px.want, 170)));
            px.h = Math.min(px.want, bottom - px.y);
         }
      });
      int realX = this.mx;
      int realY = this.my;
      ToolScreen.Panel above = this.moved ? this.held : this.under(this.mx, this.my);
      float base = Ui.opacity;
      Matrix3x2fStack m = this.g.method_51448();

      for (String name : STACK) {
         ToolScreen.Panel px = this.panels.get(name);
         if (px != null && !px.cats.isEmpty()) {
            if (px != above || this.moved || this.dropRow != null || this.pickRow != null) {
               this.mx = this.my = -9999;
            }

            int from = this.hits.size();
            float enter = Motion.easeOutCubic((this.since(this.opened) - Motion.seconds(35) * Settings.PANELS.indexOf(name)) / Motion.seconds(250));
            Ui.opacity = base * enter;
            m.pushMatrix();
            m.translate(0.0F, Motion.slide((1.0F - enter) * 12.0F));
            this.draw(px);
            m.popMatrix();
            this.mx = realX;
            this.my = realY;
            List<ToolScreen.Hit> mine = this.hits.subList(from, this.hits.size());
            px.hits = new ArrayList<>(mine);
            mine.clear();
         } else if (px != null) {
            px.hits = List.of();
         }
      }

      Ui.opacity = base;
      this.clipTop = 0;
      this.clipBottom = this.vh;

      for (int i = STACK.size() - 1; i >= 0; i--) {
         ToolScreen.Panel px = this.panels.get(STACK.get(i));
         if (px != null && !px.cats.isEmpty()) {
            this.hits.addAll(px.hits);
            this.hits.add(new ToolScreen.Hit(px.x, px.y, px.w, px.h, NOTHING, NOTHING));
         }
      }

      if (searching && this.panels.values().stream().allMatch(px -> px.cats.isEmpty())) {
         String var10000;
         if (!this.query.isBlank()) {
            var10000 = "Nothing found for \"" + this.query.strip() + "\"";
         } else {
            switch (filter) {
               case ENABLED:
                  var10000 = "No module is on";
                  break;
               case FAVORITES:
                  var10000 = "No favorites yet · click the star on a module";
                  break;
               case RECENT:
                  var10000 = "Nothing used yet";
                  break;
               default:
                  var10000 = "";
            }
         }

         String what = var10000;
         Ui.icon(this.g, "search", this.vw / 2 - 8, top + 22, 16, Ui.MUTED);
         Ui.centered(this.g, this.field_22793, what, Ui.BODY, this.vw / 2, top + 44, Ui.SUB);
      }

      this.footer(pad);
   }

   private void draw(ToolScreen.Panel p) {
      class_327 tr = this.field_22793;
      int x = p.x;
      int y = p.y;
      int w = p.w;
      int h = p.h;
      int r = Math.max(4, Ui.RADIUS);
      boolean hover = this.in(x, y, w, 22);
      boolean drag = this.held == p && this.moved;
      float hv = this.anim.to("title" + p.name, !hover && !drag ? 0.0F : 1.0F, 120);
      float surface = Math.clamp(Ui.SURFACE * FieldTools.settings.menuOpacity / 100.0F, 0.35F, 1.0F);
      if (drag) {
         Ui.shadow(this.g, x, y + 4, w, h, 16, 0.7F * Ui.SHADOW);
      }

      Ui.glass(this.g, x, y, w, h, r, surface, true);
      if (drag) {
         Ui.stroke(this.g, x, y, w, h, r, Ui.alpha(Ui.ACCENT, 160));
      }

      if (hv > 0.0F) {
         Ui.panel(this.g, x + 2, y + 2, w - 4, 18, r - 2, Ui.alpha(-1, (int)(12.0F * hv)));
      }

      long on = p.cats.stream().filter(c -> c.active().getAsBoolean()).count();
      Ui.panel(this.g, x + 6, y + 4, 14, 14, 4, Ui.alpha(Ui.ACCENT, 38));
      Ui.icon(this.g, PANEL_ICONS.getOrDefault(p.name, "settings"), x + 9, y + 7, 8, Ui.mix(Ui.ACCENT_HI, -1, hv * 0.4F));
      Ui.text(this.g, tr, p.name, Ui.STRONG, x + 25, y + 7, Ui.mix(Ui.SUB, Ui.TEXT, Math.max(hv, Math.max(p.open, 0.6F))));
      int at = x + 30 + Ui.width(tr, p.name, Ui.STRONG);
      if (p.name.equals("Configs") && !loaded.isEmpty()) {
         Ui.text(this.g, tr, Ui.fit(tr, loaded, x + w - 24 - at, Ui.MONO), Ui.MONO, at, y + 8, Ui.SUB);
      } else if (on > 0L) {
         String n = String.valueOf(on);
         int cw = Math.max(14, Ui.width(tr, n, Ui.MONO) + 8);
         Ui.panel(this.g, at - 2, y + 6, cw, 10, 5, Ui.alpha(Ui.ENABLED, 64));
         Ui.centered(this.g, tr, n, Ui.MONO, at - 2 + cw / 2, y + 8, Ui.mix(Ui.ENABLED, -1, 0.55F));
      }

      Ui.chevron(this.g, x + w - 12, y + 11, 8, (p.open - 1.0F) * 0.5F, Ui.mix(Ui.SUB, Ui.TEXT, hv));
      if (hover) {
         this.hint = p.name.equals("Pinned")
            ? "Your pinned modules · drag to move"
            : (p.open > 0.5F ? "Click to collapse · drag to move" : "Click to expand · drag to move");
      }

      int bodyTop = y + 22;
      int room = h - 22;
      float full = p.max;
      p.max = Math.max(0.0F, full - room);
      if (!(p.open <= 0.01F) && room > 2) {
         Ui.hgrad(this.g, x + 8, bodyTop - 1, (w - 16) / 2, 1, Ui.alpha(Ui.ACCENT, 0), Ui.alpha(Ui.ACCENT, Math.round(90.0F * p.open)));
         Ui.hgrad(this.g, x + 8 + (w - 16) / 2, bodyTop - 1, w - 16 - (w - 16) / 2, 1, Ui.alpha(Ui.ACCENT, Math.round(90.0F * p.open)), Ui.alpha(Ui.ACCENT, 0));
         int rowAt = 0;
         if (this.since(this.followAt) < 0.45F) {
            for (ToolScreen.Category cat : p.cats) {
               int ch = 20 + (p.direct() ? 0 : Math.round(this.bodyHeight(cat, w) * this.opened(cat)));
               if (cat.name().equals(this.follow) && rowAt + ch > p.goal + room) {
                  p.goal = Math.min(rowAt, rowAt + ch - room + 4);
               }

               if (cat.name().equals(this.follow) && rowAt < p.goal) {
                  p.goal = rowAt;
               }

               rowAt += ch;
            }
         }

         p.goal = Math.clamp(p.goal, 0.0F, p.max);
         p.at = this.anim.to("scroll" + p.name, p.goal, 180, p.goal);
         if (Math.abs(p.goal - p.at) < 0.5F) {
            p.at = p.goal;
         }

         this.clipTop = bodyTop;
         this.clipBottom = y + h - 2;
         this.g.method_44379(x, this.clipTop, x + w, Math.max(this.clipTop, this.clipBottom));
         float base = Ui.opacity;
         Ui.opacity = base * p.open;
         int ry = bodyTop + 2 - Math.round(p.at);

         for (ToolScreen.Category cat : p.cats) {
            if (p.direct()) {
               if (p.cats.size() > 1) {
                  Ui.text(this.g, tr, cat.name().toUpperCase(Locale.ROOT), Ui.MONO, x + 12, ry + 4, Ui.MUTED);
                  ry += 14;
               }

               this.rows(cat, x, ry, w);
               ry += this.bodyHeight(cat, w);
            } else {
               float open = this.opened(cat);
               this.module(cat, x, ry, w, open);
               ry += 20 + Math.round(this.bodyHeight(cat, w) * open);
            }
         }

         if (p.max > 0.0F) {
            boolean overBar = this.in(x + w - 6, bodyTop, 6, room);
            float bh = this.anim.to("bar" + p.name, !overBar && this.scrolling != p ? 0.0F : 1.0F, 120);
            Ui.scrollbar(this.g, x + w - 3, bodyTop + 1, room - 4, p.at, p.max, room, Math.round(full), bh);
            if (overBar) {
               this.hit(x + w - 6, bodyTop, 6, room, () -> {
                  this.scrolling = p;
                  this.scrollTo(p, this.my);
               }, null);
            }
         }

         Ui.opacity = base;
         this.g.method_44380();
         this.clipTop = 0;
         this.clipBottom = this.vh;
      } else {
         p.at = p.goal = 0.0F;
      }
   }

   private void scrollTo(ToolScreen.Panel p, double y) {
      int room = p.h - 22;
      float t = (float)Math.clamp((y - p.y - 22.0) / Math.max(1, room), 0.0, 1.0);
      p.goal = t * p.max;
      this.anim.set("scroll" + p.name, p.goal);
   }

   private void module(ToolScreen.Category cat, int x, int y, int w, float open) {
      class_327 tr = this.field_22793;
      String name = cat.name();
      boolean visible = y + 20 > this.clipTop && y < this.clipBottom;
      boolean hover = visible && this.in(x + 3, y, w - 6, 20) && this.my >= this.clipTop && this.my < this.clipBottom;
      if (visible) {
         this.focusList.add(name);
      }

      boolean focus = this.keyboardFocus && name.equals(this.focused);
      float hv = this.anim.to("line" + name, !hover && !focus ? 0.0F : 1.0F, 120);
      float on = this.anim.to("active" + name, cat.active().getAsBoolean() ? 1.0F : 0.0F, 180);
      float press = this.anim.to("press" + name, 0.0F, 90);
      if (visible) {
         Matrix3x2fStack m = this.g.method_51448();
         m.pushMatrix();
         if (press > 0.0F) {
            m.translate(x + w / 2.0F, y + 10.0F);
            m.scale(1.0F - 0.02F * press, 1.0F - 0.04F * press);
            m.translate(-(x + w / 2.0F), -(y + 10.0F));
         }

         if (open > 0.0F || hv > 0.0F || on > 0.0F) {
            Ui.panel(
               this.g,
               x + 3,
               y + 1,
               w - 6,
               18,
               6,
               Ui.mix(Ui.alpha(-1, (int)(9.0F * open + 12.0F * hv)), Ui.alpha(Ui.ENABLED, (int)(26.0F + 14.0F * hv)), on * 0.8F)
            );
         }

         if (focus) {
            Ui.stroke(this.g, x + 3, y + 1, w - 6, 18, 6, Ui.alpha(Ui.ACCENT, 176));
         }

         if (on > 0.0F) {
            Ui.panel(this.g, x + 4, y + 5 + Math.round(5.0F * (1.0F - on)), 2, Math.max(1, Math.round(10.0F * on)), 1, Ui.ENABLED);
         }

         int right = x + w - 8;
         Runnable master = this.master(name);
         boolean settingsAvailable = !cat.rows().isEmpty();
         int nameX = x + 12;
         if (settingsAvailable) {
            boolean overChev = hover && this.in(x + 5, y, 15, 20);
            Ui.chevron(this.g, x + 13, y + 10, 7, (open - 1.0F) * 0.5F, Ui.mix(Ui.MUTED, Ui.TEXT, Math.max(open, overChev ? 1.0F : hv * 0.6F)));
            this.hit(x + 5, y, 15, 20, () -> this.unfold(name), () -> this.unfold(name));
            if (overChev) {
               this.tip("chev" + name, open > 0.5F ? "Hide settings" : "Show settings");
            }

            nameX = x + 21;
         }

         if (master != null) {
            right -= 22;
            Ui.toggle(this.g, right, y + 4, on, hv);
            Runnable flip = this.flipper(name, master);
            this.hit(right - 3, y, 27, 20, flip, () -> this.unfold(name));
            right -= 5;
         }

         boolean fav = FieldTools.settings.menuFavorites.contains(name);
         boolean pinned = FieldTools.settings.menuPinned.contains(name);
         String key = FieldTools.settings.keybindLabels ? Modules.keyLabel(name) : "";
         if (!key.isEmpty()) {
            int kw = Ui.width(tr, key, Ui.MONO) + 8;
            right -= kw;
            Ui.panel(this.g, right, y + 5, kw, 10, 4, Ui.alpha(Ui.ELEVATED, 224));
            Ui.stroke(this.g, right, y + 5, kw, 10, 4, Ui.BORDER);
            Ui.centered(this.g, tr, key, Ui.MONO, right + kw / 2, y + 7, Ui.SUB);
            right -= 4;
         }

         if (fav || hover) {
            boolean overStar = hover && this.in(right - 11, y + 3, 12, 14);
            Ui.icon(this.g, fav ? "star_fill" : "star", right - 10, y + 6, 8, fav ? -16262 : (overStar ? Ui.TEXT : Ui.MUTED));
            this.hit(right - 12, y + 2, 13, 16, () -> {
               flip(FieldTools.settings.menuFavorites, name);
               this.cachedCats = null;
            }, null);
            if (overStar) {
               this.tip("star" + name, fav ? "Remove from favorites" : "Add to favorites");
            }
         }

         right -= 13;
         if (pinned || hover) {
            boolean overPin = hover && this.in(right - 11, y + 3, 12, 14);
            Ui.icon(this.g, "pinned", right - 10, y + 6, 8, pinned ? Ui.ACCENT_HI : (overPin ? Ui.TEXT : Ui.MUTED));
            this.hit(right - 12, y + 2, 13, 16, () -> flip(FieldTools.settings.menuPinned, name), null);
            if (overPin) {
               this.tip("pin" + name, pinned ? "Unpin" : "Pin to a panel of its own");
            }
         }

         right -= 13;
         boolean usable = master != null || settingsAvailable;
         int textColor = Ui.mix(Ui.mix(Ui.SUB, Ui.TEXT, Math.max(hv, open)), -1, on);
         String shown = Ui.fit(tr, name, right - nameX - 2, Ui.STRONG);
         Ui.highlighted(this.g, tr, shown, this.query.strip().toLowerCase(Locale.ROOT), Ui.STRONG, nameX, y + 6, textColor, Ui.ACCENT);
         if (hover && !this.in(right, y, x + w - right, 20) && !this.in(x + 5, y, 15, 20)) {
            this.hint = (master != null ? "Click to switch · right-click for settings" : "Click for settings") + " · star to favorite";
            this.tip("module" + name, ABOUT.getOrDefault(name, this.about(name)));
         }

         Runnable left = master != null ? this.flipper(name, master) : () -> this.unfold(name);
         if (usable) {
            this.hit(x + 3, y, w - 6, 20, () -> {
               this.anim.set("press" + name, 1.0F);
               left.run();
            }, () -> this.unfold(name));
         }

         m.popMatrix();
      }

      if (!(open <= 0.01F)) {
         int top = y + 20;
         int height = Math.round(this.bodyHeight(cat, w) * open);
         if (top <= this.clipBottom && top + height >= this.clipTop) {
            int savedTop = this.clipTop;
            int savedBottom = this.clipBottom;
            this.clipTop = Math.max(this.clipTop, top);
            this.clipBottom = Math.min(this.clipBottom, top + height);
            this.g.method_44379(x, this.clipTop, x + w, Math.max(this.clipTop, this.clipBottom));
            Ui.panel(this.g, x + 4, top, w - 8, height - 2, 6, Ui.alpha(Ui.BG, 70));
            Ui.stroke(this.g, x + 4, top, w - 8, height - 2, 6, Ui.alpha(-1, 8));
            float base = Ui.opacity;
            Ui.opacity = base * open;
            Matrix3x2fStack mt = this.g.method_51448();
            mt.pushMatrix();
            mt.translate(0.0F, Motion.slide(-6.0F * (1.0F - open)));
            this.rows(cat, x, top, w);
            mt.popMatrix();
            Ui.opacity = base;
            this.g.method_44380();
            this.clipTop = savedTop;
            this.clipBottom = savedBottom;
         }
      }
   }

   private Runnable flipper(String name, Runnable master) {
      return () -> {
         master.run();
         FieldTools.settings.used(name);
         this.cachedCats = null;
      };
   }

   private Runnable master(String name) {
      if (!SWITCHED.contains(name)) {
         return null;
      } else {
         for (ToolScreen.Category c : this.cachedCats) {
            if (c.name().equals(name)) {
               return c.rows().getFirst() instanceof ToolScreen.Toggle first ? first.flip() : null;
            }
         }

         return null;
      }
   }

   private String about(String name) {
      for (ToolScreen.Category c : this.cachedCats) {
         if (c.name().equals(name) && c.rows().getFirst() instanceof ToolScreen.Toggle first) {
            return first.desc();
         }
      }

      return "";
   }

   private void rows(ToolScreen.Category cat, int x, int y, int w) {
      int ry = y + 1;
      int k = 0;

      for (ToolScreen.Row r : cat.rows()) {
         int rh = this.lineHeight(r, w - 2);
         this.row(r, cat.name(), cat.name() + ":" + (this.query.isBlank() ? String.valueOf(k++) : nameOf(r)), x + 1, ry, w - 2, rh, rh == 28);
         ry += rh;
      }
   }

   private int controlWidth(ToolScreen.Row r, int w) {
      class_327 tr = this.field_22793;

      return switch (r) {
         case ToolScreen.Toggle o -> 22;
         case ToolScreen.Swatch ox -> 21 + Ui.width(tr, "000000", Ui.MONO);
         case ToolScreen.Stepper oxx -> slides(oxx)
            ? Math.min(Math.max(80, w / 2), 120)
            : Math.max(64, Ui.width(tr, String.valueOf(oxx.get().getAsInt()), Ui.STRONG) + 36);
         case ToolScreen.Choice oxxx -> {
            int widestOption = Ui.width(tr, oxxx.get().get(), Ui.STRONG);
            if (oxxx.options() != null) {
               for (String s : oxxx.options()) {
                  widestOption = Math.max(widestOption, Ui.width(tr, s, Ui.STRONG));
               }
            }

            yield this.widest.merge(oxxx.name() + oxxx.desc().length(), Math.min(widestOption, w / 2) + 26, Math::max);
         }
         case ToolScreen.Action oxxxx -> Ui.width(tr, oxxxx.label(), Ui.STRONG) + 20;
         case ToolScreen.Field oxxxxx -> 84;
         case ToolScreen.Pills oxxxxxx -> oxxxxxx.pills().stream().mapToInt(p -> Ui.width(tr, p.label(), Ui.STRONG) + 22).sum();
         case ToolScreen.Multi oxxxxxxx -> 70;
         case ToolScreen.Bind oxxxxxxxx -> Math.max(52, Ui.width(tr, this.bindLabel(oxxxxxxxx.module()), Ui.STRONG) + 20);
         default -> throw new MatchException(null, null);
      };
   }

   private int lineHeight(ToolScreen.Row r, int w) {
      return Ui.width(this.field_22793, nameOf(r), Ui.STRONG) + this.controlWidth(r, w) + 34 > w ? 34 : (FieldTools.settings.menuCompact ? 20 : 28);
   }

   private static boolean slides(ToolScreen.Stepper s) {
      return s.max() - s.min() <= 1000;
   }

   private String bindLabel(String module) {
      if (this.binding.equals(module)) {
         return "Press a key";
      } else {
         String key = Modules.keyLabel(module);
         return key.isEmpty() ? "None" : key;
      }
   }

   private void row(ToolScreen.Row r, String cat, String key, int x, int y, int w, int h, boolean described) {
      if (y <= this.clipBottom && y + h >= this.clipTop) {
         class_327 tr = this.field_22793;
         int firstHit = this.hits.size();
         boolean hover = this.in(x, y, w, h) && this.my >= this.clipTop && this.my < this.clipBottom;
         boolean wholeRow = r instanceof ToolScreen.Toggle
            || r instanceof ToolScreen.Swatch
            || r instanceof ToolScreen.Choice ch && ch.next() != null
            || r instanceof ToolScreen.Multi;
         float hv = this.anim.to("h" + key, hover ? 1.0F : 0.0F, 120);
         if (hv > 0.0F) {
            Ui.panel(this.g, x + 5, y + 1, w - 10, h - 2, 6, Ui.alpha(-1, (int)((wholeRow ? 12 : 6) * hv)));
         }

         boolean stacked = !described && h > 30;
         int right = x + w - 10;
         int cy = stacked ? y + h - 11 : y + h / 2;
         String name = nameOf(r);
         String desc = descOf(r);
         String q = this.query.strip().toLowerCase(Locale.ROOT);
         int control;
         switch (r) {
            case ToolScreen.Toggle t: {
               control = 22;
               float onx = this.anim.to("t" + key, t.get().getAsBoolean() ? 1.0F : 0.0F, 180);
               if (onx > 0.0F) {
                  Ui.glow(this.g, right - 11, cy, 30, Ui.alpha(Ui.ENABLED, (int)(50.0F * onx)));
               }

               Ui.toggle(this.g, right - 22, cy - 6, onx, hv);
               this.hit(x, y, w, h, t.flip(), t.flip());
               break;
               }
            case ToolScreen.Stepper s: {
               int value = s.get().getAsInt();
               String text = String.valueOf(value);
               boolean entering = this.typing && this.typingFor.equals("num") && this.numKey.equals(key);
               control = this.controlWidth(s, w);
               int pxx = right - control;
               int pyx = cy - 8;
               if (slides(s)) {
                  int boxW = Math.max(26, Ui.width(tr, entering ? this.numText + "_" : text, Ui.STRONG) + 10);
                  int sw = control - boxW - 6;
                  float tx = (float)(value - s.min()) / Math.max(1, s.max() - s.min());
                  float shown = this.anim.to("sl" + key, tx, 110, tx);
                  boolean active = this.slider != null && this.sliderKey.equals(key);
                  float grab = this.anim.to("grab" + key, !active && !this.in(pxx - 2, pyx, sw + 4, 16) ? 0.0F : 1.0F, 120);
                  Ui.slider(this.g, pxx, cy - 2, sw, shown, grab);
                  this.hit(pxx - 4, pyx, sw + 8, 16, () -> {
                     this.sliderKey = key;
                     this.slider = u -> {
                        double fx = Math.clamp((u - pxx) / Math.max(1, sw - 1), 0.0, 1.0);
                        int raw = s.min() + (int)Math.round(fx * (s.max() - s.min()) / s.step()) * s.step();
                        s.set().accept(Math.clamp((long)raw, s.min(), s.max()));
                     };
                     this.slider.accept(this.mx);
                  }, () -> this.numberEntry(key, s));
                  this.valueBox(
                     tr,
                     pxx + control - boxW,
                     pyx + 1,
                     boxW,
                     14,
                     entering ? this.numText : text,
                     entering,
                     this.in(pxx + control - boxW, pyx, boxW, 16),
                     key,
                     s
                  );
               } else {
                  int half = control / 2;
                  boolean hl = this.in(pxx, pyx, 14, 16);
                  boolean hr = this.in(pxx + control - 14, pyx, 14, 16);
                  Ui.panel(this.g, pxx, pyx, control, 16, 8, Ui.PILL);
                  Ui.stroke(this.g, pxx, pyx, control, 16, 8, Ui.BORDER);
                  float l = this.anim.to("l" + key, hl && value > s.min() ? 1.0F : 0.0F, 120);
                  float rr = this.anim.to("r" + key, hr && value < s.max() ? 1.0F : 0.0F, 120);
                  if (l > 0.0F) {
                     Ui.panel(this.g, pxx + 1, pyx + 1, 14, 14, 7, Ui.alpha(-1, (int)(26.0F * l)));
                  }

                  if (rr > 0.0F) {
                     Ui.panel(this.g, pxx + control - 15, pyx + 1, 14, 14, 7, Ui.alpha(-1, (int)(26.0F * rr)));
                  }

                  Ui.icon(this.g, "minus", pxx + 4, pyx + 4, 8, value > s.min() ? Ui.ACCENT_HI : Ui.MUTED);
                  Ui.icon(this.g, "plus", pxx + control - 12, pyx + 4, 8, value < s.max() ? Ui.ACCENT_HI : Ui.MUTED);
                  String shown = entering ? this.numText : text;
                  Ui.centered(this.g, tr, shown, Ui.STRONG, pxx + half, pyx + 4, entering ? Ui.ACCENT_HI : Ui.TEXT);
                  if (entering && System.nanoTime() / 500000000L % 2L == 0L) {
                     int cx = pxx + half + Ui.width(tr, shown, Ui.STRONG) / 2 + 1;
                     Ui.fill(this.g, cx, pyx + 4, cx + 1, pyx + 12, Ui.ACCENT_HI);
                  }

                  this.hit(pxx, pyx, 14, 16, () -> s.set().accept(Math.max(s.min(), value - this.amount(s))), null);
                  this.hit(pxx + control - 14, pyx, 14, 16, () -> s.set().accept(Math.min(s.max(), value + this.amount(s))), null);
                  this.hit(pxx + 14, pyx, control - 28, 16, () -> this.numberEntry(key, s), null);
                  if (this.in(pxx + 14, pyx, control - 28, 16)) {
                     this.tip("num" + key, "Click to type a number");
                  }
               }
               break;
               }
            case ToolScreen.Choice c: {
               String valuex = c.get().get();
               boolean drop = c.options() != null && c.pick() != null;
               boolean isOpen = this.dropRow == r || this.dropKey.equals(key) && this.dropRow != null;
               String textx = Ui.fit(tr, valuex, stacked ? w - 50 : Math.max(w / 2 - 26, w - 58 - Ui.width(tr, name, Ui.STRONG)), Ui.STRONG);
               control = Ui.width(tr, textx, Ui.STRONG) + (drop ? 26 : 24);
               if (drop) {
                  control = Math.max(control, Math.min(this.controlWidth(c, w), w - 30));
               }

               int pxxx = right - control;
               int pyxx = cy - 8;
               boolean active = c.next() != null || drop;
               float bh = this.anim.to("cb" + key, !this.in(pxxx, pyxx, control, 16) && !isOpen ? 0.0F : 1.0F, 120);
               Ui.pill(this.g, pxxx, pyxx, control, 16, false, Math.max(bh, hv * 0.5F), active);
               if (isOpen) {
                  Ui.stroke(this.g, pxxx, pyxx, control, 16, 8, Ui.alpha(Ui.ACCENT, 144));
               }

               Ui.text(this.g, tr, textx, Ui.STRONG, pxxx + 9, pyxx + 4, active ? Ui.TEXT : Ui.MUTED);
               if (drop) {
                  float turn = this.anim.to("dd" + key, isOpen ? 1.0F : 0.0F, 160);
                  Ui.chevron(this.g, pxxx + control - 10, cy, 7, turn, Ui.mix(Ui.SUB, Ui.ACCENT_HI, turn));
                  int ay = pyxx + 18;
                  int aw = Math.max(control, 90);
                  this.hit(x, y, w, h, () -> this.openDropdown(r, key, pxxx, ay, aw), c.prev() == null ? null : c.prev());
               } else if (c.next() != null) {
                  Ui.icon(this.g, "chevron", pxxx + control - 13, pyxx + 4, 8, Ui.SUB);
                  this.hit(x, y, w, h, c.next(), c.prev());
               }
               break;
               }
            case ToolScreen.Swatch sx: {
               control = this.controlWidth(sx, w);
               int color = sx.get().getAsInt();
               int pxxxx = right - control;
               int pyxxx = cy - 7;
               boolean isOpenx = this.pickRow == r || this.pickKey.equals(key) && this.pickRow != null;
               Ui.glow(this.g, pxxxx + 8, cy, 30, Ui.alpha(color, (int)(30.0F + 50.0F * hv)));
               Ui.panel(this.g, pxxxx, pyxxx, 16, 14, 5, 0xFF000000 | color);
               if (color >>> 24 < 255) {
                  Ui.panel(this.g, pxxxx, pyxxx, 16, 14, 5, Ui.alpha(-1, 48));
                  Ui.panel(this.g, pxxxx, pyxxx, 16, 14, 5, color);
               }

               Ui.stroke(this.g, pxxxx, pyxxx, 16, 14, 5, isOpenx ? Ui.ACCENT : Ui.mix(872415231, -1996488705, hv));
               Ui.text(this.g, tr, String.format("%06X", color & 16777215), Ui.MONO, pxxxx + 21, pyxxx + 4, Ui.MUTED);
               int ox = pxxxx - 60;
               int oy = pyxxx + 16;
               this.hit(x, y, w, h, () -> this.openPicker(r, key, ox, oy), () -> sx.set().accept(cycle(sx.get().getAsInt(), 1)));
               break;
               }
            case ToolScreen.Action a: {
               control = Ui.width(tr, a.label(), Ui.STRONG) + 20;
               int px = right - control;
               int py = cy - 8;
               float on = this.anim.to("a" + key, this.in(px, py, control, 16) ? 1.0F : 0.0F, 120);
               Ui.pill(this.g, px, py, control, 16, a.primary(), on, a.run() != null);
               Ui.text(this.g, tr, a.label(), Ui.STRONG, px + 10, py + 4, a.run() == null ? Ui.MUTED : (a.primary() ? Ui.on(Ui.ACCENT) : Ui.TEXT));
               if (a.run() != null) {
                  this.hit(px, py, control, 16, a.run(), null);
               }
               break;
               }
            case ToolScreen.Field f: {
               control = stacked ? w - 22 : Math.min(140, Math.max(w / 2, w - 30 - Ui.width(tr, name, Ui.STRONG)));
               int px = right - control;
               int py = cy - 8;
               boolean here = this.typing && this.typingFor.equals(f.id());
               float fo = this.anim.to("f" + key, here ? 1.0F : 0.0F, 120);
               Ui.panel(this.g, px, py, control, 16, 8, Ui.mix(Ui.PILL, Ui.mix(Ui.PILL, Ui.BG, 0.4F), fo));
               Ui.stroke(this.g, px, py, control, 16, 8, Ui.mix(this.in(px, py, control, 16) ? 822083583 : Ui.BORDER, Ui.ACCENT, fo));
               boolean caret = here && System.nanoTime() / 500000000L % 2L == 0L;
               String var97 = f.id();

               String shownx = switch (var97) {
                  case "block" -> this.blockQuery;
                  case "waypoint" -> this.wayName;
                  case "theme" -> this.themeName;
                  case "caSeed" -> FieldTools.settings.caSeed;
                  case "pbTp" -> FieldTools.settings.pbTpCommand;
                  case "pbMenu" -> FieldTools.settings.pbMenuItem;
                  default -> this.presetName;
               };

               while (!shownx.isEmpty() && Ui.width(tr, shownx, Ui.STRONG) > control - 18) {
                  shownx = shownx.substring(1);
               }

               Ui.text(this.g, tr, shownx.isEmpty() && !here ? "Click to type" : shownx, Ui.STRONG, px + 8, py + 4, shownx.isEmpty() ? Ui.MUTED : Ui.TEXT);
               if (caret) {
                  Ui.fill(this.g, px + 9 + Ui.width(tr, shownx, Ui.STRONG), py + 4, px + 10 + Ui.width(tr, shownx, Ui.STRONG), py + 12, Ui.ACCENT_HI);
               }

               this.hit(x, y, w, h, () -> {
                  this.typing = true;
                  this.typingFor = f.id();
               }, null);
               break;
               }
            case ToolScreen.Pills p: {
               int pxxxxx = right;

               for (int ix = p.pills().size() - 1; ix >= 0; ix--) {
                  ToolScreen.Pill bx = p.pills().get(ix);
                  int bw = Ui.width(tr, bx.label(), Ui.STRONG) + 18;
                  pxxxxx -= bw;
                  float onxx = this.anim.to("p" + key + ix, this.in(pxxxxx, cy - 8, bw, 16) ? 1.0F : 0.0F, 120);
                  Ui.pill(this.g, pxxxxx, cy - 8, bw, 16, bx.primary(), onxx, bx.run() != null);
                  Ui.text(this.g, tr, bx.label(), Ui.STRONG, pxxxxx + 9, cy - 4, bx.run() == null ? Ui.MUTED : (bx.primary() ? Ui.on(Ui.ACCENT) : Ui.TEXT));
                  if (bx.run() != null) {
                     this.hit(pxxxxx, cy - 8, bw, 16, bx.run(), null);
                  }

                  pxxxxx -= 4;
               }

               control = right - pxxxxx;
               break;
               }
            case ToolScreen.Multi mu: {
               int count = 0;

               for (int i = 0; i < mu.options().size(); i++) {
                  if (mu.on().test(i)) {
                     count++;
                  }
               }

               String textxx = count == mu.options().size() ? "All" : (count == 0 ? "None" : count + " of " + mu.options().size());
               control = 70;
               int pxxxx = right - control;
               int pyxxx = cy - 8;
               boolean isOpenx = this.dropRow == r || this.dropKey.equals(key) && this.dropRow != null;
               Ui.pill(this.g, pxxxx, pyxxx, control, 16, false, Math.max(hv * 0.5F, isOpenx ? 1.0F : 0.0F), true);
               if (isOpenx) {
                  Ui.stroke(this.g, pxxxx, pyxxx, control, 16, 8, Ui.alpha(Ui.ACCENT, 144));
               }

               Ui.text(this.g, tr, textxx, Ui.STRONG, pxxxx + 9, pyxxx + 4, Ui.TEXT);
               float turn = this.anim.to("dd" + key, isOpenx ? 1.0F : 0.0F, 160);
               Ui.chevron(this.g, pxxxx + control - 10, cy, 7, turn, Ui.mix(Ui.SUB, Ui.ACCENT_HI, turn));
               int ax = pxxxx - 60;
               int ay = pyxxx + 18;
               this.hit(x, y, w, h, () -> this.openDropdown(r, key, ax, ay, 130), null);
               break;
               }
            case ToolScreen.Bind b: {
               String label = this.bindLabel(b.module());
               boolean waiting = this.binding.equals(b.module());
               control = Math.max(52, Ui.width(tr, label, Ui.STRONG) + 20);
               int pxxxx = right - control;
               int pyxxx = cy - 8;
               float onx = this.anim.to("b" + key, !this.in(pxxxx, pyxxx, control, 16) && !waiting ? 0.0F : 1.0F, 120);
               Ui.panel(this.g, pxxxx, pyxxx, control, 16, 6, Ui.mix(Ui.PILL, Ui.PILL_HOVER, onx));
               Ui.stroke(this.g, pxxxx, pyxxx, control, 16, 6, waiting ? Ui.ACCENT : Ui.mix(Ui.BORDER, 822083583, onx));
               if (waiting) {
                  Ui.glow(this.g, pxxxx + control / 2, cy, control + 10, Ui.alpha(Ui.ACCENT, 64));
               }

               Ui.icon(this.g, "keyboard", pxxxx + 6, pyxxx + 4, 8, waiting ? Ui.ACCENT_HI : Ui.SUB);
               Ui.text(this.g, tr, label, Ui.STRONG, pxxxx + 17, pyxxx + 4, waiting ? Ui.ACCENT_HI : (label.equals("None") ? Ui.MUTED : Ui.TEXT));
               this.hit(pxxxx, pyxxx, control, 16, () -> {
                  this.binding = b.module();
                  this.capturing = -1;
               }, () -> {
                  FieldTools.settings.moduleKeys.remove(b.module());
                  this.binding = "";
               });
               if (this.in(pxxxx, pyxxx, control, 16)) {
                  this.tip("bind" + key, "Click, then press a key · Delete clears · right-click clears");
               }
               break;
               }
            default:
               throw new MatchException(null, null);
         }

         Object def = this.defaults == null ? null : this.defaults.get(cat + "|" + name);
         if (hover && def != null && differs(r, def)) {
            int rx = stacked ? x + w - 24 : right - control - 14;
            int ry = stacked ? y + 4 : cy - 5;
            boolean over = this.in(rx - 2, ry - 2, 14, 14);
            Ui.icon(this.g, "reset", rx, ry, 10, over ? Ui.ACCENT_HI : Ui.MUTED);
            int before = this.hits.size();
            this.hit(rx - 2, ry - 2, 14, 14, () -> this.resetRow(r, def), null);
            if (this.hits.size() > before) {
               this.hits.add(firstHit, this.hits.removeLast());
            }

            if (over) {
               this.tip("reset" + key, "Reset to default");
            }

            control += 14;
         }

         if (hover && desc != null && !desc.isEmpty()) {
            this.hint = desc;
            if (!described) {
               this.tip("row" + key, desc);
            }
         }

         int max = stacked ? w - 24 : right - control - 8 - (x + 12);
         boolean two = described && desc != null && !desc.isEmpty();
         Ui.highlighted(this.g, tr, Ui.fit(tr, name, max, Ui.STRONG), q, Ui.STRONG, x + 12, !two && !stacked ? cy - 4 : y + 5, Ui.TEXT, Ui.ACCENT);
         if (two) {
            Ui.text(this.g, tr, Ui.fit(tr, desc, max, Ui.BODY), Ui.BODY, x + 12, y + 16, Ui.SUB);
         }
      }
   }

   private void valueBox(class_327 tr, int x, int y, int w, int h, String text, boolean entering, boolean over, String key, ToolScreen.Stepper s) {
      Ui.panel(this.g, x, y, w, h, 5, entering ? Ui.mix(Ui.PILL, Ui.BG, 0.4F) : (over ? Ui.PILL_HOVER : Ui.alpha(Ui.PILL, 192)));
      Ui.stroke(this.g, x, y, w, h, 5, entering ? Ui.ACCENT : Ui.BORDER);
      Ui.centered(this.g, tr, text, Ui.STRONG, x + w / 2, y + 3, entering ? Ui.ACCENT_HI : Ui.TEXT);
      if (entering && System.nanoTime() / 500000000L % 2L == 0L) {
         int cx = x + w / 2 + Ui.width(tr, text, Ui.STRONG) / 2 + 1;
         Ui.fill(this.g, cx, y + 3, cx + 1, y + 11, Ui.ACCENT_HI);
      }

      this.hit(x, y - 1, w, h + 2, () -> this.numberEntry(key, s), null);
      if (over) {
         this.tip("num" + key, "Click to type a number · shift-drag is not needed, type it");
      }
   }

   private void numberEntry(String key, ToolScreen.Stepper s) {
      this.typing = true;
      this.typingFor = "num";
      this.numKey = key;
      this.numRow = s;
      this.numText = "";
   }

   private void applyNumber() {
      if (this.numRow != null) {
         try {
            if (!this.numText.isEmpty() && !this.numText.equals("-")) {
               this.numRow.set().accept(Math.clamp(Long.parseLong(this.numText), this.numRow.min(), this.numRow.max()));
            }
         } catch (NumberFormatException var2) {
            message = "Not a number";
         }

         this.numRow = null;
         this.numKey = "";
         this.numText = "";
         this.typing = false;
         this.typingFor = "preset";
      }
   }

   private int amount(ToolScreen.Stepper s) {
      class_1041 window = this.field_22787.method_22683();
      boolean shift = class_3675.method_15987(window, 340) || class_3675.method_15987(window, 344);
      return shift ? s.big() : s.step();
   }

   private static int cycle(int color, int direction) {
      int i = 0;

      while (i < COLORS.length && COLORS[i] != color) {
         i++;
      }

      return i == COLORS.length ? COLORS[0] : COLORS[Math.floorMod(i + direction, COLORS.length)];
   }

   private static <T> T step(T[] all, T current, int direction) {
      return all[Math.floorMod(Arrays.asList(all).indexOf(current) + direction, all.length)];
   }

   private static <E> ToolScreen.Choice pick(String name, String desc, E[] all, Function<E, String> label, Supplier<E> get, Consumer<E> set) {
      List<String> options = Arrays.stream(all).map(label).toList();
      return new ToolScreen.Choice(
         name,
         desc,
         () -> label.apply(get.get()),
         () -> set.accept(step(all, get.get(), 1)),
         () -> set.accept(step(all, get.get(), -1)),
         options,
         i -> set.accept(all[i])
      );
   }

   private static ToolScreen.Choice pick(String name, String desc, String[] labels, IntSupplier get, IntConsumer set) {
      return new ToolScreen.Choice(
         name,
         desc,
         () -> labels[Math.clamp((long)get.getAsInt(), 0, labels.length - 1)],
         () -> set.accept((get.getAsInt() + 1) % labels.length),
         () -> set.accept((get.getAsInt() + labels.length - 1) % labels.length),
         List.of(labels),
         set
      );
   }

   private Map<String, Object> collectDefaults() {
      HashMap<String, Object> out = new HashMap<>();

      try {
         Settings fresh = new Settings();

         for (ToolScreen.Category c : this.categories(fresh)) {
            for (ToolScreen.Row r : c.rows()) {
               Object var10000 = switch (r) {
                  case ToolScreen.Toggle t -> t.get().getAsBoolean();
                  case ToolScreen.Stepper s -> s.get().getAsInt();
                  case ToolScreen.Swatch sx -> sx.get().getAsInt();
                  case ToolScreen.Choice ch -> ch.options() != null ? ch.get().get() : null;
                  case ToolScreen.Multi mu -> {
                     boolean[] on = new boolean[mu.options().size()];

                     for (int i = 0; i < on.length; i++) {
                        on[i] = mu.on().test(i);
                     }

                     yield on;
                  }
                  default -> null;
               };

               Object v = var10000;
               if (v != null) {
                  out.put(c.name() + "|" + nameOf(r), v);
               }
            }
         }
      } catch (RuntimeException var17) {
         System.err.println("[Foundation] Defaults unavailable: " + var17);
      }

      out.remove("Theme|Theme");
      return out;
   }

   private static boolean differs(ToolScreen.Row r, Object def) {
      return switch (r) {
         case ToolScreen.Toggle t -> {
            if (def instanceof Boolean b && t.get().getAsBoolean() != b) {
               yield true;
            }

            yield false;
         }
         case ToolScreen.Stepper s -> {
            if (def instanceof Integer i && s.get().getAsInt() != i) {
               yield true;
            }

            yield false;
         }
         case ToolScreen.Swatch sx -> {
            if (def instanceof Integer i && sx.get().getAsInt() != i) {
               yield true;
            }

            yield false;
         }
         case ToolScreen.Choice ch -> {
            if (ch.options() != null && def instanceof String d && !ch.get().get().equals(d) && ch.options().contains(d)) {
               yield true;
            }

            yield false;
         }
         case ToolScreen.Multi mu -> {
            if (def instanceof boolean[] on) {
               for (int i = 0; i < on.length && i < mu.options().size(); i++) {
                  if (mu.on().test(i) != on[i]) {
                     yield true;
                  }
               }

               yield false;
            } else {
               yield false;
            }
         }
         default -> false;
      };
   }

   private void resetRow(ToolScreen.Row r, Object def) {
      switch (r) {
         case ToolScreen.Toggle t: {
            if (def instanceof Boolean b && t.get().getAsBoolean() != b) {
               t.flip().run();
            }
            break;
            }
         case ToolScreen.Stepper s: {
            if (def instanceof Integer i) {
               s.set().accept(i);
            }
            break;
            }
         case ToolScreen.Swatch sx: {
            if (def instanceof Integer i) {
               sx.set().accept(i);
            }
            break;
            }
         case ToolScreen.Choice ch: {
            if (def instanceof String d && ch.options() != null) {
               int i = ch.options().indexOf(d);
               if (i >= 0) {
                  ch.pick().accept(i);
               }
            }
            break;
            }
         case ToolScreen.Multi mu: {
            if (def instanceof boolean[] on) {
               for (int i = 0; i < on.length && i < mu.options().size(); i++) {
                  if (mu.on().test(i) != on[i]) {
                     mu.flip().accept(i);
                  }
               }
            }
            break;
            }
         default:
      }

      this.cachedCats = null;
   }

   private void openDropdown(ToolScreen.Row r, String key, int x, int y, int w) {
      if (this.dropRow != null && this.dropKey.equals(key)) {
         this.closeDropdown();
      } else {
         this.dropRow = r;
         this.dropKey = key;
         this.dropX = x;
         this.dropY = y;
         this.dropW = w;
         this.dropAt = System.nanoTime();
         this.dropScroll = 0.0F;
         this.pickRow = null;
      }
   }

   private void closeDropdown() {
      this.dropRow = null;
      this.dropClosedAt = System.nanoTime();
   }

   private void openPicker(ToolScreen.Row r, String key, int x, int y) {
      if (this.pickRow != null && this.pickKey.equals(key)) {
         this.pickRow = null;
      } else if (r instanceof ToolScreen.Swatch s) {
         this.pickRow = s;
         this.pickKey = key;
         this.pickX = x;
         this.pickY = y;
         this.pickAt = System.nanoTime();
         this.dropRow = null;
         int c = s.get().getAsInt();
         float[] hsv = hsv(c);
         this.hue = hsv[0];
         this.sat = hsv[1];
         this.val = hsv[2];
         this.alphaPick = (c >>> 24) / 255.0F;
         this.hexText = Theme.hex(c).substring(1);
      }
   }

   private static float[] hsv(int c) {
      float r = (c >> 16 & 0xFF) / 255.0F;
      float gr = (c >> 8 & 0xFF) / 255.0F;
      float b = (c & 0xFF) / 255.0F;
      float max = Math.max(r, Math.max(gr, b));
      float min = Math.min(r, Math.min(gr, b));
      float d = max - min;
      float h = 0.0F;
      if (d > 0.0F) {
         if (max == r) {
            h = (gr - b) / d % 6.0F;
         } else if (max == gr) {
            h = (b - r) / d + 2.0F;
         } else {
            h = (r - gr) / d + 4.0F;
         }

         h /= 6.0F;
         if (h < 0.0F) {
            h++;
         }
      }

      return new float[]{h, max == 0.0F ? 0.0F : d / max, max};
   }

   private static int rgb(float h, float s, float v) {
      return 0xFF000000 | class_3532.method_15369(Math.clamp(h, 0.0F, 0.9999F), Math.clamp(s, 0.0F, 1.0F), Math.clamp(v, 0.0F, 1.0F));
   }

   private void applyPicked() {
      if (this.pickRow != null) {
         int c = rgb(this.hue, this.sat, this.val);
         int a = this.pickRow.alpha() ? Math.round(this.alphaPick * 255.0F) : 255;
         this.pickRow.set().accept(a << 24 | c & 16777215);
         this.hexText = Theme.hex(this.pickRow.get().getAsInt()).substring(1);
      }
   }

   private int pickHeight() {
      return 84 + (this.pickRow != null && this.pickRow.alpha() ? 14 : 0) + 6 + 12 + 6 + 16 + 8;
   }

   private void popups() {
      class_327 tr = this.field_22793;
      if (this.dropRow != null) {
         this.g.method_71048();
         float t = Motion.easeOutCubic(Motion.progress(this.dropAt, 160));
         List<String> options = this.dropRow instanceof ToolScreen.Choice c
            ? c.options()
            : (this.dropRow instanceof ToolScreen.Multi mu ? mu.options() : List.of());
         int item = 14;
         int visible = Math.min(options.size(), 10);
         int fullH = visible * item + 6;
         int x = Math.clamp((long)this.dropX, 2, Math.max(2, this.vw - this.dropW - 2));
         int y = this.dropY;
         if (y + fullH > this.vh - 4) {
            y = Math.max(4, this.dropY - 22 - fullH);
         }

         int h = Math.max(6, Math.round(fullH * (Motion.reduced ? 1.0F : 0.6F + 0.4F * t)));
         float base = Ui.opacity;
         Ui.opacity = base * t;
         Ui.shadow(this.g, x, y + 3, this.dropW, h, 12, 0.7F * Ui.SHADOW);
         Ui.panel(this.g, x, y, this.dropW, h, 7, Ui.alpha(Ui.ELEVATED, 248));
         Ui.stroke(this.g, x, y, this.dropW, h, 7, Ui.mix(Ui.BORDER, Ui.alpha(Ui.ACCENT, 80), 0.6F));
         float maxScroll = Math.max(0, options.size() * item - visible * item);
         this.dropScroll = Math.clamp(this.dropScroll, 0.0F, maxScroll);
         this.g.method_44379(x, y + 3, x + this.dropW, y + h - 3);
         String current = this.dropRow instanceof ToolScreen.Choice cx ? cx.get().get() : "";

         for (int i = 0; i < options.size(); i++) {
            int iy = y + 3 + i * item - Math.round(this.dropScroll);
            if (iy + item >= y && iy <= y + h) {
               boolean over = this.in(x + 3, iy, this.dropW - 6, item) && this.my >= y && this.my < y + h;
               float hv = this.anim.to("opt" + this.dropKey + i, over ? 1.0F : 0.0F, 120);
               boolean selected = this.dropRow instanceof ToolScreen.Choice ? options.get(i).equals(current) : ((ToolScreen.Multi)this.dropRow).on().test(i);
               if (hv > 0.0F || selected) {
                  Ui.panel(
                     this.g,
                     x + 3,
                     iy,
                     this.dropW - 6,
                     item,
                     5,
                     selected && this.dropRow instanceof ToolScreen.Choice ? Ui.alpha(Ui.ACCENT, (int)(48.0F + 32.0F * hv)) : Ui.alpha(-1, (int)(16.0F * hv))
                  );
               }

               if (this.dropRow instanceof ToolScreen.Multi) {
                  Ui.checkbox(this.g, x + 7, iy + 2, this.anim.to("ck" + this.dropKey + i, selected ? 1.0F : 0.0F, 180), hv);
               } else if (selected) {
                  Ui.icon(this.g, "check", x + this.dropW - 15, iy + 3, 8, Ui.ACCENT_HI);
               }

               Ui.text(
                  this.g,
                  tr,
                  Ui.fit(tr, options.get(i), this.dropW - 30, Ui.STRONG),
                  Ui.STRONG,
                  x + (this.dropRow instanceof ToolScreen.Multi ? 22 : 9),
                  iy + 3,
                  selected ? Ui.TEXT : Ui.mix(Ui.SUB, Ui.TEXT, hv)
               );
               ToolScreen.Row row = this.dropRow;
               int pickIndex = i;
               if (iy >= y && iy + item <= y + h + 2) {
                  this.popupHits.add(new ToolScreen.Hit(x + 3, Math.max(iy, y), this.dropW - 6, item, () -> {
                     if (row instanceof ToolScreen.Choice cxx) {
                        cxx.pick().accept(pickIndex);
                        this.closeDropdown();
                     } else if (row instanceof ToolScreen.Multi mux) {
                        mux.flip().accept(pickIndex);
                     }

                     this.cachedCats = null;
                  }, null));
               }
            }
         }

         this.g.method_44380();
         if (maxScroll > 0.0F) {
            Ui.scrollbar(this.g, x + this.dropW - 3, y + 3, h - 6, this.dropScroll, maxScroll, visible * item, options.size() * item, 0.0F);
         }

         this.popupHits.add(new ToolScreen.Hit(x, y, this.dropW, h, NOTHING, NOTHING));
         Ui.opacity = base;
      }

      if (this.pickRow != null) {
         this.g.method_71048();
         float tx = Motion.easeOutCubic(Motion.progress(this.pickAt, 160));
         int ph = this.pickHeight();
         int xx = Math.clamp((long)this.pickX, 2, Math.max(2, this.vw - 136 - 2));
         int yx = this.pickY;
         if (yx + ph > this.vh - 4) {
            yx = Math.max(4, this.pickY - ph - 22);
         }

         float base = Ui.opacity;
         Ui.opacity = base * tx;
         Matrix3x2fStack m = this.g.method_51448();
         m.pushMatrix();
         m.translate(0.0F, Motion.slide(-4.0F * (1.0F - tx)));
         Ui.shadow(this.g, xx, yx + 3, 136, ph, 14, 0.75F * Ui.SHADOW);
         Ui.panel(this.g, xx, yx, 136, ph, 8, Ui.alpha(Ui.ELEVATED, 250));
         Ui.stroke(this.g, xx, yx, 136, ph, 8, Ui.BORDER);
         int sx = xx + 8;
         int sy = yx + 8;

         for (int ix = 0; ix < 120; ix += 2) {
            Ui.vgrad(this.g, sx + ix, sy, sx + ix + 2, sy + 62, rgb(this.hue, ix / 119.0F, 1.0F), -16777216);
         }

         Ui.stroke(this.g, sx - 1, sy - 1, 122, 64, 2, Ui.BORDER);
         int kx = sx + Math.round(this.sat * 119.0F);
         int ky = sy + Math.round((1.0F - this.val) * 61.0F);
         Ui.stroke(this.g, kx - 3, ky - 3, 7, 7, 3, -1);
         Ui.stroke(this.g, kx - 4, ky - 4, 9, 9, 4, Integer.MIN_VALUE);
         this.popupHits.add(new ToolScreen.Hit(sx, sy, 120, 62, () -> {
            this.pickDrag = 1;
            this.pickAt(this.mx, this.my);
         }, null));
         int hy = sy + 62 + 6;

         for (int ix = 0; ix < 120; ix += 2) {
            Ui.fill(this.g, sx + ix, hy, sx + ix + 2, hy + 8, rgb(ix / 119.0F, 1.0F, 1.0F));
         }

         int hx = sx + Math.round(this.hue * 119.0F);
         Ui.panel(this.g, hx - 2, hy - 1, 4, 10, 2, -1);
         Ui.stroke(this.g, hx - 2, hy - 1, 4, 10, 2, Integer.MIN_VALUE);
         this.popupHits.add(new ToolScreen.Hit(sx, hy - 2, 120, 12, () -> {
            this.pickDrag = 2;
            this.pickAt(this.mx, this.my);
         }, null));
         int ay = hy + 14;
         if (this.pickRow.alpha()) {
            for (int ix = 0; ix < 120; ix += 4) {
               Ui.fill(this.g, sx + ix, ay, sx + ix + 4, ay + 8, ix / 4 % 2 == 0 ? -12961222 : -10855846);
            }

            Ui.hgrad(this.g, sx, ay, 120, 8, Ui.alpha(rgb(this.hue, this.sat, this.val), 0), Ui.alpha(rgb(this.hue, this.sat, this.val), 255));
            int axp = sx + Math.round(this.alphaPick * 119.0F);
            Ui.panel(this.g, axp - 2, ay - 1, 4, 10, 2, -1);
            this.popupHits.add(new ToolScreen.Hit(sx, ay - 2, 120, 12, () -> {
               this.pickDrag = 3;
               this.pickAt(this.mx, this.my);
            }, null));
            ay += 14;
         }

         int px = sx;
         int[] quick = new int[]{Ui.ACCENT, Ui.ACCENT_DEEP, Ui.ENABLED, -8407041, -9508937, -16272, -34150, -415532, -1};

         for (int qc : quick) {
            boolean overx = this.in(px, ay, 11, 11);
            Ui.panel(this.g, px, ay, 11, 11, 3, qc);
            Ui.stroke(this.g, px, ay, 11, 11, 3, overx ? -1 : Ui.BORDER);
            this.popupHits.add(new ToolScreen.Hit(px, ay, 11, 11, () -> {
               float[] v = hsv(qc);
               this.hue = v[0];
               this.sat = v[1];
               this.val = v[2];
               this.applyPicked();
            }, null));
            px += 13;
         }

         int ty = ay + 18;
         boolean here = this.typing && this.typingFor.equals("hex");
         Ui.panel(this.g, sx, ty, 90, 16, 6, here ? Ui.mix(Ui.PILL, Ui.BG, 0.4F) : Ui.PILL);
         Ui.stroke(this.g, sx, ty, 90, 16, 6, here ? Ui.ACCENT : Ui.BORDER);
         Ui.text(this.g, tr, "#", Ui.MONO, sx + 6, ty + 5, Ui.MUTED);
         Ui.text(this.g, tr, this.hexText, Ui.STRONG, sx + 13, ty + 4, Ui.TEXT);
         if (here && System.nanoTime() / 500000000L % 2L == 0L) {
            int cx = sx + 14 + Ui.width(tr, this.hexText, Ui.STRONG);
            Ui.fill(this.g, cx, ty + 4, cx + 1, ty + 12, Ui.ACCENT_HI);
         }

         this.popupHits.add(new ToolScreen.Hit(sx, ty, 90, 16, () -> {
            this.typing = true;
            this.typingFor = "hex";
            this.hexText = "";
         }, null));
         int now = this.pickRow.get().getAsInt();
         Ui.panel(this.g, sx + 120 - 26, ty, 26, 16, 6, 0xFF000000 | now);
         Ui.stroke(this.g, sx + 120 - 26, ty, 26, 16, 6, Ui.BORDER);
         this.popupHits.add(new ToolScreen.Hit(xx, yx, 136, ph, NOTHING, NOTHING));
         m.popMatrix();
         Ui.opacity = base;
      }
   }

   private void pickAt(double x, double y) {
      if (this.pickRow != null) {
         int px = Math.clamp((long)this.pickX, 2, Math.max(2, this.vw - 136 - 2));
         int py = this.pickY;
         if (py + this.pickHeight() > this.vh - 4) {
            py = Math.max(4, this.pickY - this.pickHeight() - 22);
         }

         int sx = px + 8;
         int sy = py + 8;
         switch (this.pickDrag) {
            case 1:
               this.sat = (float)Math.clamp((x - sx) / 119.0, 0.0, 1.0);
               this.val = 1.0F - (float)Math.clamp((y - sy) / 61.0, 0.0, 1.0);
               break;
            case 2:
               this.hue = (float)Math.clamp((x - sx) / 119.0, 0.0, 0.9999);
               break;
            case 3:
               this.alphaPick = (float)Math.clamp((x - sx) / 119.0, 0.0, 1.0);
               break;
            default:
               return;
         }

         this.applyPicked();
      }
   }

   private List<ToolScreen.Row> anchorRows(Settings s) {
      ArrayList<ToolScreen.Row> rows = new ArrayList<>(
         List.of(
            new ToolScreen.Toggle("Anchor Macro", "Explosions can hurt you and terrain", () -> s.anchorMacro, () -> s.anchorMacro = !s.anchorMacro),
            new ToolScreen.Toggle(
               "Single click", "Keep aiming at the anchor until detonation", () -> s.anchorClickRmb, () -> s.anchorClickRmb = !s.anchorClickRmb
            ),
            new ToolScreen.Stepper("Explode slot", "1–9 or 0 for original slot", () -> s.explodeSlot, 0, 9, 1, 3, n -> s.explodeSlot = n),
            new ToolScreen.Stepper("Reach", "Blocks, limited by game reach", () -> s.anchorReach, 1, 6, 1, 2, n -> s.anchorReach = n),
            new ToolScreen.Toggle("Swing", "Animate hits and interactions", () -> s.anchorSwing, () -> s.anchorSwing = !s.anchorSwing),
            new ToolScreen.Toggle(
               "Safe Anchor", "Require cover between you and the blast. Keep obsidian in hotbar", () -> s.safeAnchor, () -> s.safeAnchor = !s.safeAnchor
            ),
            new ToolScreen.Stepper(
               "Switch delay", "Extra ticks after selecting a slot. Zero is fastest", () -> s.anchorSwitchDelay, 0, 5, 1, 1, n -> s.anchorSwitchDelay = n
            ),
            new ToolScreen.Toggle("Instant hit", "Use as soon as charge is confirmed", () -> s.anchorInstant, () -> s.anchorInstant = !s.anchorInstant)
         )
      );
      if (!s.anchorInstant) {
         rows.add(new ToolScreen.Stepper("Hit delay", "Base ticks with Instant hit off", () -> s.anchorDelay, 0, 20, 1, 5, n -> s.anchorDelay = n));
      }

      rows.addAll(
         List.of(
            new ToolScreen.Stepper("Random delay", "Extra ticks per action, including instant", () -> s.anchorJitter, 0, 10, 1, 3, n -> s.anchorJitter = n),
            new ToolScreen.Toggle("Anti-fireball", "Only deflect under crosshair", () -> s.anchorDeflect, () -> s.anchorDeflect = !s.anchorDeflect),
            new ToolScreen.Stepper("Max self damage", "Estimated HP loss limit, not guaranteed", () -> s.anchorMax, 0, 71, 1, 5, n -> s.anchorMax = n),
            new ToolScreen.Toggle("Prediction HUD", "Estimated damage and activity counts", () -> s.anchorHud, () -> s.anchorHud = !s.anchorHud),
            new ToolScreen.Swatch("Accent", "Anchor prediction card", () -> s.anchorTint, n -> s.anchorTint = n)
         )
      );
      return rows;
   }

   private static List<ToolScreen.Row> elytraRows(Settings s, List<ToolScreen.Row> rows) {
      ArrayList<ToolScreen.Row> all = new ArrayList<>(rows.subList(0, rows.size() - 1));
      all.add(new ToolScreen.Toggle("Elytra", "Fly far trips with a worn or carried elytra and rockets", () -> s.navElytra, () -> s.navElytra = !s.navElytra));
      if (s.navElytra) {
         all.add(new ToolScreen.Stepper("Fly from", "Trips at least this many blocks long", () -> s.navElytraFrom, 64, 5000, 16, 100, n -> s.navElytraFrom = n));
         all.add(
            new ToolScreen.Stepper(
               "Cruise height", "Blocks above the highest ground ahead", () -> s.navElytraHeight, 12, 128, 4, 16, n -> s.navElytraHeight = n
            )
         );
         all.add(
            new ToolScreen.Toggle(
               "Swap chestplate",
               "Put a carried elytra on to fly, and the chestplate back after",
               () -> s.navElytraSwap,
               () -> s.navElytraSwap = !s.navElytraSwap
            )
         );
      }

      all.add(rows.getLast());
      return all;
   }

   private List<ToolScreen.Row> digRows(Settings s) {
      ArrayList<ToolScreen.Pill> run = new ArrayList<>();
      boolean paused = FieldTools.digger.phase() == Phase.PAUSED;
      if (FieldTools.digger.busy()) {
         run.add(new ToolScreen.Pill("Stop", false, () -> FieldTools.digger.cancel("Stopped")));
      }

      if (FieldTools.digger.running()) {
         run.add(new ToolScreen.Pill("Pause", false, () -> FieldTools.digger.pause("Paused")));
      } else {
         run.add(new ToolScreen.Pill(paused ? "Resume" : "Start", true, () -> {
            FieldTools.digger.start(this.field_22787);
            if (FieldTools.digger.running()) {
               this.method_25419();
            } else {
               message = FieldTools.digger.status();
            }
         }));
      }

      return List.of(
         new ToolScreen.Pills(
            "Auto Dig",
            FieldTools.digger.status()
               + (FieldTools.digger.busy() ? " · " + FieldTools.digger.progressText() : " · " + Shortcuts.label(FieldTools.settings.shortcuts[4])),
            run
         ),
         new ToolScreen.Pills(
            "Corner 1",
            s.digASet ? s.digAX + ", " + s.digAY + ", " + s.digAZ : "Look at a block, or stand at it · " + Shortcuts.label(FieldTools.settings.shortcuts[5]),
            this.corner(true)
         ),
         new ToolScreen.Pills(
            "Corner 2",
            s.digBSet ? s.digBX + ", " + s.digBY + ", " + s.digBZ : "The corner diagonally across · " + Shortcuts.label(FieldTools.settings.shortcuts[5]),
            this.corner(false)
         ),
         new ToolScreen.Choice(
            "Area", "Everything from corner to corner, both included", () -> s.digASet && s.digBSet ? AutoDig.size(s) : "Not set", null, null
         ),
         new ToolScreen.Toggle("Keep containers", "Leaves chests, furnaces, doors and tables", () -> s.digKeep, () -> s.digKeep = !s.digKeep),
         new ToolScreen.Toggle("Stop when full", "Pause when no inventory slot is free", () -> s.digStopFull, () -> s.digStopFull = !s.digStopFull),
         new ToolScreen.Stepper("Stop when hurt", "After a hit at this health or less · 20 is any hit", () -> s.workHealth, 2, 20, 1, 4, n -> s.workHealth = n),
         new ToolScreen.Toggle("Show area", "Draw the area in the world", () -> s.digShow, () -> s.digShow = !s.digShow)
      );
   }

   private List<ToolScreen.Pill> corner(boolean first) {
      return List.of(
         new ToolScreen.Pill("Aim", false, () -> this.corner(FieldTools.looked(this.field_22787), first)),
         new ToolScreen.Pill(
            "Feet", false, () -> this.corner(this.field_22787.field_1724 == null ? null : this.field_22787.field_1724.method_24515().method_10074(), first)
         ),
         new ToolScreen.Pill("Paste", false, () -> {
            class_2338 p = Navigator.parse(this.field_22787.field_1774.method_1460());
            if (p != null && p.method_10264() != Integer.MIN_VALUE) {
               this.corner(p, first);
            } else {
               message = "Copy coordinates such as 100 64 -200 first";
            }
         })
      );
   }

   private void corner(class_2338 p, boolean first) {
      FieldTools.digger.cancel("Ready");
      message = FieldTools.settings.digCorner(p, first);
      String wrong = FieldTools.settings.digASet && FieldTools.settings.digBSet ? AutoDig.problem(FieldTools.settings) : null;
      if (wrong != null) {
         message = wrong;
      }
   }

   private List<ToolScreen.Row> crystalRows(Settings s) {
      ArrayList<ToolScreen.Row> rows = new ArrayList<>(
         List.of(
            new ToolScreen.Toggle("Auto Crystal", "Requires crystal in main hand", () -> s.autoCrystal, () -> s.autoCrystal = !s.autoCrystal),
            new ToolScreen.Toggle("Hold RMB", "Hold right mouse to place and break", () -> s.crystalHoldRmb, () -> s.crystalHoldRmb = !s.crystalHoldRmb),
            pick("Mode", "Classic, separation bias or restore slot", CrystalMode.values(), m -> {
               return switch (m) {
                  case CLASSIC -> "Classic";
                  case ANBS -> "ANBS+";
                  case SILENT -> "Silent";
                  default -> throw new MatchException(null, null);
               };
            }, () -> s.crystalMode, m -> s.crystalMode = m),
            new ToolScreen.Toggle("Auto Place", "Visible obsidian and bedrock", () -> s.autoPlace, () -> s.autoPlace = !s.autoPlace),
            new ToolScreen.Toggle("Auto Hit", "Attack reachable crystals", () -> s.autoHit, () -> s.autoHit = !s.autoHit),
            new ToolScreen.Toggle("Double Tap", "Faster second placement", () -> s.doubleTap, () -> s.doubleTap = !s.doubleTap),
            new ToolScreen.Toggle("Players", "Exclude allies and creative players", () -> s.targetPlayers, () -> s.targetPlayers = !s.targetPlayers),
            new ToolScreen.Toggle("Hostiles", "Include hostile mobs", () -> s.targetHostiles, () -> s.targetHostiles = !s.targetHostiles),
            new ToolScreen.Stepper("Range", "Target search in blocks", () -> s.combatRange, 2, 10, 1, 2, n -> s.combatRange = n),
            new ToolScreen.Stepper("Place delay", "Minimum ticks", () -> s.placeDelay, 1, 40, 1, 5, n -> s.placeDelay = n),
            new ToolScreen.Stepper("Hit delay", "Ticks after spotting each crystal", () -> s.hitDelay, 1, 40, 1, 5, n -> s.hitDelay = n),
            new ToolScreen.Stepper("Random delay", "Extra ticks from 0 to this value", () -> s.jitter, 0, 20, 1, 5, n -> s.jitter = n),
            new ToolScreen.Toggle("Damage sync", "Wait for hurt ticks to expire", () -> s.syncDamage, () -> s.syncDamage = !s.syncDamage)
         )
      );
      if (s.crystalMode == CrystalMode.SILENT) {
         rows.add(new ToolScreen.Toggle("Silent head bob", "Camera movement in Silent mode", () -> s.headBob, () -> s.headBob = !s.headBob));
      }

      rows.add(new ToolScreen.Toggle("Pause on kill", "Pause when the target dies", () -> s.pauseKill, () -> s.pauseKill = !s.pauseKill));
      if (s.pauseKill) {
         rows.add(new ToolScreen.Stepper("Kill pause", "Ticks before a new target", () -> s.killDelay, 1, 200, 1, 20, n -> s.killDelay = n));
      }

      rows.add(new ToolScreen.Toggle("Stats HUD", "Placements, hits and pairs", () -> s.crystalHud, () -> s.crystalHud = !s.crystalHud));
      rows.add(new ToolScreen.Swatch("Accent", "Crystal status card", () -> s.attackTint, n -> s.attackTint = n));
      return rows;
   }

   private List<ToolScreen.Row> totemRows(Settings s) {
      ArrayList<ToolScreen.Row> rows = new ArrayList<>(
         List.of(
            new ToolScreen.Toggle("Auto Totem", "Enable automatic or hover-only refill", () -> s.autoTotem, () -> s.autoTotem = !s.autoTotem),
            pick(
               "Mode",
               "Silent keeps the current slot",
               TotemMode.values(),
               m -> m == TotemMode.CLASSIC ? "Classic" : "Silent",
               () -> s.totemMode,
               m -> s.totemMode = m
            ),
            new ToolScreen.Stepper("Health", "HP threshold • pops override it", () -> s.totemHealth, 1, 40, 1, 5, n -> s.totemHealth = n),
            new ToolScreen.Stepper("Delay", "Ticks before equipping", () -> s.totemDelay, 0, 40, 1, 5, n -> s.totemDelay = n),
            new ToolScreen.Toggle("Hotbar first", "Prefer slots 1–9", () -> s.hotbarFirst, () -> s.hotbarFirst = !s.hotbarFirst),
            new ToolScreen.Toggle("Hover Totem", "Hover only: no automatic refill, even after a pop", () -> s.hoverTotem, () -> s.hoverTotem = !s.hoverTotem)
         )
      );
      if (s.hoverTotem) {
         rows.add(new ToolScreen.Stepper("Totem slot", "Hotbar destination for the next hovered totem", () -> s.hoverSlot, 1, 9, 1, 1, n -> s.hoverSlot = n));
      }

      rows.addAll(
         List.of(
            new ToolScreen.Toggle("Alerts", "Pop and refill notifications", () -> s.alerts, () -> s.alerts = !s.alerts),
            new ToolScreen.Toggle("Stats HUD", "Uses, refills and stock", () -> s.totemHud, () -> s.totemHud = !s.totemHud),
            new ToolScreen.Swatch("Accent", "Totem status card", () -> s.totemTint, n -> s.totemTint = n)
         )
      );
      return rows;
   }

   private static String destination(Settings s) {
      return !s.navSet ? "None yet" : s.navX + ", " + (s.navY == Integer.MIN_VALUE ? "any height" : s.navY) + ", " + s.navZ;
   }

   private void destination(class_2338 to, String problem) {
      if (to == null) {
         message = problem;
      } else {
         Settings s = FieldTools.settings;
         FieldTools.navigator.stop("Ready");
         s.navX = to.method_10263();
         s.navY = to.method_10264();
         s.navZ = to.method_10260();
         s.navSet = true;
         message = "Destination " + destination(s);
      }
   }

   private class_2338 aimed() {
      return this.field_22787.field_1724 != null
            && this.field_22787.field_1724.method_5745(160.0, 1.0F, false) instanceof class_3965 hit
            && hit.method_17783() == class_240.field_1332
         ? hit.method_17777().method_10093(hit.method_17780())
         : null;
   }

   private List<ToolScreen.Row> queueRows(Settings s) {
      ArrayList<ToolScreen.Row> rows = new ArrayList<>();
      List<Step> steps = FieldTools.queue.steps();
      ArrayList<ToolScreen.Pill> run = new ArrayList<>();
      Runnable stop = () -> {
         FieldTools.queue.stop("Stopped");
         message = "";
      };
      switch (FieldTools.queue.state()) {
         case RUNNING:
            run.add(new ToolScreen.Pill("Pause", false, () -> FieldTools.queue.pause("Paused")));
            run.add(new ToolScreen.Pill("Stop", false, stop));
            break;
         case PAUSED:
            run.add(new ToolScreen.Pill("Go", true, this::startQueue));
            run.add(new ToolScreen.Pill("Skip", false, () -> FieldTools.queue.skip(s.queueRepeat)));
            run.add(new ToolScreen.Pill("Stop", false, stop));
            break;
         default:
            if (!steps.isEmpty()) {
               run.add(new ToolScreen.Pill("Clear", false, () -> {
                  FieldTools.queue.clear();
                  message = "Queue emptied";
               }));
            }

            run.add(new ToolScreen.Pill("Start", true, steps.isEmpty() ? null : this::startQueue));
      }

      rows.add(
         new ToolScreen.Pills("Queue", FieldTools.queue.status() + (FieldTools.queue.rounds() > 0 ? " · round " + (FieldTools.queue.rounds() + 1) : ""), run)
      );
      if (walkPoint != null && !FieldTools.waypoints.points().contains(walkPoint)) {
         walkPoint = null;
      }

      rows.add(
         new ToolScreen.Choice(
            "Walk to",
            "Waypoint for the next walk step, or where you stand now",
            () -> walkPoint == null ? "Here" : walkPoint.name,
            () -> this.nextPoint(1),
            () -> this.nextPoint(-1)
         )
      );
      rows.add(new ToolScreen.Stepper("Wait", "Seconds for the next wait step", () -> waitFor, 5, 3600, 5, 60, n -> waitFor = n));
      rows.add(
         new ToolScreen.Pills(
            "Add step",
            "Walk to the place above, or dig the area set in Auto Dig",
            List.of(new ToolScreen.Pill("Walk", false, this::addWalk), new ToolScreen.Pill("Dig", false, this::addDig))
         )
      );
      rows.add(
         new ToolScreen.Pills(
            "",
            "Build the imported schematic, or wait as long as set above",
            List.of(
               new ToolScreen.Pill("Build", false, this::addBuild),
               new ToolScreen.Pill(
                  "Wait", false, () -> this.addStep(new Step(dev.foundation.game.TaskQueue.Kind.WAIT, "Wait " + waitFor + " s", "", null, null, waitFor))
               )
            )
         )
      );
      rows.add(new ToolScreen.Toggle("Repeat", "Start over after the last step, until you stop it", () -> s.queueRepeat, () -> s.queueRepeat = !s.queueRepeat));

      for (int i = 0; i < steps.size(); i++) {
         int k = i;
         Step t = steps.get(i);
         boolean now = FieldTools.queue.fixed(i);

         String about = switch (t.kind()) {
            case WALK -> t.a().method_23854() + " · " + Waypoints.title(t.dim());
            case DIG -> t.a().method_23854() + " to " + t.b().method_23854() + " · " + Waypoints.title(t.dim());
            case BUILD -> "The schematic in the AutoBuild workspace, at its place";
            case WAIT -> "Stand still for a while";
            default -> throw new MatchException(null, null);
         };
         rows.add(
            new ToolScreen.Pills(
               (now ? "Now: " : i + 1 + ". ") + t.label(),
               about,
               List.of(
                  new ToolScreen.Pill("Up", false, i != 0 && !now && !FieldTools.queue.fixed(i - 1) ? () -> FieldTools.queue.up(k) : null),
                  new ToolScreen.Pill("×", false, now ? null : () -> FieldTools.queue.remove(k))
               )
            )
         );
      }

      return rows;
   }

   private void startQueue() {
      FieldTools.queue.start();
      if (FieldTools.queue.running()) {
         this.method_25419();
      } else {
         message = FieldTools.queue.status();
      }
   }

   private void addStep(Step step) {
      message = FieldTools.queue.add(step);
   }

   private void nextPoint(int direction) {
      if (this.field_22787.field_1724 != null) {
         String dim = Waypoints.dimension(this.field_22787);
         ArrayList<Point> all = new ArrayList<>();
         all.add(null);

         for (Point p : FieldTools.waypoints.sorted(this.field_22787.field_1724.method_24515(), dim)) {
            if (p.dim.equals(dim)) {
               all.add(p);
            }
         }

         if (all.size() == 1) {
            message = "No waypoints here yet · press N to save one";
         }

         walkPoint = all.get(Math.floorMod(all.indexOf(walkPoint) + direction, all.size()));
      }
   }

   private void addWalk() {
      if (this.field_22787.field_1724 == null) {
         message = "Join a world first";
      } else {
         class_2338 at = walkPoint == null ? this.field_22787.field_1724.method_24515() : walkPoint.pos();
         this.addStep(
            new Step(
               dev.foundation.game.TaskQueue.Kind.WALK,
               walkPoint == null ? "Walk to " + at.method_10263() + " " + at.method_10264() + " " + at.method_10260() : "Walk to " + walkPoint.name,
               Waypoints.dimension(this.field_22787),
               at,
               null,
               0
            )
         );
      }
   }

   private void addDig() {
      Settings s = FieldTools.settings;
      String wrong = this.field_22787.field_1724 == null ? "Join a world first" : AutoDig.problem(s);
      if (wrong != null) {
         message = wrong + (this.field_22787.field_1724 == null ? "" : " in Auto Dig");
      } else {
         this.addStep(
            new Step(
               dev.foundation.game.TaskQueue.Kind.DIG,
               "Dig " + AutoDig.size(s),
               Waypoints.dimension(this.field_22787),
               new class_2338(s.digAX, s.digAY, s.digAZ),
               new class_2338(s.digBX, s.digBY, s.digBZ),
               0
            )
         );
      }
   }

   private void addBuild() {
      Plan p = FieldTools.builder.plan();
      if (p == null) {
         message = "Import a schematic in the AutoBuild workspace first";
      } else {
         String file = p.source().getFileName().toString();
         this.addStep(
            new Step(
               dev.foundation.game.TaskQueue.Kind.BUILD,
               "Build " + (file.length() > 24 ? file.substring(0, 23) + "…" : file),
               this.field_22787.field_1724 == null ? "" : Waypoints.dimension(this.field_22787),
               null,
               null,
               0
            )
         );
      }
   }

   private List<ToolScreen.Row> waypointRows(Settings s) {
      if (!this.confirm.isEmpty() && this.since(this.confirmAt) > 3.0F) {
         this.confirm = "";
      }

      ArrayList<ToolScreen.Row> rows = new ArrayList<>();
      rows.add(new ToolScreen.Toggle("Waypoints", "Show saved places · N saves where you stand", () -> s.waypoints, () -> s.waypoints = !s.waypoints));
      if (this.editing != null && !FieldTools.waypoints.points().contains(this.editing)) {
         this.editing = null;
      }

      if (this.editing != null) {
         Point p = this.editing;
         rows.add(new ToolScreen.Field("Name", "Up to 24 characters", "waypoint"));
         rows.add(new ToolScreen.Swatch("Color", "Beam, label and compass marker", () -> p.color, n -> {
            p.color = n | 0xFF000000;
            FieldTools.waypoints.changed();
         }));
         rows.add(new ToolScreen.Toggle("Visible", "Show this one in the world", () -> p.shown, () -> {
            p.shown = !p.shown;
            FieldTools.waypoints.changed();
         }));
         rows.add(
            new ToolScreen.Pills(
               "Move to",
               p.pos().method_23854() + " · " + Waypoints.title(p.dim),
               List.of(
                  new ToolScreen.Pill(
                     "Here",
                     false,
                     () -> this.move(p, this.field_22787.field_1724 == null ? null : this.field_22787.field_1724.method_24515(), "Join a world first")
                  ),
                  new ToolScreen.Pill("Aim", false, () -> this.move(p, this.aimed(), "Look at a block first"))
               )
            )
         );
         rows.add(new ToolScreen.Action("Editing", "Back to the list", "Done", true, this::doneEditing));
         return rows;
      } else {
         rows.add(new ToolScreen.Field("Name", "For the next one · empty gives it a number", "waypoint"));
         rows.add(
            new ToolScreen.Pills(
               "Save place",
               "Where you stand, the block looked at, or copied coordinates",
               List.of(
                  new ToolScreen.Pill(
                     "Here",
                     true,
                     () -> this.saveWaypoint(this.field_22787.field_1724 == null ? null : this.field_22787.field_1724.method_24515(), "Join a world first")
                  ),
                  new ToolScreen.Pill("Aim", false, () -> this.saveWaypoint(this.aimed(), "Look at a block first")),
                  new ToolScreen.Pill("Paste", false, () -> {
                     class_2338 at = Navigator.parse(this.field_22787.field_1774.method_1460());
                     this.saveWaypoint(at != null && at.method_10264() == Integer.MIN_VALUE ? null : at, "Copy coordinates such as 100 64 -200 first");
                  })
               )
            )
         );
         if (this.field_22787 != null && this.field_22787.field_1724 != null) {
            this.places(rows);
         }

         rows.add(new ToolScreen.Toggle("Light beams", "A column of light on each place", () -> s.wayBeams, () -> s.wayBeams = !s.wayBeams));
         rows.add(new ToolScreen.Toggle("Names", "Name and distance over each place", () -> s.wayNames, () -> s.wayNames = !s.wayNames));
         rows.add(new ToolScreen.Toggle("Last death", "Save where you died, in place of the one before", () -> s.wayDeath, () -> s.wayDeath = !s.wayDeath));
         rows.add(new ToolScreen.Toggle("Nether link", "Show Overworld places in the Nether and back, 8 to 1", () -> s.wayLink, () -> s.wayLink = !s.wayLink));
         rows.add(new ToolScreen.Stepper("Range", "Hide ones further away · 0 shows all", () -> s.wayRange, 0, 10000, 100, 1000, n -> s.wayRange = n));
         return rows;
      }
   }

   private void places(List<ToolScreen.Row> rows) {
      String dim = Waypoints.dimension(this.field_22787);
      class_2338 from = this.field_22787.field_1724.method_24515();

      for (Point p : FieldTools.waypoints.sorted(from, dim)) {
         boolean here = p.dim.equals(dim);
         String far = here ? Waypoints.length(Math.sqrt(p.pos().method_10262(from))) : Waypoints.title(p.dim);
         String about = (p.shown ? "" : "Hidden · ")
            + p.pos().method_23854()
            + " · "
            + (here ? Overlay.compass(from.method_10263() + 0.5, from.method_10260() + 0.5, p.pos()) : "in another dimension");
         rows.add(
            new ToolScreen.Pills(
               p.name + " · " + far,
               about,
               List.of(
                  new ToolScreen.Pill("Go", true, here ? () -> this.walkTo(p) : null),
                  new ToolScreen.Pill("Edit", false, () -> {
                     this.editing = p;
                     this.wayName = p.name;
                  }),
                  new ToolScreen.Pill(
                     this.confirm.equals("way:" + System.identityHashCode(p)) ? "Sure?" : "×",
                     false,
                     () -> this.sure("way:" + System.identityHashCode(p), () -> {
                        FieldTools.waypoints.remove(p);
                        message = "Deleted " + p.name;
                     })
                  )
               )
            )
         );
      }
   }

   private void saveWaypoint(class_2338 at, String problem) {
      if (at == null) {
         message = problem;
      } else {
         int had = FieldTools.waypoints.points().size();
         message = FieldTools.waypoints.add(this.wayName, at, Waypoints.dimension(this.field_22787));
         if (FieldTools.waypoints.points().size() > had) {
            this.wayName = "";
            FieldTools.settings.waypoints = true;
            Notifications.post(dev.foundation.game.Notifications.Kind.SUCCESS, "Waypoint saved", message);
         }
      }
   }

   private void move(Point p, class_2338 at, String problem) {
      if (at == null) {
         message = problem;
      } else {
         p.x = at.method_10263();
         p.y = at.method_10264();
         p.z = at.method_10260();
         p.dim = Waypoints.dimension(this.field_22787);
         FieldTools.waypoints.changed();
         message = "Moved " + p.name;
      }
   }

   private void doneEditing() {
      this.editing = null;
      this.typing = false;
      this.wayName = "";
   }

   private void renamed() {
      String name = Waypoints.clean(this.wayName);
      if (this.editing != null && name != null) {
         this.editing.name = name;
         FieldTools.waypoints.changed();
      }
   }

   private void walkTo(Point p) {
      this.destination(p.pos(), "");
      FieldTools.navigator.start(this.field_22787);
      if (FieldTools.navigator.active()) {
         this.method_25419();
      } else {
         message = FieldTools.navigator.status();
      }
   }

   private static Path presetFolder() {
      return FieldTools.folder.resolve("presets");
   }

   private void readPresets() {
      this.presets = new LinkedHashMap<>();

      for (String name : Presets.list(presetFolder())) {
         String about;
         try {
            List<String> on = Presets.read(presetFolder(), name).enabled();
            about = on.isEmpty() ? "Everything off" : String.join(", ", on);
         } catch (IOException var5) {
            about = var5.getMessage();
         }

         this.presets.put(name, about);
      }
   }

   private List<ToolScreen.Row> presetRows(Settings s) {
      if (this.presets == null) {
         this.readPresets();
      }

      if (!this.confirm.isEmpty() && this.since(this.confirmAt) > 3.0F) {
         this.confirm = "";
      }

      List<String> on = s.enabled();
      ArrayList<ToolScreen.Row> rows = new ArrayList<>();
      rows.add(new ToolScreen.Field("New config", "Type a name and press Enter. Empty gives it a number", "preset"));
      rows.add(
         new ToolScreen.Action(
            "Save current", on.isEmpty() ? "Everything is off right now" : "On now: " + String.join(", ", on), "Save", true, this::savePreset
         )
      );
      this.presets
         .forEach(
            (name, about) -> rows.add(
               new ToolScreen.Pills(
                  name,
                  about,
                  List.of(
                     new ToolScreen.Pill(
                        "Load", !loaded.equals(name), () -> this.run("Loaded " + name, dev.foundation.game.Notifications.Kind.CONFIG_LOADED, () -> {
                           Presets.load(presetFolder(), name, FieldTools.settings);
                           if (Live.on) {
                              FieldTools.settings.pvpOff();
                           }

                           loaded = name;
                        })
                     ),
                     new ToolScreen.Pill(
                        this.confirm.equals("save:" + name) ? "Sure?" : "Update",
                        false,
                        () -> this.sure("save:" + name, () -> this.run("Updated " + name, dev.foundation.game.Notifications.Kind.CONFIG_SAVED, () -> {
                           Presets.save(presetFolder(), name, FieldTools.settings);
                           loaded = name;
                        }))
                     ),
                     new ToolScreen.Pill(
                        this.confirm.equals("delete:" + name) ? "Sure?" : "×",
                        false,
                        () -> this.sure("delete:" + name, () -> this.run("Deleted " + name, dev.foundation.game.Notifications.Kind.INFO, () -> {
                           Presets.delete(presetFolder(), name);
                           if (loaded.equals(name)) {
                              loaded = "";
                           }
                        }))
                     )
                  )
               )
            )
         );
      rows.add(new ToolScreen.Action("All modules", "Switch everything off", "Turn off", false, () -> {
         s.allOff();
         message = "Everything is off";
      }));
      return rows;
   }

   private void run(String done, dev.foundation.game.Notifications.Kind kind, ToolScreen.FileWork work) {
      try {
         work.run();
         message = done;

         Notifications.post(kind, switch (kind) {
            case CONFIG_LOADED -> "Config loaded";
            case CONFIG_SAVED -> "Config saved";
            default -> "Configs";
         }, done);
      } catch (IOException var5) {
         message = var5.getMessage() == null ? "Could not use that preset" : var5.getMessage();
         Notifications.post(dev.foundation.game.Notifications.Kind.ERROR, "Config", message);
      }

      this.readPresets();
   }

   private void sure(String what, Runnable action) {
      if (this.confirm.equals(what)) {
         this.confirm = "";
         action.run();
      } else {
         this.confirm = what;
         this.confirmAt = System.nanoTime();
      }
   }

   private void savePreset() {
      if (this.presets == null) {
         this.readPresets();
      }

      String name = this.presetName.strip();
      if (name.isEmpty()) {
         int n = 1;

         while (this.taken("Preset " + n)) {
            n++;
         }

         name = "Preset " + n;
      }

      if (this.taken(name)) {
         message = "That name is taken · use Update on it";
      } else if (this.presets.size() >= 50) {
         message = "Delete a preset first";
      } else {
         String chosen = name;
         this.run("Saved " + chosen, dev.foundation.game.Notifications.Kind.CONFIG_SAVED, () -> Presets.save(presetFolder(), chosen, FieldTools.settings));
         if (this.taken(chosen)) {
            this.presetName = "";
            loaded = chosen;
         }
      }
   }

   private boolean taken(String name) {
      return this.presets.keySet().stream().anyMatch(name::equalsIgnoreCase);
   }

   private void chooseTheme(String name) {
      message = Theme.choose(name);
      Notifications.post(dev.foundation.game.Notifications.Kind.INFO, "Theme", name);
      this.cachedCats = null;
   }

   private List<ToolScreen.Row> themeRows(Settings s) {
      ArrayList<ToolScreen.Row> rows = new ArrayList<>();
      ArrayList<String> names = new ArrayList<>(Theme.all());
      if (!names.contains(s.theme)) {
         names.add(s.theme);
      }

      rows.add(
         new ToolScreen.Choice(
            "Theme",
            "Built-in and saved themes",
            () -> s.theme,
            () -> this.chooseTheme(names.get(Math.floorMod(names.indexOf(s.theme) + 1, names.size()))),
            () -> this.chooseTheme(names.get(Math.floorMod(names.indexOf(s.theme) - 1, names.size()))),
            names,
            i -> this.chooseTheme(names.get(i))
         )
      );
      String[] about = new String[]{
         "Highlights, switches and sliders",
         "Gradients and pressed states",
         "Behind the menu",
         "Panels and cards",
         "Buttons, fields and popups",
         "Modules that are on",
         "Names and values",
         "Descriptions and labels",
         "Hairlines around surfaces",
         "Errors and warnings"
      };

      for (int i = 0; i < 10; i++) {
         int index = i;
         rows.add(new ToolScreen.Swatch(Palette.COLOR_NAMES[i], about[i], () -> s.palette.color(index), v -> {
            s.palette.color(index, v);
            Theme.edited();
         }, index == 8));
      }

      rows.add(new ToolScreen.Stepper("Shadow", "Strength of soft shadows, percent", () -> s.palette.shadow, 0, 100, 5, 20, n -> {
         s.palette.shadow = n;
         Theme.edited();
      }));
      rows.add(new ToolScreen.Stepper("Background blur", "Blur and frost behind menus · 0 turns blur off", () -> s.palette.blur, 0, 100, 5, 20, n -> {
         s.palette.blur = n;
         Theme.edited();
      }));
      rows.add(new ToolScreen.Stepper("Corner radius", "Pixels, for panels and cards", () -> s.palette.radius, 0, 14, 1, 2, n -> {
         s.palette.radius = n;
         Theme.edited();
      }));
      rows.add(new ToolScreen.Stepper("UI opacity", "Surface opacity, percent", () -> s.palette.opacity, 40, 100, 2, 10, n -> {
         s.palette.opacity = n;
         Theme.edited();
      }));
      rows.add(new ToolScreen.Stepper("Font size", "Menu text and controls, percent", () -> s.palette.fontSize, 80, 130, 5, 10, n -> {
         s.palette.fontSize = n;
         Theme.edited();
      }));
      rows.add(new ToolScreen.Stepper("Animation speed", "Percent · higher is faster", () -> s.palette.speed, 25, 300, 5, 25, n -> {
         s.palette.speed = n;
         Theme.edited();
      }));
      rows.add(new ToolScreen.Field("Theme name", "Name to save this theme under", "theme"));
      boolean saved = Theme.saved().contains(s.theme);
      rows.add(
         new ToolScreen.Pills(
            "Custom theme",
            "Custom".equals(s.theme) ? "Unsaved changes · type a name, then Save" : "Save, share by clipboard, or delete",
            List.of(
               new ToolScreen.Pill("Save", true, () -> {
                  String n = this.themeName.isBlank() ? (saved ? s.theme : "") : this.themeName.strip();
                  message = n.isEmpty() ? "Type a theme name first" : Theme.save(n);
                  if (message.startsWith("Saved")) {
                     this.themeName = "";
                     Notifications.post(dev.foundation.game.Notifications.Kind.SUCCESS, "Theme saved", n);
                  }

                  this.cachedCats = null;
               }),
               new ToolScreen.Pill("Export", false, () -> {
                  this.field_22787.field_1774.method_1455(Theme.export());
                  message = "Theme copied to the clipboard";
                  Notifications.post(dev.foundation.game.Notifications.Kind.SUCCESS, "Theme exported", "Copied to the clipboard");
               }),
               new ToolScreen.Pill(
                  "Import",
                  false,
                  () -> {
                     message = Theme.importFrom(this.field_22787.field_1774.method_1460());
                     Notifications.post(
                        message.startsWith("Imported") ? dev.foundation.game.Notifications.Kind.SUCCESS : dev.foundation.game.Notifications.Kind.WARNING,
                        "Theme import",
                        message
                     );
                     this.cachedCats = null;
                  }
               ),
               new ToolScreen.Pill(this.confirm.equals("theme:" + s.theme) ? "Sure?" : "Delete", false, saved ? () -> this.sure("theme:" + s.theme, () -> {
                  message = Theme.delete(s.theme);
                  this.cachedCats = null;
               }) : null)
            )
         )
      );
      return rows;
   }

   private List<ToolScreen.Row> interfaceRows(Settings s) {
      return List.of(
         new ToolScreen.Stepper("Panel width", "Percent of the usual width", () -> s.menuWidth, 80, 140, 5, 10, n -> s.menuWidth = n),
         new ToolScreen.Stepper("Panel opacity", "Percent, on top of the theme's opacity", () -> s.menuOpacity, 40, 100, 5, 10, n -> s.menuOpacity = n),
         new ToolScreen.Toggle("Compact rows", "Small rows, descriptions in tooltips and the footer", () -> s.menuCompact, () -> s.menuCompact = !s.menuCompact),
         new ToolScreen.Toggle("Keybind labels", "Show each module's key on its line", () -> s.keybindLabels, () -> s.keybindLabels = !s.keybindLabels),
         new ToolScreen.Toggle(
            "Descriptions on hover", "Tooltips after a short wait", () -> s.hoverDescriptions, () -> s.hoverDescriptions = !s.hoverDescriptions
         ),
         new ToolScreen.Toggle("Reduced motion", "Changes happen at once, nothing slides", () -> s.reducedMotion, () -> s.reducedMotion = !s.reducedMotion),
         new ToolScreen.Toggle(
            "Performance mode", "No blur, shadows, glows or drifting light", () -> s.performanceMode, () -> s.performanceMode = !s.performanceMode
         ),
         new ToolScreen.Action("Layout", "Put every category back in its usual place", "Reset", false, s.menuSpots.isEmpty() ? null : () -> s.menuSpots.clear()),
         new ToolScreen.Action("Pins", s.menuPinned.size() + " pinned", "Clear", false, s.menuPinned.isEmpty() ? null : () -> s.menuPinned.clear()),
         new ToolScreen.Action("Favorites", s.menuFavorites.size() + " starred", "Clear", false, s.menuFavorites.isEmpty() ? null : () -> {
            s.menuFavorites.clear();
            this.cachedCats = null;
         }),
         new ToolScreen.Action(
            "Recent",
            s.menuRecent.isEmpty() ? "Nothing yet" : String.join(", ", s.menuRecent),
            "Clear",
            false,
            s.menuRecent.isEmpty() ? null : () -> s.menuRecent.clear()
         )
      );
   }

   private List<ToolScreen.Row> notificationRows(Settings s) {
      return List.of(
         new ToolScreen.Toggle("Notifications", "Off sends messages to the action bar", () -> s.notify, () -> s.notify = !s.notify),
         new ToolScreen.Toggle("Module switches", "A notice when a module turns on or off", () -> s.notifyModules, () -> s.notifyModules = !s.notifyModules),
         new ToolScreen.Toggle("Sounds", "A soft click with each one", () -> s.notifySound, () -> s.notifySound = !s.notifySound),
         new ToolScreen.Stepper("Duration", "Seconds on screen", () -> s.notifyTime, 1, 10, 1, 2, n -> s.notifyTime = n),
         new ToolScreen.Stepper("Max visible", "How many at once", () -> s.notifyMax, 1, 8, 1, 2, n -> s.notifyMax = n),
         new ToolScreen.Stepper("Opacity", "Percent", () -> s.notifyOpacity, 30, 100, 5, 10, n -> s.notifyOpacity = n),
         pick(
            "Position",
            "Corner of the screen",
            new String[]{"Top left", "Top right", "Bottom left", "Bottom right"},
            () -> s.notifyCorner,
            n -> s.notifyCorner = n
         ),
         new ToolScreen.Pills(
            "Preview",
            "Show one of each kind",
            List.of(
               new ToolScreen.Pill(
                  "Success", false, () -> Notifications.post(dev.foundation.game.Notifications.Kind.SUCCESS, "Success", "Everything went fine")
               ),
               new ToolScreen.Pill("Warning", false, () -> Notifications.post(dev.foundation.game.Notifications.Kind.WARNING, "Warning", "Check this setting")),
               new ToolScreen.Pill("Error", false, () -> Notifications.post(dev.foundation.game.Notifications.Kind.ERROR, "Error", "Something failed")),
               new ToolScreen.Pill("Info", false, () -> Notifications.post(dev.foundation.game.Notifications.Kind.INFO, "Information", "Just so you know"))
            )
         )
      );
   }

   private static Spot spotOf(Settings s, String id) {
      return (Spot)s.hud.computeIfAbsent(id, Hud::defaults);
   }

   private List<ToolScreen.Row> hudRows(Settings s) {
      ArrayList<ToolScreen.Row> rows = new ArrayList<>();
      rows.add(
         new ToolScreen.Action("HUD Editor", "Drag, resize and style every element", "Open", true, () -> this.field_22787.method_1507(new HudEditor(this)))
      );

      for (String id : Hud.ORDER) {
         rows.add(
            new ToolScreen.Toggle(
               Hud.title(id),
               "Show " + Hud.title(id).toLowerCase(Locale.ROOT),
               () -> spotOf(s, id).visible,
               () -> spotOf(s, id).visible = !spotOf(s, id).visible
            )
         );
      }

      rows.add(new ToolScreen.Multi("Watermark parts", "What the watermark shows", List.of("FPS", "Ping", "Clock", "Username"), i -> {
         return switch (i) {
            case 0 -> s.wmFps;
            case 1 -> s.wmPing;
            case 2 -> s.wmTime;
            default -> s.wmName;
         };
      }, i -> {
         switch (i) {
            case 0:
               s.wmFps = !s.wmFps;
               break;
            case 1:
               s.wmPing = !s.wmPing;
               break;
            case 2:
               s.wmTime = !s.wmTime;
               break;
            default:
               s.wmName = !s.wmName;
         }
      }));
      rows.add(pick("List alignment", "Side the module list lines up on", new String[]{"Auto", "Left", "Right"}, () -> s.listAlign, n -> s.listAlign = n));
      rows.add(new ToolScreen.Toggle("List background", "A backing behind each line", () -> s.listBackground, () -> s.listBackground = !s.listBackground));
      rows.add(new ToolScreen.Toggle("List side bars", "Accent bar on the aligned side", () -> s.listBars, () -> s.listBars = !s.listBars));
      rows.add(new ToolScreen.Toggle("List mode labels", "Each module's mode after its name", () -> s.listModes, () -> s.listModes = !s.listModes));
      rows.add(
         new ToolScreen.Toggle(
            "List gradient text", "Names shade from accent to secondary accent", () -> s.listGradient, () -> s.listGradient = !s.listGradient
         )
      );
      rows.add(new ToolScreen.Stepper("List spacing", "Pixels between lines", () -> s.listSpacing, 0, 6, 1, 2, n -> s.listSpacing = n));
      rows.add(new ToolScreen.Action("Positions", "Every element back in its usual place", "Reset", false, s.hud.isEmpty() ? null : () -> s.hud.clear()));
      return rows;
   }

   public boolean method_25400(class_11905 input) {
      if (this.capturing < 0 && this.binding.isEmpty() && !this.swallowChar && this.shuttingAt == 0L) {
         String typed = input.method_74226();
         if (this.typing && this.typingFor.equals("num")) {
            if (typed.matches("[0-9]") && this.numText.length() < 9) {
               this.numText = this.numText + typed;
            } else if (typed.equals("-") && this.numText.isEmpty() && this.numRow != null && this.numRow.min() < 0) {
               this.numText = "-";
            }

            return true;
         } else if (this.typing && this.typingFor.equals("hex")) {
            if (typed.matches("[0-9a-fA-F]") && this.hexText.length() < 8) {
               this.hexText = this.hexText + typed.toUpperCase(Locale.ROOT);
               Integer c = Theme.parseHex(this.hexText);
               if (c != null && this.pickRow != null) {
                  if (!this.pickRow.alpha()) {
                     c = c | 0xFF000000;
                  }

                  this.pickRow.set().accept(c);
                  float[] v = hsv(c);
                  this.hue = v[0];
                  this.sat = v[1];
                  this.val = v[2];
                  this.alphaPick = (c >>> 24) / 255.0F;
               }
            }

            return true;
         } else if (this.typing && this.typingFor.equals("block")) {
            String ch = typed.toLowerCase(Locale.ROOT);
            if (this.blockQuery.length() < 40 && ch.matches("[a-z0-9_: ./-]")) {
               this.blockQuery = this.blockQuery + ch;
               this.cachedCats = null;
            }

            return true;
         } else if (this.typing && this.typingFor.equals("theme")) {
            String next = this.themeName + typed;
            if (next.length() <= 24 && typed.matches("[A-Za-z0-9 _-]")) {
               this.themeName = next;
            }

            return true;
         } else if (this.typing && (this.typingFor.equals("caSeed") || this.typingFor.equals("pbTp") || this.typingFor.equals("pbMenu"))) {
            if (this.typingFor.equals("caSeed")) {
               if (typed.matches("[0-9-]") && FieldTools.settings.caSeed.length() < 24) {
                  FieldTools.settings.caSeed = FieldTools.settings.caSeed + typed;
               }
            } else if (this.typingFor.equals("pbTp")) {
               String cur = FieldTools.settings.pbTpCommand;
               if (typed.matches("[ -~]") && !typed.equals("\u00a7") && cur.length() + typed.length() <= 48) {
                  FieldTools.settings.pbTpCommand = cur + typed;
               }
            } else {
               String cur = FieldTools.settings.pbMenuItem;
               if (typed.matches("[ -~]") && !typed.equals("\u00a7") && cur.length() + typed.length() <= 48) {
                  FieldTools.settings.pbMenuItem = cur + typed;
               }
            }
            return true;
         } else {
            if (!this.typing && !workspace) {
               this.typing = true;
               this.typingFor = "search";
            }

            if (!this.typing) {
               return super.method_25400(input);
            } else if (this.typingFor.equals("search")) {
               if (this.query.length() < 24 && (!this.query.isEmpty() || !typed.isBlank())) {
                  this.query = this.query + typed;
                  this.keyboardFocus = false;
               }

               return true;
            } else if (this.typingFor.equals("waypoint")) {
               String now = this.wayName + typed;
               if (now.length() <= 24 && Waypoints.clean("a" + typed + "a").length() == typed.length() + 2) {
                  this.wayName = now;
                  this.renamed();
               }

               return true;
            } else {
               String next = this.presetName + typed;
               if (next.length() <= 24 && Presets.valid("a" + typed + "a")) {
                  this.presetName = next;
               }

               return true;
            }
         }
      } else {
         this.swallowChar = false;
         return true;
      }
   }

   private List<ToolScreen.Category> categories() {
      return this.categories(FieldTools.settings);
   }

   private List<ToolScreen.Category> categories(Settings s) {
      List<Kind> kinds = List.of(Kind.values());
      ArrayList<ToolScreen.Row> finder = new ArrayList<>(
         List.of(
            new ToolScreen.Toggle("Base Finder", "Scan loaded chunks for player builds", () -> s.bases, () -> s.bases = !s.bases),
            pick("Scoring", "How clues are weighed", Mode.values(), m -> m.title, () -> s.mode, m -> s.mode = m),
            new ToolScreen.Choice("Sensitivity", "Preset for score and clue variety", () -> {
               Preset px = s.preset();
               return px == null ? "Custom" : px.title;
            }, s::nextPreset, () -> s.cyclePreset(-1), Arrays.stream(Preset.values()).map(px -> px.title).toList(), i -> {
               Preset px = Preset.values()[i];
               s.threshold = px.threshold;
               s.variety = px.variety;
            }),
            new ToolScreen.Stepper("Range", "Search radius in blocks", () -> s.range, 16, 128, 8, 32, n -> s.range = n),
            new ToolScreen.Stepper("Min. score", "Points needed to show a result", () -> s.threshold, 1, 80, 1, 5, n -> s.threshold = n),
            new ToolScreen.Stepper("Clue types", "Different clue kinds required", () -> s.variety, 1, Kind.values().length, 1, 1, n -> s.variety = n),
            new ToolScreen.Multi(
               "Clues",
               "Which kinds of clue count: " + String.join(", ", kinds.stream().map(Enum::name).toList()),
               kinds.stream().map(Enum::name).toList(),
               i -> s.filters.contains(kinds.get(i)),
               i -> {
                  Kind kind = kinds.get(i);
                  if (!s.filters.remove(kind)) {
                     s.filters.add(kind);
                  }
               }
            )
         )
      );
      finder.add(new ToolScreen.Stepper("Height band", "Only bases this close to your height · 0 is all", () -> s.baseBand, 0, 256, 8, 32, n -> s.baseBand = n));
      finder.add(new ToolScreen.Toggle("Tracers", "Lines to results, even behind you", () -> s.baseTracers, () -> s.baseTracers = !s.baseTracers));
      finder.add(new ToolScreen.Swatch("Color", "Base marks, tracers and beams", () -> s.baseColor, n -> s.baseColor = n));

      String method = switch (s.method) {
         case BYPASS -> "Budding and crystal cells only";
         case LIGHT -> "Only cells with block light";
         case ANBS -> "Geode and growth in one section";
         default -> throw new MatchException(null, null);
      };
      Plan p = FieldTools.builder.plan();
      String build = FieldTools.builder.busy()
         ? FieldTools.builder.progressText()
         : (p == null ? "Import, preview and place" : p.source().getFileName().toString());
      ArrayList<ToolScreen.Pill> run = new ArrayList<>();
      if (FieldTools.builder.running()) {
         run.add(new ToolScreen.Pill("Pause", false, () -> FieldTools.builder.pause("Paused")));
         run.add(new ToolScreen.Pill("Cancel", false, this::cancelBuild));
      } else if (FieldTools.builder.phase() == dev.foundation.game.AutoBuild.Phase.PAUSED) {
         run.add(new ToolScreen.Pill("Resume", true, () -> this.begin(true)));
         run.add(new ToolScreen.Pill("Cancel", false, this::cancelBuild));
      } else {
         run.add(new ToolScreen.Pill("Start", true, p != null && !loading ? () -> this.begin(false) : null));
      }
      String style = switch (s.boxStyle) {
         case GHOST -> "See-through copies of the real blocks";
         case HIGHLIGHT -> "Glowing tinted boxes with bright edges";
         case OUTLINE -> "Clean edges only";
         default -> throw new MatchException(null, null);
      };
      ArrayList<ToolScreen.Row> tap = new ArrayList<>(
         List.of(
            new ToolScreen.Toggle("WTap", "Interrupt forward input on hit", () -> s.tap, () -> s.tap = !s.tap),
            pick("Mode", "Classic, Random", Settings.tapModes, () -> s.tapMode, n -> s.tapMode = n),
            new ToolScreen.Stepper("Delay", "Ticks before interrupt", () -> s.tapMin, 0, 10, 1, 5, n -> s.tapMin = n)
         )
      );
      if (s.tapMode == 1) {
         tap.add(new ToolScreen.Stepper("Max delay", "Random upper bound in ticks", () -> s.tapMax, 0, 15, 1, 5, n -> s.tapMax = n));
      }

      tap.addAll(
         List.of(
            new ToolScreen.Stepper("Interrupt", "Ticks off forward", () -> s.tapLength, 1, 6, 1, 5, n -> s.tapLength = n),
            new ToolScreen.Toggle("Auto walk", "Advance toward a visible target", () -> s.tapWalk, () -> s.tapWalk = !s.tapWalk),
            new ToolScreen.Toggle("Status HUD", "Show movement state", () -> s.tapHud, () -> s.tapHud = !s.tapHud),
            new ToolScreen.Swatch("Accent", "Movement card", () -> s.tapColor, n -> s.tapColor = n)
         )
      );
      ArrayList<ToolScreen.Row> flair = new ArrayList<>(
         List.of(
            new ToolScreen.Toggle("Ribbon trail", "A fading ribbon follows you", () -> s.trail, () -> s.trail = !s.trail),
            new ToolScreen.Toggle("Halo", "Floats over you in third person", () -> s.halo, () -> s.halo = !s.halo),
            new ToolScreen.Toggle("Landing ripples", "Rings spread where you land", () -> s.ripples, () -> s.ripples = !s.ripples),
            new ToolScreen.Toggle("Fireflies", "Small lights drift around you", () -> s.fireflies, () -> s.fireflies = !s.fireflies),
            new ToolScreen.Toggle("Info strip", "FPS, position and speed", () -> s.infoStrip, () -> s.infoStrip = !s.infoStrip),
            new ToolScreen.Toggle("Wings", "Six glowing feathers a side, in third person", () -> s.wings, () -> s.wings = !s.wings),
            new ToolScreen.Toggle("Shards", "Five crystals circle you", () -> s.shards, () -> s.shards = !s.shards),
            new ToolScreen.Toggle("Footprints", "Glowing steps that fade behind you", () -> s.footprints, () -> s.footprints = !s.footprints),
            new ToolScreen.Toggle("Rainbow", "Cycle colors instead of one, in every effect", () -> s.rainbow, () -> s.rainbow = !s.rainbow)
         )
      );
      if (!s.rainbow) {
         flair.add(new ToolScreen.Swatch("Color", "Used when Rainbow is off", () -> s.flairColor, n -> s.flairColor = n));
      }

      List<ToolScreen.Category> all = List.of(
         new ToolScreen.Category(
            "Shield Breaker",
            Ui.id("display"),
            () -> s.breaker,
            List.of(
               new ToolScreen.Toggle("Shield Breaker", "Use a hotbar axe against raised shields", () -> s.breaker, () -> s.breaker = !s.breaker),
               new ToolScreen.Toggle("Restore slot", "Return after the axe strike", () -> s.restoreAxe, () -> s.restoreAxe = !s.restoreAxe)
            )
         ),
         new ToolScreen.Category(
            "Hit Select",
            Ui.id("display"),
            () -> s.hitSelect,
            List.of(
               new ToolScreen.Toggle("Hit Select", "Time manual and TriggerBot hits", () -> s.hitSelect, () -> s.hitSelect = !s.hitSelect),
               new ToolScreen.Stepper("Hurt ticks", "Maximum remaining hurt ticks", () -> s.hitWindow, 0, 10, 1, 2, n -> s.hitWindow = n),
               new ToolScreen.Stepper("Charge %", "Minimum attack cooldown recovery", () -> s.hitCharge, 1, 100, 1, 5, n -> s.hitCharge = n)
            )
         ),
         new ToolScreen.Category(
            "Target HUD",
            Ui.id("display"),
            () -> s.targetHud,
            List.of(
               new ToolScreen.Toggle("Target HUD", "Health, armor, range and effects", () -> s.targetHud, () -> s.targetHud = !s.targetHud),
               new ToolScreen.Stepper("Hold time", "Ticks after looking away", () -> s.hudHold, 0, 100, 1, 5, n -> s.hudHold = n),
               new ToolScreen.Toggle("Effects", "Show visible active effects", () -> s.showEffects, () -> s.showEffects = !s.showEffects),
               new ToolScreen.Swatch("Accent", "Target card", () -> s.targetTint, n -> s.targetTint = n)
            )
         ),
         new ToolScreen.Category(
            "Auto Refill",
            Ui.id("display"),
            () -> s.refill,
            List.of(
               new ToolScreen.Toggle("Auto Refill", "Replace depleted hotbar stacks", () -> s.refill, () -> s.refill = !s.refill),
               new ToolScreen.Stepper("Delay", "Ticks after a slot empties", () -> s.refillDelay, 0, 20, 1, 5, n -> s.refillDelay = n)
            )
         ),
         new ToolScreen.Category(
            "TriggerBot",
            Ui.id("display"),
            () -> s.trigger,
            List.of(
               new ToolScreen.Toggle("TriggerBot", "Attack visible targets in reach", () -> s.trigger, () -> s.trigger = !s.trigger),
               pick("Mode", "Classic, Silent, Reactive", Settings.triggerModes, () -> s.triggerMode, n -> s.triggerMode = n),
               new ToolScreen.Stepper("Sensitivity", "Angular tolerance in degrees", () -> s.sensitivity, 1, 25, 1, 5, n -> s.sensitivity = n),
               new ToolScreen.Stepper("Delay", "Ticks before attack", () -> s.reaction, 0, 20, 1, 5, n -> s.reaction = n),
               new ToolScreen.Stepper("Variation", "Additional random ticks", () -> s.variation, 0, 10, 1, 5, n -> s.variation = n),
               new ToolScreen.Toggle("Low health", "Off prefers nearest", () -> s.triggerWeak, () -> s.triggerWeak = !s.triggerWeak),
               new ToolScreen.Toggle("Hostiles", "Include hostile mobs", () -> s.triggerMobs, () -> s.triggerMobs = !s.triggerMobs),
               new ToolScreen.Toggle("Target HUD", "Show target and timing", () -> s.triggerHud, () -> s.triggerHud = !s.triggerHud),
               new ToolScreen.Swatch("Accent", "Target card", () -> s.triggerColor, n -> s.triggerColor = n)
            )
         ),
         new ToolScreen.Category(
            "AimAssist",
            Ui.id("display"),
            () -> s.aim,
            List.of(
               new ToolScreen.Toggle("AimAssist", "Track visible targets", () -> s.aim, () -> s.aim = !s.aim),
               pick("Mode", "Classic, Silent, Smooth", Settings.aimModes, () -> s.aimMode, n -> s.aimMode = n),
               new ToolScreen.Stepper("Range", "Blocks", () -> s.aimRange, 1, 10, 1, 5, n -> s.aimRange = n),
               new ToolScreen.Stepper("Smoothness", "0 direct · 100 gradual", () -> s.aimSmooth, 0, 100, 1, 5, n -> s.aimSmooth = n),
               new ToolScreen.Stepper("Speed", "Degrees per tick", () -> s.aimSpeed, 1, 45, 1, 5, n -> s.aimSpeed = n),
               new ToolScreen.Stepper("FOV", "Full angle in degrees", () -> s.aimFov, 5, 180, 1, 5, n -> s.aimFov = n),
               new ToolScreen.Stepper("Variation", "Speed variation in percent", () -> s.aimVar, 0, 40, 1, 5, n -> s.aimVar = n),
               new ToolScreen.Toggle("Low health", "Off prefers nearest", () -> s.aimWeak, () -> s.aimWeak = !s.aimWeak),
               new ToolScreen.Toggle("Hostiles", "Include hostile mobs", () -> s.aimMobs, () -> s.aimMobs = !s.aimMobs),
               new ToolScreen.Toggle("Target HUD", "Show range and target", () -> s.aimHud, () -> s.aimHud = !s.aimHud),
               new ToolScreen.Swatch("Accent", "Aim card", () -> s.aimColor, n -> s.aimColor = n)
            )
         ),
         new ToolScreen.Category("WTap", Ui.id("display"), () -> s.tap, tap),
         new ToolScreen.Category("Auto Crystal", Ui.id("amethyst"), () -> s.autoCrystal, this.crystalRows(s)),
         new ToolScreen.Category("Anchor Macro", Ui.id("amethyst"), () -> s.anchorMacro, this.anchorRows(s)),
         new ToolScreen.Category("Auto Totem", Ui.id("display"), () -> s.autoTotem, this.totemRows(s)),
         new ToolScreen.Category(
            "Fast EXP",
            Ui.id("display"),
            () -> s.fastExp,
            List.of(
               new ToolScreen.Toggle("Fast EXP", "Hold RMB with XP bottles selected", () -> s.fastExp, () -> s.fastExp = !s.fastExp),
               new ToolScreen.Stepper("Throw rate", "Bottles per second at 20 ticks/s", () -> s.expRate, 1, 20, 1, 5, n -> s.expRate = n),
               new ToolScreen.Stepper("Bottle limit", "Per hold · 0 for unlimited", () -> s.expLimit, 0, 64, 1, 8, n -> s.expLimit = n),
               new ToolScreen.Toggle("Swing", "Animate each throw", () -> s.expSwing, () -> s.expSwing = !s.expSwing)
            )
         ),
         new ToolScreen.Category("Block ESP", Ui.id("finder"), () -> s.blockEsp, this.espRows(s)),
         new ToolScreen.Category(
            "Player Detector",
            Ui.id("finder"),
            () -> s.playerDetector,
            List.of(
               new ToolScreen.Toggle(
                  "Player Detector", "Loaded players and the locator bar", () -> s.playerDetector, () -> s.playerDetector = !s.playerDetector
               ),
               new ToolScreen.Toggle("Beams", "A column of light where each one is", () -> s.detectorBeams, () -> s.detectorBeams = !s.detectorBeams),
               new ToolScreen.Toggle("Tracers", "Lines to each one", () -> s.detectorTracers, () -> s.detectorTracers = !s.detectorTracers),
               new ToolScreen.Toggle(
                  "Arrows", "Around the crosshair, toward players off screen", () -> s.detectorArrows, () -> s.detectorArrows = !s.detectorArrows
               ),
               new ToolScreen.Toggle("List", "Names, distance and height on screen", () -> s.detectorList, () -> s.detectorList = !s.detectorList),
               new ToolScreen.Toggle("Alert", "A notice and a sound for someone new", () -> s.detectorAlerts, () -> s.detectorAlerts = !s.detectorAlerts),
               new ToolScreen.Stepper("Remember", "Seconds a lost player stays marked", () -> s.detectorKeep, 0, 600, 10, 60, n -> s.detectorKeep = n),
               new ToolScreen.Toggle(
                  "Lightning", "Far strikes, a hint that someone is there", () -> s.detectorThunder, () -> s.detectorThunder = !s.detectorThunder
               ),
               new ToolScreen.Toggle(
                  "World events", "Direction of Withers, End portals and dragon deaths", () -> s.detectorEvents, () -> s.detectorEvents = !s.detectorEvents
               ),
               new ToolScreen.Stepper(
                  "Keep signals", "Minutes a lightning or event mark stays", () -> s.detectorSignalMinutes, 1, 60, 1, 10, n -> s.detectorSignalMinutes = n
               ),
               new ToolScreen.Swatch("Color", "Everything the detector draws", () -> s.detectorColor, n -> s.detectorColor = n)
            )
         ),
         new ToolScreen.Category(
            "Vanish Detector",
            Ui.id("finder"),
            () -> s.vanishDetector,
            List.of(
               new ToolScreen.Toggle("Vanish Detector", "Spectators and vanished players", () -> s.vanishDetector, () -> s.vanishDetector = !s.vanishDetector),
               new ToolScreen.Toggle("Boxes", "Round each one, or where they were last seen", () -> s.vanishBoxes, () -> s.vanishBoxes = !s.vanishBoxes),
               new ToolScreen.Toggle("List", "Who and why, on the right", () -> s.vanishList, () -> s.vanishList = !s.vanishList),
               new ToolScreen.Toggle("Alert", "A notice and a sound for each one", () -> s.vanishAlerts, () -> s.vanishAlerts = !s.vanishAlerts)
            )
         ),
         new ToolScreen.Category("Storage ESP", Ui.id("finder"), () -> s.storageEsp, this.storageRows(s)),
         new ToolScreen.Category(
            "Spawner ESP",
            Ui.id("finder"),
            () -> s.spawnerEsp,
            List.of(
               new ToolScreen.Toggle("Spawner ESP", "Spawners through walls, with their mob", () -> s.spawnerEsp, () -> s.spawnerEsp = !s.spawnerEsp),
               new ToolScreen.Stepper("Range", "Chunks around you", () -> s.spawnerRange, 2, 32, 1, 4, n -> s.spawnerRange = n),
               new ToolScreen.Toggle("Trial spawners", "From trial chambers", () -> s.spawnerTrials, () -> s.spawnerTrials = !s.spawnerTrials),
               new ToolScreen.Toggle("Tracers", "Lines to each one", () -> s.spawnerTracers, () -> s.spawnerTracers = !s.spawnerTracers),
               new ToolScreen.Toggle("Notify", "Says when a new one turns up", () -> s.spawnerAlerts, () -> s.spawnerAlerts = !s.spawnerAlerts),
               new ToolScreen.Swatch("Color", "Boxes and lines", () -> s.spawnerColor, n -> s.spawnerColor = n)
            )
         ),
         new ToolScreen.Category(
            "Entity ESP",
            Ui.id("finder"),
            () -> s.entityEsp,
            List.of(
               new ToolScreen.Toggle("Entity ESP", "Everything the server sends, through walls", () -> s.entityEsp, () -> s.entityEsp = !s.entityEsp),
               new ToolScreen.Toggle("Players", "Invisible ones too", () -> s.entityPlayers, () -> s.entityPlayers = !s.entityPlayers),
               new ToolScreen.Toggle("Hostile mobs", "Monsters", () -> s.entityHostiles, () -> s.entityHostiles = !s.entityHostiles),
               new ToolScreen.Toggle("Creatures", "Animals, villagers and other mobs", () -> s.entityCreatures, () -> s.entityCreatures = !s.entityCreatures),
               new ToolScreen.Toggle("Items", "Dropped on the ground", () -> s.entityItems, () -> s.entityItems = !s.entityItems),
               new ToolScreen.Toggle(
                  "Everything else", "Vehicles, arrows, pearls, crystals and more", () -> s.entityOther, () -> s.entityOther = !s.entityOther
               ),
               new ToolScreen.Toggle("Names", "Name, distance and health", () -> s.entityNames, () -> s.entityNames = !s.entityNames),
               new ToolScreen.Toggle("Tracers", "Lines to players and mobs", () -> s.entityTracers, () -> s.entityTracers = !s.entityTracers),
               new ToolScreen.Swatch("Player color", "Boxes and lines", () -> s.entityPlayerColor, n -> s.entityPlayerColor = n),
               new ToolScreen.Swatch("Hostile color", "Boxes and lines", () -> s.entityHostileColor, n -> s.entityHostileColor = n),
               new ToolScreen.Swatch("Creature color", "Boxes and lines", () -> s.entityCreatureColor, n -> s.entityCreatureColor = n),
               new ToolScreen.Swatch("Item color", "Boxes", () -> s.entityItemColor, n -> s.entityItemColor = n)
            )
         ),
         new ToolScreen.Category("Base Finder", Ui.id("finder"), () -> s.bases, finder),
         new ToolScreen.Category(
            "Base ESP",
            Ui.id("finder"),
            () -> s.baseEsp,
            List.of(
               new ToolScreen.Toggle("Base ESP", "Storage and redstone clusters through walls", () -> s.baseEsp, () -> s.baseEsp = !s.baseEsp),
               new ToolScreen.Stepper("Below Y", "Only blocks under this height · 320 is every height", () -> s.baseEspY, -56, 320, 8, 64, n -> s.baseEspY = n),
               new ToolScreen.Stepper("Range", "Chunks around you", () -> s.baseEspRange, 2, 16, 1, 4, n -> s.baseEspRange = n),
               new ToolScreen.Stepper("Min. score", "A chest is 3, a shulker box 5, a repeater 2", () -> s.baseEspMin, 1, 60, 1, 5, n -> s.baseEspMin = n),
               new ToolScreen.Toggle(
                  "Skip structures", "Leaves out loot near spawners, vaults and ruins", () -> s.baseEspSkip, () -> s.baseEspSkip = !s.baseEspSkip
               ),
               new ToolScreen.Toggle("Tracers", "Lines to each cluster", () -> s.baseEspTracers, () -> s.baseEspTracers = !s.baseEspTracers),
               new ToolScreen.Toggle("Notify", "Says when a new cluster turns up", () -> s.baseEspAlerts, () -> s.baseEspAlerts = !s.baseEspAlerts),
               new ToolScreen.Swatch("Storage", "Chests, barrels, shulker boxes, hoppers", () -> s.baseEspStorage, n -> s.baseEspStorage = n),
               new ToolScreen.Swatch("Redstone", "Wire, repeaters, pistons and the like", () -> s.baseEspWire, n -> s.baseEspWire = n)
            )
         ),
         new ToolScreen.Category("Structures", Ui.id("finder"), () -> s.structures, this.structureRows(s)),
         new ToolScreen.Category(
            "Amethyst",
            Ui.id("amethyst"),
            () -> s.crystals,
            List.of(
               new ToolScreen.Toggle("Amethyst", "Find geodes with crystal growth", () -> s.crystals, () -> s.crystals = !s.crystals),
               pick("Method", method, Method.values(), m -> m.title, () -> s.method, m -> s.method = m),
               new ToolScreen.Stepper("Range", "Search radius in blocks", () -> s.crystalRange, 16, 128, 8, 32, n -> s.crystalRange = n),
               new ToolScreen.Stepper("Min. cells", "4×4×4 cells needed to show", () -> s.minimumCells, 1, 64, 1, 4, n -> s.minimumCells = n),
               new ToolScreen.Toggle("Tracers", "Lines to geodes, even behind you", () -> s.tracers, () -> s.tracers = !s.tracers),
               new ToolScreen.Swatch("Color", "Geode marks, tracers and beams", () -> s.crystalColor, n -> s.crystalColor = n)
            )
         ),
         new ToolScreen.Category("Waypoints", Ui.id("finder"), () -> s.waypoints, this.waypointRows(s)),
         new ToolScreen.Category(
            "Scan Display",
            Ui.id("display"),
            () -> false,
            List.of(
               new ToolScreen.Toggle("Mark results", "Show results in the world", () -> s.outlines, () -> s.outlines = !s.outlines),
               new ToolScreen.Toggle("Result cards", "Show findings on the HUD", () -> s.cards, () -> s.cards = !s.cards),
               new ToolScreen.Stepper("Max cards", "Cards shown at once", () -> s.maxCards, 1, 8, 1, 1, n -> s.maxCards = n),
               pick("Card order", "Which results come first", new String[]{"Nearest", "Strongest"}, () -> s.cardSort, n -> s.cardSort = n),
               new ToolScreen.Toggle("Height", "How far above or below you", () -> s.cardHeight, () -> s.cardHeight = !s.cardHeight),
               new ToolScreen.Toggle("New find notice", "Says when a base, geode or structure turns up", () -> s.findAlerts, () -> s.findAlerts = !s.findAlerts),
               new ToolScreen.Toggle("Save finds", "Keeps each one as a waypoint", () -> s.findSave, () -> s.findSave = !s.findSave),
               new ToolScreen.Toggle("Distance", "Show distance and direction", () -> s.distance, () -> s.distance = !s.distance),
               new ToolScreen.Stepper("Merge radius", "Join nearby results · 0 is off", () -> s.mergeRadius, 0, 64, 4, 16, n -> s.mergeRadius = n),
               pick("Scan load", "Frame time the scanner may use", Load.values(), l -> l.title, () -> s.load, l -> s.load = l),
               new ToolScreen.Stepper("Rescan", "Seconds between sweeps", () -> s.rescan, 1, 30, 1, 5, n -> s.rescan = n),
               new ToolScreen.Swatch("Card tint", "Background of result cards", () -> s.cardColor, n -> s.cardColor = n),
               new ToolScreen.Swatch("Card text", "Text on result cards", () -> s.textColor, n -> s.textColor = n)
            )
         ),
         new ToolScreen.Category(
            "AutoBuild",
            Ui.id("build"),
            FieldTools.builder::busy,
            List.of(
               new ToolScreen.Action("Workspace", build, "Open", true, () -> this.page(true)),
               new ToolScreen.Pills("Build", FieldTools.builder.status(), run),
               new ToolScreen.Toggle("Vanilla rules", "Smooth aim and real crosshair clicks", () -> s.natural, () -> s.natural = !s.natural),
               (ToolScreen.Row)(s.natural
                  ? new ToolScreen.Toggle("Restock hotbar", "Refill it from your inventory", () -> s.buildRestock, () -> s.buildRestock = !s.buildRestock)
                  : new ToolScreen.Choice("Restock hotbar", "Always on without vanilla rules", () -> "On", null, null)),
               new ToolScreen.Toggle(
                  "Use shulker boxes", "Places a carried box, takes blocks, picks it up again", () -> s.buildBoxes, () -> s.buildBoxes = !s.buildBoxes
               ),
               (ToolScreen.Row)(s.natural
                  ? new ToolScreen.Choice("Speed", "Managed by vanilla rules", () -> "Auto", null, null)
                  : new ToolScreen.Stepper("Speed", "Blocks placed per tick", () -> s.buildSpeed, 1, 8, 1, 2, n -> s.buildSpeed = n)),
               new ToolScreen.Toggle("Auto-walk", "Pathfind to the next part of the build", () -> s.autoWalk, () -> s.autoWalk = !s.autoWalk),
               (ToolScreen.Row)(s.natural
                  ? new ToolScreen.Choice("Strict aim", "Required by vanilla rules", () -> "On", null, null)
                  : new ToolScreen.Toggle("Strict aim", "Only click faces in line of sight", () -> s.strictAim, () -> s.strictAim = !s.strictAim)),
               new ToolScreen.Stepper(
                  "Stop when hurt", "After a hit at this health or less · 20 is any hit", () -> s.workHealth, 2, 20, 1, 4, n -> s.workHealth = n
               ),
               new ToolScreen.Toggle("Ghost preview", "Show blocks still to place", () -> Overlay.preview, () -> Overlay.preview = !Overlay.preview)
            )
         ),
         new ToolScreen.Category("Auto Dig", Ui.id("build"), FieldTools.digger::busy, this.digRows(s)),
         new ToolScreen.Category(
            "Path Finder",
            Ui.id("camera"),
            FieldTools.navigator::active,
            elytraRows(
               s,
               List.of(
                  new ToolScreen.Action(
                     "Path Finder",
                     FieldTools.navigator.status() + FieldTools.navigator.eta() + " · " + Shortcuts.label(FieldTools.settings.shortcuts[3]),
                     FieldTools.navigator.active() ? "Stop" : "Go",
                     true,
                     () -> {
                        FieldTools.navigator.toggle(this.field_22787);
                        if (FieldTools.navigator.active()) {
                           this.method_25419();
                        } else {
                           message = FieldTools.navigator.status();
                        }
                     }
                  ),
                  new ToolScreen.Pills(
                     "Destination",
                     destination(s),
                     List.of(
                        new ToolScreen.Pill("Aim", false, () -> this.destination(this.aimed(), "Look at a block first")),
                        new ToolScreen.Pill(
                           "Paste",
                           false,
                           () -> this.destination(Navigator.parse(this.field_22787.field_1774.method_1460()), "Copy coordinates such as 100 64 -200 first")
                        ),
                        new ToolScreen.Pill(
                           "Here",
                           false,
                           () -> this.destination(this.field_22787.field_1724 == null ? null : this.field_22787.field_1724.method_24515(), "Join a world first")
                        )
                     )
                  ),
                  new ToolScreen.Toggle("Open doors", "Wooden doors and gates", () -> s.navDoors, () -> s.navDoors = !s.navDoors),
                  new ToolScreen.Toggle("Place blocks", "Bridge gaps and pillar up walls", () -> s.navBridge, () -> s.navBridge = !s.navBridge),
                  new ToolScreen.Toggle(
                     "Mine through", "Breaks blocks when a way round is much longer. Needs a pickaxe", () -> s.navMine, () -> s.navMine = !s.navMine
                  ),
                  new ToolScreen.Toggle("Jump gaps", "Leap over one missing block", () -> s.navLeap, () -> s.navLeap = !s.navLeap),
                  new ToolScreen.Toggle("Swim", "Cross water", () -> s.navSwim, () -> s.navSwim = !s.navSwim),
                  new ToolScreen.Toggle("Sprint", "On straight, level stretches", () -> s.navSprint, () -> s.navSprint = !s.navSprint),
                  new ToolScreen.Stepper("Max drop", "Blocks to fall at most", () -> s.navDrop, 1, 3, 1, 1, n -> s.navDrop = n),
                  new ToolScreen.Toggle("Show route", "Draw the way ahead", () -> s.navShow, () -> s.navShow = !s.navShow)
               )
            )
         ),
         new ToolScreen.Category(
            "Base Hunt",
            Ui.id("camera"),
            FieldTools.hunt::active,
            List.of(
               new ToolScreen.Toggle(
                  "Base Hunt",
                  FieldTools.hunt.active() ? FieldTools.hunt.status() : "Turns Base ESP on. A movement key takes over",
                  FieldTools.hunt::active,
                  () -> {
                     FieldTools.hunt.toggle(this.field_22787);
                     message = FieldTools.hunt.status();
                  }
               ),
               new ToolScreen.Stepper("Depth", "Height to explore at", () -> s.huntY, -59, 0, 1, 8, n -> s.huntY = n),
               pick("Fresh base", "What to do when Base ESP finds one", BaseHunt.REACTIONS, () -> s.huntReact, n -> s.huntReact = n),
               new ToolScreen.Stepper("Stop short", "Blocks from the base to stop at", () -> s.huntStop, 4, 32, 1, 4, n -> s.huntStop = n),
               new ToolScreen.Toggle("Dig", "Tunnel where no cave leads on. Needs a pickaxe", () -> s.huntMine, () -> s.huntMine = !s.huntMine),
               new ToolScreen.Toggle("Save finds", "Keeps each one as a waypoint", () -> s.huntSave, () -> s.huntSave = !s.huntSave),
               new ToolScreen.Stepper(
                  "Stop when hurt", "After a hit at this health or less · 20 is any hit", () -> s.workHealth, 2, 20, 1, 4, n -> s.workHealth = n
               )
            )
         ),
         new ToolScreen.Category("Task Queue", Ui.id("display"), FieldTools.queue::busy, this.queueRows(s)),
         new ToolScreen.Category(
            "Auto Eat",
            Ui.id("display"),
            () -> s.autoEat,
            List.of(
               new ToolScreen.Toggle("Auto Eat", "Eats from your inventory, never anything harmful", () -> s.autoEat, () -> s.autoEat = !s.autoEat),
               new ToolScreen.Stepper("Eat at", "Hunger points left, 20 is a full bar", () -> s.eatAt, 1, 19, 1, 4, n -> s.eatAt = n),
               new ToolScreen.Toggle("When hurt", "Also below 70% health, so you heal", () -> s.eatHurt, () -> s.eatHurt = !s.eatHurt),
               new ToolScreen.Toggle("Golden apples", "Use them when nothing else is left", () -> s.eatGolden, () -> s.eatGolden = !s.eatGolden),
               new ToolScreen.Toggle(
                  "Golden rescue", "A golden apple when health runs low, even when full", () -> s.eatRescue, () -> s.eatRescue = !s.eatRescue
               ),
               new ToolScreen.Stepper("Rescue at", "Health points for the golden apple", () -> s.eatRescueAt, 2, 18, 1, 4, n -> s.eatRescueAt = n),
               new ToolScreen.Toggle("Out of food", "Says when you are hungry and carry nothing safe", () -> s.eatWarn, () -> s.eatWarn = !s.eatWarn)
            )
         ),
         new ToolScreen.Category(
            "Auto Tool",
            Ui.id("build"),
            () -> s.autoTool,
            List.of(
               new ToolScreen.Toggle("Auto Tool", "Takes the quickest tool when you mine", () -> s.autoTool, () -> s.autoTool = !s.autoTool),
               pick("Prefer", "Smart: Fortune for ores, Silk Touch for glass, ice and shelves", Settings.PREFER, () -> s.toolPrefer, n -> s.toolPrefer = n),
               new ToolScreen.Toggle("All slots", "Look outside the hotbar too", () -> s.toolBag, () -> s.toolBag = !s.toolBag),
               new ToolScreen.Toggle("Switch back", "Hold the item from before again afterwards", () -> s.toolBack, () -> s.toolBack = !s.toolBack)
            )
         ),
         new ToolScreen.Category(
            "Tool Saver",
            Ui.id("build"),
            () -> s.toolSaver,
            List.of(
               new ToolScreen.Toggle("Tool Saver", "Swaps or stops before a tool breaks", () -> s.toolSaver, () -> s.toolSaver = !s.toolSaver),
               new ToolScreen.Stepper("Uses left", "Stop at this many. Sneak to mine anyway", () -> s.toolMin, 2, 200, 1, 10, n -> s.toolMin = n),
               new ToolScreen.Toggle("Armor notice", "Says when armor or an elytra has under a tenth left", () -> s.gearWarn, () -> s.gearWarn = !s.gearWarn)
            )
         ),
         new ToolScreen.Category(
            "World Effects",
            Ui.id("visuals"),
            () -> s.beams || s.sonar || s.compass,
            List.of(
               pick("Box style", style, BoxStyle.values(), b -> b.title, () -> s.boxStyle, b -> s.boxStyle = b),
               new ToolScreen.Stepper("Strength", "How solid ghosts and highlights look", () -> s.ghostOpacity, 10, 90, 5, 20, n -> s.ghostOpacity = n),
               new ToolScreen.Toggle("Light beams", "Columns of light over results", () -> s.beams, () -> s.beams = !s.beams),
               new ToolScreen.Toggle("Sonar pulse", "A ring sweeps out with each scan", () -> s.sonar, () -> s.sonar = !s.sonar),
               new ToolScreen.Toggle("Build bursts", "Blocks flash as they land", () -> s.buildFx, () -> s.buildFx = !s.buildFx),
               new ToolScreen.Toggle("Compass", "Bearing strip with result markers", () -> s.compass, () -> s.compass = !s.compass),
               pick("Quality", "How many particles and lines effects use", new String[]{"Low", "Medium", "High"}, () -> s.fxQuality, n -> s.fxQuality = n),
               new ToolScreen.Stepper("FPS guard", "Effects thin out under this frame rate · 0 is off", () -> s.fxGuard, 0, 120, 5, 15, n -> s.fxGuard = n),
               new ToolScreen.Choice(
                  "Frame cost", "Time all world effects take in one frame", () -> String.format(Locale.ROOT, "%.2f ms", Fx.cost / 1000.0F), null, null
               )
            )
         ),
         new ToolScreen.Category(
            "Flair", Ui.id("visuals"), () -> s.trail || s.halo || s.ripples || s.fireflies || s.infoStrip || s.wings || s.shards || s.footprints, flair
         ),
         new ToolScreen.Category(
            "Elytra FX",
            Ui.id("visuals"),
            () -> s.elytraFx,
            List.of(
               new ToolScreen.Toggle("Elytra FX", "Effects while you glide", () -> s.elytraFx, () -> s.elytraFx = !s.elytraFx),
               new ToolScreen.Toggle("Wingtip trails", "Two ribbons in the air behind you", () -> s.tips, () -> s.tips = !s.tips),
               new ToolScreen.Toggle("Speed lines", "Air rushing past once you are fast", () -> s.speedLines, () -> s.speedLines = !s.speedLines),
               new ToolScreen.Toggle("Landing mark", "A ring where your course meets the ground", () -> s.landing, () -> s.landing = !s.landing),
               new ToolScreen.Toggle("Flight HUD", "Speed, height, rockets and elytra wear", () -> s.flightHud, () -> s.flightHud = !s.flightHud)
            )
         ),
         new ToolScreen.Category(
            "Hit FX",
            Ui.id("visuals"),
            () -> s.hitFx,
            List.of(
               new ToolScreen.Toggle("Hit FX", "Effects for your hits. Only looks", () -> s.hitFx, () -> s.hitFx = !s.hitFx),
               new ToolScreen.Toggle("Sparks", "Fly off what you hit, golden on a critical", () -> s.sparks, () -> s.sparks = !s.sparks),
               new ToolScreen.Toggle("Damage numbers", "The health each hit took", () -> s.damage, () -> s.damage = !s.damage),
               new ToolScreen.Toggle("Kill effect", "When something you hit dies", () -> s.killFx, () -> s.killFx = !s.killFx),
               pick("Kill style", "Rising souls, a burst or a bolt", Settings.KILLS, () -> s.killStyle, n -> s.killStyle = n),
               new ToolScreen.Toggle("Totem burst", "Rings and shards when anyone's totem pops", () -> s.popFx, () -> s.popFx = !s.popFx)
            )
         ),
         new ToolScreen.Category(
            "Crystal FX",
            Ui.id("visuals"),
            () -> s.crystalFx,
            List.of(
               new ToolScreen.Toggle("Crystal FX", "Loops of light around end crystals", () -> s.crystalFx, () -> s.crystalFx = !s.crystalFx),
               (ToolScreen.Row)(Live.on
                  ? new ToolScreen.Choice("Size", "Needs a start with Foundation installed", () -> "100", null, null)
                  : new ToolScreen.Stepper(
                     "Size", "Percent of the usual size. Hitboxes stay the same", () -> s.crystalSize, 50, 200, 5, 25, n -> s.crystalSize = n
                  )),
               new ToolScreen.Stepper("Spin", "Percent of the usual speed · 0 stands still", () -> s.crystalSpin, 0, 300, 10, 50, n -> s.crystalSpin = n),
               new ToolScreen.Swatch("Color", "Used when Rainbow is off", () -> s.crystalTint, n -> s.crystalTint = n)
            )
         ),
         new ToolScreen.Category(
            "Ambience",
            Ui.id("visuals"),
            () -> s.ambience,
            List.of(
               new ToolScreen.Toggle("Ambience", "Weather, sky and northern lights", () -> s.ambience, () -> s.ambience = !s.ambience),
               pick("Weather", "What drifts through the air", Fx.WEATHER, () -> s.weather, n -> s.weather = n),
               new ToolScreen.Stepper("Amount", "Percent", () -> s.weatherAmount, 10, 100, 5, 20, n -> s.weatherAmount = n),
               new ToolScreen.Toggle("Aurora", "Northern lights at night and in the End", () -> s.aurora, () -> s.aurora = !s.aurora),
               new ToolScreen.Toggle("Sky tint", "A wash of color over the sky", () -> s.skyTint, () -> s.skyTint = !s.skyTint),
               new ToolScreen.Stepper("Tint strength", "Percent", () -> s.skyStrength, 5, 100, 5, 20, n -> s.skyStrength = n),
               new ToolScreen.Swatch("Tint color", "Strongest at the horizon", () -> s.skyColor, n -> s.skyColor = n)
            )
         ),
         new ToolScreen.Category(
            "Block Highlight",
            Ui.id("visuals"),
            () -> s.blockGlide,
            List.of(
               new ToolScreen.Toggle(
                  "Block Highlight", "Glides between blocks and fills up while you mine", () -> s.blockGlide, () -> s.blockGlide = !s.blockGlide
               ),
               new ToolScreen.Swatch("Color", "Used when Rainbow is off", () -> s.highlightColor, n -> s.highlightColor = n)
            )
         ),
         new ToolScreen.Category(
            "Crosshair",
            Ui.id("visuals"),
            () -> s.crosshair,
            List.of(
               new ToolScreen.Toggle("Crosshair", "In place of the game's own", () -> s.crosshair, () -> s.crosshair = !s.crosshair),
               pick("Style", "Cross, dot, circle or corners", Fx.CROSSES, () -> s.crossStyle, n -> s.crossStyle = n),
               new ToolScreen.Stepper("Size", "Length of the lines", () -> s.crossSize, 1, 12, 1, 3, n -> s.crossSize = n),
               new ToolScreen.Stepper("Gap", "Free space in the middle", () -> s.crossGap, 0, 10, 1, 3, n -> s.crossGap = n),
               new ToolScreen.Toggle("Recharge", "Opens after a hit and closes when ready again", () -> s.crossMoves, () -> s.crossMoves = !s.crossMoves),
               new ToolScreen.Swatch("Color", "Used when Rainbow is off", () -> s.crossColor, n -> s.crossColor = n)
            )
         ),
         new ToolScreen.Category(
            "Freelook",
            Ui.id("camera"),
            () -> s.freelook,
            List.of(
               new ToolScreen.Toggle(
                  "Freelook",
                  "Hold " + Shortcuts.label(FieldTools.settings.shortcuts[10]) + " to look around you. Change the key in Keybinds",
                  () -> s.freelook,
                  () -> s.freelook = !s.freelook
               )
            )
         ),
         new ToolScreen.Category(
            "Zoom",
            Ui.id("visuals"),
            () -> s.zoom,
            List.of(
               new ToolScreen.Toggle(
                  "Zoom",
                  "Hold " + Shortcuts.label(FieldTools.settings.shortcuts[9]) + ", scroll to go further. Change the key in Keybinds",
                  () -> s.zoom,
                  () -> s.zoom = !s.zoom
               ),
               new ToolScreen.Stepper("Strength", "Times closer", () -> s.zoomLevel, 2, 10, 1, 2, n -> s.zoomLevel = n)
            )
         ),
         new ToolScreen.Category(
            "Low Health",
            Ui.id("visuals"),
            () -> s.pulse,
            List.of(
               new ToolScreen.Toggle("Low Health", "A red heartbeat around the screen", () -> s.pulse, () -> s.pulse = !s.pulse),
               new ToolScreen.Stepper("Starts at", "Health points, 20 is full", () -> s.pulseAt, 1, 20, 1, 4, n -> s.pulseAt = n)
            )
         ),
         new ToolScreen.Category(
            "FreeCam",
            Ui.id("camera"),
            FieldTools.camera::active,
            List.of(
               new ToolScreen.Action(
                  "FreeCam",
                  FieldTools.camera.active()
                     ? "Detached · " + Shortcuts.label(FieldTools.settings.shortcuts[1]) + " returns"
                     : "Fly the view, your body stays put",
                  FieldTools.camera.active() ? "Return" : "Detach",
                  true,
                  () -> {
                     FieldTools.camera.toggle(this.field_22787);
                     this.method_25419();
                  }
               ),
               new ToolScreen.Stepper("Speed", "Flight speed · Sprint for 3×", () -> s.speed, 1, 50, 1, 5, n -> s.speed = n),
               new ToolScreen.Toggle("Scroll speed", "The wheel makes it faster or slower", () -> s.camScroll, () -> s.camScroll = !s.camScroll),
               new ToolScreen.Toggle("Stay when hit", "Damage doesn't end it, you only get a notice", () -> s.camStay, () -> s.camStay = !s.camStay)
            )
         ),
         new ToolScreen.Category("Keybinds", Ui.id("display"), () -> false, this.shortcutRows(s)),
         new ToolScreen.Category(
            "Menu",
            Ui.id("display"),
            () -> false,
            List.of(
               new ToolScreen.Action(
                  "Defaults",
                  "Reset every setting. Configs, themes and waypoints stay",
                  this.confirm.equals("defaults") ? "Sure?" : "Reset",
                  false,
                  () -> this.sure("defaults", () -> {
                     s.copyFrom(new Settings());
                     s.allOff();
                     loaded = "";
                     message = "Settings reset";
                     Notifications.post(dev.foundation.game.Notifications.Kind.WARNING, "Settings reset", "Every setting is back to its default");
                  })
               )
            )
         ),
         new ToolScreen.Category("Config Center", Ui.id("display"), () -> false, this.presetRows(s)),
         new ToolScreen.Category("Theme", Ui.id("display"), () -> false, this.themeRows(s)),
         new ToolScreen.Category("Interface", Ui.id("display"), () -> false, this.interfaceRows(s)),
         new ToolScreen.Category("Notifications", Ui.id("display"), () -> s.notify, this.notificationRows(s)),
         new ToolScreen.Category("HUD", Ui.id("display"), () -> false, this.hudRows(s)),
         new ToolScreen.Category("Chunk Finder", Ui.id("finder"), () -> s.chunkFinder, this.chunkFinderRows(s)),
         new ToolScreen.Category("Stash Finder", Ui.id("finder"), () -> s.stashFinder, this.stashFinderRows(s)),
         new ToolScreen.Category("Prime Chunk Finder", Ui.id("finder"), () -> s.primeChunkFinder, this.primeChunkFinderRows(s)),
         new ToolScreen.Category("Region Map", Ui.id("finder"), () -> s.regionMap, this.regionMapRows(s)),
         new ToolScreen.Category("Player Bypass", Ui.id("finder"), () -> s.playerBypass, this.playerBypassRows(s)),
         new ToolScreen.Category("Cave Analyzer", Ui.id("finder"), () -> s.caveAnalyzer, this.caveAnalyzerRows(s))
      );
      return !Live.on
         ? all
         : all.stream()
            .map(
               c -> (ToolScreen.Category)(!Settings.panelOf(c.name()).equals("PvP")
                  ? c
                  : new ToolScreen.Category(
                     c.name(),
                     c.icon(),
                     () -> false,
                     List.of(new ToolScreen.Action("Needs a restart", "Loads when Minecraft starts with Foundation installed", "Not loaded", false, null))
                  ))
            )
            .toList();
   }

   private List<ToolScreen.Row> chunkFinderRows(Settings s) {
      return List.of(
         new ToolScreen.Toggle("Chunk Finder", "Spot kelp, vine, bamboo and geode patterns plus machine sounds", () -> s.chunkFinder, () -> s.chunkFinder = !s.chunkFinder),
         new ToolScreen.Stepper("Radius", "Search radius in chunks", () -> s.cfRadius, 2, 16, 1, 2, n -> s.cfRadius = n),
         new ToolScreen.Stepper("Merge", "Minimum highlight cluster size in chunks", () -> s.cfMerge, 1, 8, 1, 1, n -> s.cfMerge = n),
         new ToolScreen.Stepper("Height", "Y level of the chunk outline", () -> s.cfY, -64, 319, 1, 8, n -> s.cfY = n),
         new ToolScreen.Swatch("Color", "Chunk outline and tracer color", () -> s.cfColor, n -> s.cfColor = n),
         new ToolScreen.Stepper("Style", "0 = flat outline, 1 = bright fill", () -> s.cfStyle, 0, 1, 1, 1, n -> s.cfStyle = n),
         new ToolScreen.Toggle("Tracers", "Line from the camera to each chunk", () -> s.cfTracers, () -> s.cfTracers = !s.cfTracers),
         new ToolScreen.Toggle("Notify", "Alert when a chunk is flagged", () -> s.cfNotify, () -> s.cfNotify = !s.cfNotify),
         new ToolScreen.Toggle("Kelp patterns", "Look for unnatural kelp layouts", () -> s.cfKelp, () -> s.cfKelp = !s.cfKelp),
         new ToolScreen.Toggle("Vine patterns", "Look for unnatural vine layouts", () -> s.cfVines, () -> s.cfVines = !s.cfVines),
         new ToolScreen.Toggle("Bamboo patterns", "Look for unnatural bamboo layouts", () -> s.cfBamboo, () -> s.cfBamboo = !s.cfBamboo),
         new ToolScreen.Toggle("Amethyst geodes", "Count amethyst blocks as a geode signal", () -> s.cfGeode, () -> s.cfGeode = !s.cfGeode),
         new ToolScreen.Stepper("Geode sensitivity", "Amethyst blocks needed in a chunk", () -> s.cfGeodeSens, 1, 20, 1, 1, n -> s.cfGeodeSens = n),
         new ToolScreen.Toggle("Sound", "Pistons, chests, barrels and dispensers", () -> s.cfSound, () -> s.cfSound = !s.cfSound),
         new ToolScreen.Stepper("Sound hits", "Sounds needed inside the window", () -> s.cfSoundHits, 2, 20, 1, 1, n -> s.cfSoundHits = n),
         new ToolScreen.Stepper("Sound window", "Seconds to remember sounds", () -> s.cfSoundWindow, 10, 300, 5, 10, n -> s.cfSoundWindow = n),
         new ToolScreen.Stepper("Sound height", "Maximum Y for sounds to count", () -> s.cfSoundY, -64, 128, 1, 8, n -> s.cfSoundY = n)
      );
   }

   private List<ToolScreen.Row> stashFinderRows(Settings s) {
      return List.of(
         new ToolScreen.Toggle("Stash Finder", "Flag deepslate tools, pistons, bee hives, shafts and more", () -> s.stashFinder, () -> s.stashFinder = !s.stashFinder),
         new ToolScreen.Multi("Types", "What counts as a stash clue", java.util.Arrays.asList(StashFinder.NAMES), i -> s.sfTypes[i], i -> s.sfTypes[i] = !s.sfTypes[i]),
         new ToolScreen.Stepper("Radius", "Search radius in chunks", () -> s.sfRadius, 1, 8, 1, 1, n -> s.sfRadius = n),
         new ToolScreen.Stepper("Min Y", "Lowest block scanned", () -> s.sfMinY, -64, 320, 1, 8, n -> s.sfMinY = n),
         new ToolScreen.Stepper("Max Y", "Highest block scanned", () -> s.sfMaxY, -64, 320, 1, 8, n -> s.sfMaxY = n),
         new ToolScreen.Stepper("Style", "0 = labels, 1 = boxes only", () -> s.sfStyle, 0, 1, 1, 1, n -> s.sfStyle = n),
         new ToolScreen.Toggle("Filled boxes", "Translucent fill on marks", () -> s.sfFilled, () -> s.sfFilled = !s.sfFilled),
         new ToolScreen.Toggle("Outlines", "Box edge lines", () -> s.sfOutline, () -> s.sfOutline = !s.sfOutline),
         new ToolScreen.Toggle("Dig tracers", "Lines to shafts and dig downs", () -> s.sfDigTracers, () -> s.sfDigTracers = !s.sfDigTracers),
         new ToolScreen.Stepper("Dig depth", "Open blocks required for a dig down", () -> s.sfDigDepth, 4, 64, 1, 4, n -> s.sfDigDepth = n),
         new ToolScreen.Toggle("Stalactites", "Pointed dripstone hanging from ceilings", () -> s.sfStalactites, () -> s.sfStalactites = !s.sfStalactites),
         new ToolScreen.Stepper("Min stalactite", "Blocks in a hanging dripstone run", () -> s.sfMinStalactite, 2, 16, 1, 1, n -> s.sfMinStalactite = n),
         new ToolScreen.Toggle("Stalagmites", "Pointed dripstone standing on floors", () -> s.sfStalagmites, () -> s.sfStalagmites = !s.sfStalagmites),
         new ToolScreen.Stepper("Min stalagmite", "Blocks in a standing dripstone run", () -> s.sfMinStalagmite, 2, 16, 1, 1, n -> s.sfMinStalagmite = n),
         new ToolScreen.Stepper("Min honey", "Beehive honey level needed", () -> s.sfMinHoney, 0, 5, 1, 1, n -> s.sfMinHoney = n),
         new ToolScreen.Stepper("Min berries", "Sweet berry bush age needed", () -> s.sfMinBerry, 0, 3, 1, 1, n -> s.sfMinBerry = n),
         new ToolScreen.Stepper("Min light", "Block light level needed", () -> s.sfMinLight, 1, 15, 1, 1, n -> s.sfMinLight = n),
         new ToolScreen.Toggle("Exclude natural light", "Ignore lava, glowstone, amethyst and similar", () -> s.sfExcludeNatural, () -> s.sfExcludeNatural = !s.sfExcludeNatural),
         new ToolScreen.Toggle("Count water shafts", "Treat water in shafts as open space", () -> s.sfCountWater, () -> s.sfCountWater = !s.sfCountWater),
         new ToolScreen.Stepper("Min shaft", "Open blocks needed for a 1x1 shaft", () -> s.sfMinShaft, 2, 32, 1, 1, n -> s.sfMinShaft = n),
         new ToolScreen.Stepper("Min vein", "Blocks needed for a dirt, sand or gravel vein", () -> s.sfMinVein, 2, 21, 1, 1, n -> s.sfMinVein = n),
         new ToolScreen.Toggle("Notify", "Tell me when new marks appear", () -> s.sfNotify, () -> s.sfNotify = !s.sfNotify)
      );
   }

   private List<ToolScreen.Row> primeChunkFinderRows(Settings s) {
      return List.of(
         new ToolScreen.Toggle("Prime Chunk Finder", "Flag chunks with redstone or light changes below Y 0", () -> s.primeChunkFinder, () -> s.primeChunkFinder = !s.primeChunkFinder),
         new ToolScreen.Toggle("Tracers", "Line to each flagged chunk", () -> s.pcfTracers, () -> s.pcfTracers = !s.pcfTracers),
         new ToolScreen.Toggle("Sound", "Ding on a new flag", () -> s.pcfSound, () -> s.pcfSound = !s.pcfSound),
         new ToolScreen.Toggle("Chat", "Chat message with coordinates", () -> s.pcfChat, () -> s.pcfChat = !s.pcfChat)
      );
   }

   private List<ToolScreen.Row> regionMapRows(Settings s) {
      String[] pos = {"Top Right", "Top Left", "Bottom Right", "Bottom Left"};
      return List.of(
         new ToolScreen.Toggle("Region Map", "DonutSMP 9x9 region HUD map", () -> s.regionMap, () -> s.regionMap = !s.regionMap),
         new ToolScreen.Choice("Position", "Corner where the map is drawn", () -> pos[Math.max(0, Math.min(3, s.rmPos))], () -> s.rmPos = (s.rmPos + 1) % 4, () -> s.rmPos = (s.rmPos + 3) % 4),
         new ToolScreen.Stepper("Scale", "Map scale percentage", () -> s.rmScale, 50, 250, 5, 10, n -> s.rmScale = n),
         new ToolScreen.Stepper("Size", "Base map size in pixels", () -> s.rmSize, 90, 252, 2, 10, n -> s.rmSize = n),
         new ToolScreen.Stepper("Margin X", "Horizontal screen margin", () -> s.rmMarginX, 0, 200, 2, 10, n -> s.rmMarginX = n),
         new ToolScreen.Stepper("Margin Y", "Vertical screen margin", () -> s.rmMarginY, 0, 200, 2, 10, n -> s.rmMarginY = n),
         new ToolScreen.Stepper("Opacity", "Panel opacity percentage", () -> s.rmOpacity, 50, 100, 5, 10, n -> s.rmOpacity = n),
         new ToolScreen.Toggle("Server numbers", "Show cell numbers on the grid", () -> s.rmNumbers, () -> s.rmNumbers = !s.rmNumbers),
         new ToolScreen.Toggle("Coordinates", "Show your X and Z below the map", () -> s.rmCoords, () -> s.rmCoords = !s.rmCoords),
         new ToolScreen.Toggle("Legend", "Show region letter colors", () -> s.rmLegend, () -> s.rmLegend = !s.rmLegend),
         new ToolScreen.Toggle("Region alerts", "Notify when you enter another region", () -> s.rmAlerts, () -> s.rmAlerts = !s.rmAlerts)
      );
   }

   private List<ToolScreen.Row> playerBypassRows(Settings s) {
      return List.of(
         new ToolScreen.Toggle("Player Bypass", "Find simulated players, mobs and base clues", () -> s.playerBypass, () -> s.playerBypass = !s.playerBypass),
         new ToolScreen.Stepper("Min age", "Seconds a sighting must persist", () -> s.pbMinAge, 3, 600, 1, 5, n -> s.pbMinAge = n),
         new ToolScreen.Stepper("Min signs", "Sightings needed to confirm", () -> s.pbMinSigns, 1, 10, 1, 1, n -> s.pbMinSigns = n),
         new ToolScreen.Stepper("Memory", "Minutes to keep a target", () -> s.pbMemory, 1, 120, 1, 5, n -> s.pbMemory = n),
         new ToolScreen.Toggle("Chat", "Chat alert", () -> s.pbChat, () -> s.pbChat = !s.pbChat),
         new ToolScreen.Toggle("Popup", "Notification popup", () -> s.pbPopup, () -> s.pbPopup = !s.pbPopup),
         new ToolScreen.Toggle("Sound", "Ding on a new target", () -> s.pbSound, () -> s.pbSound = !s.pbSound),
         new ToolScreen.Toggle("Auto waypoints", "Create a waypoint for each target", () -> s.pbAutoWaypoints, () -> s.pbAutoWaypoints = !s.pbAutoWaypoints),
         new ToolScreen.Stepper("ESP style", "0 = full box, 1 = inner box", () -> s.pbEspStyle, 0, 1, 1, 1, n -> s.pbEspStyle = n),
         new ToolScreen.Toggle("3D chunks", "Draw chunk markers as full-height columns", () -> s.pbChunk3d, () -> s.pbChunk3d = !s.pbChunk3d),
         new ToolScreen.Toggle("Chunk area", "Translucent chunk fill", () -> s.pbChunkArea, () -> s.pbChunkArea = !s.pbChunkArea),
         new ToolScreen.Toggle("Beam", "Vertical beam over targets", () -> s.pbBeam, () -> s.pbBeam = !s.pbBeam),
         new ToolScreen.Toggle("Tracers", "Line to each target", () -> s.pbTracers, () -> s.pbTracers = !s.pbTracers),
         new ToolScreen.Toggle("Labels", "Name tags over targets", () -> s.pbLabels, () -> s.pbLabels = !s.pbLabels),
         new ToolScreen.Toggle("Mark clues", "Small boxes on detected base clues", () -> s.pbMarkClues, () -> s.pbMarkClues = !s.pbMarkClues),
         new ToolScreen.Toggle("Packet clues", "Use packet clues for pinpointing", () -> s.pbPacketClues, () -> s.pbPacketClues = !s.pbPacketClues),
         new ToolScreen.Toggle("Return survey", "Survey while moving away from a target", () -> s.pbReturnSurvey, () -> s.pbReturnSurvey = !s.pbReturnSurvey),
         new ToolScreen.Stepper("Survey away", "Blocks away before surveying", () -> s.pbSurveyAway, 4, 128, 1, 4, n -> s.pbSurveyAway = n),
         new ToolScreen.Stepper("Simulation distance", "Chunks to inspect around you", () -> s.pbSimDist, 1, 16, 1, 1, n -> s.pbSimDist = n),
         new ToolScreen.Toggle("Status HUD", "Player Bypass panel", () -> s.pbStatusHud, () -> s.pbStatusHud = !s.pbStatusHud),
         new ToolScreen.Toggle("Pinpoint", "Solve base location from clues", () -> s.pbPinpoint, () -> s.pbPinpoint = !s.pbPinpoint),
         new ToolScreen.Toggle("Guide arrow", "Arrow pointing at the nearest target", () -> s.pbGuideArrow, () -> s.pbGuideArrow = !s.pbGuideArrow),
         new ToolScreen.Toggle("Flight circle", "Circle around the pinpoint and on the HUD", () -> s.pbFlightCircle, () -> s.pbFlightCircle = !s.pbFlightCircle),
         new ToolScreen.Toggle("Pinpoint HUD", "Coordinates in the panel", () -> s.pbPinpointHud, () -> s.pbPinpointHud = !s.pbPinpointHud),
         new ToolScreen.Toggle("Auto teleport", "Run the teleport command on a far target", () -> s.pbAutoTp, () -> s.pbAutoTp = !s.pbAutoTp),
         new ToolScreen.Toggle("Fly mode", "Flight friendly teleport timing", () -> s.pbFlyMode, () -> s.pbFlyMode = !s.pbFlyMode),
         new ToolScreen.Toggle("Stop on find", "Stop auto teleport once confirmed", () -> s.pbStopOnFind, () -> s.pbStopOnFind = !s.pbStopOnFind),
         new ToolScreen.Field("TP command", "Command used by auto teleport", "pbTp"),
         new ToolScreen.Stepper("TP delay", "Seconds before running", () -> s.pbTpDelay, 1, 30, 1, 1, n -> s.pbTpDelay = n),
         new ToolScreen.Stepper("TP timeout", "Seconds between attempts", () -> s.pbTpTimeout, 1, 60, 1, 1, n -> s.pbTpTimeout = n),
         new ToolScreen.Stepper("Max TPs", "0 = unlimited", () -> s.pbMaxTp, 0, 100, 1, 5, n -> s.pbMaxTp = n),
         new ToolScreen.Field("Menu item", "Optional teleport menu item name", "pbMenu"),
         new ToolScreen.Toggle("Theme color", "Follow the Foundation accent color", () -> s.pbThemeColor, () -> s.pbThemeColor = !s.pbThemeColor),
         new ToolScreen.Toggle("Debug", "Show debug counters", () -> s.pbDebug, () -> s.pbDebug = !s.pbDebug),
         new ToolScreen.Swatch("Color", "Target outline color", () -> s.pbColor, n -> s.pbColor = n),
         new ToolScreen.Stepper("Marker height", "Y level of the chunk marker", () -> s.pbHeight, -64, 320, 1, 8, n -> s.pbHeight = n)
      );
   }

   private List<ToolScreen.Row> caveAnalyzerRows(Settings s) {
      return List.of(
         new ToolScreen.Toggle("Cave Analyzer", "Seed based cave shell overlay", () -> s.caveAnalyzer, () -> s.caveAnalyzer = !s.caveAnalyzer),
         new ToolScreen.Field("Seed", "World seed used for caves", "caSeed"),
         new ToolScreen.Stepper("Dimension", "0 = Overworld, 1 = Nether", () -> s.caDimension, 0, 1, 1, 1, n -> s.caDimension = n),
         new ToolScreen.Stepper("Style", "0 = floor, 1 = floor and roof, 2 = solid", () -> s.caStyle, 0, 2, 1, 1, n -> s.caStyle = n),
         new ToolScreen.Stepper("Min Y", "Lowest cave Y", () -> s.caMinY, -64, 64, 1, 4, n -> s.caMinY = n),
         new ToolScreen.Stepper("Max Y", "Highest cave Y", () -> s.caMaxY, -60, 128, 1, 4, n -> s.caMaxY = n),
         new ToolScreen.Stepper("Resolution", "Block step per sample", () -> s.caRes, 1, 4, 1, 1, n -> s.caRes = n),
         new ToolScreen.Stepper("Range", "Chunks around you, 0 = default", () -> s.caRange, 0, 8, 1, 1, n -> s.caRange = n),
         new ToolScreen.Toggle("Gradient", "Color by depth", () -> s.caGradient, () -> s.caGradient = !s.caGradient),
         new ToolScreen.Swatch("Color", "Cave shell color", () -> s.caColor, n -> s.caColor = n),
         new ToolScreen.Stepper("Opacity", "Fill opacity 1..55", () -> s.caOpacity, 1, 55, 1, 2, n -> s.caOpacity = n),
         new ToolScreen.Stepper("Max quads", "Render budget", () -> s.caMaxQuads, 1000, 60000, 500, 2000, n -> s.caMaxQuads = n)
      );
   }

   private List<ToolScreen.Row> structureRows(Settings s) {
      List<Site> found = FieldTools.structures.sites;
      long exact = found.stream().filter(x -> x.status() == Status.EXACT || x.status() == Status.SEEN).count();
      String summary = !s.structures ? "Off" : (found.isEmpty() ? "None yet" : found.size() + " · " + exact + " confirmed");
      String nearest = "None";
      String where = "Nothing in range";
      if (!found.isEmpty() && this.field_22787 != null && this.field_22787.field_1724 != null) {
         Site n = found.getFirst();
         int m = (int)Math.round(Math.sqrt(this.field_22787.field_1724.method_24515().method_10262(n.center())));
         nearest = n.name();
         where = m
            + "m "
            + Overlay.compass(this.field_22787.field_1724.method_23317(), this.field_22787.field_1724.method_23321(), n.center())
            + " · "
            + n.status().title;
      }

      String shown = nearest;
      boolean local = this.field_22787 != null && this.field_22787.method_1576() != null;
      String seedText = local ? "This world's own seed" : (s.seed.isBlank() ? "Copy a seed, then Paste" : "Seed " + s.seed);
      ArrayList<ToolScreen.Pill> seedPills = new ArrayList<>();
      if (!local) {
         seedPills.add(new ToolScreen.Pill("Paste", true, () -> {
            String clip = this.field_22787.field_1774.method_1460().strip();
            if (!clip.isEmpty() && clip.length() <= 64) {
               s.seed = clip;
               message = "Seed set";
            } else {
               message = "Clipboard has no seed";
            }
         }));
         if (!s.seed.isBlank()) {
            seedPills.add(new ToolScreen.Pill("Clear", false, () -> s.seed = ""));
         }
      }

      return List.of(
         new ToolScreen.Toggle("Structure Detector", "Villages, trial chambers, dungeons and more", () -> s.structures, () -> s.structures = !s.structures),
         new ToolScreen.Pills("Seed", seedText, seedPills),
         new ToolScreen.Toggle(
            "Exact in singleplayer", "Read real structures from your own world", () -> s.exactStructures, () -> s.exactStructures = !s.exactStructures
         ),
         new ToolScreen.Toggle(
            "Ignore in Base Finder", "Clues inside structures don't count", () -> s.ignoreStructures, () -> s.ignoreStructures = !s.ignoreStructures
         ),
         new ToolScreen.Stepper("Range", "Search radius in blocks", () -> s.structureRange, 64, 1024, 32, 128, n -> s.structureRange = n),
         new ToolScreen.Toggle("Outlines", "Draw each structure's bounds", () -> s.structureMarks, () -> s.structureMarks = !s.structureMarks),
         new ToolScreen.Toggle("Names", "Name and distance over each one that is sure", () -> s.structureNames, () -> s.structureNames = !s.structureNames),
         new ToolScreen.Swatch("Color", "Structure outlines", () -> s.structureColor, n -> s.structureColor = n),
         new ToolScreen.Choice("Found", FieldTools.structures.source, () -> summary, null, null),
         new ToolScreen.Choice("Nearest", where, () -> shown, null, null)
      );
   }

   private void workspace(int pad, int top) {
      class_327 tr = this.field_22793;
      Plan p = FieldTools.builder.plan();
      int bottom = this.vh - pad - 28;
      int avail = this.vw - 2 * pad;
      int rightW = Math.max(176, Math.min(268, avail * 42 / 100));
      int leftW = avail - rightW - 10;
      int h = bottom - top;
      this.clipTop = 0;
      this.clipBottom = this.vh;
      Ui.glass(this.g, pad, top, leftW, h, Math.max(6, Ui.RADIUS));
      String[] tabs = new String[]{"View", "Items", "Boxes"};
      int tx = pad + 10;
      int segW = 0;

      for (int i = 0; i < 3; i++) {
         segW += Math.min(Ui.width(tr, tabs[i], Ui.STRONG) + 20, (leftW - 28) / 3) + 2;
      }

      Ui.panel(this.g, tx - 2, top + 8, segW + 2, 19, 9, Ui.alpha(Ui.ELEVATED, 208));

      for (int i = 0; i < 3; i++) {
         int bw = Math.min(Ui.width(tr, tabs[i], Ui.STRONG) + 20, (leftW - 28) / 3);
         int mode = i;
         float hv = this.anim.to("tab" + i, this.in(tx, top + 9, bw, 17) ? 1.0F : 0.0F, 120);
         float sel = this.anim.to("tabsel" + i, view == i ? 1.0F : 0.0F, 180);
         if (sel > 0.0F) {
            Ui.panel(this.g, tx, top + 9, bw, 17, 8, Ui.alpha(Ui.ACCENT, (int)(80.0F * sel)));
         } else if (hv > 0.0F) {
            Ui.panel(this.g, tx, top + 9, bw, 17, 8, Ui.alpha(-1, (int)(14.0F * hv)));
         }

         Ui.centered(this.g, tr, tabs[i], Ui.STRONG, tx + bw / 2, top + 14, view == i ? Ui.TEXT : (p == null ? Ui.MUTED : Ui.mix(Ui.SUB, Ui.TEXT, hv)));
         if (p != null) {
            this.hit(tx, top + 9, bw, 17, () -> {
               view = mode;
               this.listScroll = 0;
            }, null);
         }

         tx += bw + 2;
      }

      if (p != null && tx + Ui.width(tr, p.size(), Ui.MONO) <= pad + leftW - 10) {
         Ui.text(this.g, tr, p.size(), Ui.MONO, pad + leftW - 10 - Ui.width(tr, p.size(), Ui.MONO), top + 15, Ui.SUB);
      }

      int vx = pad + 8;
      int vy = top + 34;
      int vwid = leftW - 16;
      int vhgt = h - 42;
      Ui.panel(this.g, vx, vy, vwid, vhgt, 7, Ui.alpha(Ui.BG, 192));
      Ui.stroke(this.g, vx, vy, vwid, vhgt, 7, Ui.BORDER);
      this.viewport = new ToolScreen.Hit(vx, vy, vwid, vhgt, null, null);
      if (p == null) {
         float bob = Motion.reduced ? 0.0F : (float)Math.sin(System.nanoTime() / 1.0E9 * 1.6) * 3.0F;
         Ui.glow(this.g, vx + vwid / 2, vy + vhgt / 2 - 18 + (int)bob, 64, Ui.alpha(Ui.ACCENT, 70));
         Ui.icon(this.g, "automation", vx + vwid / 2 - 12, vy + vhgt / 2 - 30 + (int)bob, 24, Ui.alpha(Ui.ACCENT_HI, 170));
         Ui.centered(this.g, tr, "No schematic loaded", Ui.STRONG, vx + vwid / 2, vy + vhgt / 2 + 2, Ui.TEXT);
         Ui.centered(this.g, tr, "Import one to preview it here", Ui.BODY, vx + vwid / 2, vy + vhgt / 2 + 14, Ui.SUB);
      } else if (view == 0) {
         this.g.method_44379(vx + 1, vy + 1, vx + vwid - 1, vy + vhgt - 1);
         this.model.draw(this.g, p, vx + 1, vy + 1, vwid - 2, vhgt - 2);
         this.g.method_44380();
         Ui.text(this.g, tr, Ui.fit(tr, "DRAG TO ORBIT · SCROLL TO ZOOM", vwid - 16, Ui.MONO), Ui.MONO, vx + 8, vy + vhgt - 12, Ui.MUTED);
      } else {
         this.list(p, vx + 4, vy + 4, vwid - 8, vhgt - 8);
      }

      int rx = pad + leftW + 10;
      Ui.glass(this.g, rx, top, rightW, h, Math.max(6, Ui.RADIUS));
      Ui.text(this.g, tr, "Placement", Ui.STRONG, rx + 12, top + 9, Ui.TEXT);
      Ui.text(this.g, tr, "ANCHOR · ENGINE · PATH", Ui.MONO, rx + 12, top + 21, Ui.MUTED);
      Ui.hgrad(this.g, rx + 10, top + 36, rightW - 20, 1, Ui.alpha(Ui.ACCENT, 112), Ui.alpha(Ui.ACCENT, 0));
      List<ToolScreen.Row> rows = this.placementRows(p);
      int listTop = top + 36 + 2;
      int listBottom = top + h - 4;
      this.sideMax = Math.max(0, rows.size() * 24 - (listBottom - listTop));
      this.sideGoal = Math.clamp(this.sideGoal, 0.0F, (float)this.sideMax);
      this.side = this.anim.to("side", this.sideGoal, 180, this.sideGoal);
      this.sideArea = new ToolScreen.Hit(rx, listTop, rightW, listBottom - listTop, null, null);
      this.clipTop = listTop;
      this.clipBottom = listBottom;
      this.g.method_44379(rx, listTop, rx + rightW, listBottom);

      for (int i = 0; i < rows.size(); i++) {
         int ry = listTop + i * 24 - Math.round(this.side);
         this.row(rows.get(i), "Placement", "w" + i, rx, ry, rightW, 24, false);
         if (i < rows.size() - 1 && ry + 24 > listTop) {
            Ui.fill(this.g, rx + 12, ry + 24 - 1, rx + rightW - 12, ry + 24, Ui.LINE);
         }
      }

      this.g.method_44380();
      if (this.sideMax > 0) {
         Ui.scrollbar(this.g, rx + rightW - 3, listTop, listBottom - listTop, this.side, this.sideMax, listBottom - listTop, rows.size() * 24, 0.0F);
      }

      this.clipTop = 0;
      this.clipBottom = this.vh;
      int fy = this.vh - pad - 18;
      Ui.fill(this.g, pad, fy - 6, this.vw - pad, fy - 5, Ui.LINE);
      float progress = this.anim.to("progress", p == null ? 0.0F : FieldTools.builder.percent() / 100.0F, 400);
      int px = pad + Math.round((this.vw - 2 * pad) * progress);
      if (progress > 0.0F) {
         Ui.hgrad(this.g, pad, fy - 6, px - pad, 1, Ui.ACCENT_DEEP, Ui.ACCENT);
         Ui.glow(this.g, px, fy - 6, 18, Ui.alpha(Ui.ACCENT_HI, FieldTools.builder.running() ? 200 : 90));
      }

      ArrayList<ToolScreen.Pill> actions = new ArrayList<>();
      boolean paused = FieldTools.builder.phase() == dev.foundation.game.AutoBuild.Phase.PAUSED;
      if (FieldTools.builder.skipped() > 0 && (paused || FieldTools.builder.phase() == dev.foundation.game.AutoBuild.Phase.COMPLETE)) {
         actions.add(new ToolScreen.Pill("Retry skipped", false, () -> {
            if (FieldTools.builder.retrySkipped()) {
               message = "";
            }
         }));
      }

      if (FieldTools.builder.running()) {
         actions.add(new ToolScreen.Pill("Pause", false, () -> FieldTools.builder.pause("Paused")));
      }

      if (paused) {
         actions.add(new ToolScreen.Pill("Resume", true, loading ? null : () -> this.begin(true)));
      }

      if (!FieldTools.builder.busy()) {
         actions.add(new ToolScreen.Pill("Start", true, p != null && !loading ? () -> this.begin(false) : null));
      }

      actions.add(new ToolScreen.Pill("Cancel", false, !loading && p != null ? this::cancelBuild : null));
      int ax = this.vw - pad;

      for (int ix = actions.size() - 1; ix >= 0; ix--) {
         ToolScreen.Pill b = actions.get(ix);
         int bwx = Ui.width(tr, b.label(), Ui.STRONG) + 22;
         ax -= bwx;
         float hvx = this.anim.to("act" + b.label(), this.in(ax, fy, bwx, 18) ? 1.0F : 0.0F, 120);
         Ui.pill(this.g, ax, fy, bwx, 18, b.primary(), hvx, b.run() != null);
         Ui.text(this.g, tr, b.label(), Ui.STRONG, ax + 11, fy + 5, b.run() == null ? Ui.MUTED : (b.primary() ? Ui.on(Ui.ACCENT) : Ui.TEXT));
         if (b.run() != null) {
            this.hit(ax, fy, bwx, 18, b.run(), null);
         }

         ax -= 6;
      }

      int color = Ui.SUB;
      String status;
      if (loading) {
         status = "Reading schematic…";
         Ui.spinner(this.g, pad + 4, fy + 9, 4, Ui.ACCENT_HI);
      } else if (!message.isEmpty()) {
         status = message;
         color = -16262;
      } else {
         status = FieldTools.builder.status();
         if (FieldTools.builder.busy() || FieldTools.builder.phase() == dev.foundation.game.AutoBuild.Phase.COMPLETE) {
            status = status + "   " + FieldTools.builder.progressText();
         }

         String need = FieldTools.builder.missingText();
         if (!need.isEmpty() && FieldTools.builder.running()) {
            status = need;
            color = -16262;
         }
      }

      Ui.text(this.g, tr, Ui.fit(tr, status, ax - pad - 8 - (loading ? 12 : 0), Ui.BODY), Ui.BODY, pad + (loading ? 12 : 0), fy + 5, color);
   }

   private List<ToolScreen.Row> placementRows(Plan p) {
      ArrayList<ToolScreen.Row> rows = new ArrayList<>();
      rows.add(
         new ToolScreen.Pills(
            "File",
            "",
            List.of(
               new ToolScreen.Pill("Import", p == null, loading ? null : () -> this.open(false)),
               new ToolScreen.Pill("Restore", false, loading ? null : () -> this.open(true)),
               new ToolScreen.Pill("Save", false, p != null && !loading ? () -> {
                  try {
                     p.save(FieldTools.folder, slot);
                     message = "Saved to slot " + slot;
                     Notifications.post(dev.foundation.game.Notifications.Kind.SUCCESS, "Schematic saved", "Slot " + slot);
                  } catch (Exception var2x) {
                     message = "Save failed · " + var2x.getMessage();
                  }
               } : null)
            )
         )
      );
      rows.add(
         new ToolScreen.Choice(
            "Slot", "", () -> "Slot " + slot + (Plan.exists(FieldTools.folder, slot) ? " ★" : ""), () -> slot = slot % 8 + 1, () -> slot = (slot + 6) % 8 + 1
         )
      );
      if (p == null) {
         return rows;
      } else {
         rows.add(
            new ToolScreen.Choice(
               "Engine",
               "",
               () -> p.creative() ? "Creative solo" : "Survival",
               () -> this.edit(p, p.anchor(), p.rotation(), p.mirror(), !p.creative()),
               () -> this.edit(p, p.anchor(), p.rotation(), p.mirror(), !p.creative())
            )
         );
         class_2338 pos = p.anchor();

         for (int i = 0; i < 3; i++) {
            int axis = i;
            int value = i == 0 ? pos.method_10263() : (i == 1 ? pos.method_10264() : pos.method_10260());
            rows.add(new ToolScreen.Stepper("XYZ".substring(i, i + 1), "", () -> value, i == 1 ? -4096 : -30000000, i == 1 ? 4096 : 30000000, 1, 16, n -> {
               class_2338 moved = pos.method_10069(axis == 0 ? n - value : 0, axis == 1 ? n - value : 0, axis == 2 ? n - value : 0);
               this.edit(p, moved, p.rotation(), p.mirror(), p.creative());
            }));
         }

         rows.add(
            new ToolScreen.Choice(
               "Rotation",
               "",
               () -> p.rotation().ordinal() * 90 + "°",
               () -> this.edit(p, pos, step(class_2470.values(), p.rotation(), 1), p.mirror(), p.creative()),
               () -> this.edit(p, pos, step(class_2470.values(), p.rotation(), -1), p.mirror(), p.creative())
            )
         );
         rows.add(
            new ToolScreen.Choice(
               "Mirror",
               "",
               () -> {
                  return switch (p.mirror()) {
                     case field_11302 -> "Off";
                     case field_11301 -> "X";
                     case field_11300 -> "Z";
                     default -> throw new MatchException(null, null);
                  };
               },
               () -> this.edit(p, pos, p.rotation(), step(class_2415.values(), p.mirror(), 1), p.creative()),
               () -> this.edit(p, pos, p.rotation(), step(class_2415.values(), p.mirror(), -1), p.creative())
            )
         );
         rows.add(
            new ToolScreen.Action(
               "Anchor", "", "Move here", false, () -> this.edit(p, this.field_22787.field_1724.method_24515(), p.rotation(), p.mirror(), p.creative())
            )
         );
         rows.add(new ToolScreen.Toggle("Ghost", "", () -> Overlay.preview, () -> Overlay.preview = !Overlay.preview));
         rows.add(
            new ToolScreen.Choice(
               "Box style",
               "",
               () -> FieldTools.settings.boxStyle.title,
               () -> FieldTools.settings.boxStyle = step(BoxStyle.values(), FieldTools.settings.boxStyle, 1),
               () -> FieldTools.settings.boxStyle = step(BoxStyle.values(), FieldTools.settings.boxStyle, -1)
            )
         );
         rows.add(
            new ToolScreen.Toggle("Vanilla rules", "", () -> FieldTools.settings.natural, () -> FieldTools.settings.natural = !FieldTools.settings.natural)
         );
         if (!FieldTools.settings.natural) {
            rows.add(new ToolScreen.Stepper("Speed", "", () -> FieldTools.settings.buildSpeed, 1, 8, 1, 2, n -> FieldTools.settings.buildSpeed = n));
         }

         rows.add(
            new ToolScreen.Toggle("Auto-walk", "", () -> FieldTools.settings.autoWalk, () -> FieldTools.settings.autoWalk = !FieldTools.settings.autoWalk)
         );
         return rows;
      }
   }

   private void list(Plan p, int x, int y, int w, int h) {
      class_327 tr = this.field_22793;
      int line = 0;
      int slotIndex = 0;
      this.g.method_44379(x, y, x + w, y + h);

      for (Entry<class_1792, Integer> entry : p.packing().counts().entrySet()) {
         int remaining = entry.getValue();
         int max = entry.getKey().method_7882();

         do {
            int n = view == 1 ? remaining : Math.min(remaining, (27 - slotIndex % 27) * max);
            int v = y + (line - this.listScroll) * 20;
            if (v + 18 > y && v < y + h) {
               if (line % 2 == 0) {
                  Ui.panel(this.g, x, v, w, 19, 6, 184549375);
               }

               this.g.method_51427(new class_1799((class_1935)entry.getKey()), x + 3, v + 1);
               String name = entry.getKey() == class_1802.field_8162 ? "No item" : entry.getKey().method_63680().getString();
               int have = view == 1 && !p.creative() ? this.owned(entry.getKey()) : -1;
               String amount = have >= 0 ? have + " / " + n : String.valueOf(n);
               if (view == 2) {
                  String box = "BOX " + (1 + slotIndex / 27);
                  Ui.text(this.g, tr, box, Ui.MONO, x + w - 6 - Ui.width(tr, box, Ui.MONO), v + 6, Ui.MUTED);
               }

               Ui.text(this.g, tr, Ui.fit(tr, name, w - 110, Ui.BODY), Ui.BODY, x + 24, v + 6, Ui.TEXT);
               int ac = have >= 0 && have < n ? -16262 : Ui.ACCENT_HI;
               int ax = view == 2 ? x + w - 70 - Ui.width(tr, amount, Ui.STRONG) : x + w - 6 - Ui.width(tr, amount, Ui.STRONG);
               Ui.text(this.g, tr, amount, Ui.STRONG, ax, v + 6, ac);
            }

            line++;
            remaining -= n;
            slotIndex += Math.ceilDiv(n, max);
         } while (remaining <= 0);
      }

      this.g.method_44380();
      this.listMax = Math.max(0, line - h / 20);
      this.listScroll = Math.min(this.listScroll, this.listMax);
   }

   private int owned(class_1792 item) {
      if (this.field_22787.field_1724 == null) {
         return 0;
      } else {
         int total = 0;

         for (class_1799 stack : this.field_22787.field_1724.method_31548().method_67533()) {
            if (stack.method_31574(item)) {
               total += stack.method_7947();
            }
         }

         return total;
      }
   }

   private void cancelBuild() {
      FieldTools.builder.cancel();
      message = "";
      Overlay.preview = false;
   }

   private void begin(boolean resume) {
      if (!loading) {
         message = "";
         FieldTools.builder.start(this.field_22787, resume);
         if (FieldTools.builder.running()) {
            this.method_25419();
         } else {
            message = FieldTools.builder.status();
         }
      }
   }

   private void edit(Plan plan, class_2338 pos, class_2470 rotation, class_2415 mirror, boolean creative) {
      if (!loading) {
         try {
            FieldTools.builder.replace(plan.edit(pos, rotation, mirror, creative));
         } catch (IllegalArgumentException var7) {
            message = var7.getMessage();
            return;
         }

         message = "";
         Overlay.preview = true;
      }
   }

   private void open(boolean restore) {
      if (!loading) {
         FieldTools.builder.cancel();
         int index = slot;
         class_2338 anchor = this.field_22787.field_1724.method_24515().method_10079(this.field_22787.field_1724.method_5735(), 3);
         class_638 level = this.field_22787.field_1687;
         class_310 c = this.field_22787;
         String startFolder = FieldTools.settings.lastFolder;
         loading = true;
         this.cachedCats = null;
         message = "";
         CompletableFuture.<Plan>supplyAsync(() -> {
            try {
               if (restore) {
                  return Plan.restore(FieldTools.folder, index);
               } else {
                  MemoryStack stack = MemoryStack.stackPush();

                  String file;
                  try {
                     PointerBuffer filters = stack.pointers(stack.UTF8("*.schem"), stack.UTF8("*.litematic"), stack.UTF8("*.nbt"));
                     String start = startFolder.isEmpty() ? "" : startFolder + File.separator;
                     file = TinyFileDialogs.tinyfd_openFileDialog("Import schematic", start, filters, "Minecraft schematics", false);
                  } catch (Throwable var9) {
                     if (stack != null) {
                        try {
                           stack.close();
                        } catch (Throwable var8) {
                           var9.addSuppressed(var8);
                        }
                     }

                     throw var9;
                  }

                  if (stack != null) {
                     stack.close();
                  }

                  return file == null ? null : Plan.load(Path.of(file), anchor);
               }
            } catch (Exception var10) {
               throw new CompletionException(var10);
            }
         }).whenComplete((plan, error) -> c.execute(() -> {
            loading = false;
            this.cachedCats = null;
            if (error != null) {
               message = "Import failed · " + (error.getCause() == null ? error : error.getCause()).getMessage();
               Notifications.post(dev.foundation.game.Notifications.Kind.ERROR, "Import failed", message);
            } else if (plan != null && level == c.field_1687) {
               FieldTools.builder.replace(plan);
               if (!restore && plan.source().getParent() != null) {
                  FieldTools.settings.lastFolder = plan.source().getParent().toString();
               }

               Overlay.preview = true;
               this.listScroll = 0;
               view = 0;
               message = "";
               Notifications.post(dev.foundation.game.Notifications.Kind.SUCCESS, "Schematic loaded", plan.source().getFileName().toString());
            } else {
               message = "Import cancelled";
            }
         }));
      }
   }

   private boolean in(int x, int y, int w, int h) {
      return this.mx >= x && this.mx < x + w && this.my >= y && this.my < y + h;
   }

   private void hit(int x, int y, int w, int h, Runnable left, Runnable right) {
      int top = Math.max(y, this.clipTop);
      int bottom = Math.min(y + h, this.clipBottom);
      if (bottom > top) {
         this.hits.add(new ToolScreen.Hit(x, top, w, bottom - top, left, right));
      }
   }

   public boolean method_25402(class_11909 click, boolean twice) {
      if (this.shuttingAt == 0L && this.closingAt == 0L) {
         double cx = click.comp_4798() / this.k;
         double cy = click.comp_4799() / this.k;
         this.mx = (int)Math.round(cx);
         this.my = (int)Math.round(cy);
         int button = click.method_74245();
         this.keyboardFocus = false;
         if (button == 0 && this.overDestruct(cx, cy)) {
            if (this.armedAt != 0L && !(this.since(this.armedAt) >= 3.0F)) {
               this.saveBeforeExit();
               this.shuttingAt = System.nanoTime();
               FieldTools.sessionStopped = true;
               FieldTools.stopTools(this.field_22787, true);
               this.hits.clear();
            } else {
               this.armedAt = System.nanoTime();
            }

            return true;
         } else {
            this.armedAt = 0L;
            if (this.dropRow == null && this.pickRow == null) {
               if (this.typing && this.typingFor.equals("num")) {
                  this.applyNumber();
               }

               this.cachedCats = null;
               this.typing = false;
               this.capturing = -1;
               this.binding = "";
               this.swallowChar = false;
               this.typingFor = "preset";
               if (button != 0 && button != 1) {
                  return false;
               } else {
                  if (!workspace) {
                     ToolScreen.Panel var12 = this.under(cx, cy);
                     if (var12 instanceof ToolScreen.Panel) {
                        STACK.remove(var12.name);
                        STACK.add(var12.name);
                        if (cy < var12.y + 22) {
                           this.held = var12;
                           this.moved = false;
                           this.pressX = cx;
                           this.pressY = cy;
                           this.grabX = cx - var12.x;
                           this.grabY = cy - var12.y;
                           if (button == 1) {
                              this.held = null;
                              flip(FieldTools.settings.menuOpen, "panel:" + var12.name);
                           }

                           return true;
                        }
                     }
                  }

                  this.dragging = button == 0
                     && workspace
                     && view == 0
                     && this.viewport != null
                     && this.viewport.includes(cx, cy)
                     && FieldTools.builder.plan() != null;

                  for (ToolScreen.Hit hit : this.hits) {
                     if (hit.includes(cx, cy)) {
                        Runnable action = button == 0 ? hit.left() : hit.right();
                        if (action != null) {
                           action.run();
                           return true;
                        }
                     }
                  }

                  return this.dragging;
               }
            } else {
               if (this.typing && this.typingFor.equals("hex")) {
                  this.typing = false;
                  this.typingFor = "preset";
               }

               for (ToolScreen.Hit hitx : this.popupHits) {
                  if (hitx.includes(cx, cy)) {
                     Runnable action = button == 0 ? hitx.left() : hitx.right();
                     if (action != null) {
                        action.run();
                     }

                     return true;
                  }
               }

               this.dropRow = null;
               this.pickRow = null;
               return true;
            }
         }
      } else {
         return true;
      }
   }

   public boolean method_25406(class_11909 click) {
      this.slider = null;
      this.sliderKey = "";
      this.pickDrag = 0;
      this.dragging = false;
      this.scrolling = null;
      if (this.held != null) {
         if (!this.moved) {
            flip(FieldTools.settings.menuOpen, "panel:" + this.held.name);
         }

         this.held = null;
         this.moved = false;
         return true;
      } else {
         return super.method_25406(click);
      }
   }

   public boolean method_25403(class_11909 click, double dx, double dy) {
      double cx = click.comp_4798() / this.k;
      double cy = click.comp_4799() / this.k;
      this.mx = (int)Math.round(cx);
      this.my = (int)Math.round(cy);
      if (this.pickDrag != 0) {
         this.pickAt(cx, cy);
         return true;
      } else if (this.slider != null) {
         this.slider.accept(cx);
         return true;
      } else if (this.scrolling != null) {
         this.scrollTo(this.scrolling, cy);
         return true;
      } else if (this.held != null) {
         if (!this.moved && Math.hypot(cx - this.pressX, cy - this.pressY) < 4.0) {
            return true;
         } else {
            this.moved = true;
            this.drop(this.held, (int)Math.round(cx - this.grabX), (int)Math.round(cy - this.grabY));
            return true;
         }
      } else if (!this.dragging) {
         return false;
      } else {
         this.model.drag(dx, dy);
         return true;
      }
   }

   private void drop(ToolScreen.Panel p, int x, int y) {
      int bestX = 6;
      int bestY = 6;
      int toX = x;
      int toY = y;

      for (ToolScreen.Panel o : this.panels.values()) {
         if (o != p && !o.cats.isEmpty()) {
            for (int at : new int[]{o.x, o.x + o.w + 6, o.x - p.w - 6}) {
               if (Math.abs(x - at) < bestX) {
                  bestX = Math.abs(x - at);
                  toX = at;
               }
            }

            for (int atx : new int[]{o.y, o.y + o.h + 6}) {
               if (Math.abs(y - atx) < bestY) {
                  bestY = Math.abs(y - atx);
                  toY = atx;
               }
            }
         }
      }

      toX = Math.clamp((long)toX, 2, Math.max(2, this.vw - p.w - 2));
      toY = Math.clamp((long)toY, 0, Math.max(0, this.vh - 22 - 2));
      FieldTools.settings
         .menuSpots
         .put(
            p.name,
            new int[]{Math.clamp((long)Math.round(toX * 10000.0F / this.vw), 0, 10000), Math.clamp((long)Math.round(toY * 10000.0F / this.vh), 0, 10000)}
         );
   }

   public boolean method_25401(double x, double y, double dx, double dy) {
      x /= this.k;
      y /= this.k;
      if (this.dropRow != null) {
         this.dropScroll -= (float)dy * 14.0F;
         return true;
      } else if (this.pickRow != null) {
         return true;
      } else if (workspace) {
         if (this.viewport != null && this.viewport.includes(x, y) && FieldTools.builder.plan() != null) {
            if (view == 0) {
               this.model.zoom(dy);
            } else {
               this.listScroll = Math.clamp((long)(this.listScroll - (int)Math.signum(dy)), 0, this.listMax);
            }

            return true;
         } else if (this.sideArea != null && this.sideArea.includes(x, y)) {
            this.sideGoal = Math.clamp(this.sideGoal - (float)dy * 24.0F, 0.0F, (float)this.sideMax);
            return true;
         } else {
            return false;
         }
      } else {
         this.followAt = 0L;
         ToolScreen.Panel var10 = this.under(x, y);
         if (var10 instanceof ToolScreen.Panel) {
            var10.goal = Math.clamp(var10.goal - (float)dy * 30.0F, 0.0F, var10.max);
         }

         return true;
      }
   }

   private boolean navigate(int key) {
      if (!workspace && !this.focusList.isEmpty()) {
         int at = this.focusList.indexOf(this.focused);
         switch (key) {
            case 257:
            case 335:
               if (at < 0) {
                  return false;
               }

               Runnable m = this.master(this.focused);
               if (m != null) {
                  this.flipper(this.focused, m).run();
               } else {
                  this.unfold(this.focused);
               }
               break;
            case 262:
               if (at >= 0 && !FieldTools.settings.menuOpen.contains(this.focused)) {
                  this.unfold(this.focused);
               }
               break;
            case 263:
               if (at >= 0) {
                  FieldTools.settings.menuOpen.remove(this.focused);
               }
               break;
            case 264:
               this.focused = this.focusList.get(at < 0 ? 0 : Math.min(this.focusList.size() - 1, at + 1));
               break;
            case 265:
               this.focused = this.focusList.get(at < 0 ? 0 : Math.max(0, at - 1));
               break;
            default:
               return false;
         }

         this.keyboardFocus = true;
         this.follow = this.focused;
         this.followAt = System.nanoTime();
         this.cachedCats = null;
         return true;
      } else {
         return false;
      }
   }

   public boolean method_25404(class_11908 input) {
      if (this.shuttingAt == 0L && this.closingAt == 0L) {
         this.armedAt = 0L;
         this.swallowChar = false;
         int key = input.comp_4795();
         if (!this.binding.isEmpty()) {
            String module = this.binding;
            this.binding = "";
            this.swallowChar = true;
            this.cachedCats = null;
            if (key != 256 && key >= 32 && key <= 348) {
               if (key != 261 && key != 259) {
                  for (int i = 0; i < FieldTools.settings.shortcuts.length; i++) {
                     if (FieldTools.settings.shortcuts[i] == key) {
                        message = "Already used by " + Shortcuts.LABELS[i];
                        return true;
                     }
                  }

                  for (Entry<String, Integer> e : FieldTools.settings.moduleKeys.entrySet()) {
                     if (e.getValue() == key && !e.getKey().equals(module)) {
                        message = "Already used by " + e.getKey();
                        return true;
                     }
                  }

                  FieldTools.settings.moduleKeys.put(module, key);
                  message = module + " · " + Shortcuts.label(key);
                  return true;
               } else {
                  FieldTools.settings.moduleKeys.remove(module);
                  message = "No key for " + module;
                  return true;
               }
            } else {
               return true;
            }
         } else if (this.capturing >= 0) {
            int index = this.capturing;
            int k2 = key;
            this.capturing = -1;
            this.cachedCats = null;
            this.swallowChar = true;
            if (key != 256 && key >= 32 && key <= 348) {
               if (key == 261 || key == 259) {
                  k2 = -1;
               }

               if (k2 < 0 && index == 0) {
                  message = "Menu needs a key";
                  return true;
               } else {
                  for (int ix = 0; ix < FieldTools.settings.shortcuts.length; ix++) {
                     if (ix != index && k2 >= 0 && FieldTools.settings.shortcuts[ix] == k2) {
                        message = "Already used by " + Shortcuts.LABELS[ix];
                        return true;
                     }
                  }

                  for (Entry<String, Integer> ex : FieldTools.settings.moduleKeys.entrySet()) {
                     if (k2 >= 0 && ex.getValue() == k2) {
                        message = "Already used by " + ex.getKey();
                        return true;
                     }
                  }

                  FieldTools.settings.shortcuts[index] = k2;
                  message = "";
                  return true;
               }
            } else {
               return true;
            }
         } else if (this.typing && this.typingFor.equals("num")) {
            switch (key) {
               case 256:
                  this.numRow = null;
                  this.numKey = "";
                  this.numText = "";
                  this.typing = false;
                  this.typingFor = "preset";
                  break;
               case 257:
               case 258:
               case 335:
                  this.applyNumber();
                  break;
               case 259:
                  if (!this.numText.isEmpty()) {
                     this.numText = this.numText.substring(0, this.numText.length() - 1);
                  }
            }

            return true;
         } else if (this.typing && this.typingFor.equals("hex")) {
            switch (key) {
               case 256:
               case 257:
               case 335:
                  this.typing = false;
                  this.typingFor = "preset";
                  if (this.pickRow != null) {
                     this.hexText = Theme.hex(this.pickRow.get().getAsInt()).substring(1);
                  }
                  break;
               case 259:
                  if (!this.hexText.isEmpty()) {
                     this.hexText = this.hexText.substring(0, this.hexText.length() - 1);
                  }
            }

            return true;
         } else if ((this.dropRow != null || this.pickRow != null) && key == 256) {
            this.dropRow = null;
            this.pickRow = null;
            return true;
         } else if (this.typing && this.typingFor.equals("block")) {
            switch (key) {
               case 256:
               case 257:
               case 335:
                  this.typing = false;
                  break;
               case 259:
                  if (!this.blockQuery.isEmpty()) {
                     this.blockQuery = this.blockQuery.substring(0, this.blockQuery.length() - 1);
                  }
            }

            this.cachedCats = null;
            return true;
         } else if (this.typing && this.typingFor.equals("theme")) {
            switch (key) {
               case 256:
                  this.typing = false;
                  break;
               case 257:
               case 335:
                  this.typing = false;
                  if (!this.themeName.isBlank()) {
                     message = Theme.save(this.themeName.strip());
                     if (message.startsWith("Saved")) {
                        this.themeName = "";
                     }
                  }

                  this.cachedCats = null;
                  break;
               case 259:
                  if (!this.themeName.isEmpty()) {
                     this.themeName = this.themeName.substring(0, this.themeName.length() - 1);
                  }
            }

            return true;
         } else if (this.typing && (this.typingFor.equals("caSeed") || this.typingFor.equals("pbTp") || this.typingFor.equals("pbMenu"))) {
            switch (key) {
               case 256:
               case 257:
               case 335:
                  this.typing = false;
                  this.typingFor = "preset";
                  break;
               case 259:
                  if (this.typingFor.equals("caSeed")) {
                     String v = FieldTools.settings.caSeed;
                     if (!v.isEmpty()) FieldTools.settings.caSeed = v.substring(0, v.length() - 1);
                  } else if (this.typingFor.equals("pbTp")) {
                     String v = FieldTools.settings.pbTpCommand;
                     if (!v.isEmpty()) FieldTools.settings.pbTpCommand = v.substring(0, v.length() - 1);
                  } else {
                     String v = FieldTools.settings.pbMenuItem;
                     if (!v.isEmpty()) FieldTools.settings.pbMenuItem = v.substring(0, v.length() - 1);
                  }
            }
            return true;
         } else if (workspace || (this.typing ? !this.typingFor.equals("search") : this.query.isEmpty())) {
            if (this.typing && this.typingFor.equals("waypoint")) {
               switch (key) {
                  case 256:
                     this.typing = false;
                     break;
                  case 257:
                  case 335:
                     this.typing = false;
                     if (this.editing != null) {
                        this.doneEditing();
                     } else {
                        this.saveWaypoint(this.field_22787.field_1724 == null ? null : this.field_22787.field_1724.method_24515(), "Join a world first");
                     }

                     this.cachedCats = null;
                     break;
                  case 259:
                     if (!this.wayName.isEmpty()) {
                        this.wayName = this.wayName.substring(0, this.wayName.offsetByCodePoints(this.wayName.length(), -1));
                        this.renamed();
                     }
               }

               return true;
            } else if (this.typing) {
               switch (key) {
                  case 256:
                     this.typing = false;
                     break;
                  case 257:
                  case 335:
                     this.typing = false;
                     this.savePreset();
                     this.cachedCats = null;
                     break;
                  case 259:
                     if (!this.presetName.isEmpty()) {
                        this.presetName = this.presetName.substring(0, this.presetName.length() - 1);
                     }
               }

               return true;
            } else if (workspace && key == 259) {
               this.page(false);
               return true;
            } else if (!workspace && key == 258) {
               filter = ToolScreen.Filter.values()[(filter.ordinal() + 1) % ToolScreen.Filter.values().length];
               this.cachedCats = null;
               return true;
            } else {
               return this.navigate(key) ? true : super.method_25404(input);
            }
         } else {
            switch (key) {
               case 256:
                  this.typing = false;
                  if (!this.query.isEmpty()) {
                     this.query = "";
                     return true;
                  }

                  return super.method_25404(input);
               case 257:
               case 335:
                  this.typing = false;
                  if (!this.focusList.isEmpty()) {
                     this.focused = this.focusList.getFirst();
                     this.keyboardFocus = true;
                  }

                  return true;
               case 259:
                  if (!this.query.isEmpty()) {
                     this.query = this.query.substring(0, this.query.offsetByCodePoints(this.query.length(), -1));
                  }

                  return true;
               case 264:
               case 265:
                  this.typing = false;
                  return this.navigate(key);
               default:
                  return super.method_25404(input);
            }
         }
      } else {
         return true;
      }
   }

   private record Action(String name, String desc, String label, boolean primary, Runnable run) implements ToolScreen.Row {
   }

   private record Bind(String name, String desc, String module) implements ToolScreen.Row {
   }

   private record Category(String name, class_2960 icon, BooleanSupplier active, List<ToolScreen.Row> rows) {
   }

   private record Choice(String name, String desc, Supplier<String> get, Runnable next, Runnable prev, List<String> options, IntConsumer pick)
      implements ToolScreen.Row {
      Choice(String name, String desc, Supplier<String> get, Runnable next, Runnable prev) {
         this(name, desc, get, next, prev, null, null);
      }
   }

   private record Field(String name, String desc, String id) implements ToolScreen.Row {
   }

   private interface FileWork {
      void run() throws IOException;
   }

   private static enum Filter {
      ALL("All"),
      ENABLED("Enabled"),
      FAVORITES("Favorites"),
      RECENT("Recent");

      final String title;

      private Filter(String t) {
         this.title = t;
      }
   }

   private record Hit(int x, int y, int w, int h, Runnable left, Runnable right) {
      boolean includes(double u, double v) {
         return u >= this.x && u < this.x + this.w && v >= this.y && v < this.y + this.h;
      }
   }

   private record Multi(String name, String desc, List<String> options, IntPredicate on, IntConsumer flip) implements ToolScreen.Row {
   }

   private static final class Panel {
      final String name;
      int x;
      int y;
      int w;
      int h;
      int want;
      float open;
      float at;
      float goal;
      float max;
      List<ToolScreen.Category> cats = List.of();
      List<ToolScreen.Hit> hits = List.of();

      Panel(String name) {
         this.name = name;
      }

      boolean includes(double u, double v) {
         return !this.cats.isEmpty() && u >= this.x && u < this.x + this.w && v >= this.y && v < this.y + this.h;
      }

      boolean direct() {
         return this.name.equals("Configs") || this.name.equals("Settings");
      }
   }

   private record Pill(String label, boolean primary, Runnable run) {
   }

   private record Pills(String name, String desc, List<ToolScreen.Pill> pills) implements ToolScreen.Row {
   }

   private sealed interface Row
      permits ToolScreen.Toggle,
      ToolScreen.Stepper,
      ToolScreen.Choice,
      ToolScreen.Swatch,
      ToolScreen.Action,
      ToolScreen.Pills,
      ToolScreen.Field,
      ToolScreen.Multi,
      ToolScreen.Bind {
   }

   private record Stepper(String name, String desc, IntSupplier get, int min, int max, int step, int big, IntConsumer set) implements ToolScreen.Row {
   }

   private record Swatch(String name, String desc, IntSupplier get, IntConsumer set, boolean alpha) implements ToolScreen.Row {
      Swatch(String name, String desc, IntSupplier get, IntConsumer set) {
         this(name, desc, get, set, false);
      }
   }

   private record Toggle(String name, String desc, BooleanSupplier get, Runnable flip) implements ToolScreen.Row {
   }
}
