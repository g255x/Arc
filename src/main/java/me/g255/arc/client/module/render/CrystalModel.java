package me.g255.arc.client.module.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import me.g255.arc.client.event.render.RenderEvent3;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class CrystalModel extends ClientModule {
   private static CrystalModel INSTANCE;
   private final Identifier id = Identifier.of("arc", "textures/glow.png");
   Setting crystal73 = this.registerSetting(new BooleanSetting("Glow", "Draw bloom on crystals", false));
   Setting color = this.registerSetting(new ColorSetting("Color", "Color of glow", isPacket2(), this::isColorVisible));
   Setting crystal74 = this.registerSetting(new NumberSetting("Spin", "The spin speed of crystals", 0.0F, 1.0F, 10.0F));
   Setting bounce = this.registerSetting(new BooleanSetting("Bounce", "The crystal bounce", true));
   Setting scale = this.registerSetting(new NumberSetting("Scale", "The scale of crystals", 0.1F, 1.0F, 1.5F));
   Setting offset = this.registerSetting(new NumberSetting("Offset", "The offset of crystals", -1.0F, 0.0F, 1.0F));
   public static boolean isCrystal42;

   public CrystalModel() {
      super("CrystalModel", "Renders the crystal model", ModuleCategory.RENDER);
      INSTANCE = this;
   }

   public static CrystalModel createCrystal21() {
      return INSTANCE;
   }

   @EventListener(priority = 1)
   public void onRenderEvent3(RenderEvent3 renderEvent3) {
      renderEvent3.getEntity4((Float)this.crystal74.getValue());
      renderEvent3.computeEntity9((Boolean)this.bounce.getValue());
      renderEvent3.getValue90((Float)this.scale.getValue());
      renderEvent3.lastCrystal = (Float)this.offset.getValue();
      if ((Boolean)this.crystal73.getValue()) {
         float crystal410;
         if (!renderEvent3.isEntity21()) {
            crystal410 = -1.2F;
         } else {
            float crystal411 = renderEvent3.prevCrystal;
            crystal410 = EndCrystalEntityRenderer.getYOffset(renderEvent3.endCrystalEntity, crystal411);
         }

         float crystal412 = crystal410 + renderEvent3.lastCrystal;
         renderEvent3.matrices.push();
         MatrixStack crystal413 = renderEvent3.matrices;
         Quaternionf quaternionf = renderEvent3.getEntityRenderDispatcher().getRotation();
         crystal413.multiply(quaternionf);
         Camera camera = client.gameRenderer.getCamera();
         Vec3d vec = camera.getPos();
         crystal413 = renderEvent3.matrices;
         RotationAxis crystal414 = RotationAxis.POSITIVE_X;
         float crystal415 = camera.getPitch();
         Quaternionf quaternionf2 = crystal414.rotationDegrees(crystal415);
         crystal413.multiply(quaternionf2);
         crystal413 = renderEvent3.matrices;
         crystal414 = RotationAxis.POSITIVE_Y;
         float crystal416 = camera.getYaw() + 180.0F;
         Quaternionf quaternionf3 = crystal414.rotationDegrees(crystal416);
         crystal413.multiply(quaternionf3);
         crystal413 = renderEvent3.matrices;
         double crystal417 = renderEvent3.endCrystalEntity.getX() - vec.getX();
         double crystal418 = renderEvent3.endCrystalEntity.getZ() - vec.getZ();
         double crystal419 = renderEvent3.endCrystalEntity.getY() - vec.getY();
         double crystal420 = crystal417;
         crystal413.translate(crystal420, crystal419, crystal418);
         crystal413 = renderEvent3.matrices;
         float crystal421;
         float crystal422 = crystal421 = renderEvent3.getAmount39();
         float crystal423 = renderEvent3.getAmount39();
         crystal413.scale(crystal423, crystal422, crystal421);
         renderEvent3.matrices.scale(2.0F, 2.0F, 2.0F);
         float crystal424 = 1.5F + crystal412 / 2.0F;
         renderEvent3.matrices.translate(0.0F, crystal424, 0.0F);
         crystal413 = renderEvent3.matrices;
         crystal414 = RotationAxis.POSITIVE_Y;
         float event1436 = -camera.getYaw();
         Quaternionf quaternionf4 = crystal414.rotationDegrees(event1436);
         crystal413.multiply(quaternionf4);
         crystal413 = renderEvent3.matrices;
         crystal414 = RotationAxis.POSITIVE_X;
         float event1437 = camera.getPitch();
         Quaternionf quaternionf5 = crystal414.rotationDegrees(event1437);
         crystal413.multiply(quaternionf5);
         crystal413 = renderEvent3.matrices;
         Quaternionf quaternionf6 = RotationAxis.POSITIVE_Z.rotationDegrees(180.0F);
         crystal413.multiply(quaternionf6);
         RenderSystem.enableBlend();
         RenderSystem.disableDepthTest();
         RenderSystem.setShaderTexture(0, this.id);
         renderEvent3.matrices.translate(-2.5F, -2.5F, 0.0F);
         RenderSystem.setShaderColor(
            ((Color)this.color.getValue()).getRed() / 255.0F,
            ((Color)this.color.getValue()).getGreen() / 255.0F,
            ((Color)this.color.getValue()).getBlue() / 255.0F,
            ((Color)this.color.getValue()).getAlpha() / 255.0F
         );
         this.renderEvent16(renderEvent3.matrices);
         RenderSystem.disableBlend();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         renderEvent3.matrices.pop();
      }
   }

   public void renderEvent16(MatrixStack matrices2) {
      this.renderEvent17(matrices2);
   }

   public void renderEvent17(MatrixStack matrices2) {
      this.renderMatrix37(matrices2);
   }

   private void renderMatrix37(MatrixStack matrices2) {
      this.renderMatrix38(matrices2.peek().getPositionMatrix());
   }

   public void renderMatrix38(Matrix4f matrix4f) {
      RenderSystem.setShader(GameRenderer::getPositionTexProgram);
      Tessellator matrix250 = Tessellator.getInstance();
      VertexFormat vertexFormat = VertexFormats.POSITION_TEXTURE;
      DrawMode drawMode = DrawMode.QUADS;
      BufferBuilder bufferBuilder = matrix250.begin(drawMode, vertexFormat);
      bufferBuilder.vertex(matrix4f, 0.0F, 0.0F, 0.0F).texture(0.0F, 0.0F);
      bufferBuilder.vertex(matrix4f, 0.0F, 5.0F, 0.0F).texture(0.0F, 1.0F);
      bufferBuilder.vertex(matrix4f, 5.0F, 5.0F, 0.0F).texture(1.0F, 1.0F);
      bufferBuilder.vertex(matrix4f, 5.0F, 0.0F, 0.0F).texture(1.0F, 0.0F);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
   }

   public boolean isMatrix3() {
      return (Boolean)this.bounce.getValue();
   }

   public float createMatrix12() {
      return (Float)this.crystal74.getValue();
   }

   public float getColor26() {
      return (Float)this.scale.getValue();
   }

   public float createColor50() {
      return (Float)this.offset.getValue();
   }

   private Boolean isColorVisible() {
      return (Boolean)this.crystal73.getValue();
   }

   private static Color isPacket2() {
      return new Color(255, 255, 255, 100);
   }
}
