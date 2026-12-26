package me.g255.arc.client.module;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.UnknownEvent3;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.mixin.PlayerMoveC2SPacketMixin;
import me.g255.arc.client.model.CheatPlaceMode;
import me.g255.arc.client.model.GrimNCPMode;
import me.g255.arc.client.model.AttackMode;
import me.g255.arc.client.model.network.NormalPacketMode;
import me.g255.arc.client.model.player.DisableLimitMode;
import me.g255.arc.client.model.player.SwingMode;
import me.g255.arc.client.model.render.NormalHeadOnlyMode;
import me.g255.arc.client.model.world.VanillaNcpMode;
import me.g255.arc.client.module.exploit.Disabler;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class HitResultWorldHelper extends Module3 {
   private static HitResultWorldHelper INSTANCE;
   private final Stopwatch stopwatch = new StopwatchImpl();
   Setting cheatPlaceMode = this.registerSetting(new EnumSetting("Page", "The pages", CheatPlaceMode.CHEAT, CheatPlaceMode.values()));
   Setting grimNCPMode = this.registerSetting(new EnumSetting("Mode", "Applies anticheat optimizations", GrimNCPMode.VANILLA, GrimNCPMode.values(), this::isGrimNCPModeVisible));
   Setting booleanSetting1 = this.registerSetting(new BooleanSetting("Pick", "Use pick to swap item (SwapAction-Pick)", true, this::isBooleanSetting1Visible));
   Setting numberSetting1 = this.registerSetting(new NumberSetting("Damage", "Multiplier for mining progress required", 0.0, 1.0, 2.0, this::isNumberSetting1Visible));
   Setting vanillaNcpMode = this.registerSetting(new EnumSetting("Placement", "Check if the direction can be clicked (used to bypass anti cheat)", VanillaNcpMode.Vanilla, VanillaNcpMode.values(), this::isVanillaNcpModeVisible));
   Setting normalPacketMode = this.registerSetting(new EnumSetting("Place", "Place mode", NormalPacketMode.PACKET, NormalPacketMode.values(), this::isNormalPacketModeVisible));
   Setting swingMode = this.registerSetting(new EnumSetting("PlaceSwing", "Swing side for block interaction", SwingMode.Normal, SwingMode.values(), this::isSwingModeVisible));
   Setting booleanSetting2 = this.registerSetting(new BooleanSetting("MultiPlace", "Allows placement on unconfirmed blocks", true, this::isBooleanSetting2Visible));
   Setting booleanSetting3 = this.registerSetting(new BooleanSetting("MultiPoint", "Use the closest hit vector for block interaction", true, this::isBooleanSetting3Visible));
   Setting booleanSetting4 = this.registerSetting(new BooleanSetting("ClosestDirection", "Use the closest direction for block interaction", true, this::isBooleanSetting4Visible));
   Setting booleanSetting5 = this.registerSetting(new BooleanSetting("GrimAirplace", "Allow you air place on Grim AntiCheat (Version restrictions)", false, this::isBooleanSetting5Visible));
   Setting booleanSetting6 = this.registerSetting(new BooleanSetting("SneakingSpoof", "When interact block is clickable send sneak packet", false, this::isBooleanSetting6Visible));
   Setting swingMode2 = this.registerSetting(new EnumSetting("AttackSwing", "Swing side for attack entity", SwingMode.Normal, SwingMode.values(), this::isSwingMode2Visible));
   Setting numberSetting2 = this.registerSetting(new NumberSetting("AttackDelay", "Delay (tick) for break crystal", 0.0F, 1.0F, 20.0F, this::isNumberSetting2Visible));
   Setting unidentifiedOption5Mode = this.registerSetting(
      new EnumSetting("Attack", "Attack mode", AttackMode.UNIDENTIFIEDOPTION5, AttackMode.values(), this::isUnidentifiedOption5ModeVisible)
   );
   Setting booleanSetting7 = this.registerSetting(new BooleanSetting("MovementSync", "Fixes movement on Grim when rotating", false, this::isBooleanSetting7Visible));
   Setting booleanSetting8 = this.registerSetting(new BooleanSetting("MouseSensFix", "Fixes movement on Grim when applying mouse sensitivity", false, this::isBooleanSetting8Visible));
   Setting normalHeadOnlyMode = this.registerSetting(new EnumSetting("Animation", "Rotation apply player animation", NormalHeadOnlyMode.Normal, NormalHeadOnlyMode.values(), this::isNormalHeadOnlyModeVisible));
   Setting disableLimitMode = this.registerSetting(new EnumSetting("RotateBack", "Snap back to bypass the grim check", DisableLimitMode.Disable, DisableLimitMode.values(), this::isDisableLimitModeVisible));
   Setting booleanSetting9 = this.registerSetting(new BooleanSetting("RaytraceFix", "Allows you to spoof your raytrace", false, this::isBooleanSetting9Visible));
   private float crystal9 = Float.NaN;
   public static boolean prevIsCrystal;

   public HitResultWorldHelper() {
      super("AntiCheat", "Settings for anticheat configs", ModuleCategory.CLIENT);
      INSTANCE = this;
   }

   public static HitResultWorldHelper getInstance() {
      return INSTANCE;
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         PlacementUtils.getPosition();
      }
   }

   @EventListener(priority = 10000)
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if (client.player != null && client.world != null) {
         if (this.isFlag23() && (Boolean)this.booleanSetting9.getValue()) {
            Packet setting408 = sendImmediatelyEvent.getPacket();
            if (setting408 instanceof PlayerInteractBlockC2SPacket && this.stopwatch.hasElapsed(250)) {
               BlockHitResult blockHitResult = ((PlayerInteractBlockC2SPacket)setting408).getBlockHitResult();
               BlockPos pos = blockHitResult.getBlockPos();
               ClientPlayerEntity setting409 = client.player;
               ClientWorld setting410 = client.world;
               Vec3d setting411 = setting409.getEyePos();
               Vec3d setting412 = pos.toCenterPos();
               net.minecraft.util.math.Direction direction = blockHitResult.getSide();
               RaycastContext raycastContext = new RaycastContext(setting411, setting412.offset(direction, 0.5), ShapeType.COLLIDER, FluidHandling.NONE, client.player);
               BlockHitResult blockHitResult2 = setting410.raycast(raycastContext);
               setting410 = client.world;
               Box box = client.player.getBoundingBox().stretch(0.0, 0.15, 0.0);
               if (setting410.isSpaceEmpty(box) && blockHitResult2 != null && blockHitResult2.getType() == Type.BLOCK && !blockHitResult2.getBlockPos().equals(pos)) {
                  this.crystal9 = -75.0F;
                  this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
               }
            }
         }

         Packet setting413 = sendImmediatelyEvent.getPacket();
         if (setting413 instanceof PlayerMoveC2SPacket && ((PlayerMoveC2SPacket)setting413).changesLook() && !Float.isNaN(this.crystal9)) {
            ((PlayerMoveC2SPacketMixin)((PlayerMoveC2SPacket)setting413)).hookSetPitch(this.crystal9);
            this.crystal9 = Float.NaN;
         }
      }
   }

   @EventListener
   public void computeSetting15(UnknownEvent3 unknownEvent3) {
      if (unknownEvent3.getEventPhase() == EventPhase.otherEVENT && unknownEvent3.getSetting() == this.booleanSetting9 && !(Boolean)this.booleanSetting9.getValue()) {
         this.crystal9 = Float.NaN;
      }
   }

   public boolean isSetting14() {
      return (Boolean)this.booleanSetting1.getValue();
   }

   public boolean isSetting15() {
      return (Boolean)this.booleanSetting6.getValue();
   }

   public VanillaNcpMode getSetting16() {
      return (VanillaNcpMode)this.vanillaNcpMode.getValue();
   }

   public SwingMode getSetting17() {
      return (SwingMode)this.swingMode2.getValue();
   }

   public SwingMode getSetting18() {
      return (SwingMode)this.swingMode.getValue();
   }

   public Float getSetting19() {
      return (Float)this.numberSetting2.getValue();
   }

   public Boolean getSetting8() {
      boolean isSetting155;
      if (this.unidentifiedOption5Mode.getValue() == AttackMode.otherUNIDENTIFIEDOPTION5) {
         isSetting155 = true;
      } else {
         isSetting155 = false;
      }

      return isSetting155;
   }

   public Boolean getPacket5() {
      boolean isPacket53;
      if (this.normalPacketMode.getValue() != NormalPacketMode.PACKET && this.normalPacketMode.getValue() != NormalPacketMode.SOUND_PACKET) {
         isPacket53 = false;
      } else {
         isPacket53 = true;
      }

      return isPacket53;
   }

   public Boolean getPacket6() {
      boolean isSetting156;
      if (this.normalPacketMode.getValue() == NormalPacketMode.SOUND_PACKET) {
         isSetting156 = true;
      } else {
         isSetting156 = false;
      }

      return isSetting156;
   }

   public Boolean getSetting9() {
      return (Boolean)this.booleanSetting2.getValue();
   }

   public Boolean getSetting10() {
      return (Boolean)this.booleanSetting3.getValue();
   }

   public Boolean getSetting11() {
      return (Boolean)this.booleanSetting4.getValue();
   }

   public Boolean getSetting12() {
      return (Boolean)this.booleanSetting5.getValue();
   }

   public Double getSetting13() {
      return (Double)this.numberSetting1.getValue();
   }

   public boolean isSetting11() {
      boolean isSetting157;
      if (this.grimNCPMode.getValue() == GrimNCPMode.GRIMNCPMODE) {
         isSetting157 = true;
      } else {
         isSetting157 = false;
      }

      return isSetting157;
   }

   public boolean isFlag23() {
      boolean isFlag126;
      if (this.grimNCPMode.getValue() == GrimNCPMode.N_C_P) {
         isFlag126 = true;
      } else {
         isFlag126 = false;
      }

      return isFlag126;
   }

   public boolean isSetting12() {
      boolean isSetting158;
      if (!(Boolean)this.booleanSetting7.getValue() || Disabler.createSetting117().isEnabled() && Disabler.createSetting117().isEvent27()) {
         isSetting158 = false;
      } else {
         isSetting158 = true;
      }

      return isSetting158;
   }

   public DisableLimitMode getSetting14() {
      return (DisableLimitMode)this.disableLimitMode.getValue();
   }

   public boolean isSetting13() {
      return (Boolean)this.booleanSetting8.getValue();
   }

   public NormalHeadOnlyMode getSetting15() {
      return (NormalHeadOnlyMode)this.normalHeadOnlyMode.getValue();
   }

   private Boolean isBooleanSetting9Visible() {
      boolean isSetting159;
      if (this.grimNCPMode.getValue() == GrimNCPMode.N_C_P && ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isTarget10()) {
         isSetting159 = true;
      } else {
         isSetting159 = false;
      }

      return isSetting159;
   }

   private Boolean isDisableLimitModeVisible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isTarget10();
   }

   private Boolean isNormalHeadOnlyModeVisible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isTarget10();
   }

   private Boolean isBooleanSetting8Visible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isTarget10();
   }

   private Boolean isBooleanSetting7Visible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isTarget10();
   }

   private Boolean isUnidentifiedOption5ModeVisible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isTarget9();
   }

   private Boolean isNumberSetting2Visible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isTarget9();
   }

   private Boolean isSwingMode2Visible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isTarget9();
   }

   private Boolean isBooleanSetting6Visible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isFlag61();
   }

   private Boolean isBooleanSetting5Visible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isFlag61();
   }

   private Boolean isBooleanSetting4Visible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isFlag61();
   }

   private Boolean isBooleanSetting3Visible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isFlag61();
   }

   private Boolean isBooleanSetting2Visible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isFlag61();
   }

   private Boolean isSwingModeVisible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isFlag61();
   }

   private Boolean isNormalPacketModeVisible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isFlag61();
   }

   private Boolean isVanillaNcpModeVisible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isFlag61();
   }

   private Boolean isNumberSetting1Visible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isTarget8();
   }

   private Boolean isBooleanSetting1Visible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isTarget8();
   }

   private Boolean isGrimNCPModeVisible() {
      return ((CheatPlaceMode)this.cheatPlaceMode.getValue()).isTarget8();
   }
}
