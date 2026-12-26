package me.g255.arc.client.utils.render;

import com.mojang.blaze3d.platform.GlStateManager;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;
import me.g255.arc.client.Mc;
import java.nio.FloatBuffer;
import java.util.List;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL32C;
import me.g255.arc.client.mixin.BufferRendererMixin;
import me.g255.arc.client.model.render.GlCapabilityState;

public class RenderUtils2 {
   private static final FloatBuffer matrix4 = BufferUtils.createFloatBuffer(16);
   private static final GlCapabilityState matrix5 = computeTexture5("DEPTH");
   private static final GlCapabilityState matrix6 = computeTexture5("BLEND");
   private static final GlCapabilityState matrix7 = computeTexture5("CULL");
   private static final GlCapabilityState value49 = computeTexture5("SCISSOR");
   private static boolean isFlag71;
   private static boolean isFlag72;
   private static boolean isFlag73;
   private static boolean isFlag74;
   public static int value50;
   private static int value51;

   private RenderUtils2() {
   }

   public static int getTexture2() {
      return GlStateManager._glGenVertexArrays();
   }

   public static int getFramebuffer5() {
      return GlStateManager._glGenBuffers();
   }

   public static int getFramebuffer6() {
      return GlStateManager._genTexture();
   }

   public static int getFramebuffer7() {
      return GlStateManager.glGenFramebuffers();
   }

   public static void getShader5(int shader232) {
      GlStateManager._glDeleteBuffers(shader232);
   }

   public static void getShader6(int shader233) {
      GlStateManager._glDeleteVertexArrays(shader233);
   }

   public static void getShader7(int shader234) {
      GlStateManager.glDeleteShader(shader234);
   }

   public static void getShader8(int shader235) {
      GlStateManager._deleteTexture(shader235);
   }

   public static void setShader2(int shader236) {
      GlStateManager._glDeleteFramebuffers(shader236);
   }

   public static void setFramebuffer3(int framebuffer67) {
      GlStateManager.glDeleteProgram(framebuffer67);
   }

   public static void setFramebuffer(int framebuffer68) {
      GlStateManager._glBindVertexArray(framebuffer68);
      BufferRendererMixin.setCurrentVertexBuffer(null);
   }

   public static void setValue4(int value182) {
      GlStateManager._glBindBuffer(34962, value182);
   }

   public static void setFramebuffer2(int framebuffer69) {
      if (framebuffer69 != 0) {
         value51 = value50;
      }

      GlStateManager._glBindBuffer(34963, framebuffer69 != 0 ? framebuffer69 : value51);
   }

   public static void getFramebuffer2(int framebuffer70) {
      GlStateManager._glBindFramebuffer(36160, framebuffer70);
   }

   public static void getFramebuffer3(int framebuffer71, ByteBuffer byteBuffer) {
      GlStateManager._glBufferData(framebuffer71, byteBuffer, 35048);
   }

   public static void getFramebuffer4(int framebuffer72, int framebuffer73) {
      GlStateManager._drawElements(framebuffer72, framebuffer73, 5125, 0L);
   }

   public static void createShader6(int shader237) {
      GlStateManager._enableVertexAttribArray(shader237);
   }

   public static void createShader7(int shader238, int shader239, int shader240, boolean isShader9, int shader241, long shader242) {
      GlStateManager._vertexAttribPointer(shader238, shader239, shader240, isShader9, shader241, shader242);
   }

   public static int createShader8(int shader243) {
      return GlStateManager.glCreateShader(shader243);
   }

   public static void createShader9(int shader244, String str) {
      GlStateManager.glShaderSource(shader244, List.of(str));
   }

   public static String createShader10(int shader245) {
      GlStateManager.glCompileShader(shader245);
      return GlStateManager.glGetShaderi(shader245, 35713) == 0 ? GlStateManager.glGetShaderInfoLog(shader245, 512) : null;
   }

   public static int createShader11() {
      return GlStateManager.glCreateProgram();
   }

   public static String createShader12(int shader246, int shader247, int shader248) {
      GlStateManager.glAttachShader(shader246, shader247);
      GlStateManager.glAttachShader(shader246, shader248);
      GlStateManager.glLinkProgram(shader246);
      return GlStateManager.glGetProgrami(shader246, 35714) == 0 ? GlStateManager.glGetProgramInfoLog(shader246, 512) : null;
   }

   public static void createShader13(int shader249) {
      GlStateManager._glUseProgram(shader249);
   }

   public static void computeShader(int shader250, int shader251) {
      GlStateManager._viewport(0, 0, shader250, shader251);
   }

   public static int computeShader2(int shader252, String str) {
      return GlStateManager._glGetUniformLocation(shader252, str);
   }

   public static void computeShader3(int shader253, int shader254) {
      GlStateManager._glUniform1i(shader253, shader254);
   }

   public static void computeShader4(int shader255, float shader256) {
      GL32C.glUniform1f(shader255, shader256);
   }

   public static void getShader3(int shader257, float shader258, float shader259) {
      GL32C.glUniform2f(shader257, shader258, shader259);
   }

   public static void getShader4(int shader260, float shader261, float shader262, float shader263) {
      GL32C.glUniform3f(shader260, shader261, shader262, shader263);
   }

   public static void computeMatrix2(int matrix644, float matrix645, float matrix646, float matrix647, float matrix648) {
      GL32C.glUniform4f(matrix644, matrix645, matrix646, matrix647, matrix648);
   }

   public static void computeMatrix3(int matrix649, float[] matrix650) {
      GL32C.glUniform3fv(matrix649, matrix650);
   }

   public static void renderMatrix7(int matrix651, Matrix4f matrix4f) {
      matrix4f.get(matrix4);
      GlStateManager._glUniformMatrix4(matrix651, false, matrix4);
   }

   public static void computeMatrix4(int matrix652, int matrix653) {
      GlStateManager._pixelStore(matrix652, matrix653);
   }

   public static void computeMatrix5(int matrix654, int matrix655) {
      GlStateManager._texParameter(3553, matrix654, matrix655);
   }

   public static void getValue15(int value183, int value184, int value185, int value186, ByteBuffer byteBuffer) {
      GL32C.glTexImage2D(3553, 0, value183, value184, value185, 0, value186, 5121, byteBuffer);
   }

   public static void getValue16() {
      computeMatrix4(3312, 0);
      computeMatrix4(3313, 0);
      computeMatrix4(3314, 0);
      computeMatrix4(32878, 0);
      computeMatrix4(3315, 0);
      computeMatrix4(3316, 0);
      computeMatrix4(32877, 0);
      computeMatrix4(3317, 4);
   }

   public static void getFramebuffer8() {
      GL32C.glGenerateMipmap(3553);
   }

   public static void getFramebuffer9(int framebuffer74) {
      GlStateManager._glFramebufferTexture2D(36160, 36064, 3553, framebuffer74, 0);
   }

   public static void getFramebuffer10(int framebuffer75) {
      GlStateManager._clearColor(0.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager._clear(framebuffer75, false);
   }

   public static void getFramebuffer11() {
      isFlag71 = matrix5.isTarget();
      isFlag72 = matrix6.isTarget();
      isFlag73 = matrix7.isTarget();
      isFlag74 = value49.isTarget();
   }

   public static void getValue17() {
      matrix5.setValue2(isFlag71);
      matrix6.setValue2(isFlag72);
      matrix7.setValue2(isFlag73);
      value49.setValue2(isFlag74);
      computeTexture2();
   }

   public static void getValue18() {
      GlStateManager._enableDepthTest();
   }

   public static void getValue19() {
      GlStateManager._disableDepthTest();
   }

   public static void getValue20() {
      GlStateManager._enableBlend();
      GlStateManager._blendFunc(770, 771);
   }

   public static void getValue21() {
      GlStateManager._enableBlend();
      GlStateManager._blendFunc(770, 32772);
   }

   public static void getValue22() {
      GlStateManager._disableBlend();
   }

   public static void getValue23() {
      GlStateManager._enableCull();
   }

   public static void getValue24() {
      GlStateManager._disableCull();
   }

   public static void getValue25() {
      GlStateManager._enableScissorTest();
   }

   public static void getValue26() {
      GlStateManager._disableScissorTest();
   }

   public static void computeTexture() {
      GL32C.glEnable(2848);
      GL32C.glLineWidth(1.0F);
   }

   public static void computeTexture2() {
      GL32C.glDisable(2848);
   }

   public static void computeTexture3(Identifier id) {
      GlStateManager._activeTexture(33984);
      Mc.client.getTextureManager().bindTexture(id);
   }

   public static void computeTexture4(int texture44) {
      GlStateManager._activeTexture(33984);
      GlStateManager._bindTexture(texture44);
   }

   public static void setTexture(int texture45) {
      computeTexture4(texture45);
   }

   public static void setTexture2() {
      GlStateManager._activeTexture(33984);
   }

   private static GlCapabilityState computeTexture5(String str) {
      try {
         Field field = GlStateManager.class.getDeclaredField(str);
         field.setAccessible(true);
         Object texture46 = field.get(null);
         String texture47 = FabricLoader.getInstance().getMappingResolver().mapClassName("intermediary", "com.mojang.blaze3d.platform.GlStateManager$class_1018");
         Field field2 = null;
         Field[] fields = texture46.getClass().getDeclaredFields();

         for (int index282 = 0; index282 < fields.length; index282++) {
            Field field3 = fields[index282];
            if (field3.getType().getName().equals(texture47)) {
               field2 = field3;
               break;
            }
         }

         field2.setAccessible(true);
         return (GlCapabilityState)field2.get(texture46);
      } catch (Exception exception) {
         throw new IllegalStateException("Could not find GL state tracker '" + str + "'", exception);
      }
   }
}
