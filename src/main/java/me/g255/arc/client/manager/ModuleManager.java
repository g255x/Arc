package me.g255.arc.client.manager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.config.ConfigContainer;
import me.g255.arc.client.module.Armor;
import me.g255.arc.client.module.Chests;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ColorHelper;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.module.Coords;
import me.g255.arc.client.module.Crosshair;
import me.g255.arc.client.module.Direction;
import me.g255.arc.client.module.DrawStackRenderModule;
import me.g255.arc.client.module.Durability;
import me.g255.arc.client.module.FPS;
import me.g255.arc.client.module.HUDLegacy;
import me.g255.arc.client.module.HitResultWorldHelper;
import me.g255.arc.client.module.Items;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.module.ModuleManagerColorHelper;
import me.g255.arc.client.module.ModuleManagerExplosionS2CPacketPlayerPositionLookS2CPacketHelper;
import me.g255.arc.client.module.ModuleManagerScreenHelper;
import me.g255.arc.client.module.Modules;
import me.g255.arc.client.module.Notification;
import me.g255.arc.client.module.Ping;
import me.g255.arc.client.module.ServerBrand;
import me.g255.arc.client.module.Speeds;
import me.g255.arc.client.module.StackPotionContentsComponentManager;
import me.g255.arc.client.module.TPS;
import me.g255.arc.client.module.TextRadar;
import me.g255.arc.client.module.Watermark;
import me.g255.arc.client.module.client.Font;
import me.g255.arc.client.module.client.HUD;
import me.g255.arc.client.module.client.PlayerModule;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.module.combat.AntiCrawl;
import me.g255.arc.client.module.combat.AntiPhase;
import me.g255.arc.client.module.combat.AntiRegear;
import me.g255.arc.client.module.combat.AntiWeakness;
import me.g255.arc.client.module.combat.ArmorAlert;
import me.g255.arc.client.module.combat.Aura;
import me.g255.arc.client.module.combat.AutoAnchor;
import me.g255.arc.client.module.combat.SelfAnchorCleaner;
import me.g255.arc.client.module.movement.VClip;
import me.g255.arc.client.module.combat.AutoCrystal;
import me.g255.arc.client.module.combat.AutoLog;
import me.g255.arc.client.module.combat.AutoMine;
import me.g255.arc.client.module.combat.AutoPotion;
import me.g255.arc.client.module.combat.AutoRelease;
import me.g255.arc.client.module.combat.AutoSpear;
import me.g255.arc.client.module.combat.AutoTrap;
import me.g255.arc.client.module.combat.AutoWeb;
import me.g255.arc.client.module.combat.AutoXP;
import me.g255.arc.client.module.combat.Blocker;
import me.g255.arc.client.module.combat.CrawlTrap;
import me.g255.arc.client.module.combat.Criticals;
import me.g255.arc.client.module.combat.Flatten;
import me.g255.arc.client.module.combat.MainHand;
import me.g255.arc.client.module.combat.NoHitDelay;
import me.g255.arc.client.module.combat.Offhand;
import me.g255.arc.client.module.combat.PearlBlocker;
import me.g255.arc.client.module.combat.Penetrate;
import me.g255.arc.client.module.combat.PistonCrystal;
import me.g255.arc.client.module.combat.PistonKick;
import me.g255.arc.client.module.combat.SelfBow;
import me.g255.arc.client.module.combat.SelfTrap;
import me.g255.arc.client.module.combat.ShieldBreaker;
import me.g255.arc.client.module.combat.SpearAura;
import me.g255.arc.client.module.combat.Surround;
import me.g255.arc.client.module.exploit.AntiHunger;
import me.g255.arc.client.module.exploit.AntiKick;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.module.exploit.ChorusControl;
import me.g255.arc.client.module.exploit.Crasher;
import me.g255.arc.client.module.exploit.Disabler;
import me.g255.arc.client.module.exploit.DurableElytra;
import me.g255.arc.client.module.exploit.FakeLatency;
import me.g255.arc.client.module.exploit.FakeVanilla;
import me.g255.arc.client.module.exploit.FastLatency;
import me.g255.arc.client.module.exploit.FastProjectile;
import me.g255.arc.client.module.exploit.GodMode;
import me.g255.arc.client.module.exploit.HandlerRevision;
import me.g255.arc.client.module.exploit.MaceSpoof;
import me.g255.arc.client.module.exploit.NoGlitch;
import me.g255.arc.client.module.exploit.NoMineAnimation;
import me.g255.arc.client.module.exploit.PacketCanceler;
import me.g255.arc.client.module.exploit.PacketFly;
import me.g255.arc.client.module.exploit.Phase;
import me.g255.arc.client.module.exploit.RocketExtend;
import me.g255.arc.client.module.exploit.ScreenKeeper;
import me.g255.arc.client.module.exploit.SpearFix;
import me.g255.arc.client.module.exploit.TridentTweaks;
import me.g255.arc.client.module.exploit.XCarry;
import me.g255.arc.client.module.hud.RenderModule;
import me.g255.arc.client.module.hud.BackpackHud;
import me.g255.arc.client.module.hud.PlayerModelHud;
import me.g255.arc.client.module.hud.GifHud;
import me.g255.arc.client.module.misc.AdaptiveFPS;
import me.g255.arc.client.module.misc.AntiAFK;
import me.g255.arc.client.module.misc.AntiSpam;
import me.g255.arc.client.module.misc.AnvilRename;
import me.g255.arc.client.module.misc.AutoEZ;
import me.g255.arc.client.module.misc.AutoLogin;
import me.g255.arc.client.module.misc.AutoReconnect;
import me.g255.arc.client.module.misc.BetterChat;
import me.g255.arc.client.module.misc.ChatNotifier;
import me.g255.arc.client.module.misc.ExtraTab;
import me.g255.arc.client.module.misc.FakePlayer;
import me.g255.arc.client.module.misc.NameProtect;
import me.g255.arc.client.module.misc.NoPacketKick;
import me.g255.arc.client.module.misc.NoSoundLag;
import me.g255.arc.client.module.misc.PMSound;
import me.g255.arc.client.module.misc.PacketLogger;
import me.g255.arc.client.module.misc.Ping2;
import me.g255.arc.client.module.misc.PotionTracker;
import me.g255.arc.client.module.misc.SkinBlink;
import me.g255.arc.client.module.misc.Spammer;
import me.g255.arc.client.module.misc.SpinBot;
import me.g255.arc.client.module.misc.Timer;
import me.g255.arc.client.module.misc.Tooltips;
import me.g255.arc.client.module.misc.TrueDurability;
import me.g255.arc.client.module.movement.AntiLevitation;
import me.g255.arc.client.module.movement.AutoWalk;
import me.g255.arc.client.module.movement.Avoid;
import me.g255.arc.client.module.movement.ElytraAcclerate;
import me.g255.arc.client.module.movement.ElytraFly;
import me.g255.arc.client.module.movement.ElytraRoam;
import me.g255.arc.client.module.movement.EntityControl;
import me.g255.arc.client.module.movement.EntitySpeed;
import me.g255.arc.client.module.movement.FakeFly;
import me.g255.arc.client.module.movement.FastFall;
import me.g255.arc.client.module.movement.FastSwim;
import me.g255.arc.client.module.movement.Flight;
import me.g255.arc.client.module.movement.Follower;
import me.g255.arc.client.module.movement.LongJump;
import me.g255.arc.client.module.movement.NoFall;
import me.g255.arc.client.module.movement.NoJumpDelay;
import me.g255.arc.client.module.movement.NoSlow;
import me.g255.arc.client.module.movement.Parkour;
import me.g255.arc.client.module.movement.RocketBoost;
import me.g255.arc.client.module.movement.SafeWalk;
import me.g255.arc.client.module.movement.Speed;
import me.g255.arc.client.module.movement.Sprint;
import me.g255.arc.client.module.movement.Step;
import me.g255.arc.client.module.movement.Strafe;
import me.g255.arc.client.module.movement.Teleport;
import me.g255.arc.client.module.movement.TickShift;
import me.g255.arc.client.module.movement.Velocity;
import me.g255.arc.client.module.movement.Yaw;
import me.g255.arc.client.module.player.AccuratePotion;
import me.g255.arc.client.module.player.AirPlace;
import me.g255.arc.client.module.player.AutoArmor;
import me.g255.arc.client.module.player.AutoEat;
import me.g255.arc.client.module.player.AutoFish;
import me.g255.arc.client.module.player.AutoMount;
import me.g255.arc.client.module.player.AutoRespawn;
import me.g255.arc.client.module.player.AutoTool;
import me.g255.arc.client.module.player.BlockPosBoxMultitask;
import me.g255.arc.client.module.player.ChestStealer;
import me.g255.arc.client.module.player.FastPlace;
import me.g255.arc.client.module.player.FreeLook;
import me.g255.arc.client.module.player.Freecam;
import me.g255.arc.client.module.player.GhostHand;
import me.g255.arc.client.module.player.InventoryManager;
import me.g255.arc.client.module.player.MultiTask2;
import me.g255.arc.client.module.player.NoInteract;
import me.g255.arc.client.module.player.NoRotate;
import me.g255.arc.client.module.player.NoSlotSet;
import me.g255.arc.client.module.player.PacketEat;
import me.g255.arc.client.module.player.Reach;
import me.g255.arc.client.module.player.Replenish;
import me.g255.arc.client.module.player.Scaffold;
import me.g255.arc.client.module.player.Swing;
import me.g255.arc.client.module.player.TweakMarco;
import me.g255.arc.client.module.render.Ambience;
import me.g255.arc.client.module.render.Animations;
import me.g255.arc.client.module.render.AntiAliasing;
import me.g255.arc.client.module.render.AspectRatio;
import me.g255.arc.client.module.render.BetterHotbar;
import me.g255.arc.client.module.render.BlockHighlight;
import me.g255.arc.client.module.render.Breadcrumbs;
import me.g255.arc.client.module.render.BreakESP;
import me.g255.arc.client.module.render.Chams;
import me.g255.arc.client.module.render.CrystalModel;
import me.g255.arc.client.module.render.ESP;
import me.g255.arc.client.module.render.Fullbright;
import me.g255.arc.client.module.render.Glint;
import me.g255.arc.client.module.render.HoleESP;
import me.g255.arc.client.module.render.KillEffects;
import me.g255.arc.client.module.render.Nametags;
import me.g255.arc.client.module.render.NoRender;
import me.g255.arc.client.module.render.Particles;
import me.g255.arc.client.module.render.PhantomView;
import me.g255.arc.client.module.render.PhaseESP;
import me.g255.arc.client.module.render.PlaceEcho;
import me.g255.arc.client.module.render.PopChams;
import me.g255.arc.client.module.render.Search;
import me.g255.arc.client.module.render.Shaders;
import me.g255.arc.client.module.render.Skybox;
import me.g255.arc.client.module.render.StorageESP;
import me.g255.arc.client.module.render.TargetESP;
import me.g255.arc.client.module.render.Tracers;
import me.g255.arc.client.module.render.Trajectories;
import me.g255.arc.client.module.render.TrueSight;
import me.g255.arc.client.module.render.ViewModel;
import me.g255.arc.client.module.render.Waypoints;
import me.g255.arc.client.module.render.Zoom;

public final class ModuleManager {
   private final Map map;
   private static final String waypoint = "Registered {} modules!";

   public ModuleManager() {
      LinkedHashMap linkedHashMap = new LinkedHashMap();
      this.map = Collections.synchronizedMap(linkedHashMap);
      this.createColor20();
   }

   private void createColor20() {
      this.createModule7(
         new PearlBlocker(),
         new PotionTracker(),
         new AutoEZ(),
         new BetterHotbar(),
         new HitResultWorldHelper(),
         new UI(),
         new ColorHelper3(),
         new PlayerModule(),
         new Font(),
         new HUD(),
         new ColorHelper(),
         new AntiAliasing(),
         new AntiCrawl(),
         new AntiRegear(),
         new CrawlTrap(),
         new AntiWeakness(),
         new Aura(),
         new SpearAura(),
         new ArmorAlert(),
         new AutoMine(),
        new AutoAnchor(),
        new SelfAnchorCleaner(),
        new AutoArmor(),
         new AutoRelease(),
         new AutoCrystal(),
         new AutoLog(),
         new Glint(),
         new AutoPotion(),
         new Offhand(),
         new MainHand(),
         new AutoSpear(),
         new AutoTrap(),
         new AutoWeb(),
         new AutoXP(),
         new Penetrate(),
         new AntiPhase(),
         new Criticals(),
         new SelfTrap(),
         new Surround(),
         new Flatten(),
         new NoHitDelay(),
         new PistonKick(),
         new ShieldBreaker(),
         new PistonCrystal(),
         new Replenish(),
         new SelfBow(),
         new AntiHunger(),
         new ChorusControl(),
         new FakeVanilla(),
         new Crasher(),
         new Disabler(),
         new RocketExtend(),
         new ScreenKeeper(),
         new FakeLatency(),
         new FastLatency(),
         new FastProjectile(),
         new GodMode(),
         new HandlerRevision(),
         new MaceSpoof(),
         new NoMineAnimation(),
         new PacketCanceler(),
        new PacketFly(),
        new VClip(),
         new Phase(),
         new Reach(),
         new AntiAFK(),
         new SpinBot(),
         new AntiSpam(),
         new AnvilRename(),
         new AutoEat(),
         new AutoFish(),
         new AutoMount(),
         new AutoReconnect(),
         new AutoRespawn(),
         new BetterChat(),
         new GhostHand(),
         new InventoryManager(),
         new ChatNotifier(),
         new ChestStealer(),
         new TweakMarco(),
         new DurableElytra(),
         new FakePlayer(),
         new StackPotionContentsComponentManager(),
         new NoPacketKick(),
         new NoSoundLag(),
         new PMSound(),
         new ModuleManagerExplosionS2CPacketPlayerPositionLookS2CPacketHelper(),
         new SkinBlink(),
         new Spammer(),
         new Swing(),
         new Timer(),
         new TrueDurability(),
         new AdaptiveFPS(),
         new XCarry(),
         new AntiLevitation(),
         new AutoWalk(),
         new ElytraFly(),
         new EntityControl(),
         new EntitySpeed(),
         new Blink(),
         new FastFall(),
         new FastSwim(),
         new RocketBoost(),
         new Flight(),
         new Follower(),
         new LongJump(),
         new Strafe(),
         new NoFall(),
         new NoJumpDelay(),
         new NoSlow(),
         new ElytraRoam(),
         new Parkour(),
         new SafeWalk(),
         new Speed(),
         new Sprint(),
         new Step(),
         new TickShift(),
         new TridentTweaks(),
         new Ping2(),
         new Velocity(),
         new Yaw(),
         new Ambience(),
         new Animations(),
         new AspectRatio(),
         new BlockHighlight(),
         new Breadcrumbs(),
         new BreakESP(),
         new CrystalModel(),
         new Chams(),
         new ESP(),
         new ExtraTab(),
         new Freecam(),
         new FreeLook(),
         new Fullbright(),
         new HoleESP(),
         new KillEffects(),
         new NameProtect(),
         new Nametags(),
         new NoRender(),
         new NoRotate(),
         new Particles(),
         new PhaseESP(),
         new PlaceEcho(),
         new TargetESP(),
         new PopChams(),
         new Search(),
         new Shaders(),
         new Skybox(),
         new StorageESP(),
         new Tooltips(),
         new Tracers(),
         new Teleport(),
         new Trajectories(),
         new TrueSight(),
         new PhantomView(),
         new ViewModel(),
         new Waypoints(),
         new AccuratePotion(),
         new Zoom(),
         new AirPlace(),
         new NoInteract(),
         new BlockPosBoxMultitask(),
         new AutoTool(),
         new AntiKick(),
         new Avoid(),
         new FastPlace(),
         new MultiTask2(),
         new NoGlitch(),
         new NoSlotSet(),
         new Scaffold(),
         new PacketEat(),
         new AutoLogin(),
         new FakeFly(),
         new ElytraAcclerate(),
         new PacketLogger(),
         new Blocker(),
         new SpearFix()
      );
      this.createModule8(
         new HUDLegacy(),
         new PlayerModelHud(),
         new BackpackHud(),
         new GifHud(),
         new Speeds(),
         new Chests(),
         new FPS(),
         new Modules(),
         new TPS(),
         new DrawStackRenderModule(),
         new Armor(),
         new Notification(),
         new Ping(),
         new Crosshair(),
         new Durability(),
         new Coords(),
         new ServerBrand(),
         new Direction(),
         new Watermark(),
         new TextRadar(),
         new ModuleManagerScreenHelper(),
         new Items()
      );
      if (Bootstrap.isMouse()) {
         this.getModule6(new ModuleManagerColorHelper());
      }

      Iterator module268 = this.createModule11().iterator();

      while (module268.hasNext()) {
         Object module269 = module268.next();
         if (module269 instanceof ClientModule) {
            Managers.playerScreenManager.setMovement(((ClientModule)module269).computeSetting2());
         }
      }

      Bootstrap.createValue15("Registered {} modules!", this.map.size());
   }

   private void createModule7(ModuleBase... value) {
      Comparator comparator = Comparator.comparing(new Function() {
         @Override
         public Object apply(Object value) {
            return ((ConfigContainer)value).getText2();
         }
      });
      Arrays.sort(value, comparator);

      for (ModuleBase moduleBase : value) {
         this.getModule6(moduleBase);
      }
   }

   private void createModule8(RenderModule... value) {
      Comparator comparator = Comparator.comparing(new Function() {
         @Override
         public Object apply(Object value) {
            return ((ConfigContainer)value).getText2();
         }
      });
      Arrays.sort(value, comparator);

      for (RenderModule renderModule : value) {
         this.getModule6(renderModule);
         Managers.drawMatrixManager.createValue11(renderModule);
      }
   }

   public void getModule6(ModuleBase moduleBase) {
      Map module270 = this.map;
      String str = moduleBase.getConfigKey();
      module270.put(str, moduleBase);
   }

   public void createModule9(ModuleBase moduleBase) {
      Map module271 = this.map;
      String str = moduleBase.getConfigKey();
      module271.remove(str);
   }

   public ModuleBase createModule10(String str) {
      return (ModuleBase)this.map.get(str);
   }

   public List createModule11() {
      return new ArrayList(this.map.values());
   }
}
