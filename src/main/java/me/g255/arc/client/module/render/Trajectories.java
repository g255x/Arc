package me.g255.arc.client.module.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.VertexSorter;
import java.util.Iterator;
import net.minecraft.block.Blocks;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.joml.Matrix4f;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.utils.world.EntityBoxUtils;
import me.g255.arc.client.world.ProjectileEntityVec3dProjectileEntity;
import net.minecraft.entity.projectile.thrown.EggEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.entity.projectile.thrown.SnowballEntity;
import net.minecraft.item.EggItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.Item;
import net.minecraft.item.LingeringPotionItem;
import net.minecraft.item.SnowballItem;
import net.minecraft.item.SplashPotionItem;
import net.minecraft.item.TridentItem;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Trajectories extends ClientModule {
   Setting hand = this.registerSetting(new BooleanSetting("Hand", "Render the trajectory of the projectile you’re holding", true));
   Setting pearl = this.registerSetting(new BooleanSetting("Pearl", "Render the trajectory path of the pearls", true));

   public Trajectories() {
      super("Trajectories", "Renders the trajectory path of projectiles", ModuleCategory.RENDER);
   }

   @EventListener
   public void createModule6(Render3DContext render3DContext) {
      MatrixStack matrixStack = new MatrixStack();
      if ((Boolean)this.pearl.getValue()) {
         Iterator setting799 = client.world.getEntities().iterator();
         while (setting799.hasNext()) {
            Entity event1543 = (Entity)setting799.next();
            if (!(event1543 instanceof EnderPearlEntity) || !(Boolean)this.pearl.getValue()) {
               continue;
            }

            ProjectileEntityVec3dProjectileEntity projectileEntityVec3dProjectileEntity = new ProjectileEntityVec3dProjectileEntity((ProjectileEntity)event1543);
            int matrix330 = 0;
            for (int index226 = 0; index226 < 500; index226++) {
               HitResult hitResult = projectileEntityVec3dProjectileEntity.createSpeed3();
               if (hitResult == null) {
                  render3DContext.boxRenderer.computeMatrix9(
                     projectileEntityVec3dProjectileEntity.prevX,
                     projectileEntityVec3dProjectileEntity.prevY,
                     projectileEntityVec3dProjectileEntity.prevZ,
                     projectileEntityVec3dProjectileEntity.getX(),
                     projectileEntityVec3dProjectileEntity.getY(),
                     projectileEntityVec3dProjectileEntity.getZ(),
                     ColorHelper3.getInstance().createSetting89(matrix330)
                  );
                  matrix330 += 40;
                  continue;
               }

               if (hitResult.getType() == HitResult.Type.BLOCK && hitResult instanceof BlockHitResult) {
                  BlockHitResult blockHitResult = (BlockHitResult)hitResult;
                  int color435 = blockHitResult.getBlockPos().getX();
                  int color436 = blockHitResult.getBlockPos().getY();
                  int color437 = blockHitResult.getBlockPos().getZ();
                  render3DContext.boxRenderer.getColor13(color435, color436, color437, color435 + 1, color436 + 1, color437 + 1, ColorHelper3.getInstance().createSetting89(40), ColorHelper3.getInstance().createSetting89(140), ShapeMode.SIDE, 0);
               } else if (hitResult.getType() == HitResult.Type.ENTITY && hitResult instanceof EntityHitResult) {
                  EntityHitResult entityHitResult = (EntityHitResult)hitResult;
                  Box box = EntityBoxUtils.createBox2(entityHitResult.getEntity());
                  render3DContext.boxRenderer.computeColor16(box, ColorHelper3.getInstance().createSetting89(40), ColorHelper3.getInstance().createSetting89(140), ShapeMode.SIDE, 0);
               }

               break;
            }
         }
      }

      if (!(Boolean)this.hand.getValue()) {
         return;
      }

      double matrix331 = (double)((Integer)client.options.getFov().getValue()).intValue();
      ItemStack stack = client.player.getMainHandStack();
      Item matrix332 = stack.getItem();
      matrixStack.multiplyPositionMatrix(client.gameRenderer.getBasicProjectionMatrix(matrix331));
      Matrix4f matrix4f = RenderSystem.getProjectionMatrix();
      RenderSystem.setProjectionMatrix(matrixStack.peek().getPositionMatrix(), VertexSorter.BY_DISTANCE);
      boolean isMatrix6 = (matrix332 instanceof BowItem || matrix332 instanceof CrossbowItem || matrix332 instanceof TridentItem) && client.player.getItemUseTime() > 0 || this.isItemStack3(matrix332);
      if (!isMatrix6) {
         RenderSystem.setProjectionMatrix(matrix4f, VertexSorter.BY_DISTANCE);
         return;
      }

      float matrix333 = client.player.getYaw();
      double matrix334 = EntityBoxUtils.createVector3(client.player.prevX, client.player.getX(), (double)client.getRenderTickCounter().getTickDelta(true));
      double matrix335 = EntityBoxUtils.createVector3(client.player.prevY, client.player.getY(), (double)client.getRenderTickCounter().getTickDelta(true));
      double matrix336 = EntityBoxUtils.createVector3(client.player.prevZ, client.player.getZ(), (double)client.getRenderTickCounter().getTickDelta(true));
      matrix335 = matrix335 + (double)client.player.getEyeHeight(client.player.getPose()) - 0.1000000014901161;
      if (matrix332 == client.player.getMainHandStack().getItem()) {
         matrix334 -= (double)(MathHelper.cos(matrix333 / 180.0F * 3.1415927F) * 0.16F);
         matrix336 -= (double)(MathHelper.sin(matrix333 / 180.0F * 3.1415927F) * 0.16F);
      } else {
         matrix334 += (double)(MathHelper.cos(matrix333 / 180.0F * 3.1415927F) * 0.16F);
         matrix336 += (double)(MathHelper.sin(matrix333 / 180.0F * 3.1415927F) * 0.16F);
      }

      float tick2 = matrix332 instanceof BowItem ? 1.0F : 0.4F;
      double velocity106 = (double)(-MathHelper.sin(matrix333 / 180.0F * 3.1415927F) * MathHelper.cos(client.player.getPitch() / 180.0F * 3.1415927F) * tick2);
      float player27 = client.player.getPitch();
      int player28 = matrix332 instanceof SplashPotionItem || matrix332 instanceof LingeringPotionItem || matrix332 instanceof ExperienceBottleItem ? -20 : 0;
      double velocity107 = (double)(-MathHelper.sin((player27 + (float)player28) / 180.0F * 3.1415927F) * tick2);
      double velocity108 = (double)(MathHelper.cos(matrix333 / 180.0F * 3.1415927F) * MathHelper.cos(client.player.getPitch() / 180.0F * 3.1415927F) * tick2);
      float player29 = (float)client.player.getItemUseTime() / 20.0F;
      player29 = (player29 * player29 + player29 * 2.0F) / 3.0F;
      if (player29 > 1.0F) {
         player29 = 1.0F;
      }

      float player30 = MathHelper.sqrt((float)(velocity106 * velocity106 + velocity107 * velocity107 + velocity108 * velocity108));
      velocity106 /= (double)player30;
      velocity107 /= (double)player30;
      velocity108 /= (double)player30;
      float player31;
      if (matrix332 instanceof BowItem) {
         player31 = player29 * 2.0F;
      } else if (matrix332 instanceof CrossbowItem) {
         player31 = 2.2F;
      } else {
         player31 = 1.0F;
      }

      float velocity109 = player31 * this.computeMatrix7(matrix332);
      velocity106 *= (double)velocity109;
      velocity107 *= (double)velocity109;
      velocity108 *= (double)velocity109;
      if (!client.player.isOnGround()) {
         velocity107 += client.player.getVelocity().getY();
      }

      velocity106 += client.player.getVelocity().getX();
      velocity108 += client.player.getVelocity().getZ();
      float velocity110 = matrix332 instanceof BowItem || matrix332 instanceof CrossbowItem ? 0.3F : 0.25F;
      boolean isVelocity9 = false;

      while (!isVelocity9) {
         boolean isVelocity10 = false;
         Vec3d vec = new Vec3d(matrix334, matrix335, matrix336);
         matrix334 += velocity106;
         matrix335 += velocity107;
         matrix336 += velocity108;
         BlockPos pos = BlockPos.ofFloored(matrix334, matrix335, matrix336);
         if (client.world.getBlockState(pos).getBlock() == Blocks.WATER) {
            velocity106 *= 0.8;
            velocity107 *= 0.8;
            velocity108 *= 0.8;
         } else {
            velocity106 *= 0.99;
            velocity107 *= 0.99;
            velocity108 *= 0.99;
         }

         if (matrix332 instanceof BowItem) {
            velocity107 -= 0.05F;
         } else if (client.player.getMainHandStack().getItem() instanceof CrossbowItem) {
            velocity107 -= 0.05F;
         } else {
            velocity107 -= 0.03F;
         }

         Box color438 = new Box(matrix334 - (double)velocity110, matrix335 - (double)velocity110, matrix336 - (double)velocity110, matrix334 + (double)velocity110, matrix335 + (double)velocity110, matrix336 + (double)velocity110);
         Iterator color439 = client.world.getOtherEntities((Entity)null, color438).iterator();
         while (color439.hasNext()) {
            Entity color440 = (Entity)color439.next();
            if (color440 == client.player || this.isEntity5(color440)) {
               continue;
            }

            Box color441 = EntityBoxUtils.createBox2(color440);
            render3DContext.boxRenderer.computeColor16(color441, ColorHelper3.getInstance().createSetting89(40), ColorHelper3.getInstance().createSetting89(140), ShapeMode.SIDE, 0);
            isVelocity10 = true;
         }

         Vec3d matrix337 = new Vec3d(matrix334, matrix335, matrix336);
         BlockHitResult blockHitResult2 = client.world.raycast(new RaycastContext(vec, matrix337, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, client.player));
         if (blockHitResult2 != null && blockHitResult2.getType() == HitResult.Type.BLOCK) {
            isVelocity10 = true;
            render3DContext.boxRenderer.getColor13(matrix334 - 0.25, matrix335 - 0.25, matrix336 - 0.25, matrix334 + 0.25, matrix335 + 0.25, matrix336 + 0.25, ColorHelper3.getInstance().createSetting89(40), ColorHelper3.getInstance().createSetting89(140), ShapeMode.SIDE, 0);
         }

         if (matrix335 < (double)client.world.getBottomY()) {
            RenderSystem.setProjectionMatrix(matrix4f, VertexSorter.BY_DISTANCE);
            return;
         }

         if (velocity106 == 0.0 && velocity107 == 0.0 && velocity108 == 0.0) {
            continue;
         }

         render3DContext.boxRenderer.computeMatrix9(vec.getX(), vec.getY(), vec.getZ(), matrix337.getX(), matrix337.getY(), matrix337.getZ(), ColorHelper3.getInstance().createSetting87());
         if (isVelocity10) {
            isVelocity9 = true;
         }
      }

      RenderSystem.setProjectionMatrix(matrix4f, VertexSorter.BY_DISTANCE);
   }

   private float computeMatrix7(Item matrix338) {
      if (matrix338 instanceof SplashPotionItem || matrix338 instanceof LingeringPotionItem) {
         return 0.4F;
      } else if (matrix338 instanceof ExperienceBottleItem) {
         return 0.5F;
      } else {
         return matrix338 instanceof TridentItem ? 2.0F : 1.5F;
      }
   }

   private boolean isItemStack3(Item itemStack65) {
      boolean isItemStack17;
      if (!(itemStack65 instanceof EnderPearlItem)
         && !(itemStack65 instanceof ExperienceBottleItem)
         && !(itemStack65 instanceof SnowballItem)
         && !(itemStack65 instanceof EggItem)
         && !(itemStack65 instanceof SplashPotionItem)
         && !(itemStack65 instanceof LingeringPotionItem)) {
         isItemStack17 = false;
      } else {
         isItemStack17 = true;
      }

      return isItemStack17;
   }

   private boolean isEntity5(Entity entity125) {
      boolean newIsEntity;
      if (!(entity125 instanceof ExperienceBottleEntity)
         && !(entity125 instanceof EnderPearlEntity)
         && !(entity125 instanceof ExperienceOrbEntity)
         && !(entity125 instanceof PotionEntity)
         && !(entity125 instanceof ArrowEntity)
         && !(entity125 instanceof TridentEntity)
         && !(entity125 instanceof SnowballEntity)
         && !(entity125 instanceof EggEntity)) {
         newIsEntity = false;
      } else {
         newIsEntity = true;
      }

      return newIsEntity;
   }
}
