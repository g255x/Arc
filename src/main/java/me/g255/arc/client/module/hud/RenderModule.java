package me.g255.arc.client.module.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import org.joml.Matrix4f;
import me.g255.arc.client.manager.DrawMatrixManager;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.model.render.LeftMiddleMode;
import me.g255.arc.client.model.render.TopMiddleMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.client.HUD;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.setting.StringSetting;
import me.g255.arc.client.utils.render.RenderModuleHelper;

public abstract class RenderModule extends ClientModule {
   public Setting numberSetting1 = this.registerSetting(new NumberSetting("X-Position", "", 0.0F, 100.0F, 9999.0F, RenderModule::isNumberSetting1Visible));
   public Setting numberSetting2 = this.registerSetting(new NumberSetting("Y-Position", "", 0.0F, 100.0F, 9999.0F, RenderModule::isNumberSetting2Visible));
   public Setting leftMiddleMode = this.registerSetting(new EnumSetting("X-Anchor", "", LeftMiddleMode.OFFSET, LeftMiddleMode.values(), RenderModule::isLeftMiddleModeVisible));
   public Setting topMiddleMode = this.registerSetting(new EnumSetting("Y-Anchor", "", TopMiddleMode.otherOFFSET, TopMiddleMode.values(), RenderModule::isTopMiddleModeVisible));
   protected Setting textSetting1 = this.registerSetting(new StringSetting("SnapAt", "", "", RenderModule::isTextSetting1Visible));
   protected Setting booleanSetting1_2 = this.registerSetting(new BooleanSetting("BackGround", "", false));
   public Setting numberSetting3 = this.registerSetting(new NumberSetting("Round", "", 0.0F, 4.0F, 10.0F, this::isNumberSetting3Visible));
   public Setting colorSetting1 = this.registerSetting(new ColorSetting("BGColor", "", new Color(0, 0, 0, 100), true, false, this::isColorSetting1Visible));
   protected Setting booleanSetting2_2 = this.registerSetting(new BooleanSetting("PostEffect", "", true, this::isBooleanSetting2Visible));

   public RenderModule(String str, String anchor44) {
      super(str, anchor44, ModuleCategory.otherMOVEMENT);
      this.getSetting5(this.getBooleanSetting1());
   }

   public void createSetting5(DrawContext context) {
      float setting436 = this.add();
      float setting437 = this.computeSetting21();
      float setting438 = this.getCornerOffsetX();
      float setting439 = this.getCornerOffsetY();
      setSetting4(context, setting436, setting437, setting438, setting439, Color.WHITE);
      createMatrix9(setting436 + setting438 / 2.0F, setting437 + setting439 / 2.0F - 2.0F, setting436 + setting438 / 2.0F, setting437 + setting439 / 2.0F + 2.0F, Color.WHITE);
      createMatrix9(setting436 + setting438 / 2.0F - 2.0F, setting437 + setting439 / 2.0F, setting436 + setting438 / 2.0F + 2.0F, setting437 + setting439 / 2.0F, Color.WHITE);
   }

   public boolean isColor14(double color134, double color135) {
      return isSetting22(color134, color135, this.add(), this.computeSetting21(), this.getCornerOffsetX(), this.getCornerOffsetY());
   }

   public static boolean isSetting22(double setting440, double setting441, double setting442, double setting443, double setting444, double setting445) {
      return setting440 >= setting442 && setting440 <= setting442 + setting444 && setting441 >= setting443 && setting441 <= setting443 + setting445;
   }

   public abstract void onPreRender();

   public abstract void render(DrawContext setting446);

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public float add() {
      if (!((String)this.textSetting1.getValue()).isEmpty()) {
         RenderModule renderModule = Managers.drawMatrixManager.createValue12((String)this.textSetting1.getValue());
         if (renderModule != null) {
            switch (RenderModuleHelper.targetOffset[((LeftMiddleMode)this.leftMiddleMode.getValue()).ordinal()]) {
               case 1:
                  return renderModule.add() - this.getCornerOffsetX();
               case 2:
                  return renderModule.add() + renderModule.getCornerOffsetX();
               case 3:
                  return renderModule.add() + (Float)this.numberSetting1.getValue();
               case 4:
                  return renderModule.add() + renderModule.getCornerOffsetX() - this.getCornerOffsetX() - (Float)this.numberSetting1.getValue();
               case 5:
                  return renderModule.add() + renderModule.getCornerOffsetX() / 2.0F - this.getCornerOffsetX() / 2.0F;
            }
         }
      }

      switch (RenderModuleHelper.targetOffset[((LeftMiddleMode)this.leftMiddleMode.getValue()).ordinal()]) {
         case 1:
            return (Float)this.numberSetting1.getValue();
         case 2:
            return client.getWindow().getScaledWidth() - this.getCornerOffsetX() + (Float)this.numberSetting1.getValue();
         case 3:
         case 4:
         default:
            return (Float)this.numberSetting1.getValue();
         case 5:
            return client.getWindow().getScaledWidth() / 2.0F - this.getCornerOffsetX() / 2.0F + (Float)this.numberSetting1.getValue();
      }
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public float computeSetting21() {
      if (!((String)this.textSetting1.getValue()).isEmpty()) {
         RenderModule renderModule = Managers.drawMatrixManager.createValue12((String)this.textSetting1.getValue());
         if (renderModule != null) {
            switch (RenderModuleHelper.prevOffset[((TopMiddleMode)this.topMiddleMode.getValue()).ordinal()]) {
               case 1:
                  return renderModule.computeSetting21() - this.getCornerOffsetY();
               case 2:
                  return renderModule.computeSetting21() + renderModule.getCornerOffsetY();
               case 3:
                  return renderModule.computeSetting21() + (Float)this.numberSetting2.getValue();
               case 4:
                  return renderModule.computeSetting21() + renderModule.getCornerOffsetY() - this.getCornerOffsetY() - (Float)this.numberSetting2.getValue();
               case 5:
                  return renderModule.computeSetting21() + renderModule.getCornerOffsetY() / 2.0F - this.getCornerOffsetY() / 2.0F;
            }
         }
      }

      switch (RenderModuleHelper.prevOffset[((TopMiddleMode)this.topMiddleMode.getValue()).ordinal()]) {
         case 1:
            return (Float)this.numberSetting2.getValue();
         case 2:
            return (float)(
               client.getWindow().getScaledHeight() - this.getCornerOffsetY() + (Float)this.numberSetting2.getValue()
                  - ((Float)this.numberSetting2.getValue() >= -14.0F ? HUD.createSetting137().createEvent77() : 0.0)
            );
         case 3:
         case 4:
         default:
            return (Float)this.numberSetting2.getValue();
         case 5:
            return client.getWindow().getScaledHeight() / 2.0F - this.getCornerOffsetY() / 2.0F + (Float)this.numberSetting2.getValue();
      }
   }

   public void computeSetting22(float setting447, float setting448, LeftMiddleMode leftMiddleMode2, TopMiddleMode topMiddleMode2) {
      this.numberSetting1.setValue(setting447);
      this.numberSetting2.setValue(setting448);
      this.leftMiddleMode.setValue(leftMiddleMode2);
      this.topMiddleMode.setValue(topMiddleMode2);
      this.textSetting1.setValue("");
   }

   public void getSetting25(float setting449, TopMiddleMode topMiddleMode2, String str) {
      this.numberSetting2.setValue(setting449);
      this.topMiddleMode.setValue(topMiddleMode2);
      this.textSetting1.setValue(str);
   }

   public void getSetting26(float setting450, LeftMiddleMode leftMiddleMode2, String str) {
      this.numberSetting1.setValue(setting450);
      this.leftMiddleMode.setValue(leftMiddleMode2);
      this.textSetting1.setValue(str);
   }

   public String getSetting27() {
      return (String)this.textSetting1.getValue();
   }

   public boolean isSetting23() {
      return (Boolean)this.booleanSetting2_2.getValue();
   }

   public boolean isSetting24() {
      return (Boolean)this.booleanSetting1_2.getValue();
   }

   public float getCornerOffsetX() {
      return (Boolean)this.booleanSetting1_2.getValue() ? 4.0F : 0.0F;
   }

   public float getCornerOffsetY() {
      return (Boolean)this.booleanSetting1_2.getValue() ? 4.0F : 0.0F;
   }

   public void renderWithRoundedCorners(DrawContext context) {
      RenderUtils.renderGlyph3(context.getMatrices(), this.add(), this.computeSetting21(), this.getCornerOffsetX(), this.getCornerOffsetY(), (Float)this.numberSetting3.getValue(), (Color)this.colorSetting1.getValue());
   }

   public static void setSetting4(DrawContext context, float setting451, float setting452, float setting453, float setting454, Color setting455) {
      Matrix4f matrix4f = context.getMatrices().peek().getPositionMatrix();
      RenderSystem.enableBlend();
      RenderSystem.setShader(GameRenderer::getPositionColorProgram);
      Tessellator setting456 = Tessellator.getInstance();
      VertexFormat vertexFormat = VertexFormats.POSITION_COLOR;
      DrawMode drawMode = DrawMode.DEBUG_LINE_STRIP;
      BufferBuilder bufferBuilder = setting456.begin(drawMode, vertexFormat);
      float matrix200 = setting452 + setting454;
      VertexConsumer vertexConsumer = bufferBuilder.vertex(matrix4f, setting451, matrix200, 0.0F);
      int matrix201 = setting455.getRGB();
      vertexConsumer.color(matrix201);
      float matrix202 = setting451 + setting453;
      float matrix203 = setting452 + setting454;
      float matrix204 = matrix202;
      VertexConsumer vertexConsumer2 = bufferBuilder.vertex(matrix4f, matrix204, matrix203, 0.0F);
      int matrix205 = setting455.getRGB();
      vertexConsumer2.color(matrix205);
      float matrix206 = setting451 + setting453;
      VertexConsumer vertexConsumer3 = bufferBuilder.vertex(matrix4f, matrix206, setting452, 0.0F);
      int matrix207 = setting455.getRGB();
      vertexConsumer3.color(matrix207);
      VertexConsumer vertexConsumer4 = bufferBuilder.vertex(matrix4f, setting451, setting452, 0.0F);
      int matrix208 = setting455.getRGB();
      vertexConsumer4.color(matrix208);
      float matrix209 = setting452 + setting454;
      VertexConsumer vertexConsumer5 = bufferBuilder.vertex(matrix4f, setting451, matrix209, 0.0F);
      int matrix210 = setting455.getRGB();
      vertexConsumer5.color(matrix210);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.disableBlend();
   }

   public static void createMatrix9(float matrix211, float matrix212, float matrix213, float matrix214, Color matrix215) {
      DrawMatrixManager.drawTextLayerTypeHelper.getColor27(matrix211, matrix212, matrix213, matrix214, matrix215);
   }

   public void createColor25(DrawContext context, String str, float color136, float color137) {
      int color138 = HUD.createSetting137().computeEvent100(color137);
      this.getColor16(context, str, color136, color137 + 1.0F, color138);
   }

   public void getColor16(DrawContext context, String str, float color139, float color140, int color141) {
      DrawMatrixManager.drawTextLayerTypeHelper.computeGlyph7(context, str, color139, color140 + 1.0F, color141);
   }

   public LeftMiddleMode getValue51() {
      return (LeftMiddleMode)this.leftMiddleMode.getValue();
   }

   public TopMiddleMode getSetting28() {
      return (TopMiddleMode)this.topMiddleMode.getValue();
   }

   @Override
   public boolean isHidden() {
      return true;
   }

   private Boolean isBooleanSetting2Visible() {
      return (Boolean)this.booleanSetting1_2.getValue();
   }

   private Boolean isColorSetting1Visible() {
      return (Boolean)this.booleanSetting1_2.getValue();
   }

   private Boolean isNumberSetting3Visible() {
      return (Boolean)this.booleanSetting1_2.getValue();
   }

   private static Boolean isTextSetting1Visible() {
      return false;
   }

   private static Boolean isTopMiddleModeVisible() {
      return false;
   }

   private static Boolean isLeftMiddleModeVisible() {
      return false;
   }

   private static Boolean isNumberSetting2Visible() {
      return false;
   }

   private static Boolean isNumberSetting1Visible() {
      return false;
   }
}
