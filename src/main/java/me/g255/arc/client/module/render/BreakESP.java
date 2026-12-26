package me.g255.arc.client.module.render;

import java.awt.Color;
import java.util.Iterator;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.PlayerBlockPosHelper;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class BreakESP extends ClientModule {
   final Color color = new Color(255, 6, 6);
   final Color firstMineTarget = new Color(0, 255, 12);
   final Color tempMineTarget = new Color(255, 179, 96);
   Setting range = this.registerSetting(new NumberSetting("Range", "The range to render breaking blocks", 5.0F, 10.0F, 50.0F));
   Setting progress = this.registerSetting(new BooleanSetting("Progress", "Show mining progress", true));
   Setting name = this.registerSetting(new BooleanSetting("Name", "Show miner name", true));
   Setting shape = this.registerSetting(new EnumSetting("Shape", "How the shapes are rendered.", ShapeMode.SIDE, ShapeMode.values()));
   Setting side = this.registerSetting(new ColorSetting("Side", "Color of side", colorFromInt(70)));
   Setting line = this.registerSetting(new ColorSetting("Line", "Color of line", colorFromInt(100)));
   Setting easing = this.registerSetting(new EnumSetting("Easing", "Animation easing", Easing.CUBIC_IN_OUT, Easing.values()));
   Setting extraMine = this.registerSetting(new BooleanSetting("ExtraMine", "", true));
   Setting extraBox = this.registerSetting(new ColorSetting("ExtraBox", "", colorFromInt(100)));
   Setting extraFill = this.registerSetting(new ColorSetting("ExtraFill", "", colorFromInt(70)));
   public static boolean tempIsMineTarget;

   public BreakESP() {
      super("BreakESP", "Highlights blocks that are being broken", ModuleCategory.RENDER);
   }

   @EventListener
   public void createMineTarget(Render3DContext render3DContext) {
      Iterator setting734 = Managers.breakManager.concurrentHashMap.values().iterator();
      while (setting734.hasNext()) {
         PlayerBlockPosHelper playerBlockPosHelper = (PlayerBlockPosHelper)setting734.next();
         PlayerEntity player = playerBlockPosHelper.createPosition7();
         if (player == null) {
            continue;
         }

         BlockPos pos = playerBlockPosHelper.pos;
         if (WorldUtils.computeVector4(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > ((Float)this.range.getValue()).floatValue()) {
            continue;
         }

         double color168 = 0.5 * ((Easing)this.easing.getValue()).ease(1.0 - Math.min(playerBlockPosHelper.stopwatchImpl.getElapsedTime() / playerBlockPosHelper.position13, 1.0));
         Box box = new Box(pos).shrink(color168, color168, color168).shrink(-color168, -color168, -color168);
         render3DContext.boxRenderer.computeColor18(box, (Color)this.side.getValue(), (Color)this.line.getValue(), (ShapeMode)this.shape.getValue());
         boolean oldIsColor = (Boolean)this.name.getValue();
         boolean isColor26 = (Boolean)this.progress.getValue();
         if (oldIsColor) {
            RenderUtils.renderMatrix26(render3DContext.matrices, player.getGameProfile().getName(), pos.toCenterPos().add(0.0, isColor26 ? 0.15 : 0.0, 0.0), -1);
         }

         if (isColor26) {
            String string;
            if (playerBlockPosHelper.isPosition65) {
               string = "§4Failed";
            } else if (playerBlockPosHelper.isPosition66) {
               string = "Broke";
            } else {
               string = module12.format(Math.min(1.0, playerBlockPosHelper.stopwatchImpl.getElapsedTime() / playerBlockPosHelper.position13) * 100.0);
            }

            Vec3d vec = pos.toCenterPos().add(0.0, oldIsColor ? -0.15 : 0.0, 0.0);
            int mineTarget66;
            if (playerBlockPosHelper.isPosition66) {
               mineTarget66 = (client.world.isAir(pos) ? this.firstMineTarget : this.color).getRGB();
            } else {
               mineTarget66 = ColorUtils.createColor41(this.color, this.firstMineTarget, (double)playerBlockPosHelper.stopwatchImpl.getElapsedTime() / playerBlockPosHelper.position13).getRGB();
            }

            RenderUtils.renderMatrix26(render3DContext.matrices, string, vec, mineTarget66);
         }
      }

      if (!(Boolean)this.extraMine.getValue()) {
         return;
      }

      Iterator mineTarget67 = Managers.breakManager.concurrentHashMap2.values().iterator();
      while (mineTarget67.hasNext()) {
         PlayerBlockPosHelper playerBlockPosHelper2 = (PlayerBlockPosHelper)mineTarget67.next();
         PlayerEntity mineTarget68 = playerBlockPosHelper2.createPosition7();
         if (mineTarget68 == null) {
            continue;
         }

         BlockPos color169 = playerBlockPosHelper2.pos;
         if (WorldUtils.computeVector4(color169.getX() + 0.5, color169.getY() + 0.5, color169.getZ() + 0.5) > ((Float)this.range.getValue()).floatValue()) {
            continue;
         }

         PlayerBlockPosHelper playerBlockPosHelper3 = Managers.breakManager.computeDistance6(color169);
         if (playerBlockPosHelper3 != null && playerBlockPosHelper3.pos.equals(color169)) {
            continue;
         }

         double color170 = 0.5 * ((Easing)this.easing.getValue()).ease(1.0 - Math.min(playerBlockPosHelper2.stopwatchImpl.getElapsedTime() / playerBlockPosHelper2.position13, 1.0));
         Box color171 = new Box(color169).shrink(color170, color170, color170).shrink(-color170, -color170, -color170);
         render3DContext.boxRenderer.computeColor18(color171, (Color)this.extraFill.getValue(), (Color)this.extraBox.getValue(), (ShapeMode)this.shape.getValue());
         boolean isColor27 = (Boolean)this.name.getValue();
         boolean isColor28 = (Boolean)this.progress.getValue();
         if (isColor27) {
            RenderUtils.renderMatrix26(render3DContext.matrices, mineTarget68.getGameProfile().getName(), color169.toCenterPos().add(0.0, isColor28 ? 0.15 : 0.0, 0.0), -1);
         }

         if (isColor28) {
            RenderUtils.renderMatrix26(render3DContext.matrices, "Double", color169.toCenterPos().add(0.0, isColor27 ? -0.15 : 0.0, 0.0), this.tempMineTarget.getRGB());
         }
      }
   }

   private static Color colorFromInt(int color172) {
      return new Color(0, 0, 0, color172);
   }
}
