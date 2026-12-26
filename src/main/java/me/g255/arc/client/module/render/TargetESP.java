package me.g255.arc.client.module.render;

import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.model.render.TargetESPGhostTapeMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.combat.Aura;
import me.g255.arc.client.module.combat.AutoAnchor;
import me.g255.arc.client.module.combat.AutoCrystal;
import me.g255.arc.client.module.combat.AutoMine;
import me.g255.arc.client.module.combat.PistonCrystal;
import me.g255.arc.client.module.combat.SpearAura;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.render.Vec3dGameRendererHelper;
import me.g255.arc.client.utils.world.EntityBoxUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;
import java.util.HashMap;

public class TargetESP extends ClientModule {
   Setting mode = this.registerSetting(new EnumSetting("Mode", "mode", TargetESPGhostTapeMode.Jello, TargetESPGhostTapeMode.values()));
   Setting color = this.registerSetting(createColorSetting("Color", "ESP color", getDecimalFormat(), this::isColorVisible));
   Setting shine = this.registerSetting(new BooleanSetting("Shine", "Enables color shine", false, this::isShineVisible));
   private static final Identifier[] module134 = new Identifier[30];
   private final Identifier id = Identifier.of("arc", "textures/glow.png");
   private final StopwatchImpl stopwatchImpl = new StopwatchImpl();
   int module135 = 0;
   private static final long module131 = 0L;
   private static final String[] module132 = null;
   private static final String[] module133 = null;
   private static final Map setting97 = new HashMap();

   static {
      for (int event1538 = 1; event1538 <= 30; event1538++) {
         module134[event1538 - 1] = Identifier.of("arc", "textures/wtf/frame_" + event1538 + ".png");
      }
   }

   public TargetESP() {
      super("TargetESP", "See targets through walls", ModuleCategory.RENDER);
   }

   @EventListener(priority = -1)
   public void computeAnchor4(Render3DContext render3DContext) {
      if (client.gameRenderer != null && client.world != null && client.getCameraEntity() != null) {
         Entity anchor54 = AutoCrystal.createCrystal23().createDamage3();
         if (anchor54 == null) {
            anchor54 = AutoAnchor.createAnchor().computeAnchor();
         }

         if (anchor54 == null) {
            anchor54 = PistonCrystal.z().entity;
         }

         if (anchor54 == null) {
            anchor54 = Aura.createEvent46().computeEntity6();
         }

         if (anchor54 == null) {
            anchor54 = AutoMine.createMineTarget3().getEntity();
         }

         if (anchor54 == null && SpearAura.createSetting93() != null) {
            anchor54 = SpearAura.createSetting93().computeSprint();
         }

         if (anchor54 != null) {
            if (!RenderUtils.isBoxVisible(anchor54.getBoundingBox().stretch(1.0, 1.0, 1.0))) {
               return;
            }

            if ((Boolean)this.shine.getValue() && (this.mode.getValue() == TargetESPGhostTapeMode.otherTARGET || this.mode.getValue() == TargetESPGhostTapeMode.Jello)) {
               render3DContext.boxRenderer.renderMatrix13(render3DContext.matrices);
               render3DContext.boxRenderer.createMatrix4();
               Vec3dGameRendererHelper.currentIsMatrix = true;
            }

            switch ((TargetESPGhostTapeMode)this.mode.getValue()) {
               case Ghost:
                  this.renderMatrix35(anchor54, render3DContext.matrices, render3DContext.newMatrix);
                  break;
               case otherTARGET:
                  this.createColor29(render3DContext, anchor54, (Color)this.color.getValue(), render3DContext.newMatrix);
                  break;
               case Jello:
                  this.createMatrix11(render3DContext, anchor54, (Color)this.color.getValue(), render3DContext.newMatrix);
                  break;
               case nextTARGET:
                  this.renderMatrix34(anchor54, render3DContext.matrices, render3DContext.newMatrix);
            }

            if ((Boolean)this.shine.getValue() && (this.mode.getValue() == TargetESPGhostTapeMode.otherTARGET || this.mode.getValue() == TargetESPGhostTapeMode.Jello)) {
               render3DContext.boxRenderer.renderMatrix13(render3DContext.matrices);
               Vec3dGameRendererHelper.currentIsMatrix = false;
               render3DContext.boxRenderer.createMatrix4();
            }
         }
      }
   }

   public void createColor29(Render3DContext render3DContext, Entity color277, Color color278, float color279) {
      ArrayList arrayList = new ArrayList();
      ArrayList color280 = new ArrayList();
      ArrayList color281 = new ArrayList();
      double color282 = color277.prevX + (color277.getX() - color277.prevX) * color279;
      double color283 = color277.prevY + (color277.getY() - color277.prevY) * color279;
      double color284 = color277.prevZ + (color277.getZ() - color277.prevZ) * color279;
      double color285 = color277.getHeight();
      int color286 = 0;

      do {
         double vector196 = Math.sin(Math.toRadians(color286));
         Vec3d vec = new Vec3d((float)(Math.cos(Math.toRadians(color286)) * 0.5) + color282, color285 + color283, (float)(vector196 * 0.5) + color284);
         arrayList.add(vec);
         double vector197 = Math.sin(Math.toRadians((color286 + 120) % 360));
         Vec3d vector198 = new Vec3d((float)(Math.cos(Math.toRadians((color286 + 120) % 360)) * 0.5) + color282, color285 + color283, (float)(vector197 * 0.5) + color284);
         color280.add(vector198);
         double color287 = Math.sin(Math.toRadians((color286 + 240) % 360));
         Vec3d color288 = new Vec3d((float)(Math.cos(Math.toRadians((color286 + 240) % 360)) * 0.5) + color282, color285 + color283, (float)(color287 * 0.5) + color284);
         color281.add(color288);
         color285 -= 0.004F;
      } while (++color286 <= 361);

      Vec3dGameRendererHelper vec3dGameRendererHelper = render3DContext.boxRenderer.vec3dGameRendererHelper2;

      for (int index223 = 0; index223 < arrayList.size() - 1; index223++) {
         float color289 = 1.0F - (index223 + (float)this.stopwatchImpl.getElapsedTime() / 5.0F) % 360.0F / 60.0F;
         Color color290 = ColorUtils.withAlpha(ColorUtils.createColor40(color278, (int)(index223 / 20.0F)), (int)(color289 * 255.0F));
         int color291 = index223;
         Vec3dGameRendererHelper color292 = vec3dGameRendererHelper;
         ArrayList color293 = arrayList;
         int color294 = color291;
         double color295 = (float)((Vec3d)color293.get(color294)).x;
         ArrayList color296 = arrayList;
         int color297 = index223;
         double color298 = (float)((Vec3d)color296.get(color297)).y;
         ArrayList color299 = arrayList;
         int color300 = index223;
         int color301 = color292.putPosition(color295, color298, (float)((Vec3d)color299.get(color300)).z).computeColor35(color290).nextVertexIndex();
         color291 = index223 + 1;
         Vec3dGameRendererHelper vec3dGameRendererHelper3 = vec3dGameRendererHelper;
         double color302 = (float)((Vec3d)arrayList.get(color291)).x;
         color299 = arrayList;
         int color303 = index223 + 1;
         double color304 = (float)((Vec3d)color299.get(color303)).y + 0.1F;
         ArrayList color305 = arrayList;
         int color306 = index223 + 1;
         int color307 = vec3dGameRendererHelper3.putPosition(color302, color304, (float)((Vec3d)color305.get(color306)).z).computeColor35(color290).nextVertexIndex();
         color291 = index223 + 1;
         Vec3dGameRendererHelper vec3dGameRendererHelper4 = vec3dGameRendererHelper;
         double color308 = (float)((Vec3d)arrayList.get(color291)).x;
         color305 = arrayList;
         int color309 = index223 + 1;
         double color310 = (float)((Vec3d)color305.get(color309)).y;
         ArrayList color311 = arrayList;
         int color312 = index223 + 1;
         color291 = vec3dGameRendererHelper4.putPosition(color308, color310, (float)((Vec3d)color311.get(color312)).z).computeColor35(color290).nextVertexIndex();
         int color313 = color307;
         int color314 = color301;
         vec3dGameRendererHelper.getValue92(color314, color313, color291);
         color291 = index223;
         color292 = vec3dGameRendererHelper;
         color293 = arrayList;
         int color315 = color291;
         double color316 = (float)((Vec3d)color293.get(color315)).x;
         color296 = arrayList;
         int color317 = index223;
         double color318 = (float)((Vec3d)color296.get(color317)).y;
         color299 = arrayList;
         int color319 = index223;
         int color320 = color292.putPosition(color316, color318, (float)((Vec3d)color299.get(color319)).z).computeColor35(color290).nextVertexIndex();
         color291 = index223;
         Vec3dGameRendererHelper vec3dGameRendererHelper5 = vec3dGameRendererHelper;
         color296 = arrayList;
         int color321 = color291;
         double color322 = (float)((Vec3d)color296.get(color321)).x;
         color299 = arrayList;
         int color323 = index223;
         double color324 = (float)((Vec3d)color299.get(color323)).y + 0.1F;
         color305 = arrayList;
         int color325 = index223;
         int color326 = vec3dGameRendererHelper5.putPosition(color322, color324, (float)((Vec3d)color305.get(color325)).z).computeColor35(color290).nextVertexIndex();
         color291 = index223 + 1;
         Vec3dGameRendererHelper vec3dGameRendererHelper6 = vec3dGameRendererHelper;
         double color327 = (float)((Vec3d)arrayList.get(color291)).x;
         color305 = arrayList;
         int color328 = index223 + 1;
         double color329 = (float)((Vec3d)color305.get(color328)).y + 0.1F;
         color311 = arrayList;
         int color330 = index223 + 1;
         color291 = vec3dGameRendererHelper6.putPosition(color327, color329, (float)((Vec3d)color311.get(color330)).z).computeColor35(color290).nextVertexIndex();
         color313 = color326;
         color314 = color320;
         vec3dGameRendererHelper.getValue92(color314, color313, color291);
      }

      for (int index224 = 0; index224 < color280.size() - 1; index224++) {
         float color331 = 1.0F - (index224 + (float)this.stopwatchImpl.getElapsedTime() / 5.0F) % 360.0F / 60.0F;
         Color color332 = ColorUtils.withAlpha(ColorUtils.createColor40(color278, (int)(index224 / 20.0F)), (int)(color331 * 255.0F));
         int color333 = index224;
         Vec3dGameRendererHelper vec3dGameRendererHelper7 = vec3dGameRendererHelper;
         ArrayList color334 = color280;
         int color335 = color333;
         double color336 = (float)((Vec3d)color334.get(color335)).x;
         ArrayList color337 = color280;
         int color338 = index224;
         double color339 = (float)((Vec3d)color337.get(color338)).y;
         ArrayList color340 = color280;
         int color341 = index224;
         int color342 = vec3dGameRendererHelper7.putPosition(color336, color339, (float)((Vec3d)color340.get(color341)).z).computeColor35(color332).nextVertexIndex();
         color333 = index224 + 1;
         Vec3dGameRendererHelper vec3dGameRendererHelper8 = vec3dGameRendererHelper;
         double color343 = (float)((Vec3d)color280.get(color333)).x;
         color340 = color280;
         int color344 = index224 + 1;
         double color345 = (float)((Vec3d)color340.get(color344)).y + 0.1F;
         ArrayList color346 = color280;
         int color347 = index224 + 1;
         int color348 = vec3dGameRendererHelper8.putPosition(color343, color345, (float)((Vec3d)color346.get(color347)).z).computeColor35(color332).nextVertexIndex();
         color333 = index224 + 1;
         Vec3dGameRendererHelper vec3dGameRendererHelper9 = vec3dGameRendererHelper;
         double color349 = (float)((Vec3d)color280.get(color333)).x;
         color346 = color280;
         int color350 = index224 + 1;
         double color351 = (float)((Vec3d)color346.get(color350)).y;
         ArrayList color352 = color280;
         int color353 = index224 + 1;
         color333 = vec3dGameRendererHelper9.putPosition(color349, color351, (float)((Vec3d)color352.get(color353)).z).computeColor35(color332).nextVertexIndex();
         int color354 = color348;
         int color355 = color342;
         vec3dGameRendererHelper.getValue92(color355, color354, color333);
         color333 = index224;
         vec3dGameRendererHelper7 = vec3dGameRendererHelper;
         color334 = color280;
         int color356 = color333;
         double color357 = (float)((Vec3d)color334.get(color356)).x;
         color337 = color280;
         int color358 = index224;
         double color359 = (float)((Vec3d)color337.get(color358)).y;
         color340 = color280;
         int color360 = index224;
         int color361 = vec3dGameRendererHelper7.putPosition(color357, color359, (float)((Vec3d)color340.get(color360)).z).computeColor35(color332).nextVertexIndex();
         color333 = index224;
         Vec3dGameRendererHelper vec3dGameRendererHelper10 = vec3dGameRendererHelper;
         color337 = color280;
         int color362 = color333;
         double color363 = (float)((Vec3d)color337.get(color362)).x;
         color340 = color280;
         int color364 = index224;
         double color365 = (float)((Vec3d)color340.get(color364)).y + 0.1F;
         color346 = color280;
         int color366 = index224;
         int color367 = vec3dGameRendererHelper10.putPosition(color363, color365, (float)((Vec3d)color346.get(color366)).z).computeColor35(color332).nextVertexIndex();
         color333 = index224 + 1;
         Vec3dGameRendererHelper vec3dGameRendererHelper11 = vec3dGameRendererHelper;
         double color368 = (float)((Vec3d)color280.get(color333)).x;
         color346 = color280;
         int color369 = index224 + 1;
         double color370 = (float)((Vec3d)color346.get(color369)).y + 0.1F;
         color352 = color280;
         int color371 = index224 + 1;
         color333 = vec3dGameRendererHelper11.putPosition(color368, color370, (float)((Vec3d)color352.get(color371)).z).computeColor35(color332).nextVertexIndex();
         color354 = color367;
         color355 = color361;
         vec3dGameRendererHelper.getValue92(color355, color354, color333);
      }

      for (int index225 = 0; index225 < color281.size() - 1; index225++) {
         float color372 = 1.0F - (index225 + (float)this.stopwatchImpl.getElapsedTime() / 5.0F) % 360.0F / 60.0F;
         Color color373 = ColorUtils.withAlpha(ColorUtils.createColor40(color278, (int)(index225 / 20.0F)), (int)(color372 * 255.0F));
         int color374 = index225;
         Vec3dGameRendererHelper vec3dGameRendererHelper12 = vec3dGameRendererHelper;
         ArrayList color375 = color281;
         int color376 = color374;
         double color377 = (float)((Vec3d)color375.get(color376)).x;
         ArrayList color378 = color281;
         int color379 = index225;
         double color380 = (float)((Vec3d)color378.get(color379)).y;
         ArrayList color381 = color281;
         int color382 = index225;
         int color383 = vec3dGameRendererHelper12.putPosition(color377, color380, (float)((Vec3d)color381.get(color382)).z).computeColor35(color373).nextVertexIndex();
         color374 = index225 + 1;
         Vec3dGameRendererHelper vec3dGameRendererHelper13 = vec3dGameRendererHelper;
         double color384 = (float)((Vec3d)color281.get(color374)).x;
         color381 = color281;
         int color385 = index225 + 1;
         double color386 = (float)((Vec3d)color381.get(color385)).y + 0.1F;
         ArrayList color387 = color281;
         int color388 = index225 + 1;
         int color389 = vec3dGameRendererHelper13.putPosition(color384, color386, (float)((Vec3d)color387.get(color388)).z).computeColor35(color373).nextVertexIndex();
         color374 = index225 + 1;
         Vec3dGameRendererHelper vec3dGameRendererHelper14 = vec3dGameRendererHelper;
         double color390 = (float)((Vec3d)color281.get(color374)).x;
         color387 = color281;
         int color391 = index225 + 1;
         double color392 = (float)((Vec3d)color387.get(color391)).y;
         ArrayList color393 = color281;
         int color394 = index225 + 1;
         color374 = vec3dGameRendererHelper14.putPosition(color390, color392, (float)((Vec3d)color393.get(color394)).z).computeColor35(color373).nextVertexIndex();
         int color395 = color389;
         int color396 = color383;
         vec3dGameRendererHelper.getValue92(color396, color395, color374);
         color374 = index225;
         vec3dGameRendererHelper12 = vec3dGameRendererHelper;
         color375 = color281;
         int color397 = color374;
         double color398 = (float)((Vec3d)color375.get(color397)).x;
         color378 = color281;
         int color399 = index225;
         double color400 = (float)((Vec3d)color378.get(color399)).y;
         color381 = color281;
         int color401 = index225;
         int color402 = vec3dGameRendererHelper12.putPosition(color398, color400, (float)((Vec3d)color381.get(color401)).z).computeColor35(color373).nextVertexIndex();
         color374 = index225;
         Vec3dGameRendererHelper vec3dGameRendererHelper15 = vec3dGameRendererHelper;
         color378 = color281;
         int color403 = color374;
         double color404 = (float)((Vec3d)color378.get(color403)).x;
         color381 = color281;
         int color405 = index225;
         double color406 = (float)((Vec3d)color381.get(color405)).y + 0.1F;
         color387 = color281;
         int color407 = index225;
         int color408 = vec3dGameRendererHelper15.putPosition(color404, color406, (float)((Vec3d)color387.get(color407)).z).computeColor35(color373).nextVertexIndex();
         color374 = index225 + 1;
         Vec3dGameRendererHelper vec3dGameRendererHelper16 = vec3dGameRendererHelper;
         double color409 = (float)((Vec3d)color281.get(color374)).x;
         color387 = color281;
         int matrix285 = index225 + 1;
         double matrix286 = (float)((Vec3d)color387.get(matrix285)).y + 0.1F;
         color393 = color281;
         int matrix287 = index225 + 1;
         color374 = vec3dGameRendererHelper16.putPosition(color409, matrix286, (float)((Vec3d)color393.get(matrix287)).z).computeColor35(color373).nextVertexIndex();
         color395 = color408;
         color396 = color402;
         vec3dGameRendererHelper.getValue92(color396, color395, color374);
      }
   }

   private void renderMatrix34(Entity matrix288, MatrixStack matrices2, float matrix289) {
      if (this.stopwatchImpl.hasElapsed(30)) {
         this.module135 = (this.module135 + 1) % 30;
         this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
      }

      RenderSystem.disableDepthTest();
      Camera camera = client.gameRenderer.getCamera();
      Vec3d vec = EntityBoxUtils.createVector(matrix288, matrix289);
      double matrix290 = vec.getX();
      double matrix291 = matrix288.getBoundingBox().getLengthY() / 2.0 + vec.getY();
      double yaw130 = vec.getZ();
      matrices2.push();
      double yaw131 = matrix290 - camera.getPos().getX();
      double yaw132 = matrix291 - camera.getPos().getY();
      double yaw133 = yaw130 - camera.getPos().getZ();
      double yaw134 = yaw132;
      double shader61 = yaw131;
      matrices2.translate(shader61, yaw134, yaw133);
      RotationAxis rotationAxis = RotationAxis.POSITIVE_Y;
      float matrix292 = -camera.getYaw();
      Quaternionf quaternionf = rotationAxis.rotationDegrees(matrix292);
      matrices2.multiply(quaternionf);
      RotationAxis rotationAxis2 = RotationAxis.POSITIVE_X;
      float matrix293 = camera.getPitch();
      Quaternionf quaternionf2 = rotationAxis2.rotationDegrees(matrix293);
      matrices2.multiply(quaternionf2);
      matrices2.scale(-0.1F, -0.1F, 1.0F);
      RenderSystem.setShaderTexture(0, module134[this.module135]);
      Matrix4f matrix4f = matrices2.peek().getPositionMatrix();
      RenderSystem.setShader(GameRenderer::getPositionTexProgram);
      Tessellator tessellator = Tessellator.getInstance();
      VertexFormat vertexFormat = VertexFormats.POSITION_TEXTURE;
      DrawMode drawMode = DrawMode.QUADS;
      BufferBuilder bufferBuilder = tessellator.begin(drawMode, vertexFormat);
      bufferBuilder.vertex(matrix4f, -10.0F, -10.0F, 0.0F).texture(0.0F, 0.0F);
      bufferBuilder.vertex(matrix4f, -10.0F, 10.0F, 0.0F).texture(0.0F, 1.0F);
      bufferBuilder.vertex(matrix4f, 10.0F, 10.0F, 0.0F).texture(1.0F, 1.0F);
      bufferBuilder.vertex(matrix4f, 10.0F, -10.0F, 0.0F).texture(1.0F, 0.0F);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.enableDepthTest();
      matrices2.pop();
   }

   private static double createMatrix10(double matrix294) {
      return Math.abs(1.0 + Math.sin(matrix294)) / 2.0;
   }

   public void createMatrix11(Render3DContext render3DContext, Entity matrix295, Color matrix296, float matrix297) {
      double color410 = this.stopwatchImpl.getElapsedTime() / 300.0;
      double color411 = createMatrix10(color410 - 0.45F);
      double color412 = createMatrix10(color410);
      double color413 = matrix295.prevX + (matrix295.getX() - matrix295.prevX) * matrix297;
      double color414 = matrix295.prevY + (matrix295.getY() - matrix295.prevY) * matrix297 + color411 * matrix295.getHeight();
      double color415 = matrix295.prevZ + (matrix295.getZ() - matrix295.prevZ) * matrix297;
      double color416 = matrix295.prevY + (matrix295.getY() - matrix295.prevY) * matrix297 + color412 * matrix295.getHeight();
      Vec3dGameRendererHelper vec3dGameRendererHelper = render3DContext.boxRenderer.vec3dGameRendererHelper2;
      int color417 = 0;

      do {
         float vector199 = (float)(
            color413
               + Math.cos(color417 * 6.28 / 30.0)
                  * (matrix295.getBoundingBox().maxX - matrix295.getBoundingBox().minX + (matrix295.getBoundingBox().maxZ - matrix295.getBoundingBox().minZ))
                  * 0.5
         );
         float vector200 = (float)(
            color415
               + Math.sin(color417 * 6.28 / 30.0)
                  * (matrix295.getBoundingBox().maxX - matrix295.getBoundingBox().minX + (matrix295.getBoundingBox().maxZ - matrix295.getBoundingBox().minZ))
                  * 0.5
         );
         float box42 = (float)(
            color413
               + Math.cos((color417 + 1) * 6.28 / 30.0)
                  * (matrix295.getBoundingBox().maxX - matrix295.getBoundingBox().minX + (matrix295.getBoundingBox().maxZ - matrix295.getBoundingBox().minZ))
                  * 0.5
         );
         float color418 = (float)(
            color415
               + Math.sin((color417 + 1) * 6.28 / 30.0)
                  * (matrix295.getBoundingBox().maxX - matrix295.getBoundingBox().minX + (matrix295.getBoundingBox().maxZ - matrix295.getBoundingBox().minZ))
                  * 0.5
         );
         double color419 = vector199;
         double color420 = (float)color416;
         double color421 = vector200;
         double color422 = color420;
         double color423 = color419;
         int color424 = vec3dGameRendererHelper.putPosition(color423, color422, color421).computeColor35(matrix296).nextVertexIndex();
         color420 = vector199;
         double color425 = (float)color414;
         color421 = vector200;
         color422 = color425;
         color423 = color420;
         int color426 = vec3dGameRendererHelper.putPosition(color423, color422, color421).computeColor35(ColorUtils.withAlpha(matrix296, 0)).nextVertexIndex();
         color425 = box42;
         double color427 = (float)color416;
         color421 = color418;
         color422 = color427;
         color423 = color425;
         int color428 = vec3dGameRendererHelper.putPosition(color423, color422, color421).computeColor35(matrix296).nextVertexIndex();
         int color429 = color426;
         int color430 = color424;
         vec3dGameRendererHelper.getValue92(color430, color429, color428);
         color419 = vector199;
         color420 = (float)color414;
         color421 = vector200;
         color422 = color420;
         color423 = color419;
         int color431 = vec3dGameRendererHelper.putPosition(color423, color422, color421).computeColor35(ColorUtils.withAlpha(matrix296, 0)).nextVertexIndex();
         color420 = box42;
         color425 = (float)color414;
         color421 = color418;
         color422 = color425;
         color423 = color420;
         int color432 = vec3dGameRendererHelper.putPosition(color423, color422, color421).computeColor35(ColorUtils.withAlpha(matrix296, 0)).nextVertexIndex();
         color425 = box42;
         color427 = (float)color416;
         color421 = color418;
         color422 = color427;
         color423 = color425;
         color428 = vec3dGameRendererHelper.putPosition(color423, color422, color421).computeColor35(matrix296).nextVertexIndex();
         color429 = color432;
         color430 = color431;
         vec3dGameRendererHelper.getValue92(color430, color429, color428);
      } while (++color417 < 30);
   }

   public void renderMatrix35(Entity matrix298, MatrixStack matrices2, float matrix299) {
      Camera camera = client.gameRenderer.getCamera();
      matrices2.push();
      double matrix300 = EntityBoxUtils.createVector3(matrix298.prevX, matrix298.getX(), matrix299) - camera.getPos().getX();
      double matrix301 = EntityBoxUtils.createVector3(matrix298.prevY, matrix298.getY(), matrix299) - camera.getPos().getY();
      double matrix302 = EntityBoxUtils.createVector3(matrix298.prevZ, matrix298.getZ(), matrix299) - camera.getPos().getZ();
      float matrix303 = (float)EntityBoxUtils.createVector3(matrix298.age - 1, matrix298.age, matrix299);
      RenderSystem.enableBlend();
      BufferBuilder bufferBuilder;
      int matrix304;
      int matrix305;
      if ((Boolean)this.shine.getValue()) {
         RenderSystem.blendFunc(SrcFactor.SRC_ALPHA, DstFactor.ONE);
         RenderSystem.disableDepthTest();
         RenderSystem.setShaderTexture(0, this.id);
         RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
         Tessellator shader62 = Tessellator.getInstance();
         VertexFormat vertexFormat = VertexFormats.POSITION_TEXTURE_COLOR;
         DrawMode drawMode = DrawMode.QUADS;
         bufferBuilder = shader62.begin(drawMode, vertexFormat);
         matrix304 = 0;
         matrix305 = 0;
         double shader63 = Math.toRadians(((0 / 1.5F + matrix303) * 8.0F + 0 * 120) % 2880.0F);
         double shader64 = Math.sin(Math.toRadians(matrix303 * 2.5F + 0 * (0 + 1)) * 3.0) / 1.8F;
         float shader65 = 0 / 14.0F;
         matrices2.push();
         double texture30 = matrix300 + Math.cos(shader63) * matrix298.getWidth();
         double texture31 = matrix301 + 1.0 + shader64;
         double yaw135 = matrix302 + Math.sin(shader63) * matrix298.getWidth();
         double matrix306 = texture31;
         double matrix307 = texture30;
         matrices2.translate(matrix307, matrix306, yaw135);
         RotationAxis rotationAxis = RotationAxis.POSITIVE_Y;
         float matrix308 = -camera.getYaw();
         Quaternionf quaternionf = rotationAxis.rotationDegrees(matrix308);
         matrices2.multiply(quaternionf);
         RotationAxis rotationAxis2 = RotationAxis.POSITIVE_X;
         float matrix309 = camera.getPitch();
         Quaternionf quaternionf2 = rotationAxis2.rotationDegrees(matrix309);
         matrices2.multiply(quaternionf2);
         Matrix4f matrix4f = matrices2.peek().getPositionMatrix();
         int matrix310 = ColorUtils.withAlpha((Color)this.color.getValue(), (int)(180.0F * shader65)).getRGB();
         float matrix311 = Math.max(0.24F * shader65, 0.2F);
         BufferBuilder bufferBuilder2 = bufferBuilder;
         float matrix312 = -matrix311;
         bufferBuilder2.vertex(matrix4f, matrix312, matrix311, 0.0F).texture(0.0F, 1.0F).color(matrix310);
         bufferBuilder.vertex(matrix4f, matrix311, matrix311, 0.0F).texture(1.0F, 1.0F).color(matrix310);
         BufferBuilder bufferBuilder3 = bufferBuilder;
         float matrix313 = -matrix311;
         bufferBuilder3.vertex(matrix4f, matrix311, matrix313, 0.0F).texture(1.0F, 0.0F).color(matrix310);
         BufferBuilder bufferBuilder4 = bufferBuilder;
         float matrix314;
         float matrix315 = matrix314 = -matrix311;
         bufferBuilder4.vertex(matrix4f, matrix315, matrix314, 0.0F).texture(0.0F, 0.0F).color(matrix310);
         matrices2.pop();
         matrix305++;
      } else {
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableDepthTest();
         RenderSystem.setShaderTexture(0, this.id);
         RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
         Tessellator tessellator = Tessellator.getInstance();
         VertexFormat vertexFormat2 = VertexFormats.POSITION_TEXTURE_COLOR;
         DrawMode drawMode2 = DrawMode.QUADS;
         bufferBuilder = tessellator.begin(drawMode2, vertexFormat2);
         matrix304 = 0;
         if (0 >= 3) {
            BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
            matrices2.pop();
            return;
         }

         matrix305 = 0;
      }

      while (true) {
         while (matrix305 > 14) {
            if (++matrix304 >= 3) {
               BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
               RenderSystem.enableDepthTest();
               RenderSystem.disableBlend();
               matrices2.pop();
               return;
            }

            matrix305 = 0;
         }

         double yaw136 = Math.toRadians(((matrix305 / 1.5F + matrix303) * 8.0F + matrix304 * 120) % 2880.0F);
         double yaw137 = Math.sin(Math.toRadians(matrix303 * 2.5F + matrix305 * (matrix304 + 1)) * 3.0) / 1.8F;
         float color433 = matrix305 / 14.0F;
         matrices2.push();
         double yaw138 = matrix300 + Math.cos(yaw136) * matrix298.getWidth();
         double yaw139 = matrix301 + 1.0 + yaw137;
         double yaw140 = matrix302 + Math.sin(yaw136) * matrix298.getWidth();
         double matrix316 = yaw139;
         double matrix317 = yaw138;
         matrices2.translate(matrix317, matrix316, yaw140);
         RotationAxis rotationAxis3 = RotationAxis.POSITIVE_Y;
         float matrix318 = -camera.getYaw();
         Quaternionf quaternionf3 = rotationAxis3.rotationDegrees(matrix318);
         matrices2.multiply(quaternionf3);
         RotationAxis rotationAxis4 = RotationAxis.POSITIVE_X;
         float matrix319 = camera.getPitch();
         Quaternionf quaternionf4 = rotationAxis4.rotationDegrees(matrix319);
         matrices2.multiply(quaternionf4);
         Matrix4f matrix4f2 = matrices2.peek().getPositionMatrix();
         int matrix320 = ColorUtils.withAlpha((Color)this.color.getValue(), (int)(180.0F * color433)).getRGB();
         float matrix321 = Math.max(0.24F * color433, 0.2F);
         BufferBuilder bufferBuilder5 = bufferBuilder;
         float matrix322 = -matrix321;
         bufferBuilder5.vertex(matrix4f2, matrix322, matrix321, 0.0F).texture(0.0F, 1.0F).color(matrix320);
         bufferBuilder.vertex(matrix4f2, matrix321, matrix321, 0.0F).texture(1.0F, 1.0F).color(matrix320);
         bufferBuilder5 = bufferBuilder;
         float matrix323 = -matrix321;
         bufferBuilder5.vertex(matrix4f2, matrix321, matrix323, 0.0F).texture(1.0F, 0.0F).color(matrix320);
         bufferBuilder5 = bufferBuilder;
         float matrix324;
         float matrix325 = matrix324 = -matrix321;
         bufferBuilder5.vertex(matrix4f2, matrix325, matrix324, 0.0F).texture(0.0F, 0.0F).color(matrix320);
         matrices2.pop();
         matrix305++;
      }
   }

   private Boolean isShineVisible() {
      boolean isMatrix5;
      if (this.mode.getValue() != TargetESPGhostTapeMode.nextTARGET) {
         isMatrix5 = true;
      } else {
         isMatrix5 = false;
      }

      return isMatrix5;
   }

   private Boolean isColorVisible() {
      boolean isSetting230;
      if (this.mode.getValue() != TargetESPGhostTapeMode.nextTARGET) {
         isSetting230 = true;
      } else {
         isSetting230 = false;
      }

      return isSetting230;
   }

   private static ColorSetting createColorSetting(String str, String setting797, Color setting798, Supplier supplier) {
      return new ColorSetting(str, setting797, setting798, true, true, supplier);
   }

   private static Color getDecimalFormat() {
      return new Color(0, 0, 0, 255);
   }
}
