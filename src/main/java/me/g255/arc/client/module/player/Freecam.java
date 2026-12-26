package me.g255.arc.client.module.player;

import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.DisconnectEvent;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.OnKeyEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.UpdateEvent;
import me.g255.arc.client.event.player.UpdateDeathEvent;
import me.g255.arc.client.event.player.UpdateRotationEvent;
import me.g255.arc.client.event.render.BobViewEvent;
import me.g255.arc.client.event.render.RenderEvent14;
import me.g255.arc.client.event.render.RenderFirstPersonItem_2Event;
import me.g255.arc.client.event.world.CameraPositionVecEvent;
import me.g255.arc.client.event.world.GetCameraPosVecEvent;
import me.g255.arc.client.event.world.UpdatePositionEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.player.FreecamPlayerCameraMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.player.GameOptionsKeyBindingKeyboardInput;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.KeybindSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.KeybindAction;
import me.g255.arc.client.utils.movement.MovementRotation;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.world.Vec3dEntityUtils2;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Freecam extends ClientModule {
   private static Freecam INSTANCE;
   public Vec3d vec;
   public Vec3d module105;
   public float module103;
   public float module104;
   public boolean isModule72 = false;
   public Setting speed = this.registerSetting(new NumberSetting("Speed", "The move speed of the camera", 0.1F, 4.0F, 10.0F));
   Setting controlKey = this.registerSetting(new KeybindSetting("ControlKey", "", createSetting122(this.getConfigKey() + "-control", Freecam::isControlKeyVisible)));
   Setting toggleControl = this.registerSetting(new BooleanSetting("ToggleControl", "Allows toggling control key instead of holding", false));
   Setting interact = this.registerSetting(new EnumSetting("Interact", "The interaction type of the camera", FreecamPlayerCameraMode.CAMERA, FreecamPlayerCameraMode.values()));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Rotate to the point of interaction", false));
   public static boolean isSetting80;

   public Freecam() {
      super("Freecam", "Allows you to control the camera separately from the player", ModuleCategory.PLAYER);
      INSTANCE = this;
   }

   public static Freecam createSetting110() {
      return INSTANCE;
   }

   @Override
   protected void onDisable() {
      if (client.player != null) {
         this.isModule72 = false;
         this.vec = client.gameRenderer.getCamera().getPos();
         this.module105 = this.vec;
         this.module103 = client.player.getYaw();
         this.module104 = client.player.getPitch();
         ClientPlayerEntity firstKey = client.player;
         GameOptionsKeyBindingKeyboardInput gameOptionsKeyBindingKeyboardInput = new GameOptionsKeyBindingKeyboardInput(this, client.options);
         firstKey.input = gameOptionsKeyBindingKeyboardInput;
      }
   }

   @Override
   public void enable() {
      if (client.player != null) {
         ClientPlayerEntity event1358 = client.player;
         KeyboardInput keyboardInput = new KeyboardInput(client.options);
         event1358.input = keyboardInput;
      }
   }

   @EventListener
   public void createEvent60(UpdateDeathEvent updateDeathEvent) {
      if (updateDeathEvent.getLiving() == client.player) {
         this.disable();
      }
   }

   @EventListener
   public void onOnKey(OnKeyEvent onKeyEvent) {
      if (onKeyEvent.getEvent19() != 2 && onKeyEvent.getEvent18() == ((KeybindAction)this.controlKey.getValue()).createValue35()) {
         if (!(Boolean)this.toggleControl.getValue()) {
            boolean isEvent234;
            if (onKeyEvent.getEvent19() == 1) {
               isEvent234 = true;
            } else {
               isEvent234 = false;
            }

            this.isModule72 = isEvent234;
         } else if (onKeyEvent.getEvent19() == 1) {
            boolean isEvent235;
            if (!this.isModule72) {
               isEvent235 = true;
            } else {
               isEvent235 = false;
            }

            this.isModule72 = isEvent235;
         }
      }
   }

   @EventListener
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      this.disable();
   }

   @EventListener
   public void onUpdatePosition(UpdatePositionEvent updatePositionEvent) {
      Vec3d event1359;
      if (this.isModule72) {
         event1359 = this.vec;
      } else {
         Vec3d event1360 = this.module105;
         Vec3d event1361 = this.vec;
         double event1362 = updatePositionEvent.createVector11();
         Vec3d event1363 = event1361;
         event1359 = event1360.lerp(event1363, event1362);
      }

      updatePositionEvent.createVector13(event1359);
   }

   @EventListener
   public void onUpdateRotation(UpdateRotationEvent updateRotationEvent) {
      updateRotationEvent.getValue11(new Vec2f(this.module103, this.module104));
   }

   @EventListener
   public void onUpdate(UpdateEvent updateEvent) {
      if (!this.isModule72) {
         updateEvent.cancel();
         this.createVector19(updateEvent.getEvent61(), updateEvent.getEvent62());
      }
   }

   @EventListener
   public void onCameraPositionVec(CameraPositionVecEvent cameraPositionVecEvent) {
      if (cameraPositionVecEvent.getEntity() == client.player) {
         if (!this.isModule72 && this.interact.getValue() == FreecamPlayerCameraMode.CAMERA) {
            cameraPositionVecEvent.setVec(this.vec);
         }
      }
   }

   @EventListener
   public void onGetCameraPosVec(GetCameraPosVecEvent getCameraPosVecEvent) {
      if (getCameraPosVecEvent.getEntity() == client.player) {
         if (!this.isModule72 && this.interact.getValue() == FreecamPlayerCameraMode.CAMERA) {
            getCameraPosVecEvent.setVec(RotationUtils.createVector30(this.module104, this.module103));
         }
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if (!this.isModule72 && (Boolean)this.rotate.getValue()) {
            float[] event1364 = new float[]{this.module103, this.module104};
            Vec3d event1365 = this.vec;
            HitResult hitResult = Vec3dEntityUtils2.createYaw4(client.player.getBlockInteractionRange(), event1365, event1364);
            if (hitResult.getType() == Type.BLOCK) {
               float[] event1366 = RotationUtils.createVector24(hitResult.getPos());
               Managers.movementTracker.computeMouse(new MovementRotation(1, event1366[0], event1366[1]));
            }
         }
      }
   }

   @EventListener
   public void onRenderEvent14(RenderEvent14 renderEvent14) {
      renderEvent14.cancel();
   }

   @EventListener
   public void onRenderFirstPersonItem_2(RenderFirstPersonItem_2Event renderFirstPersonItem2Event) {
      renderFirstPersonItem2Event.cancel();
   }

   @EventListener
   public void onBobView(BobViewEvent bobViewEvent) {
      if (this.isModule72) {
         bobViewEvent.cancel();
      }
   }

   public float getEvent58(boolean isEvent236, boolean isEvent237) {
      if (isEvent236 == isEvent237) {
         return 0.0F;
      }

      float event1367;
      if (isEvent236) {
         event1367 = 1.0F;
      } else {
         event1367 = -1.0F;
      }

      return event1367;
   }

   public Vec2f getVec22(float amount99, float amount100, float amount101) {
      if (amount100 == 0.0F && amount101 == 0.0F) {
         return Vec2f.ZERO;
      }

      if (amount100 != 0.0F && amount101 != 0.0F) {
         Math.sin(Math.PI / 4);
         amount100 *= 0.70710677F;
         Math.cos(Math.PI / 4);
         amount101 *= 0.70710677F;
      }

      return new Vec2f(
         (float)(amount100 * amount99 * -Math.sin(Math.toRadians(this.module103)) + amount101 * amount99 * Math.cos(Math.toRadians(this.module103))),
         (float)(amount100 * amount99 * Math.cos(Math.toRadians(this.module103)) - amount101 * amount99 * -Math.sin(Math.toRadians(this.module103)))
      );
   }

   public void createVector19(double vector177, double vector178) {
      float vector179 = (float)vector178 * 0.15F;
      float vector180 = (float)vector177 * 0.15F;
      this.module104 += vector179;
      this.module103 += vector180;
      this.module104 = MathHelper.clamp(this.module104, -90.0F, 90.0F);
   }

   public Vec3d getVec() {
      return this.vec;
   }

   public Vec3d getVec2() {
      return this.module105;
   }

   public float[] createVector20() {
      return new float[]{this.module103, this.module104};
   }

   private static void isControlKeyVisible() {
   }

   private static KeybindAction createSetting122(String str, Runnable runnable) {
      return new KeybindAction(str, 342, runnable);
   }
}
