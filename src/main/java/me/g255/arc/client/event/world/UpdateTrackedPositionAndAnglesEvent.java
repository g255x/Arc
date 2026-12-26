package me.g255.arc.client.event.world;

import net.minecraft.entity.LivingEntity;
import me.g255.arc.client.event.Event;

public class UpdateTrackedPositionAndAnglesEvent extends Event {
   private final LivingEntity living;
   private final double event90;
   private final double event91;
   private final double event92;
   private final float event93;
   private final float event94;
   public static boolean isEvent150;

   public UpdateTrackedPositionAndAnglesEvent(LivingEntity living2, double event305, double event306, double event307, float event308, float event309) {
      this.living = living2;
      this.event90 = event305;
      this.event91 = event306;
      this.event92 = event307;
      this.event93 = event308;
      this.event94 = event309;
   }

   public LivingEntity getLiving() {
      return this.living;
   }

   public double computeEntity4() {
      return this.event90;
   }

   public double computeEntity5() {
      return this.event91;
   }

   public double getAmount19() {
      return this.event92;
   }

   public float getAmount20() {
      return this.event93;
   }

   public float getAmount21() {
      return this.event94;
   }
}
