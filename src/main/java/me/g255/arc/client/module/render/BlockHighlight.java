package me.g255.arc.client.module.render;

import java.awt.Color;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import me.g255.arc.client.event.render.ShouldRenderBlockOutlineEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class BlockHighlight extends ClientModule {
   private final Map map = new HashMap();
   Setting shape = this.registerSetting(new EnumSetting("Shape", "Box rendering mode", ShapeMode.Lines, ShapeMode.values()));
   Setting debugEntities = this.registerSetting(new BooleanSetting("Debug-Entities", "Highlights entity bounding boxes for debug purposes", false));
   Setting width = this.registerSetting(new NumberSetting("Width", "The line width of the highlight", 1.0F, 1.0F, 5.0F));
   Setting side = this.registerSetting(new ColorSetting("Side", "The color of the sides", createColor47(60)));
   Setting line = this.registerSetting(new ColorSetting("Line", "The color of the lines", createColor47(255)));
   Setting module109 = this.registerSetting(new BooleanSetting("Fade", "Fades the block highlight", false));
   Setting fadeTime = this.registerSetting(new NumberSetting("Fade-Time", "Timer for the fade", 0, 200, 1000));
   private double module110;

   public BlockHighlight() {
      super("BlockHighlight", "Highlights the block the player is facing", ModuleCategory.RENDER);
   }

   @Override
   public String getModuleInfo() {
      if (client.world == null) {
         return super.getModuleInfo();
      }

      HitResult hitResult = client.crosshairTarget;
      if (hitResult instanceof BlockHitResult) {
         ClientWorld target35 = client.world;
         BlockPos pos = ((BlockHitResult)hitResult).getBlockPos();
         if (target35.getBlockState(pos).isAir()) {
            return super.getModuleInfo();
         }
      }

      DecimalFormat decimalFormat = createSetting2();
      double event1413 = this.module110;
      return decimalFormat.format(event1413);
   }

   @Override
   public void enable() {
      this.map.clear();
   }

   @EventListener
   public void getEvent52(Render3DContext render3DContext) {
      if (client.world != null) {
         if (!(Boolean)this.module109.getValue() && !this.map.isEmpty()) {
            this.map.clear();
         }

         label68: {
            HitResult hitResult = client.crosshairTarget;
            label49:
            if (hitResult != null) {
               Vec3d vec = Managers.vec3dPlayerHelper.createVector5();
               Box box;
               if ((Boolean)this.debugEntities.getValue() && hitResult.getType() == Type.ENTITY) {
                  box = ((EntityHitResult)hitResult).getEntity().getBoundingBox();
                  Vec3d distance132 = vec;
                  Vec3d distance133 = hitResult.getPos();
                  this.module110 = distance132.distanceTo(distance133);
                  if ((Boolean)this.module109.getValue()) {
                     Map distance134 = this.map;
                     EasingAnimation unidentifiedHelper7 = createEvent55(((Integer)this.fadeTime.getValue()).intValue());
                     distance134.put(box, unidentifiedHelper7);
                  }
               } else {
                  if (hitResult.getType() != Type.BLOCK) {
                     break label49;
                  }

                  BlockPos pos = ((BlockHitResult)hitResult).getBlockPos();
                  BlockState position399 = client.world.getBlockState(pos);
                  ClientWorld world2 = client.world;
                  VoxelShape voxelShape = position399.getOutlineShape((BlockView)world2, pos);
                  if (voxelShape.isEmpty()) {
                     return;
                  }

                  Box distance135 = voxelShape.getBoundingBox();
                  box = new Box(
                     pos.getX() + distance135.minX,
                     pos.getY() + distance135.minY,
                     pos.getZ() + distance135.minZ,
                     pos.getX() + distance135.maxX,
                     pos.getY() + distance135.maxY,
                     pos.getZ() + distance135.maxZ
                  );
                  Vec3d distance136 = vec;
                  Vec3d color160 = hitResult.getPos();
                  this.module110 = distance136.distanceTo(color160);
                  if ((Boolean)this.module109.getValue()) {
                     Map color161 = this.map;
                     EasingAnimation unidentifiedHelper72 = createEvent55(((Integer)this.fadeTime.getValue()).intValue());
                     color161.put(box, unidentifiedHelper72);
                  }
               }

               if (!(Boolean)this.module109.getValue()) {
                  if (box != null) {
                     render3DContext.boxRenderer.computeColor18(box, (Color)this.side.getValue(), (Color)this.line.getValue(), (ShapeMode)this.shape.getValue());
                  }

                  return;
               }
               break label68;
            }

            if (!(Boolean)this.module109.getValue()) {
               return;
            }
         }

         Iterator color162 = this.map.entrySet().iterator();

         while (color162.hasNext()) {
            Entry entry = (Entry)color162.next();
            Box color163 = (Box)entry.getKey();
            ((EasingAnimation)entry.getValue()).setReverse(false);
            if (!(((EasingAnimation)entry.getValue()).getEasedProgress() < 0.01F)) {
               int event1414 = (int)(((Color)this.side.getValue()).getAlpha() * ((EasingAnimation)entry.getValue()).getEasedProgress());
               int event1415 = (int)(((Color)this.line.getValue()).getAlpha() * ((EasingAnimation)entry.getValue()).getEasedProgress());
               Color color = ColorUtils.withAlpha((Color)this.side.getValue(), event1414);
               Color event1416 = ColorUtils.withAlpha((Color)this.line.getValue(), event1415);
               render3DContext.boxRenderer.computeColor18(color163, color, event1416, (ShapeMode)this.shape.getValue());
            }
         }
      }
   }

   @EventListener
   public void onShouldRenderBlockOutline(ShouldRenderBlockOutlineEvent shouldRenderBlockOutlineEvent) {
      shouldRenderBlockOutlineEvent.cancel();
   }

   private static DecimalFormat createSetting2() {
      return new DecimalFormat("0.0");
   }

   private static EasingAnimation createEvent55(float event1417) {
      return new EasingAnimation(true, event1417);
   }

   private static Color createColor47(int color164) {
      return new Color(255, 0, 0, color164);
   }
}
