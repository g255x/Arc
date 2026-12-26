package me.g255.arc.client.utils.render;

import net.minecraft.client.util.math.MatrixStack;
import me.g255.arc.client.render.BoxRenderer;
import me.g255.arc.client.utils.render.Render3DContext;

public class Render3DContext {
   private static final Render3DContext INSTANCE = new Render3DContext();
   private static boolean prevIsMatrix;
   private static long firstMatrix;
   public MatrixStack matrices;
   public BoxRenderer boxRenderer;
   public double tempMatrix;
   public float newMatrix;
   public double oldMatrix;
   public double matrix2;
   public double matrix3;
   private static final long lastMatrix = 0L;

   public static Render3DContext renderMatrix31(MatrixStack matrices2, BoxRenderer boxRenderer2, float matrix639, double matrix640, double matrix641, double matrix642) {
      INSTANCE.matrices = matrices2;
      INSTANCE.boxRenderer = boxRenderer2;
      long matrix643 = System.currentTimeMillis();
      INSTANCE.tempMatrix = matrix643 - firstMatrix;
      firstMatrix = matrix643;
      INSTANCE.newMatrix = matrix639;
      INSTANCE.oldMatrix = matrix640;
      INSTANCE.matrix2 = matrix641;
      INSTANCE.matrix3 = matrix642;
      return INSTANCE;
   }
}
