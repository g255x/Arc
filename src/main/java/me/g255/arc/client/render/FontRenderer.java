package me.g255.arc.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.awt.Color;
import java.awt.Font;
import java.io.Closeable;
import java.io.InputStream;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import me.g255.arc.client.Mc;
import me.g255.arc.client.model.render.DisableNormalMode;
import me.g255.arc.client.model.render.GlyphMatrix4f;
import me.g255.arc.client.model.render.TextureWidthTextureHeight;
import me.g255.arc.client.module.ColorHelper;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.utils.render.RandomHexUtils;

public final class FontRenderer implements Closeable {
   private final float module147;
   private final ObjectList objectList = new ObjectArrayList();
   private final Char2ObjectOpenHashMap char2ObjectOpenHashMap = new Char2ObjectOpenHashMap();
   private final Map map = new Object2ObjectOpenHashMap();
   private Font module149;
   private int module148;
   private int module150;
   private boolean nextIsGlyph;
   private Tessellator tessellator;

   public FontRenderer(long glyph86, InputStream inputStream, float glyph87) {
      FontRenderer glyph88 = this;
      byte glyph89 = 0;
      InputStream glyph90 = inputStream;

      try {
         glyph88.module149 = Font.createFont(glyph89, glyph90);
      } catch (Throwable error) {
         error.printStackTrace();
         this.module149 = new Font("Tahoma", 0, Math.round(glyph87));
      }

      this.module147 = glyph87;
      this.createMatrix6(this.module149, glyph87);
   }

   private void createMatrix6(Font matrix480, float matrix481) {
      this.module150 = (int)Mc.client.getWindow().getScaleFactor();
      this.module148 = this.module150;
      float matrix482 = matrix481 * this.module148;
      this.module149 = matrix480.deriveFont(matrix482);
   }

   public void renderMatrix14(MatrixStack matrices, String str, double matrix483, double matrix484, int matrix485) {
      this.renderMatrix16(matrices, str, matrix483, matrix484, matrix485, true);
   }

   public void renderMatrix15(MatrixStack matrices, String str, double matrix486, double matrix487, int matrix488) {
      this.renderMatrix16(matrices, str, matrix486, matrix487, matrix488, false);
   }

   private void renderMatrix16(MatrixStack matrices, String str, double matrix489, double matrix490, int matrix491, boolean isMatrix8) {
      float matrix492 = (matrix491 >> 16 & 0xFF) / 255.0F;
      float matrix493 = (matrix491 >> 8 & 0xFF) / 255.0F;
      float matrix494 = (matrix491 & 0xFF) / 255.0F;
      float matrix495 = (matrix491 >> 24 & 0xFF) / 255.0F;
      this.renderMatrix19(matrices, str, (float)matrix489, (float)matrix490, matrix492, matrix493, matrix494, matrix495, isMatrix8);
   }

   public void renderMatrix17(MatrixStack matrices, String str, double matrix496, double matrix497, Color matrix498) {
      this.renderMatrix18(matrices, str, matrix496, matrix497, matrix498);
   }

   public void renderMatrix18(MatrixStack matrices, String str, double matrix499, double matrix500, Color matrix501) {
      this.renderMatrix19(matrices, str, (float)matrix499, (float)matrix500, matrix501.getRed() / 255.0F, matrix501.getGreen() / 255.0F, matrix501.getBlue() / 255.0F, matrix501.getAlpha(), false);
   }

   public void renderMatrix19(MatrixStack matrices, String str, float matrix502, float matrix503, float matrix504, float matrix505, float matrix506, float matrix507, boolean isMatrix9) {
      DisableNormalMode disableNormalMode = isMatrix9 ? DisableNormalMode.NORMAL : DisableNormalMode.DISABLE;
      this.renderMatrix21(matrices, str, matrix502, matrix503, matrix504, matrix505, matrix506, matrix507, disableNormalMode);
   }

   public void renderMatrix20(MatrixStack matrices, String str, float matrix508, float matrix509, float matrix510, float matrix511, float matrix512, float matrix513) {
      this.renderMatrix21(matrices, str, matrix508, matrix509, matrix510, matrix511, matrix512, matrix513, DisableNormalMode.OUTLINE);
   }

   public void computeMatrix10() {
      this.nextIsGlyph = true;
      if ((int)Mc.client.getWindow().getScaleFactor() != this.module150) {
         this.close();
         this.createMatrix6(this.module149, this.module147);
      }
   }

   private void renderMatrix21(MatrixStack matrices, String str, float matrix514, float matrix515, float matrix516, float matrix517, float matrix518, float glyph91, DisableNormalMode disableNormalMode) {
      boolean isMatrix10 = this.nextIsGlyph;
      if (!isMatrix10) {
         this.computeMatrix10();
      }

      float glyph92 = matrix516;
      float glyph93 = matrix517;
      float glyph94 = matrix518;
      matrices.push();
      matrix515 -= 3.0F;
      matrices.translate(matrix514, matrix515, 0.0F);
      matrices.scale(1.0F / this.module148, 1.0F / this.module148, 0.0F);
      this.tessellator = Tessellator.getInstance();
      Matrix4f matrix4f2 = new Matrix4f(matrices.peek().getPositionMatrix());
      char[] matrix519 = str.toCharArray();
      float glyph95 = 0.0F;
      float glyph96 = 0.0F;
      int matrix520 = 0;
      synchronized (this.map) {
         for (int index248 = 0; index248 < matrix519.length; index248++) {
            char glyph97 = matrix519[index248];
            if (glyph97 == 167) {
               if (++index248 >= matrix519.length) {
                  break;
               }

               glyph97 = matrix519[index248];
               if (glyph97 == 'r') {
                  glyph92 = matrix516;
                  glyph93 = matrix517;
                  glyph94 = matrix518;
               } else {
                  int glyph98 = this.computeColor20(glyph97);
                  glyph92 = (glyph98 >> 16 & 0xFF) / 255.0F;
                  glyph93 = (glyph98 >> 8 & 0xFF) / 255.0F;
                  glyph94 = (glyph98 & 0xFF) / 255.0F;
               }
            } else if (glyph97 == '\n') {
               glyph96 += this.getGlyph(str.substring(matrix520, index248)) * this.module148;
               glyph95 = 0.0F;
               matrix520 = index248 + 1;
            } else {
               TextureWidthTextureHeight textureWidthTextureHeight = this.computeGlyph2(glyph97);
               if (textureWidthTextureHeight != null) {
                  if (textureWidthTextureHeight.value() != ' ') {
                     Identifier id = textureWidthTextureHeight.owner().getGlyph3();
                     GlyphMatrix4f glyphMatrix4f = new GlyphMatrix4f(glyph95, glyph96, glyph92, glyph93, glyph94, textureWidthTextureHeight, matrix4f2, glyph91, disableNormalMode);
                     ((ObjectList)this.map.computeIfAbsent(id, glyph99 -> createColor24((Identifier)glyph99))).add(glyphMatrix4f);
                  }

                  glyph95 += textureWidthTextureHeight.width();
               }
            }
         }

         if (!isMatrix10) {
            this.setModule();
         }
      }

      matrices.pop();
   }

   public void setModule() {
      if (this.nextIsGlyph) {
         if (!this.map.isEmpty()) {
            me.g255.arc.client.module.client.Font module340 = me.g255.arc.client.module.client.Font.createSetting116();
            float module341 = module340.getOffset3();
            float module342 = module340.getOffset2();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            RenderSystem.texParameter(3553, 10241, 9729);
            RenderSystem.texParameter(3553, 10240, 9729);
            RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
            Iterator module343 = this.map.entrySet().iterator();

            label44:
            while (true) {
               Entry entry;
               while (true) {
                  if (!module343.hasNext()) {
                     RenderSystem.disableBlend();
                     break label44;
                  }

                  entry = (Entry)module343.next();
                  byte shader71 = 0;
                  Entry shader72 = entry;

                  try {
                     RenderSystem.setShaderTexture(shader71, (Identifier)shader72.getKey());
                     break;
                  } catch (Exception exception2) {
                  }
               }

               VertexFormat vertexFormat = VertexFormats.POSITION_TEXTURE_COLOR;
               DrawMode drawMode = DrawMode.QUADS;
               BufferBuilder bufferBuilder = this.tessellator.begin(drawMode, vertexFormat);
               ObjectListIterator objectListIterator = ((ObjectList)entry.getValue()).iterator();

               while (((Iterator)objectListIterator).hasNext()) {
                  GlyphMatrix4f glyphMatrix4f = (GlyphMatrix4f)((Iterator)objectListIterator).next();
                  float glyph100 = glyphMatrix4f.x();
                  float glyph101 = glyphMatrix4f.y();
                  float glyph102 = glyphMatrix4f.red();
                  float glyph103 = glyphMatrix4f.green();
                  float glyph104 = glyphMatrix4f.blue();
                  TextureWidthTextureHeight textureWidthTextureHeight = glyphMatrix4f.glyph();
                  IdentifierNativeImageBackedTextureManager identifierNativeImageBackedTextureManager = textureWidthTextureHeight.owner();
                  float glyph105 = textureWidthTextureHeight.width();
                  float glyph106 = textureWidthTextureHeight.height();
                  float glyph107 = identifierNativeImageBackedTextureManager.computeValue12();
                  float glyph108 = identifierNativeImageBackedTextureManager.createValue72();
                  float glyph109 = textureWidthTextureHeight.textureWidth() / glyph107;
                  float glyph110 = textureWidthTextureHeight.textureHeight() / glyph108;
                  float glyph111 = (textureWidthTextureHeight.textureWidth() + glyph105) / glyph107;
                  float glyph112 = (textureWidthTextureHeight.textureHeight() + glyph106) / glyph108;
                  if (glyphMatrix4f.getMode() == DisableNormalMode.NORMAL) {
                     renderMatrix22(
                        bufferBuilder,
                        glyphMatrix4f.matrix4f(),
                        glyph100 + module342,
                        glyph101 + module342,
                        glyph105,
                        glyph106,
                        glyph109,
                        glyph110,
                        glyph111,
                        glyph112,
                        glyph102 * module341,
                        glyph103 * module341,
                        glyph104 * module341,
                        glyphMatrix4f.alpha()
                     );
                  } else if (glyphMatrix4f.getMode() == DisableNormalMode.OUTLINE) {
                     renderMatrix22(
                        bufferBuilder,
                        glyphMatrix4f.matrix4f(),
                        glyph100 + module342,
                        glyph101 + module342,
                        glyph105,
                        glyph106,
                        glyph109,
                        glyph110,
                        glyph111,
                        glyph112,
                        glyph102 * module341,
                        glyph103 * module341,
                        glyph104 * module341,
                        glyphMatrix4f.alpha()
                     );
                     renderMatrix22(
                        bufferBuilder,
                        glyphMatrix4f.matrix4f(),
                        glyph100 - module342,
                        glyph101 - module342,
                        glyph105,
                        glyph106,
                        glyph109,
                        glyph110,
                        glyph111,
                        glyph112,
                        glyph102 * module341,
                        glyph103 * module341,
                        glyph104 * module341,
                        glyphMatrix4f.alpha()
                     );
                     renderMatrix22(
                        bufferBuilder,
                        glyphMatrix4f.matrix4f(),
                        glyph100 - module342,
                        glyph101 + module342,
                        glyph105,
                        glyph106,
                        glyph109,
                        glyph110,
                        glyph111,
                        glyph112,
                        glyph102 * module341,
                        glyph103 * module341,
                        glyph104 * module341,
                        glyphMatrix4f.alpha()
                     );
                     renderMatrix22(
                        bufferBuilder,
                        glyphMatrix4f.matrix4f(),
                        glyph100 + module342,
                        glyph101 - module342,
                        glyph105,
                        glyph106,
                        glyph109,
                        glyph110,
                        glyph111,
                        glyph112,
                        glyph102 * module341,
                        glyph103 * module341,
                        glyph104 * module341,
                        glyphMatrix4f.alpha()
                     );
                  }

                  renderMatrix22(bufferBuilder, glyphMatrix4f.matrix4f(), glyph100, glyph101, glyph105, glyph106, glyph109, glyph110, glyph111, glyph112, glyph102, glyph103, glyph104, glyphMatrix4f.alpha());
               }

               BuiltBuffer builtBuffer = bufferBuilder.endNullable();
               if (builtBuffer != null) {
                  BufferRenderer.drawWithGlobalProgram(builtBuffer);
               }
            }
         }

         this.tessellator = null;
         this.nextIsGlyph = false;
         this.map.clear();
      }
   }

   private static void renderMatrix22(
      BufferBuilder bufferBuilder,
      Matrix4f matrix4f2,
      float matrix521,
      float matrix522,
      float matrix523,
      float matrix524,
      float matrix525,
      float matrix526,
      float matrix527,
      float matrix528,
      float matrix529,
      float matrix530,
      float matrix531,
      float matrix532
   ) {
      float matrix533 = matrix522 + matrix524;
      bufferBuilder.vertex(matrix4f2, matrix521, matrix533, 0.0F).color(matrix529, matrix530, matrix531, matrix532).texture(matrix525, matrix528);
      float matrix534 = matrix521 + matrix523;
      float matrix535 = matrix522 + matrix524;
      float matrix536 = matrix534;
      bufferBuilder.vertex(matrix4f2, matrix536, matrix535, 0.0F).color(matrix529, matrix530, matrix531, matrix532).texture(matrix527, matrix528);
      float matrix537 = matrix521 + matrix523;
      bufferBuilder.vertex(matrix4f2, matrix537, matrix522, 0.0F).color(matrix529, matrix530, matrix531, matrix532).texture(matrix527, matrix526);
      bufferBuilder.vertex(matrix4f2, matrix521, matrix522, 0.0F).color(matrix529, matrix530, matrix531, matrix532).texture(matrix525, matrix526);
   }

   public float createMatrix7(String str) {
      float glyph113 = 0.0F;
      float matrix538 = 0.0F;

      for (int index249 = 0; index249 < str.length(); index249++) {
         int matrix539 = index249;
         char glyph114 = str.charAt(matrix539);
         if (glyph114 == 167) {
            if (++index249 >= str.length()) {
               break;
            }

            str.charAt(index249);
         } else if (glyph114 == '\n') {
            matrix538 = Math.max(glyph113, matrix538);
            glyph113 = 0.0F;
         } else {
            TextureWidthTextureHeight textureWidthTextureHeight = this.computeGlyph2(glyph114);
            if (textureWidthTextureHeight != null) {
               glyph113 += (float)textureWidthTextureHeight.width() / this.module148;
            }
         }
      }

      return Math.max(glyph113, matrix538);
   }

   public float getGlyph(String str) {
      if (str.isEmpty()) {
         TextureWidthTextureHeight textureWidthTextureHeight = this.computeGlyph2(' ');
         return textureWidthTextureHeight != null ? (float)textureWidthTextureHeight.height() / this.module148 : this.module147;
      }

      float glyph115 = 0.0F;
      float glyph116 = 0.0F;
      int glyph117 = 0;
      if (0 < str.length()) {
         label155: {
            char glyph118;
            label154: {
               label163: {
                  glyph118 = str.charAt(0);
                  if (glyph118 == 167) {
                     while (true) {
                        if (++glyph117 >= str.length()) {
                           return 0.0F + 0.0F;
                        }

                        str.charAt(glyph117);
                        if (++glyph117 >= str.length()) {
                           return 0.0F + 0.0F;
                        }

                        glyph118 = str.charAt(glyph117);
                        if (glyph118 != 167) {
                           if (glyph118 != '\n') {
                              break label154;
                           }
                           break;
                        }
                     }
                  } else {
                     if (glyph118 != '\n') {
                        break label154;
                     }

                     if (0.0F != 0.0F) {
                        break label163;
                     }
                  }

                  TextureWidthTextureHeight textureWidthTextureHeight2 = this.computeGlyph2(' ');
                  glyph115 = textureWidthTextureHeight2 != null ? (float)textureWidthTextureHeight2.height() / this.module148 : this.module147;
               }

               label140:
               while (true) {
                  glyph116 += glyph115;

                  while (++glyph117 < str.length()) {
                     glyph118 = str.charAt(glyph117);
                     if (glyph118 == 167) {
                        if (++glyph117 >= str.length()) {
                           return 0.0F + glyph116;
                        }

                        str.charAt(glyph117);
                     } else {
                        if (glyph118 == '\n') {
                           TextureWidthTextureHeight textureWidthTextureHeight3 = this.computeGlyph2(' ');
                           glyph115 = textureWidthTextureHeight3 != null ? (float)textureWidthTextureHeight3.height() / this.module148 : this.module147;
                           continue label140;
                        }

                        TextureWidthTextureHeight textureWidthTextureHeight4 = this.computeGlyph2(glyph118);
                        if (textureWidthTextureHeight4 != null) {
                           glyph115 = Math.max((float)textureWidthTextureHeight4.height() / this.module148, 0.0F);
                           break label155;
                        }
                     }
                  }

                  return 0.0F + glyph116;
               }
            }

            TextureWidthTextureHeight textureWidthTextureHeight5 = this.computeGlyph2(glyph118);
            if (textureWidthTextureHeight5 != null) {
               glyph115 = Math.max((float)textureWidthTextureHeight5.height() / this.module148, 0.0F);
            }
         }

         label118:
         while (++glyph117 < str.length()) {
            char glyph119 = str.charAt(glyph117);
            if (glyph119 != 167) {
               if (glyph119 != '\n') {
                  TextureWidthTextureHeight textureWidthTextureHeight6 = this.computeGlyph2(glyph119);
                  if (textureWidthTextureHeight6 != null) {
                     glyph115 = Math.max((float)textureWidthTextureHeight6.height() / this.module148, glyph115);
                  }
               } else {
                  if (glyph115 == 0.0F) {
                     TextureWidthTextureHeight textureWidthTextureHeight7 = this.computeGlyph2(' ');
                     glyph115 = textureWidthTextureHeight7 != null ? (float)textureWidthTextureHeight7.height() / this.module148 : this.module147;
                  }

                  label111:
                  while (true) {
                     glyph116 += glyph115;

                     while (++glyph117 < str.length()) {
                        glyph119 = str.charAt(glyph117);
                        if (glyph119 == 167) {
                           if (++glyph117 >= str.length()) {
                              return 0.0F + glyph116;
                           }

                           str.charAt(glyph117);
                        } else {
                           if (glyph119 == '\n') {
                              TextureWidthTextureHeight textureWidthTextureHeight8 = this.computeGlyph2(' ');
                              glyph115 = textureWidthTextureHeight8 != null ? (float)textureWidthTextureHeight8.height() / this.module148 : this.module147;
                              continue label111;
                           }

                           TextureWidthTextureHeight textureWidthTextureHeight9 = this.computeGlyph2(glyph119);
                           if (textureWidthTextureHeight9 != null) {
                              glyph115 = Math.max((float)textureWidthTextureHeight9.height() / this.module148, 0.0F);
                              continue label118;
                           }
                        }
                     }

                     return 0.0F + glyph116;
                  }
               }
            } else {
               if (++glyph117 < str.length()) {
                  str.charAt(glyph117);
                  continue;
               }
               break;
            }
         }

         return glyph115 + glyph116;
      } else {
         return 0.0F + 0.0F;
      }
   }

   public float computeGlyph() {
      return this.module147;
   }

   private TextureWidthTextureHeight computeGlyph2(char glyph120) {
      TextureWidthTextureHeight textureWidthTextureHeight = (TextureWidthTextureHeight)this.char2ObjectOpenHashMap.get(glyph120);
      if (textureWidthTextureHeight != null) {
         return textureWidthTextureHeight;
      }

      TextureWidthTextureHeight textureWidthTextureHeight2 = this.getGlyph2(glyph120);
      if (textureWidthTextureHeight2 != null) {
         this.char2ObjectOpenHashMap.put(glyph120, textureWidthTextureHeight2);
      }

      return textureWidthTextureHeight2;
   }

   private TextureWidthTextureHeight getGlyph2(char glyph121) {
      ObjectListIterator objectListIterator = this.objectList.iterator();

      while (((Iterator)objectListIterator).hasNext()) {
         IdentifierNativeImageBackedTextureManager identifierNativeImageBackedTextureManager = (IdentifierNativeImageBackedTextureManager)((Iterator)objectListIterator).next();
         if (identifierNativeImageBackedTextureManager.isTexture2(glyph121)) {
            return identifierNativeImageBackedTextureManager.computeGlyph4(glyph121);
         }
      }

      // 字形图集按 256 字符一块构建（每块都要对 256 个字跑一遍 AWT getStringBounds + drawString）；
      // 中文第一次出现时会卡好几秒，这里把块缩小到 32 字，首次构建成本约降为 1/8。
      int module344 = glyph121 / 32 * 32;
      me.g255.arc.client.module.client.Font module345 = me.g255.arc.client.module.client.Font.createSetting116();
      IdentifierNativeImageBackedTextureManager identifierNativeImageBackedTextureManager2 = new IdentifierNativeImageBackedTextureManager(
         (char)module344, (char)(module344 + 32), this.module149, this.computeColor19(), module345.isSetting44(), module345.isSetting45()
      );
      this.objectList.add(identifierNativeImageBackedTextureManager2);
      return identifierNativeImageBackedTextureManager2.computeGlyph4(glyph121);
   }

   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   @Override
   public void close() {
      FontRenderer glyph122 = this;

      try {
         ObjectListIterator objectListIterator = glyph122.objectList.iterator();

         while (((Iterator)objectListIterator).hasNext()) {
            ((IdentifierNativeImageBackedTextureManager)((Iterator)objectListIterator).next()).computeGlyph5();
         }
      } catch (Exception exception2) {
         exception2.printStackTrace();
         return;
      }

      glyph122 = this;

      try {
         glyph122.objectList.clear();
         this.char2ObjectOpenHashMap.clear();
      } catch (Exception exception3) {
         exception3.printStackTrace();
      }
   }

   public Identifier computeColor19() {
      String str = "font/storage/" + RandomHexUtils.createIndex8(32);
      return Identifier.of("arc", str);
   }

   private int computeColor20(char color641) {
      return switch (color641) {
         case '0' -> Color.BLACK.getRGB();
         case '1' -> -16777046;
         case '2' -> -16733696;
         case '3' -> -16733526;
         case '4' -> -5636096;
         case '5' -> -5635926;
         case '6' -> -22016;
         case '7' -> -5592406;
         case '8' -> -11184811;
         case '9' -> -11184641;
         default -> -1;
         case 'a' -> -11141291;
         case 'b' -> -11141121;
         case 'c' -> -43691;
         case 'd' -> -43521;
         case 'e' -> -171;
         case 'f' -> -1;
         case 'g' -> ColorHelper.createFriend4().computeSetting35();
         case 's' -> ColorHelper3.getInstance().createSetting90();
      };
   }

   static ObjectList createColor24(Identifier id) {
      return new ObjectArrayList();
   }
}
