package me.g255.arc.client.event.render;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.decoration.EndCrystalEntity;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class RenderEvent3 extends Event {
   public final EndCrystalEntity endCrystalEntity;
   public final float targetCrystal;
   public final float prevCrystal;
   public final MatrixStack matrices;
   public final int currentCrystal;
   public final ModelPart modelPart;
   public final ModelPart modelPart2;
   public float lastCrystal;
   public boolean nextIsCrystal;
   private final EntityRenderDispatcher entityRenderDispatcher;
   public float firstCrystal = 1.0F;
   public float tempCrystal = 1.0F;
   public boolean targetIsCrystal = true;
   public static boolean otherIsCrystal;

   public RenderEvent3(EndCrystalEntity endCrystalEntity2, float crystal132, float crystal133, MatrixStack matrices2, int crystal134, ModelPart modelPart3, ModelPart modelPart4, EntityRenderDispatcher entityRenderDispatcher2) {
      this.endCrystalEntity = endCrystalEntity2;
      this.targetCrystal = crystal132;
      this.prevCrystal = crystal133;
      this.matrices = matrices2;
      this.currentCrystal = crystal134;
      this.modelPart = modelPart3;
      this.modelPart2 = modelPart4;
      this.entityRenderDispatcher = entityRenderDispatcher2;
   }

   public float getCrystal3() {
      return this.firstCrystal;
   }

   public void getEntity4(float entity4) {
      this.firstCrystal = entity4;
   }

   public float getAmount39() {
      return this.tempCrystal;
   }

   public void getValue90(float amount2) {
      this.tempCrystal = amount2;
   }

   public boolean isEntity21() {
      return this.targetIsCrystal;
   }

   public void computeEntity9(boolean otherIsEntity) {
      this.targetIsCrystal = otherIsEntity;
   }

   public EntityRenderDispatcher getEntityRenderDispatcher() {
      return this.entityRenderDispatcher;
   }
}
