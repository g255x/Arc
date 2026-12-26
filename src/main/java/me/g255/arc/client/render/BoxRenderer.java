package me.g255.arc.client.render;

import java.awt.Color;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.Mc;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.model.render.LinesTrianglesMode;
import me.g255.arc.client.model.render.ShaderUniformType;
import me.g255.arc.client.utils.render.ColorManagerRenderHook;
import me.g255.arc.client.utils.render.ColorManagerHolder;
import me.g255.arc.client.utils.render.Vec3dGameRendererHelper;
import me.g255.arc.client.utils.world.BoxRendererDirectionUtils;

public class BoxRenderer {
   public final Vec3dGameRendererHelper vec3dGameRendererHelper = new ColorManagerRenderHook(
      ColorManagerHolder.colorManager, LinesTrianglesMode.Lines, ShaderUniformType.newCOLOR, ShaderUniformType.Color
   );
   public final Vec3dGameRendererHelper vec3dGameRendererHelper2 = new ColorManagerRenderHook(
      ColorManagerHolder.colorManager, LinesTrianglesMode.Triangles, ShaderUniformType.newCOLOR, ShaderUniformType.Color
   );

   public void createMatrix4() {
      this.vec3dGameRendererHelper.createVector31();
      this.vec3dGameRendererHelper2.createVector31();
   }

   public void createMatrix5() {
      this.vec3dGameRendererHelper.createValue64();
      this.vec3dGameRendererHelper2.createValue64();
   }

   public void renderMatrix13(MatrixStack matrices) {
      this.vec3dGameRendererHelper.renderMatrix40(matrices);
      this.vec3dGameRendererHelper2.renderMatrix40(matrices);
   }

   public void computeMatrix8(double matrix339, double matrix340, double matrix341, double matrix342, double matrix343, double matrix344, Color color, Color matrix345) {
      this.vec3dGameRendererHelper
         .putIndex(this.vec3dGameRendererHelper.putPosition(matrix339, matrix340, matrix341).computeColor35(color).nextVertexIndex(), this.vec3dGameRendererHelper.putPosition(matrix342, matrix343, matrix344).computeColor35(matrix345).nextVertexIndex());
   }

   public void computeMatrix9(double matrix346, double matrix347, double matrix348, double matrix349, double matrix350, double matrix351, Color color) {
      this.computeMatrix8(matrix346, matrix347, matrix348, matrix349, matrix350, matrix351, color, color);
   }

   public void computeColor9(double color456, double color457, double color458, double color459, double color460, double color461, Color color, Color color462, double color463) {
      color463 /= 250.0;
      Vec3d vec = Mc.client.gameRenderer.getCamera().getPos();
      double color464 = color459 - color456;
      double color465 = color460 - color457;
      double color466 = color461 - color458;
      double color467 = (color456 + color459) * 0.5 - vec.x;
      double color468 = (color457 + color460) * 0.5 - vec.y;
      double color469 = (color458 + color461) * 0.5 - vec.z;
      double color470 = color465 * color469 - color466 * color468;
      double color471 = color466 * color467 - color464 * color469;
      double vector204 = color464 * color468 - color465 * color467;
      double vector205 = Math.sqrt(color470 * color470 + color471 * color471 + vector204 * vector204);
      if (vector205 < 1.0E-10) {
         if (Math.abs(color465) < 0.9) {
            color470 = color466;
            color471 = 0.0;
            vector204 = -color464;
         } else {
            color470 = 0.0;
            color471 = -color466;
            vector204 = color465;
         }

         vector205 = Math.sqrt(color470 * color470 + color471 * color471 + vector204 * vector204);
         if (vector205 < 1.0E-10) {
            return;
         }
      }

      double color472 = color463 * 0.5;
      double color473 = color470 / vector205 * color472;
      double color474 = color471 / vector205 * color472;
      double color475 = vector204 / vector205 * color472;
      this.vec3dGameRendererHelper2
         .getValue91(
            this.vec3dGameRendererHelper2.putPosition(color456 - color473, color457 - color474, color458 - color475).computeColor35(color).nextVertexIndex(),
            this.vec3dGameRendererHelper2.putPosition(color456 + color473, color457 + color474, color458 + color475).computeColor35(color).nextVertexIndex(),
            this.vec3dGameRendererHelper2.putPosition(color459 + color473, color460 + color474, color461 + color475).computeColor35(color462).nextVertexIndex(),
            this.vec3dGameRendererHelper2.putPosition(color459 - color473, color460 - color474, color461 - color475).computeColor35(color462).nextVertexIndex()
         );
   }

   public void computeColor10(double color476, double color477, double color478, double color479, double color480, double color481, Color color, double color482) {
      this.computeColor9(color476, color477, color478, color479, color480, color481, color, color, color482);
   }

   public void computeColor11(short color483, double color484, double color485, double color486, double color487, double color488, double color489, int color490, Color color, int color491) {
      if (color.getAlpha() > 0) {
         int color492 = this.vec3dGameRendererHelper.putPosition(color484, color485, color486).computeColor35(color).nextVertexIndex();
         int color493 = this.vec3dGameRendererHelper.putPosition(color484, color485, color489).computeColor35(color).nextVertexIndex();
         int color494 = this.vec3dGameRendererHelper.putPosition(color487, color485, color486).computeColor35(color).nextVertexIndex();
         int color495 = this.vec3dGameRendererHelper.putPosition(color487, color485, color489).computeColor35(color).nextVertexIndex();
         int color496 = this.vec3dGameRendererHelper.putPosition(color484, color488, color486).computeColor35(color).nextVertexIndex();
         int color497 = this.vec3dGameRendererHelper.putPosition(color484, color488, color489).computeColor35(color).nextVertexIndex();
         int color498 = this.vec3dGameRendererHelper.putPosition(color487, color488, color486).computeColor35(color).nextVertexIndex();
         int color499 = this.vec3dGameRendererHelper.putPosition(color487, color488, color489).computeColor35(color).nextVertexIndex();
         if (color491 == 0) {
            this.vec3dGameRendererHelper.putIndex(color492, color496);
            this.vec3dGameRendererHelper.putIndex(color493, color497);
            this.vec3dGameRendererHelper.putIndex(color494, color498);
            this.vec3dGameRendererHelper.putIndex(color495, color499);
            this.vec3dGameRendererHelper.putIndex(color492, color493);
            this.vec3dGameRendererHelper.putIndex(color494, color495);
            this.vec3dGameRendererHelper.putIndex(color492, color494);
            this.vec3dGameRendererHelper.putIndex(color493, color495);
            this.vec3dGameRendererHelper.putIndex(color496, color497);
            this.vec3dGameRendererHelper.putIndex(color498, color499);
            this.vec3dGameRendererHelper.putIndex(color496, color498);
            this.vec3dGameRendererHelper.putIndex(color497, color499);
         } else {
            if (BoxRendererDirectionUtils.isFlag28(color491, (byte)32) && BoxRendererDirectionUtils.isFlag28(color491, (byte)8)) {
               this.vec3dGameRendererHelper.putIndex(color492, color496);
            }

            if (BoxRendererDirectionUtils.isFlag28(color491, (byte)32) && BoxRendererDirectionUtils.isFlag28(color491, (byte)16)) {
               this.vec3dGameRendererHelper.putIndex(color493, color497);
            }

            if (BoxRendererDirectionUtils.isFlag28(color491, (byte)64) && BoxRendererDirectionUtils.isFlag28(color491, (byte)8)) {
               this.vec3dGameRendererHelper.putIndex(color494, color498);
            }

            if (BoxRendererDirectionUtils.isFlag28(color491, (byte)64) && BoxRendererDirectionUtils.isFlag28(color491, (byte)16)) {
               this.vec3dGameRendererHelper.putIndex(color495, color499);
            }

            if (BoxRendererDirectionUtils.isFlag28(color491, (byte)32) && BoxRendererDirectionUtils.isFlag28(color491, (byte)4)) {
               this.vec3dGameRendererHelper.putIndex(color492, color493);
            }

            if (BoxRendererDirectionUtils.isFlag28(color491, (byte)64) && BoxRendererDirectionUtils.isFlag28(color491, (byte)4)) {
               this.vec3dGameRendererHelper.putIndex(color494, color495);
            }

            if (BoxRendererDirectionUtils.isFlag28(color491, (byte)8) && BoxRendererDirectionUtils.isFlag28(color491, (byte)4)) {
               this.vec3dGameRendererHelper.putIndex(color492, color494);
            }

            if (BoxRendererDirectionUtils.isFlag28(color491, (byte)16) && BoxRendererDirectionUtils.isFlag28(color491, (byte)4)) {
               this.vec3dGameRendererHelper.putIndex(color493, color495);
            }

            if (BoxRendererDirectionUtils.isFlag28(color491, (byte)32) && BoxRendererDirectionUtils.isFlag28(color491, (byte)2)) {
               this.vec3dGameRendererHelper.putIndex(color496, color497);
            }

            if (BoxRendererDirectionUtils.isFlag28(color491, (byte)64) && BoxRendererDirectionUtils.isFlag28(color491, (byte)2)) {
               this.vec3dGameRendererHelper.putIndex(color498, color499);
            }

            if (BoxRendererDirectionUtils.isFlag28(color491, (byte)8) && BoxRendererDirectionUtils.isFlag28(color491, (byte)2)) {
               this.vec3dGameRendererHelper.putIndex(color496, color498);
            }

            if (BoxRendererDirectionUtils.isFlag28(color491, (byte)16) && BoxRendererDirectionUtils.isFlag28(color491, (byte)2)) {
               this.vec3dGameRendererHelper.putIndex(color497, color499);
            }
         }

         this.vec3dGameRendererHelper.createValue63();
      }
   }

   public void getColor5(int color500, int color501, int color502, Color color, long color503, int color504) {
      long color505 = 45206904086668L ^ color503 ^ 48059560027898L;
      int color506 = (int)((45206904086668L ^ color503 ^ 48059560027898L) >>> 48);
      int color507 = (int)((45206904086668L ^ color503 ^ 48059560027898L) << 16 >>> 48);
      int color508 = (int)(color505 << 32 >>> 32);
      this.computeColor11((short)color507, color500, color501, color502, color500 + 1, color501 + 1, color502 + 1, color508, color, color504);
   }

   public void getColor6(
      double color509,
      double color510,
      double color511,
      double color512,
      double color513,
      double color514,
      double color515,
      double color516,
      double color517,
      double color518,
      double color519,
      double color520,
      Color color,
      Color color521,
      Color color522,
      Color color523
   ) {
      this.vec3dGameRendererHelper2
         .getValue91(
            this.vec3dGameRendererHelper2.putPosition(color509, color510, color511).computeColor35(color523).nextVertexIndex(),
            this.vec3dGameRendererHelper2.putPosition(color512, color513, color514).computeColor35(color).nextVertexIndex(),
            this.vec3dGameRendererHelper2.putPosition(color515, color516, color517).computeColor35(color521).nextVertexIndex(),
            this.vec3dGameRendererHelper2.putPosition(color518, color519, color520).computeColor35(color522).nextVertexIndex()
         );
   }

   public void getColor7(
      double color524,
      double color525,
      double color526,
      double color527,
      double color528,
      double color529,
      double color530,
      double color531,
      double color532,
      double color533,
      double color534,
      double color535,
      Color color
   ) {
      this.getColor6(color524, color525, color526, color527, color528, color529, color530, color531, color532, color533, color534, color535, color, color, color, color);
   }

   public void getColor8(double color536, double color537, double color538, double color539, double color540, double color541, Color color) {
      this.getColor7(color536, color537, color538, color536, color540, color538, color539, color540, color541, color539, color537, color541, color);
   }

   public void getColor9(double color542, double color543, double color544, double color545, double color546, Color color) {
      this.getColor7(color542, color543, color544, color542, color543, color546, color545, color543, color546, color545, color543, color544, color);
   }

   public void getColor10(double color547, double color548, double color549, double color550, double color551, double color552, Color color, Color color553) {
      this.getColor6(color547, color548, color549, color547, color551, color549, color550, color551, color552, color550, color548, color552, color, color, color553, color553);
   }

   public void getColor11(
      double color554,
      double color555,
      double color556,
      double color557,
      double color558,
      double color559,
      double color560,
      double color561,
      double color562,
      double color563,
      double color564,
      double color565,
      Color color,
      Color color566,
      ShapeMode shapeMode
   ) {
      if (shapeMode.isSide()) {
         int color567 = this.vec3dGameRendererHelper.putPosition(color554, color555, color556).computeColor35(color566).nextVertexIndex();
         int color568 = this.vec3dGameRendererHelper.putPosition(color557, color558, color559).computeColor35(color566).nextVertexIndex();
         int color569 = this.vec3dGameRendererHelper.putPosition(color560, color561, color562).computeColor35(color566).nextVertexIndex();
         int color570 = this.vec3dGameRendererHelper.putPosition(color563, color564, color565).computeColor35(color566).nextVertexIndex();
         this.vec3dGameRendererHelper.putIndex(color567, color568);
         this.vec3dGameRendererHelper.putIndex(color568, color569);
         this.vec3dGameRendererHelper.putIndex(color569, color570);
         this.vec3dGameRendererHelper.putIndex(color570, color567);
      }

      if (shapeMode.isSide2()) {
         this.getColor7(color554, color555, color556, color557, color558, color559, color560, color561, color562, color563, color564, color565, color);
      }
   }

   public void computeColor12(double color571, double color572, double color573, double color574, double color575, double color576, Color color, Color color577, ShapeMode shapeMode) {
      this.getColor11(color571, color572, color573, color571, color575, color573, color574, color575, color576, color574, color572, color576, color, color577, shapeMode);
   }

   public void computeColor13(double color578, double color579, double color580, double color581, double color582, Color color, Color color583, ShapeMode shapeMode) {
      this.getColor11(color578, color579, color580, color578, color579, color582, color581, color579, color582, color581, color579, color580, color, color583, shapeMode);
   }

   public void computeColor14(double color584, double color585, double color586, double color587, double color588, double color589, Color color, int color590) {
      if (color.getAlpha() > 0) {
         int color591 = this.vec3dGameRendererHelper2.putPosition(color584, color585, color586).computeColor35(color).nextVertexIndex();
         int color592 = this.vec3dGameRendererHelper2.putPosition(color584, color585, color589).computeColor35(color).nextVertexIndex();
         int color593 = this.vec3dGameRendererHelper2.putPosition(color587, color585, color586).computeColor35(color).nextVertexIndex();
         int color594 = this.vec3dGameRendererHelper2.putPosition(color587, color585, color589).computeColor35(color).nextVertexIndex();
         int color595 = this.vec3dGameRendererHelper2.putPosition(color584, color588, color586).computeColor35(color).nextVertexIndex();
         int color596 = this.vec3dGameRendererHelper2.putPosition(color584, color588, color589).computeColor35(color).nextVertexIndex();
         int color597 = this.vec3dGameRendererHelper2.putPosition(color587, color588, color586).computeColor35(color).nextVertexIndex();
         int color598 = this.vec3dGameRendererHelper2.putPosition(color587, color588, color589).computeColor35(color).nextVertexIndex();
         if (color590 == 0) {
            this.vec3dGameRendererHelper2.getValue91(color591, color592, color596, color595);
            this.vec3dGameRendererHelper2.getValue91(color593, color597, color598, color594);
            this.vec3dGameRendererHelper2.getValue91(color591, color595, color597, color593);
            this.vec3dGameRendererHelper2.getValue91(color592, color594, color598, color596);
            this.vec3dGameRendererHelper2.getValue91(color591, color593, color594, color592);
            this.vec3dGameRendererHelper2.getValue91(color595, color596, color598, color597);
         } else {
            if (BoxRendererDirectionUtils.isFlag28(color590, (byte)32)) {
               this.vec3dGameRendererHelper2.getValue91(color591, color592, color596, color595);
            }

            if (BoxRendererDirectionUtils.isFlag28(color590, (byte)64)) {
               this.vec3dGameRendererHelper2.getValue91(color593, color597, color598, color594);
            }

            if (BoxRendererDirectionUtils.isFlag28(color590, (byte)8)) {
               this.vec3dGameRendererHelper2.getValue91(color591, color595, color597, color593);
            }

            if (BoxRendererDirectionUtils.isFlag28(color590, (byte)16)) {
               this.vec3dGameRendererHelper2.getValue91(color592, color594, color598, color596);
            }

            if (BoxRendererDirectionUtils.isFlag28(color590, (byte)4)) {
               this.vec3dGameRendererHelper2.getValue91(color591, color593, color594, color592);
            }

            if (BoxRendererDirectionUtils.isFlag28(color590, (byte)2)) {
               this.vec3dGameRendererHelper2.getValue91(color595, color596, color598, color597);
            }
         }

         this.vec3dGameRendererHelper2.createValue63();
      }
   }

   public void getColor12(int color599, int color600, int color601, Color color, int color602) {
      this.computeColor14(color599, color600, color601, color599 + 1, color600 + 1, color601 + 1, color, color602);
   }

   public void getColor13(double color603, double color604, double color605, double color606, double color607, double color608, Color color, Color color609, ShapeMode shapeMode, int color610) {
      if (shapeMode.isSide()) {
         this.computeColor11((short)15019, color603, color604, color605, color606, color607, color608, -109391825, color609, color610);
      }

      if (shapeMode.isSide2()) {
         this.computeColor14(color603, color604, color605, color606, color607, color608, color, color610);
      }
   }

   public void computeColor15(BlockPos pos, Color color, Color color611, ShapeMode shapeMode) {
      if (shapeMode.isSide()) {
         this.computeColor11((short)15019, pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1, -109391825, color611, 0);
      }

      if (shapeMode.isSide2()) {
         this.computeColor14(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1, color, 0);
      }
   }

   public void computeColor16(Box box, Color color, Color color612, ShapeMode shapeMode, int color613) {
      if (shapeMode.isSide()) {
         this.computeColor11((short)15019, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, -109391825, color612, color613);
      }

      if (shapeMode.isSide2()) {
         this.computeColor14(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, color, color613);
      }
   }

   public void getColor14(double color614, double color615, double color616, double color617, double color618, double color619, Color color, Color color620, ShapeMode shapeMode) {
      if (shapeMode.isSide()) {
         this.computeColor11((short)15019, color614, color615, color616, color617, color618, color619, -109391825, color620, 0);
      }

      if (shapeMode.isSide2()) {
         this.computeColor14(color614, color615, color616, color617, color618, color619, color, 0);
      }
   }

   public void computeColor17(BlockPos pos, Color color, Color color621, ShapeMode shapeMode) {
      if (shapeMode.isSide()) {
         this.computeColor11((short)15019, pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1, -109391825, color621, 0);
      }

      if (shapeMode.isSide2()) {
         this.computeColor14(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1, color, 0);
      }
   }

   public void computeColor18(Box box, Color color, Color color622, ShapeMode shapeMode) {
      if (shapeMode.isSide()) {
         this.computeColor11((short)15019, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, -109391825, color622, 0);
      }

      if (shapeMode.isSide2()) {
         this.computeColor14(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, color, 0);
      }
   }

   public void getColor15(Box box, ShapeMode shapeMode, Color color, Color color623) {
      double color624 = box.minX;
      double color625 = box.minY;
      double color626 = box.minZ;
      double color627 = box.maxX;
      double color628 = box.maxY;
      double color629 = box.maxZ;
      if (shapeMode.isSide()) {
         this.computeMatrix8(color624, color625, color626, color624, color628, color626, color623, color);
         this.computeMatrix8(color624, color625, color629, color624, color628, color629, color623, color);
         this.computeMatrix8(color627, color625, color626, color627, color628, color626, color623, color);
         this.computeMatrix8(color627, color625, color629, color627, color628, color629, color623, color);
         this.computeMatrix9(color624, color625, color626, color627, color625, color626, color623);
         this.computeMatrix9(color624, color628, color626, color627, color628, color626, color);
         this.computeMatrix9(color624, color625, color629, color627, color625, color629, color623);
         this.computeMatrix9(color624, color628, color629, color627, color628, color629, color);
         this.computeMatrix9(color624, color625, color626, color624, color625, color629, color623);
         this.computeMatrix9(color624, color628, color626, color624, color628, color629, color);
         this.computeMatrix9(color627, color625, color626, color627, color625, color629, color623);
         this.computeMatrix9(color627, color628, color626, color627, color628, color629, color);
      }

      if (shapeMode.isSide2()) {
         this.getColor7(color624, color628, color626, color624, color628, color629, color627, color628, color629, color627, color628, color626, color);
         this.getColor7(color624, color625, color626, color624, color625, color629, color627, color625, color629, color627, color625, color626, color623);
         this.getColor10(color624, color625, color626, color627, color628, color626, color, color623);
         this.getColor10(color624, color625, color629, color627, color628, color629, color, color623);
         this.getColor10(color624, color625, color626, color624, color628, color629, color, color623);
         this.getColor10(color627, color625, color626, color627, color628, color629, color, color623);
      }
   }
}
