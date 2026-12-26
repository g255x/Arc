package me.g255.arc.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.awt.Color;
import java.nio.charset.StandardCharsets;
import org.apache.commons.io.IOUtils;
import org.joml.Matrix4f;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.utils.render.RenderUtils2;

public class ColorManager {
   public static ColorManager colorManager;
   private final int matrix;
   private final Object2IntMap object2IntMap;

   public ColorManager(String str, String matrix477) {
      this.object2IntMap = new Object2IntOpenHashMap();
      int shader66 = RenderUtils2.createShader8(35633);
      RenderUtils2.createShader9(shader66, this.createShader20(str));
      String shader67 = RenderUtils2.createShader10(shader66);
      if (shader67 != null) {
         Bootstrap.logError("Failed to compile vertex shader (" + str + "): " + shader67);
         throw new RuntimeException("Failed to compile vertex shader (" + str + "): " + shader67);
      }

      int shader68 = RenderUtils2.createShader8(35632);
      RenderUtils2.createShader9(shader68, this.createShader20(matrix477));
      String shader69 = RenderUtils2.createShader10(shader68);
      if (shader69 != null) {
         Bootstrap.logError("Failed to compile fragment shader (" + matrix477 + "): " + shader69);
         throw new RuntimeException("Failed to compile fragment shader (" + matrix477 + "): " + shader69);
      }

      this.matrix = RenderUtils2.createShader11();
      String shader70 = RenderUtils2.createShader12(this.matrix, shader66, shader68);
      if (shader70 != null) {
         Bootstrap.logError("Failed to link program: " + shader70);
         throw new RuntimeException("Failed to link program: " + shader70);
      }

      RenderUtils2.getShader7(shader66);
      RenderUtils2.getShader7(shader68);
   }

   private String createShader20(String str) {
      try {
         return IOUtils.toString(Bootstrap.createFile3("assets/arc/shaders/" + str), StandardCharsets.UTF_8);
      } catch (Exception exception) {
         throw new IllegalStateException("Could not read shader '" + str + "'", exception);
      }
   }

   public void createShader21() {
      RenderUtils2.createShader13(this.matrix);
      colorManager = this;
   }

   private int createShader22(String str) {
      if (this.object2IntMap.containsKey(str)) {
         return this.object2IntMap.getInt(str);
      }

      int color639 = RenderUtils2.computeShader2(this.matrix, str);
      this.object2IntMap.put(str, color639);
      return color639;
   }

   public void computeValue7(String str, boolean isFlag143) {
      RenderUtils2.computeShader3(this.createShader22(str), isFlag143 ? 1 : 0);
   }

   public void getValue53(String str) {
      RenderUtils2.computeShader3(this.createShader22(str), 0);
   }

   public void computeColor21(String str, double color640) {
      RenderUtils2.computeShader4(this.createShader22(str), (float)color640);
   }

   public void computeMatrix13(String str, double matrix478, double matrix479) {
      RenderUtils2.getShader3(this.createShader22(str), (float)matrix478, (float)matrix479);
   }

   public void computeMatrix14(String str, Color color) {
      RenderUtils2.computeMatrix2(this.createShader22(str), color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
   }

   public void renderMatrix33(String str, Matrix4f matrix4f) {
      RenderUtils2.renderMatrix7(this.createShader22(str), matrix4f);
   }

   public void computeMatrix15() {
      this.renderMatrix33("u_Proj", RenderSystem.getProjectionMatrix());
      this.renderMatrix33("u_ModelView", RenderSystem.getModelViewStack());
   }
}
