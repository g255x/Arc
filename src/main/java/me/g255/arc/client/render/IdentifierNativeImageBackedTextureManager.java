package me.g255.arc.client.render;

import it.unimi.dsi.fastutil.chars.Char2ObjectArrayMap;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.RenderingHints.Key;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.WritableRaster;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;
import org.lwjgl.system.MemoryUtil;
import me.g255.arc.client.Mc;
import me.g255.arc.client.mixin.NativeImageMixin;
import me.g255.arc.client.model.render.TextureWidthTextureHeight;

public class IdentifierNativeImageBackedTextureManager {
   private final char currentGlyph;
   private final char lastGlyph;
   private final Font tempGlyph;
   private final Identifier id;
   private final int firstGlyph;
   private final Char2ObjectArrayMap char2ObjectArrayMap = new Char2ObjectArrayMap();
   private final boolean targetIsGlyph;
   private final boolean prevIsGlyph;
   private int firstTexture;
   private int tempTexture;
   private boolean firstIsTexture;
   private static final String lastTexture = "Unknown data buffer type: ";

   public IdentifierNativeImageBackedTextureManager(char glyph123, char glyph124, Font glyph125, Identifier glyph126, boolean oldIsGlyph, boolean isGlyph2) {
      this.currentGlyph = glyph123;
      this.lastGlyph = glyph124;
      this.tempGlyph = glyph125;
      this.id = glyph126;
      this.firstGlyph = 5;
      this.targetIsGlyph = oldIsGlyph;
      this.prevIsGlyph = isGlyph2;
   }

   public TextureWidthTextureHeight computeGlyph4(char glyph127) {
      if (!this.firstIsTexture) {
         this.createTexture4();
      }

      return (TextureWidthTextureHeight)this.char2ObjectArrayMap.get(glyph127);
   }

   public void computeGlyph5() {
      TextureManager glyph128 = Mc.client.getTextureManager();
      Identifier glyph129 = this.id;
      glyph128.destroyTexture(glyph129);
      this.char2ObjectArrayMap.clear();
      this.firstIsTexture = false;
   }

   public boolean isTexture2(char texture32) {
      return texture32 >= this.currentGlyph && texture32 < this.lastGlyph;
   }

   public void createTexture4() {
      if (!this.firstIsTexture) {
         ArrayList arrayList = new ArrayList();
         int value144 = this.lastGlyph - this.currentGlyph - 1;
         int value145 = (int)(Math.ceil(Math.sqrt(value144)) * 1.5);
         int value146 = 0;
         int value147 = 0;
         int value148 = 0;
         int value149 = 0;
         int glyph130 = 0;
         int glyph131 = 0;
         int value150 = 0;
         FontRenderContext fontRenderContext = new FontRenderContext(new AffineTransform(), this.targetIsGlyph, this.prevIsGlyph);

         while (value146 <= value144) {
            char glyph132 = (char)(this.currentGlyph + value146);
            Font value151 = this.tempGlyph;
            String str = String.valueOf(glyph132);
            Rectangle2D rectangle2D = value151.getStringBounds(str, fontRenderContext);
            int glyph133 = (int)Math.ceil(rectangle2D.getWidth());
            int glyph134 = (int)Math.ceil(rectangle2D.getHeight());
            value146++;
            value148 = Math.max(value148, glyph130 + glyph133);
            value149 = Math.max(value149, glyph131 + glyph134);
            if (value147 >= value145) {
               glyph130 = 0;
               glyph131 += value150 + this.firstGlyph;
               value147 = 0;
               value150 = 0;
            }

            value150 = Math.max(value150, glyph134);
            TextureWidthTextureHeight textureWidthTextureHeight = new TextureWidthTextureHeight(glyph130, glyph131, glyph133, glyph134, glyph132, this);
            arrayList.add(textureWidthTextureHeight);
            glyph130 += glyph133 + this.firstGlyph;
            value147++;
         }

         BufferedImage bufferedImage = new BufferedImage(Math.max(value148 + this.firstGlyph, 1), Math.max(value149 + this.firstGlyph, 1), 2);
         this.firstTexture = bufferedImage.getWidth();
         this.tempTexture = bufferedImage.getHeight();
         Graphics2D graphics2D = bufferedImage.createGraphics();
         Color color = new Color(255, 255, 255, 0);
         graphics2D.setColor(color);
         int color642 = this.tempTexture;
         int color643 = this.firstTexture;
         graphics2D.fillRect(0, 0, color643, color642);
         Color color644 = Color.WHITE;
         graphics2D.setColor(color644);
         Object color645 = this.prevIsGlyph ? RenderingHints.VALUE_FRACTIONALMETRICS_ON : RenderingHints.VALUE_FRACTIONALMETRICS_OFF;
         Key key = RenderingHints.KEY_FRACTIONALMETRICS;
         graphics2D.setRenderingHint(key, color645);
         Object glyph135 = this.targetIsGlyph ? RenderingHints.VALUE_ANTIALIAS_ON : RenderingHints.VALUE_ANTIALIAS_OFF;
         Key glyph136 = RenderingHints.KEY_ANTIALIASING;
         graphics2D.setRenderingHint(glyph136, glyph135);
         Object glyph137 = this.targetIsGlyph ? RenderingHints.VALUE_TEXT_ANTIALIAS_ON : RenderingHints.VALUE_TEXT_ANTIALIAS_OFF;
         Key glyph138 = RenderingHints.KEY_TEXT_ANTIALIASING;
         graphics2D.setRenderingHint(glyph138, glyph137);
         Iterator glyph139 = arrayList.iterator();

         while (glyph139.hasNext()) {
            TextureWidthTextureHeight textureWidthTextureHeight2 = (TextureWidthTextureHeight)glyph139.next();
            Font glyph140 = this.tempGlyph;
            graphics2D.setFont(glyph140);
            FontMetrics fontMetrics = graphics2D.getFontMetrics();
            String glyph141 = String.valueOf(textureWidthTextureHeight2.value());
            int glyph142 = textureWidthTextureHeight2.textureHeight() + fontMetrics.getAscent();
            int glyph143 = textureWidthTextureHeight2.textureWidth();
            String glyph144 = glyph141;
            graphics2D.drawString(glyph144, glyph143, glyph142);
            this.char2ObjectArrayMap.put(textureWidthTextureHeight2.value(), textureWidthTextureHeight2);
         }

         this.createColor55(this.id, bufferedImage);
         this.firstIsTexture = true;
      }
   }

   public Identifier getGlyph3() {
      return this.id;
   }

   public int computeValue12() {
      return this.firstTexture;
   }

   public int createValue72() {
      return this.tempTexture;
   }

   public void createColor55(Identifier texture33, BufferedImage bufferedImage) {
      try {
         int width = bufferedImage.getWidth();
         int height = bufferedImage.getHeight();
         NativeImage nativeImage = new NativeImage(NativeImage.Format.RGBA, width, height, false);
         long pointer = ((NativeImageMixin)(Object)nativeImage).hookGetPointer();
         IntBuffer intBuffer = MemoryUtil.memIntBuffer(pointer, nativeImage.getWidth() * nativeImage.getHeight());
         WritableRaster raster = bufferedImage.getRaster();
         ColorModel colorModel = bufferedImage.getColorModel();
         int bands = raster.getNumBands();
         int dataType = raster.getDataBuffer().getDataType();
         Object pixel = switch (dataType) {
            case 0 -> new byte[bands];
            case 1 -> new short[bands];
            case 3 -> new int[bands];
            case 4 -> new float[bands];
            case 5 -> new double[bands];
            default -> throw new IllegalArgumentException("Unknown data buffer type: " + dataType);
         };

         for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
               raster.getDataElements(x, y, pixel);
               int alpha = colorModel.getAlpha(pixel);
               int red = colorModel.getRed(pixel);
               int green = colorModel.getGreen(pixel);
               int blue = colorModel.getBlue(pixel);
               intBuffer.put(alpha << 24 | blue << 16 | green << 8 | red);
            }
         }

         NativeImageBackedTexture texture = new NativeImageBackedTexture(nativeImage);
         texture.upload();
         texture.setFilter(true, true);
         if (RenderSystem.isOnRenderThread()) {
            Mc.client.getTextureManager().registerTexture(texture33, (AbstractTexture)texture);
         } else {
            RenderSystem.recordRenderCall(() -> computeTexture8(texture33, texture));
         }
      } catch (Throwable currentException) {
         currentException.printStackTrace();
      }
   }

   static void computeTexture8(Identifier texture34, NativeImageBackedTexture nativeImageBackedTexture) {
      Mc.client.getTextureManager().registerTexture(texture34, (AbstractTexture)nativeImageBackedTexture);
   }
}
