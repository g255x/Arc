package me.g255.arc.client.utils.render;

import com.mojang.datafixers.util.Pair;
import java.awt.Color;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPart.Cuboid;
import net.minecraft.client.model.ModelPart.Quad;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.BoatEntityRenderer;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.SheepWoolFeatureRenderer;
import net.minecraft.client.render.entity.model.AnimalModel;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.CompositeEntityModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.LlamaEntityModel;
import net.minecraft.client.render.entity.model.ModelWithWaterPatch;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.model.RabbitEntityModel;
import net.minecraft.client.render.entity.model.SheepWoolEntityModel;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.render.entity.model.BipedEntityModel.ArmPose;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.BoatEntity.Type;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;
import me.g255.arc.client.Mc;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.HitResultWorldHelper;
import me.g255.arc.client.module.render.CrystalModel;
import me.g255.arc.client.render.BoxRenderer;
import me.g255.arc.client.utils.player.PlayerMathHelperUtils;

public class MatrixModelPartUtils {
   private static final MatrixStack crystal77 = new MatrixStack();
   private static final Vector4f crystal78 = new Vector4f();
   private static final Vector4f crystal79 = new Vector4f();
   private static final Vector4f crystal80 = new Vector4f();
   private static final Vector4f crystal81 = new Vector4f();
   private static double crystal82;
   private static double nextMatrix;
   private static double targetMatrix;
   private static Color color;
   private static Color otherMatrix;
   private static ShapeMode shapeMode;
   private static final long color10 = 0L;

   private MatrixModelPartUtils() {
   }

   public static void getColor22(Render3DContext render3DContext, Entity color848, Color color849, Color color850, ShapeMode shapeMode2) {
      computeColor31(render3DContext, render3DContext.newMatrix, color848, 1.0, color849, color850, shapeMode2, 0.0F, false, false);
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void computeColor31(
      Render3DContext render3DContext, float color851, Entity color852, double color853, Color color854, Color color855, ShapeMode shapeMode2, float color856, boolean isColor40, boolean isColor41
   ) {
      color = color854;
      otherMatrix = color855;
      shapeMode = shapeMode2;
      crystal82 = MathHelper.lerp(color851, color852.lastRenderX, color852.getX());
      nextMatrix = MathHelper.lerp(color851, color852.lastRenderY, color852.getY());
      targetMatrix = MathHelper.lerp(color851, color852.lastRenderZ, color852.getZ());
      crystal77.push();
      float color857;
      float matrix618 = color857 = (float)color853;
      float matrix619 = (float)color853;
      crystal77.scale(matrix619, matrix618, color857);
      EntityRenderer entityRenderer = Mc.client.getEntityRenderDispatcher().getRenderer(color852);
      if (entityRenderer instanceof LivingEntityRenderer) {
         EntityPose entityPose = EntityPose.SLEEPING;
         if (((LivingEntity)color852).isInPose(entityPose)) {
            Direction direction = ((LivingEntity)color852).getSleepingDirection();
            if (direction != null) {
               EntityPose entityPose2 = EntityPose.STANDING;
               float matrix620 = ((LivingEntity)color852).getEyeHeight(entityPose2) - 0.1F;
               MatrixStack matrix621 = crystal77;
               float matrix622 = -direction.getOffsetZ() * matrix620;
               float matrix623 = -direction.getOffsetX() * matrix620;
               matrix621.translate(matrix623, 0.0F, matrix622);
            }
         }

         EntityModel entityModel = ((LivingEntityRenderer)entityRenderer).getModel();
         if (entityRenderer instanceof PlayerEntityRenderer) {
            PlayerEntityModel playerEntityModel = (PlayerEntityModel)((PlayerEntityRenderer)entityRenderer).getModel();
            boolean isMatrix11 = color852.isInSneakingPose() || isColor41;
            playerEntityModel.sneaking = isMatrix11;
            if (playerEntityModel.sneaking) {
               crystal77.translate(0.0, -0.125, 0.0);
            }

            AbstractClientPlayerEntity entity138 = (AbstractClientPlayerEntity)color852;
            Hand hand = Hand.MAIN_HAND;
            ArmPose armPose = PlayerEntityRenderer.getArmPose(entity138, hand);
            entity138 = (AbstractClientPlayerEntity)color852;
            Hand entity139 = Hand.OFF_HAND;
            ArmPose armPose2 = PlayerEntityRenderer.getArmPose(entity138, entity139);
            if (armPose.isTwoHanded()) {
               armPose2 = ((LivingEntity)color852).getOffHandStack().isEmpty() ? ArmPose.EMPTY : ArmPose.ITEM;
            }

            if (((LivingEntity)color852).getMainArm() == Arm.RIGHT) {
               playerEntityModel.rightArmPose = armPose;
               playerEntityModel.leftArmPose = armPose2;
            } else {
               playerEntityModel.rightArmPose = armPose2;
               playerEntityModel.leftArmPose = armPose;
            }
         }

         float currentProgress = ((LivingEntity)color852).getHandSwingProgress(color851);
         entityModel.handSwingProgress = currentProgress;
         boolean isProgress = ((LivingEntity)color852).hasVehicle();
         entityModel.riding = isProgress;
         boolean otherIsProgress = ((LivingEntity)color852).isBaby();
         entityModel.child = otherIsProgress;
         float lastProgress;
         float firstProgress;
         float tempProgress;
         if (color852 == Mc.client.player) {
            switch (NormalHeadOnlyModeSwitchMap.tempIndex[HitResultWorldHelper.getInstance().getSetting15().ordinal()]) {
               case 1:
                  lastProgress = PlayerMathHelperUtils.getEntity5(color851) + color856;
                  firstProgress = PlayerMathHelperUtils.getEntity6(color851) + color856;
                  tempProgress = PlayerMathHelperUtils.getEntity7(color851);
                  break;
               case 2:
                  lastProgress = PlayerMathHelperUtils.getEntity6(color851) + color856;
                  firstProgress = PlayerMathHelperUtils.getEntity6(color851) + color856;
                  tempProgress = PlayerMathHelperUtils.getEntity7(color851);
                  break;
               case 3:
                  lastProgress = MathHelper.lerpAngleDegrees(color851, ((LivingEntity)color852).prevBodyYaw, ((LivingEntity)color852).bodyYaw) + color856;
                  firstProgress = PlayerMathHelperUtils.getEntity6(color851) + color856;
                  tempProgress = PlayerMathHelperUtils.getEntity7(color851);
                  break;
               default:
                  lastProgress = MathHelper.lerpAngleDegrees(color851, ((LivingEntity)color852).prevBodyYaw, ((LivingEntity)color852).bodyYaw) + color856;
                  firstProgress = MathHelper.lerpAngleDegrees(color851, ((LivingEntity)color852).prevHeadYaw, ((LivingEntity)color852).headYaw) + color856;
                  tempProgress = MathHelper.lerp(color851, ((LivingEntity)color852).prevPitch, ((LivingEntity)color852).getPitch());
            }
         } else {
            lastProgress = MathHelper.lerpAngleDegrees(color851, ((LivingEntity)color852).prevBodyYaw, ((LivingEntity)color852).bodyYaw) + color856;
            firstProgress = MathHelper.lerpAngleDegrees(color851, ((LivingEntity)color852).prevHeadYaw, ((LivingEntity)color852).headYaw) + color856;
            tempProgress = MathHelper.lerp(color851, ((LivingEntity)color852).prevPitch, ((LivingEntity)color852).getPitch());
         }

         float entity140 = firstProgress - lastProgress;
         if (((LivingEntity)color852).hasVehicle()) {
            Entity entity141 = ((LivingEntity)color852).getVehicle();
            if (entity141 instanceof LivingEntity) {
               lastProgress = MathHelper.lerpAngleDegrees(color851, ((LivingEntity)entity141).prevBodyYaw, ((LivingEntity)entity141).bodyYaw);
               float entity142 = MathHelper.wrapDegrees(firstProgress - lastProgress);
               if (entity142 < -85.0F) {
                  entity142 = -85.0F;
               }

               if (entity142 >= 85.0F) {
                  entity142 = 85.0F;
               }

               lastProgress = firstProgress - entity142;
               if (entity142 * entity142 > 2500.0F) {
                  lastProgress += (float)(entity142 * 0.2);
               }

               entity140 = firstProgress - lastProgress;
            }
         }

         float speed36 = ((LivingEntityRenderer)entityRenderer).getAnimationProgress((LivingEntity)color852, color851);
         float speed37 = 0.0F;
         float speed38 = 0.0F;
         if (!((LivingEntity)color852).hasVehicle() && ((LivingEntity)color852).isAlive()) {
            speed37 = ((LivingEntity)color852).limbAnimator.getSpeed(color851);
            speed38 = ((LivingEntity)color852).limbAnimator.getPos(color851);
            if (((LivingEntity)color852).isBaby()) {
               speed38 *= 3.0F;
            }

            if (speed37 > 1.0F) {
               speed37 = 1.0F;
            }
         }

         float matrix624 = isColor40 ? 0.0F : speed38;
         float matrix625 = isColor40 ? 0.0F : speed37;
         float matrix626 = matrix624;
         entityModel.animateModel(color852, matrix626, matrix625, color851);
         matrix624 = isColor40 ? 0.0F : speed38;
         float matrix627 = isColor40 ? 0.0F : speed37;
         float matrix628 = matrix624;
         entityModel.setAngles(color852, matrix628, matrix627, speed36, entity140, tempProgress);
         MatrixStack matrix629 = crystal77;
         float matrix630 = ((LivingEntity)color852).getScale();
         MatrixStack matrices = matrix629;
         ((LivingEntityRenderer)entityRenderer).setupTransforms((LivingEntity)color852, matrices, speed36, lastProgress, color851, matrix630);
         crystal77.scale(-1.0F, -1.0F, 1.0F);
         MatrixStack matrices2 = crystal77;
         ((LivingEntityRenderer)entityRenderer).scale((LivingEntity)color852, matrices2, color851);
         crystal77.translate(0.0, -1.501F, 0.0);
         if (entityModel instanceof AnimalModel) {
            if (((AnimalModel)entityModel).child) {
               crystal77.push();
               if (((AnimalModel)entityModel).headScaled) {
                  float matrix631 = 1.5F / ((AnimalModel)entityModel).invertedChildHeadScale;
                  crystal77.scale(matrix631, matrix631, matrix631);
               }

               double offset53 = ((AnimalModel)entityModel).childHeadYOffset / 16.0F;
               double offset54 = ((AnimalModel)entityModel).childHeadZOffset / 16.0F;
               double offset55 = offset53;
               crystal77.translate(0.0, offset55, offset54);
               if (entityModel instanceof BipedEntityModel) {
                  getMatrix(render3DContext.boxRenderer, ((BipedEntityModel)entityModel).head);
               } else {
                  Iterable iterable = ((AnimalModel)entityModel).getHeadParts();
                  final Render3DContext render3DContext2 = render3DContext;
                  Consumer consumer = new Consumer() {
                     @Override
                     public void accept(Object offset56) {
                        MatrixModelPartUtils.getValue85(render3DContext2, offset56);
                     }
                  };
                  iterable.forEach(consumer);
               }

               crystal77.pop();
               crystal77.push();
               float offset57 = 1.0F / ((AnimalModel)entityModel).invertedChildBodyScale;
               crystal77.scale(offset57, offset57, offset57);
               double offset58 = ((AnimalModel)entityModel).childBodyYOffset / 16.0F;
               crystal77.translate(0.0, offset58, 0.0);
               if (entityModel instanceof BipedEntityModel) {
                  getMatrix(render3DContext.boxRenderer, ((BipedEntityModel)entityModel).body);
                  getMatrix(render3DContext.boxRenderer, ((BipedEntityModel)entityModel).leftArm);
                  getMatrix(render3DContext.boxRenderer, ((BipedEntityModel)entityModel).rightArm);
                  getMatrix(render3DContext.boxRenderer, ((BipedEntityModel)entityModel).leftLeg);
                  getMatrix(render3DContext.boxRenderer, ((BipedEntityModel)entityModel).rightLeg);
               } else {
                  Iterable iterable2 = ((AnimalModel)entityModel).getBodyParts();
                  final Render3DContext render3DContext3 = render3DContext;
                  Consumer consumer2 = new Consumer() {
                     @Override
                     public void accept(Object entity143) {
                        MatrixModelPartUtils.getValue84(render3DContext3, entity143);
                     }
                  };
                  iterable2.forEach(consumer2);
               }

               crystal77.pop();
            } else if (entityModel instanceof BipedEntityModel) {
               getMatrix(render3DContext.boxRenderer, ((BipedEntityModel)entityModel).head);
               getMatrix(render3DContext.boxRenderer, ((BipedEntityModel)entityModel).body);
               getMatrix(render3DContext.boxRenderer, ((BipedEntityModel)entityModel).leftArm);
               getMatrix(render3DContext.boxRenderer, ((BipedEntityModel)entityModel).rightArm);
               getMatrix(render3DContext.boxRenderer, ((BipedEntityModel)entityModel).leftLeg);
               getMatrix(render3DContext.boxRenderer, ((BipedEntityModel)entityModel).rightLeg);
            } else {
               Iterable iterable3 = ((AnimalModel)entityModel).getHeadParts();
               final Render3DContext render3DContext4 = render3DContext;
               Consumer consumer3 = new Consumer() {
                  @Override
                  public void accept(Object entity144) {
                     MatrixModelPartUtils.getValue83(render3DContext4, entity144);
                  }
               };
               iterable3.forEach(consumer3);
               iterable3 = ((AnimalModel)entityModel).getBodyParts();
               final Render3DContext render3DContext5 = render3DContext;
               Consumer consumer4 = new Consumer() {
                  @Override
                  public void accept(Object entity145) {
                     MatrixModelPartUtils.getValue82(render3DContext5, entity145);
                  }
               };
               iterable3.forEach(consumer4);
            }
         } else {
            Objects.requireNonNull(entityModel);
            switch (entityModel == null
               ? -1
               : (
                  0 <= 0 && entityModel instanceof SinglePartEntityModel
                     ? 0
                     : (
                        0 <= 1 && entityModel instanceof CompositeEntityModel
                           ? 1
                           : (0 <= 2 && entityModel instanceof LlamaEntityModel ? 2 : (0 <= 3 && entityModel instanceof RabbitEntityModel ? 3 : 4))
                     )
               )) {
               case 0:
                  getMatrix(render3DContext.boxRenderer, ((SinglePartEntityModel)entityModel).getPart());
                  break;
               case 1:
                  Iterable iterable4 = ((CompositeEntityModel)entityModel).getParts();
                  final Render3DContext render3DContext6 = render3DContext;
                  Consumer consumer5 = new Consumer() {
                     @Override
                     public void accept(Object scale33) {
                        MatrixModelPartUtils.getValue81(render3DContext6, scale33);
                     }
                  };
                  iterable4.forEach(consumer5);
                  break;
               case 2:
                  if (((LlamaEntityModel)entityModel).child) {
                     crystal77.push();
                     crystal77.scale(0.71428573F, 0.64935064F, 0.7936508F);
                     crystal77.translate(0.0, 1.3125, 0.22F);
                     getMatrix(render3DContext.boxRenderer, ((LlamaEntityModel)entityModel).head);
                     crystal77.pop();
                     crystal77.push();
                     crystal77.scale(0.625F, 0.45454544F, 0.45454544F);
                     crystal77.translate(0.0, 2.0625, 0.0);
                     getMatrix(render3DContext.boxRenderer, ((LlamaEntityModel)entityModel).body);
                     crystal77.pop();
                     crystal77.push();
                     crystal77.scale(0.45454544F, 0.41322312F, 0.45454544F);
                     crystal77.translate(0.0, 2.0625, 0.0);
                     getMatrix(render3DContext.boxRenderer, ((LlamaEntityModel)entityModel).rightHindLeg);
                     getMatrix(render3DContext.boxRenderer, ((LlamaEntityModel)entityModel).leftHindLeg);
                     getMatrix(render3DContext.boxRenderer, ((LlamaEntityModel)entityModel).rightFrontLeg);
                     getMatrix(render3DContext.boxRenderer, ((LlamaEntityModel)entityModel).leftFrontLeg);
                     getMatrix(render3DContext.boxRenderer, ((LlamaEntityModel)entityModel).rightChest);
                     getMatrix(render3DContext.boxRenderer, ((LlamaEntityModel)entityModel).leftChest);
                     crystal77.pop();
                  } else {
                     getMatrix(render3DContext.boxRenderer, ((LlamaEntityModel)entityModel).head);
                     getMatrix(render3DContext.boxRenderer, ((LlamaEntityModel)entityModel).body);
                     getMatrix(render3DContext.boxRenderer, ((LlamaEntityModel)entityModel).rightHindLeg);
                     getMatrix(render3DContext.boxRenderer, ((LlamaEntityModel)entityModel).leftHindLeg);
                     getMatrix(render3DContext.boxRenderer, ((LlamaEntityModel)entityModel).rightFrontLeg);
                     getMatrix(render3DContext.boxRenderer, ((LlamaEntityModel)entityModel).leftFrontLeg);
                     getMatrix(render3DContext.boxRenderer, ((LlamaEntityModel)entityModel).rightChest);
                     getMatrix(render3DContext.boxRenderer, ((LlamaEntityModel)entityModel).leftChest);
                  }
                  break;
               case 3:
                  if (((RabbitEntityModel)entityModel).child) {
                     crystal77.push();
                     crystal77.scale(0.56666666F, 0.56666666F, 0.56666666F);
                     crystal77.translate(0.0, 1.375, 0.125);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).head);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).leftEar);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).rightEar);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).nose);
                     crystal77.pop();
                     crystal77.push();
                     crystal77.scale(0.4F, 0.4F, 0.4F);
                     crystal77.translate(0.0, 2.25, 0.0);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).leftHindLeg);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).rightHindLeg);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).leftHaunch);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).rightHaunch);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).body);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).leftFrontLeg);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).rightFrontLeg);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).tail);
                     crystal77.pop();
                  } else {
                     crystal77.push();
                     crystal77.scale(0.6F, 0.6F, 0.6F);
                     crystal77.translate(0.0, 1.0, 0.0);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).leftHindLeg);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).rightHindLeg);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).leftHaunch);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).rightHaunch);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).body);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).leftFrontLeg);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).rightFrontLeg);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).head);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).rightEar);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).leftEar);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).tail);
                     getMatrix(render3DContext.boxRenderer, ((RabbitEntityModel)entityModel).nose);
                     crystal77.pop();
                  }
            }
         }

         float crystal430 = color851;
         float crystal431 = tempProgress;
         float crystal432 = entity140;
         float crystal433 = speed36;
         float crystal434 = speed37;
         float crystal435 = speed38;
         Entity crystal436 = color852;
         computeColor32(render3DContext.boxRenderer, (LivingEntityRenderer)entityRenderer, (LivingEntity)crystal436, crystal435, crystal434, crystal433, crystal432, crystal431, crystal430);
      }

      if (entityRenderer instanceof EndCrystalEntityRenderer) {
         CrystalModel crystalModel = CrystalModel.createCrystal21();
         boolean isCrystal124 = crystalModel.isEnabled();
         crystal77.push();
         float crystal437;
         if (isCrystal124 && !crystalModel.isMatrix3()) {
            crystal437 = -1.2F;
         } else {
            crystal437 = EndCrystalEntityRenderer.getYOffset((EndCrystalEntity)color852, color851);
         }

         if (isCrystal124) {
            crystal437 += crystalModel.createColor50();
         }

         float crystal438;
         if (isCrystal124) {
            crystal438 = (((EndCrystalEntity)color852).endCrystalAge + color851) * crystalModel.createMatrix12() * 3.0F;
         } else {
            crystal438 = (((EndCrystalEntity)color852).endCrystalAge + color851) * 3.0F;
         }

         crystal77.push();
         if (isCrystal124) {
            MatrixStack matrices3 = crystal77;
            float crystal439;
            float crystal440 = crystal439 = 2.0F * crystalModel.getColor26();
            float crystal441 = 2.0F * crystalModel.getColor26();
            matrices3.scale(crystal441, crystal440, crystal439);
         } else {
            crystal77.scale(2.0F, 2.0F, 2.0F);
         }

         crystal77.translate(0.0, -0.5, 0.0);
         if (((EndCrystalEntity)color852).shouldShowBottom()) {
            getMatrix(render3DContext.boxRenderer, ((EndCrystalEntityRenderer)entityRenderer).bottom);
         }

         MatrixStack matrices4 = crystal77;
         Quaternionf quaternionf = RotationAxis.POSITIVE_Y.rotationDegrees(crystal438);
         matrices4.multiply(quaternionf);
         double crystal442 = 1.5F + crystal437 / 2.0F;
         crystal77.translate(0.0, crystal442, 0.0);
         matrices4 = crystal77;
         Quaternionf quaternionf2 = new Quaternionf()
            .setAngleAxis((float) (Math.PI / 3), EndCrystalEntityRenderer.SINE_45_DEGREES, 0.0F, EndCrystalEntityRenderer.SINE_45_DEGREES);
         matrices4.multiply(quaternionf2);
         getMatrix(render3DContext.boxRenderer, ((EndCrystalEntityRenderer)entityRenderer).frame);
         crystal77.scale(0.875F, 0.875F, 0.875F);
         matrices4 = crystal77;
         Quaternionf quaternionf3 = new Quaternionf()
            .setAngleAxis((float) (Math.PI / 3), EndCrystalEntityRenderer.SINE_45_DEGREES, 0.0F, EndCrystalEntityRenderer.SINE_45_DEGREES);
         matrices4.multiply(quaternionf3);
         matrices4 = crystal77;
         Quaternionf quaternionf4 = RotationAxis.POSITIVE_Y.rotationDegrees(crystal438);
         matrices4.multiply(quaternionf4);
         getMatrix(render3DContext.boxRenderer, ((EndCrystalEntityRenderer)entityRenderer).frame);
         crystal77.scale(0.875F, 0.875F, 0.875F);
         matrices4 = crystal77;
         Quaternionf quaternionf5 = new Quaternionf()
            .setAngleAxis((float) (Math.PI / 3), EndCrystalEntityRenderer.SINE_45_DEGREES, 0.0F, EndCrystalEntityRenderer.SINE_45_DEGREES);
         matrices4.multiply(quaternionf5);
         matrices4 = crystal77;
         Quaternionf quaternionf6 = RotationAxis.POSITIVE_Y.rotationDegrees(crystal438);
         matrices4.multiply(quaternionf6);
         getMatrix(render3DContext.boxRenderer, ((EndCrystalEntityRenderer)entityRenderer).core);
         crystal77.pop();
         crystal77.pop();
      } else if (entityRenderer instanceof BoatEntityRenderer) {
         crystal77.push();
         crystal77.translate(0.0, 0.375, 0.0);
         MatrixStack matrices5 = crystal77;
         RotationAxis rotationAxis = RotationAxis.POSITIVE_Y;
         float crystal443 = 180.0F - MathHelper.lerp(color851, color852.prevYaw, color852.getYaw());
         Quaternionf quaternionf7 = rotationAxis.rotationDegrees(crystal443);
         matrices5.multiply(quaternionf7);
         float matrix632 = ((BoatEntity)color852).getDamageWobbleTicks() - color851;
         float matrix633 = ((BoatEntity)color852).getDamageWobbleStrength() - color851;
         if (matrix633 < 0.0F) {
            matrix633 = 0.0F;
         }

         if (matrix632 > 0.0F) {
            matrices5 = crystal77;
            rotationAxis = RotationAxis.POSITIVE_X;
            float texture43 = MathHelper.sin(matrix632) * matrix632 * matrix633 / 10.0F * ((BoatEntity)color852).getDamageWobbleSide();
            Quaternionf quaternionf8 = rotationAxis.rotationDegrees(texture43);
            matrices5.multiply(quaternionf8);
         }

         if (!MathHelper.approximatelyEquals(((BoatEntity)color852).interpolateBubbleWobble(color851), 0.0F)) {
            matrices5 = crystal77;
            Quaternionf quaternionf9 = new Quaternionf().setAngleAxis(((BoatEntity)color852).interpolateBubbleWobble(color851), 1.0F, 0.0F, 1.0F);
            matrices5.multiply(quaternionf9);
         }

         Map map = ((BoatEntityRenderer)entityRenderer).texturesAndModels;
         Type type = ((BoatEntity)color852).getVariant();
         CompositeEntityModel compositeEntityModel = (CompositeEntityModel)((Pair)map.get(type)).getSecond();
         crystal77.scale(-1.0F, -1.0F, 1.0F);
         matrices5 = crystal77;
         Quaternionf quaternionf10 = RotationAxis.POSITIVE_Y.rotationDegrees(90.0F);
         matrices5.multiply(quaternionf10);
         compositeEntityModel.setAngles(color852, color851, 0.0F, -0.1F, 0.0F, 0.0F);
         Iterable iterable5 = compositeEntityModel.getParts();
         final Render3DContext render3DContext7 = render3DContext;
         Consumer consumer6 = new Consumer() {
            @Override
            public void accept(Object yaw144) {
               MatrixModelPartUtils.getValue80(render3DContext7, (ModelPart)yaw144);
            }
         };
         iterable5.forEach(consumer6);
         if (!((BoatEntity)color852).isSubmergedInWater() && compositeEntityModel instanceof ModelWithWaterPatch) {
            getMatrix(render3DContext.boxRenderer, ((ModelWithWaterPatch)compositeEntityModel).getWaterPatch());
         }

         crystal77.pop();
      } else if (entityRenderer instanceof ItemEntityRenderer) {
         double box64 = (color852.getX() - color852.prevX) * color851;
         double color858 = (color852.getY() - color852.prevY) * color851;
         double color859 = (color852.getZ() - color852.prevZ) * color851;
         Box box = color852.getBoundingBox();
         render3DContext.boxRenderer
            .getColor13(
               box64 + box.minX,
               color858 + box.minY,
               color859 + box.minZ,
               box64 + box.maxX,
               color858 + box.maxY,
               color859 + box.maxZ,
               color854,
               color855,
               shapeMode2,
               0
            );
      }

      crystal77.pop();
   }

   private static void computeColor32(
      BoxRenderer boxRenderer2, LivingEntityRenderer livingEntityRenderer, LivingEntity living, float color860, float color861, float color862, float color863, float color864, float color865
   ) {
      Iterator newProgress = livingEntityRenderer.features.iterator();

      while (newProgress.hasNext()) {
         FeatureRenderer featureRenderer = (FeatureRenderer)newProgress.next();
         if (featureRenderer instanceof SheepWoolFeatureRenderer && living instanceof SheepEntity && !((SheepEntity)living).isSheared() && !((SheepEntity)living).isInvisible()
            )
          {
            SheepWoolEntityModel sheepWoolEntityModel = ((SheepWoolFeatureRenderer)featureRenderer).model;
            float oldProgress = living.getHandSwingProgress(color865);
            sheepWoolEntityModel.handSwingProgress = oldProgress;
            boolean nextIsProgress = living.hasVehicle();
            sheepWoolEntityModel.riding = nextIsProgress;
            boolean targetIsProgress = living.isBaby();
            sheepWoolEntityModel.child = targetIsProgress;
            ((EntityModel)sheepWoolEntityModel).animateModel((Entity)living, color860, color861, color865);
            ((EntityModel)sheepWoolEntityModel).setAngles((Entity)living, color860, color861, color862, color863, color864);
            Iterable progress2 = sheepWoolEntityModel.getHeadParts();
            final BoxRenderer boxRenderer3 = boxRenderer2;
            Consumer consumer = new Consumer() {
               @Override
               public void accept(Object livingEntityRenderer) {
                  MatrixModelPartUtils.id(boxRenderer3, (ModelPart)livingEntityRenderer);
               }
            };
            progress2.forEach(consumer);
            progress2 = sheepWoolEntityModel.getBodyParts();
            final BoxRenderer boxRenderer4 = boxRenderer2;
            Consumer consumer2 = new Consumer() {
               @Override
               public void accept(Object livingEntityRenderer) {
                  MatrixModelPartUtils.getColor23(boxRenderer4, (ModelPart)livingEntityRenderer);
               }
            };
            progress2.forEach(consumer2);
         }
      }
   }

   private static void getMatrix(BoxRenderer boxRenderer2, ModelPart modelPart) {
      if (modelPart.visible && (!modelPart.cuboids.isEmpty() || !modelPart.children.isEmpty())) {
         crystal77.push();
         MatrixStack matrices = crystal77;
         modelPart.rotate(matrices);
         Iterator matrix634 = modelPart.cuboids.iterator();

         while (matrix634.hasNext()) {
            Cuboid cuboid = (Cuboid)matrix634.next();
            setMatrix3(boxRenderer2, cuboid, crystal82, nextMatrix, targetMatrix);
         }

         matrix634 = modelPart.children.values().iterator();

         while (matrix634.hasNext()) {
            ModelPart modelPart2 = (ModelPart)matrix634.next();
            getMatrix(boxRenderer2, modelPart2);
         }

         crystal77.pop();
      }
   }

   private static void setMatrix3(BoxRenderer boxRenderer2, Cuboid cuboid, double matrix635, double matrix636, double matrix637) {
      Matrix4f matrix4f = crystal77.peek().getPositionMatrix();

      for (Quad matrix638 : cuboid.sides) {
         crystal78.set(matrix638.vertices[0].pos.x / 16.0F, matrix638.vertices[0].pos.y / 16.0F, matrix638.vertices[0].pos.z / 16.0F, 1.0F);
         crystal78.mul(matrix4f);
         crystal79.set(matrix638.vertices[1].pos.x / 16.0F, matrix638.vertices[1].pos.y / 16.0F, matrix638.vertices[1].pos.z / 16.0F, 1.0F);
         crystal79.mul(matrix4f);
         crystal80.set(matrix638.vertices[2].pos.x / 16.0F, matrix638.vertices[2].pos.y / 16.0F, matrix638.vertices[2].pos.z / 16.0F, 1.0F);
         crystal80.mul(matrix4f);
         crystal81.set(matrix638.vertices[3].pos.x / 16.0F, matrix638.vertices[3].pos.y / 16.0F, matrix638.vertices[3].pos.z / 16.0F, 1.0F);
         crystal81.mul(matrix4f);
         if (shapeMode.isSide2()) {
            boxRenderer2.vec3dGameRendererHelper2
               .getValue91(
                  boxRenderer2.vec3dGameRendererHelper2.putPosition(matrix635 + crystal78.x, matrix636 + crystal78.y, matrix637 + crystal78.z).computeColor35(color).nextVertexIndex(),
                  boxRenderer2.vec3dGameRendererHelper2.putPosition(matrix635 + crystal79.x, matrix636 + crystal79.y, matrix637 + crystal79.z).computeColor35(color).nextVertexIndex(),
                  boxRenderer2.vec3dGameRendererHelper2.putPosition(matrix635 + crystal80.x, matrix636 + crystal80.y, matrix637 + crystal80.z).computeColor35(color).nextVertexIndex(),
                  boxRenderer2.vec3dGameRendererHelper2.putPosition(matrix635 + crystal81.x, matrix636 + crystal81.y, matrix637 + crystal81.z).computeColor35(color).nextVertexIndex()
               );
         }

         if (shapeMode.isSide()) {
            boxRenderer2.computeMatrix9(matrix635 + crystal78.x, matrix636 + crystal78.y, matrix637 + crystal78.z, matrix635 + crystal79.x, matrix636 + crystal79.y, matrix637 + crystal79.z, otherMatrix);
            boxRenderer2.computeMatrix9(matrix635 + crystal79.x, matrix636 + crystal79.y, matrix637 + crystal79.z, matrix635 + crystal80.x, matrix636 + crystal80.y, matrix637 + crystal80.z, otherMatrix);
            boxRenderer2.computeMatrix9(matrix635 + crystal80.x, matrix636 + crystal80.y, matrix637 + crystal80.z, matrix635 + crystal81.x, matrix636 + crystal81.y, matrix637 + crystal81.z, otherMatrix);
            boxRenderer2.computeMatrix9(matrix635 + crystal78.x, matrix636 + crystal78.y, matrix637 + crystal78.z, matrix635 + crystal78.x, matrix636 + crystal78.y, matrix637 + crystal78.z, otherMatrix);
         }
      }
   }

   static void getColor23(BoxRenderer boxRenderer2, ModelPart modelPart) {
      getMatrix(boxRenderer2, modelPart);
   }

   static void id(BoxRenderer boxRenderer2, ModelPart modelPart) {
      getMatrix(boxRenderer2, modelPart);
   }

   static void getValue80(Render3DContext render3DContext, ModelPart modelPart) {
      getMatrix(render3DContext.boxRenderer, modelPart);
   }

   static void getValue81(Render3DContext render3DContext, Object value168) {
      getMatrix(render3DContext.boxRenderer, (ModelPart)value168);
   }

   static void getValue82(Render3DContext render3DContext, Object value169) {
      getMatrix(render3DContext.boxRenderer, (ModelPart)value169);
   }

   static void getValue83(Render3DContext render3DContext, Object value170) {
      getMatrix(render3DContext.boxRenderer, (ModelPart)value170);
   }

   static void getValue84(Render3DContext render3DContext, Object value171) {
      getMatrix(render3DContext.boxRenderer, (ModelPart)value171);
   }

   static void getValue85(Render3DContext render3DContext, Object value172) {
      getMatrix(render3DContext.boxRenderer, (ModelPart)value172);
   }
}
