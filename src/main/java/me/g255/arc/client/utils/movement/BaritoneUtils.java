package me.g255.arc.client.utils.movement;

import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.GoalBlock;

public class BaritoneUtils {
   public static boolean isMovement7() {
      return BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().isPathing();
   }

   public static void setSetting9() {
      BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().forceCancel();
   }

   public static void setSetting10(int setting920, int setting921, int setting922) {
      BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalBlock(setting920, setting921, setting922));
   }

   public static boolean isSetting43() {
      return (Boolean)BaritoneAPI.getSettings().freeLook.value;
   }
}
