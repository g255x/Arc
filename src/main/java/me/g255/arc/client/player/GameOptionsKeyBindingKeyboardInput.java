package me.g255.arc.client.player;

import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.math.Vec2f;
import me.g255.arc.client.module.player.Freecam;

public class GameOptionsKeyBindingKeyboardInput extends KeyboardInput {
   public final GameOptions gameOptions;
   final Freecam freecam;
   public static boolean isModule86;

   public GameOptionsKeyBindingKeyboardInput(Freecam freecam2, GameOptions gameOptions2) {
      super(gameOptions2);
      this.freecam = freecam2;
      this.gameOptions = gameOptions2;
   }

   public void tick(boolean slowDown, float slowDownFactor) {
      if (this.freecam.isModule72) {
         super.tick(slowDown, slowDownFactor);
      } else {
         this.getJump();
         float speed32 = (Float)this.freecam.speed.getValue() / 10.0F;
         float speed33 = this.freecam.getEvent58(this.gameOptions.forwardKey.isPressed(), this.gameOptions.backKey.isPressed());
         float speed34 = this.freecam.getEvent58(this.gameOptions.leftKey.isPressed(), this.gameOptions.rightKey.isPressed());
         Vec2f vec2f = this.freecam.getVec22(speed32, speed33, speed34);
         float speed35 = 0.0F;
         if (this.gameOptions.jumpKey.isPressed()) {
            speed35 = 0.0F + speed32;
         } else if (this.gameOptions.sneakKey.isPressed()) {
            speed35 = 0.0F - speed32;
         }

         this.freecam.module105 = this.freecam.vec;
         double jump8 = vec2f.x;
         double jump9 = speed35;
         double jump10 = vec2f.y;
         double jump11 = jump9;
         double movement102 = jump8;
         this.freecam.vec = this.freecam.vec.add(movement102, jump11, jump10);
      }
   }

   public void getJump() {
      this.pressingForward = false;
      this.pressingBack = false;
      this.pressingLeft = false;
      this.pressingRight = false;
      this.movementForward = 0.0F;
      this.movementSideways = 0.0F;
      this.jumping = false;
      this.sneaking = false;
   }
}
