package me.g255.arc.client.utils.render;

import net.minecraft.client.util.math.MatrixStack;
import me.g255.arc.client.model.render.LinesTrianglesMode;
import me.g255.arc.client.model.render.ShaderUniformType;

public class MatrixUtils {
   private static Vec3dGameRendererHelper vec3dGameRendererHelper;
   private static final MatrixStack currentMatrix = new MatrixStack();
   private static final long prevMatrix = 0L;

   private MatrixUtils() {
   }

   public static void createMatrix() {
      vec3dGameRendererHelper = new Vec3dGameRendererHelper(LinesTrianglesMode.Triangles, ShaderUniformType.tempCOLOR);
      vec3dGameRendererHelper.createVector31();
      vec3dGameRendererHelper.getValue91(
         vec3dGameRendererHelper.putTexture(-1.0, -1.0).nextVertexIndex(),
         vec3dGameRendererHelper.putTexture(-1.0, 1.0).nextVertexIndex(),
         vec3dGameRendererHelper.putTexture(1.0, 1.0).nextVertexIndex(),
         vec3dGameRendererHelper.putTexture(1.0, -1.0).nextVertexIndex()
      );
      vec3dGameRendererHelper.createValue64();
   }

   public static void getVector2() {
      long vector231 = (132273415924242L ^ prevMatrix ^ 116211189468243L) >>> 32;
      int vector232 = (int)((132273415924242L ^ prevMatrix ^ 116211189468243L) << 32 >>> 32);
      vec3dGameRendererHelper.renderMatrix39(vector231, vector232, currentMatrix);
   }

   public static void getVector3() {
      vec3dGameRendererHelper.renderMatrix40(currentMatrix);
   }

   public static void getVector4() {
      vec3dGameRendererHelper.computeColor36();
   }
}
