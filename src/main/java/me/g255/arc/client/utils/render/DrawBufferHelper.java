package me.g255.arc.client.utils.render;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.block.Block;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.StringHelper;
import me.g255.arc.client.Mc;
import me.g255.arc.client.model.player.OffsetItem;
import me.g255.arc.client.render.FontRenderer;

public class DrawBufferHelper extends BufferVertexHelper {
   private final ArrayList arrayList = new ArrayList();
   private final ArrayList newGlyph = new ArrayList();
   private List list;
   private List oldGlyph;
   private boolean currentIsGlyph = true;
   private boolean lastIsGlyph = false;
   private String text = "Search";

   public DrawBufferHelper(List scale29, boolean currentIsScale) {
      this(Mc.client.getWindow().getScaledWidth() / 2.0F - 100.0F, Mc.client.getWindow().getScaledHeight() / 2.0F - 150.0F, scale29, currentIsScale);
   }

   public DrawBufferHelper(float scale30, float scale31, List scale32, boolean lastIsScale) {
      super(scale30, scale31);
      if (lastIsScale) {
         this.oldGlyph = scale32;
      } else {
         this.list = scale32;
      }

      this.setOffset();
      int offset14 = 0;

      for (Iterator offset15 = Registries.BLOCK.iterator(); offset15.hasNext(); offset14++) {
         Block block2 = (Block)offset15.next();
         ArrayList offset16 = this.newGlyph;
         OffsetItem offsetItem = new OffsetItem(offset14, offset14 * 20, block2.asItem(), block2.getTranslationKey());
         offset16.add(offsetItem);
      }

      if (this.oldGlyph == null) {
         for (Iterator offset17 = Registries.ITEM.iterator(); offset17.hasNext(); offset14++) {
            Item offset18 = (Item)offset17.next();
            ArrayList offset19 = this.newGlyph;
            OffsetItem offsetItem2 = new OffsetItem(offset14, offset14 * 20, offset18, offset18.getTranslationKey());
            offset19.add(offsetItem2);
         }
      }
   }

   public static String createOffset3(String str) {
      String offset20 = "";
      if (str != null && !str.isEmpty()) {
         int matrix617 = str.length() - 1;
         offset20 = str.substring(0, matrix617);
      }

      return offset20;
   }

   @Override
   public void setGlyph(DrawContext context, int glyph146, int glyph147) {
      super.setGlyph(context, glyph146, glyph147);
      boolean isGlyph5 = isMatrix2(glyph146, glyph147, this.getWidget10() + this.getAmount15() - 90.0F, this.getAmount14() + 3.0F, 70.0, 10.0);
      MatrixStack glyph148 = context.getMatrices();
      float glyph149 = this.getWidget10() + this.getAmount15() - 90.0F;
      float glyph150 = this.getAmount14() + 3.0F;
      Color glyph151 = isGlyph5 ? new Color(-981236861, true) : new Color(-984131753, true);
      renderMatrix10(glyph148, glyph149, glyph150, 70.0F, 10.0F, glyph151);
      FontLoader.fontRenderer.renderMatrix15(context.getMatrices(), this.text, this.getWidget10() + this.getAmount15() - 86.0F, this.getAmount14() + 5.0F, (new Color(14013909)).getRGB());
      RenderSystem.setShader(GameRenderer::getPositionColorProgram);
      int glyph152 = this.currentIsGlyph ? (new Color(14013909)).getRGB() : Color.GRAY.getRGB();
      int glyph153 = this.currentIsGlyph ? Color.GRAY.getRGB() : (new Color(12434877)).getRGB();
      Tessellator tessellator = Tessellator.getInstance();
      VertexFormat vertexFormat = VertexFormats.POSITION_COLOR;
      DrawMode drawMode = DrawMode.DEBUG_LINE_STRIP;
      BufferBuilder bufferBuilder = tessellator.begin(drawMode, vertexFormat);
      glyph149 = this.getWidget10() + 1.5F;
      float glyph154 = this.getAmount14() + 29.0F;
      float glyph155 = glyph149;
      VertexConsumer vertexConsumer = bufferBuilder.vertex(glyph155, glyph154, 0.0F);
      int color750 = Color.DARK_GRAY.getRGB();
      vertexConsumer.color(color750);
      glyph149 = this.getWidget10() + 8.0F;
      float color751 = this.getAmount14() + 29.0F;
      float color752 = glyph149;
      bufferBuilder.vertex(color752, color751, 0.0F).color(glyph152);
      glyph149 = this.getWidget10() + 8.0F;
      float color753 = this.getAmount14() + 19.0F;
      float color754 = glyph149;
      bufferBuilder.vertex(color754, color753, 0.0F).color(glyph152);
      glyph149 = this.getWidget10() + 48.0F;
      float color755 = this.getAmount14() + 19.0F;
      float color756 = glyph149;
      bufferBuilder.vertex(color756, color755, 0.0F).color(glyph152);
      glyph149 = this.getWidget10() + 54.0F;
      float color757 = this.getAmount14() + 29.0F;
      float color758 = glyph149;
      bufferBuilder.vertex(color758, color757, 0.0F).color(glyph152);
      glyph149 = this.getWidget10() + 52.0F;
      float color759 = this.getAmount14() + 25.0F;
      float color760 = glyph149;
      bufferBuilder.vertex(color760, color759, 0.0F).color(glyph153);
      glyph149 = this.getWidget10() + 52.0F;
      float color761 = this.getAmount14() + 19.0F;
      float color762 = glyph149;
      bufferBuilder.vertex(color762, color761, 0.0F).color(glyph153);
      glyph149 = this.getWidget10() + 92.0F;
      float color763 = this.getAmount14() + 19.0F;
      float color764 = glyph149;
      bufferBuilder.vertex(color764, color763, 0.0F).color(glyph153);
      glyph149 = this.getWidget10() + 100.0F;
      float color765 = this.getAmount14() + 29.0F;
      float glyph156 = glyph149;
      VertexConsumer vertexConsumer2 = bufferBuilder.vertex(glyph156, color765, 0.0F);
      int glyph157 = Color.GRAY.getRGB();
      vertexConsumer2.color(glyph157);
      glyph149 = this.getWidget10() + this.getAmount15() - 1.0F;
      float glyph158 = this.getAmount14() + 29.0F;
      float glyph159 = glyph149;
      VertexConsumer vertexConsumer3 = bufferBuilder.vertex(glyph159, glyph158, 0.0F);
      int glyph160 = Color.DARK_GRAY.getRGB();
      vertexConsumer3.color(glyph160);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      FontLoader.fontRenderer.renderMatrix15(context.getMatrices(), "All", this.getWidget10() + 25.0F, this.getAmount14() + 22.0F, glyph152);
      FontLoader.fontRenderer.renderMatrix15(context.getMatrices(), "Selected", this.getWidget10() + 58.0F, this.getAmount14() + 22.0F, glyph153);
      if (!this.currentIsGlyph && this.arrayList.isEmpty()) {
         FontLoader.fontRenderer
            .renderMatrix15(
               context.getMatrices(),
               "It's empty here yet",
               this.getWidget10() + this.getAmount15() / 2.0F - FontLoader.fontRenderer.createMatrix7("It's empty here yet") / 2.0F,
               this.getAmount14() + this.getAmount16() / 2.0F,
               (new Color(12434877)).getRGB()
            );
      }

      int glyph161 = (int)this.getWidget10();
      int glyph162 = (int)(this.getAmount14() + 30.0F);
      int glyph163 = (int)(this.getWidget10() + this.getAmount15());
      int glyph164 = (int)(this.getAmount14() + this.getAmount16() - 1.0F);
      int glyph165 = glyph163;
      int color766 = glyph162;
      int color767 = glyph161;
      context.enableScissor(color767, color766, glyph165, glyph164);
      Iterator offset21 = (this.currentIsGlyph ? this.newGlyph : this.arrayList).iterator();

      while (offset21.hasNext()) {
         OffsetItem offsetItem = (OffsetItem)offset21.next();
         if (!(offsetItem.offset() + this.getAmount14() + 25.0F + this.getAmount17() > this.getAmount14() + this.getAmount16()) && !(offsetItem.offset() + this.getAmount17() + this.getAmount14() + 10.0F < this.getAmount14())) {
            context.getMatrices().push();
            glyph148 = context.getMatrices();
            glyph149 = this.getWidget10() + 6.0F;
            float glyph166 = offsetItem.offset() + this.getAmount14() + 32.0F + this.getAmount17();
            float glyph167 = glyph149;
            glyph148.translate(glyph167, glyph166, 0.0F);
            ItemStack stack = offsetItem.getItem().getDefaultStack();
            context.drawItem(stack, 0, 0);
            context.getMatrices().pop();
            FontRenderer fontRenderer2 = FontLoader.fontRenderer;
            MatrixStack matrices = context.getMatrices();
            String str = offsetItem.getKey();
            Object[] glyph168 = new Object[0];
            fontRenderer2.renderMatrix15(matrices, I18n.translate(str, glyph168), this.getWidget10() + 26.0F, offsetItem.offset() + this.getAmount14() + 38.0F + this.getAmount17(), (new Color(12434877)).getRGB());
            boolean isGlyph6 = isMatrix2(glyph146, glyph147, this.getWidget10() + this.getAmount15() - 20.0F, offsetItem.offset() + this.getAmount14() + 35.0F + this.getAmount17(), 11.0, 11.0);
            glyph148 = context.getMatrices();
            glyph149 = this.getWidget10() + this.getAmount15() - 20.0F;
            glyph150 = offsetItem.offset() + this.getAmount14() + 35.0F + this.getAmount17();
            glyph151 = isGlyph6 ? new Color(-981828998, true) : new Color(-984131753, true);
            renderMatrix10(glyph148, glyph149, glyph150, 11.0F, 11.0F, glyph151);
            Stream stream2 = this.arrayList.stream();
            final OffsetItem offsetItem2 = offsetItem;
            Predicate predicate = new Predicate() {
               @Override
               public boolean test(Object context) {
                  return DrawBufferHelper.isOffset2(offsetItem2, (OffsetItem)context);
               }
            };
            boolean isColor38 = stream2.anyMatch(predicate);
            if (this.currentIsGlyph && !isColor38) {
               TextRenderer textRenderer2 = Mc.client.textRenderer;
               int offset22 = (int)(this.getWidget10() + this.getAmount15() - 17.0F);
               int offset23 = (int)(offsetItem.offset() + this.getAmount14() + 37.0F + this.getAmount17());
               int offset24 = offset22;
               TextRenderer textRenderer3 = textRenderer2;
               context.drawText(textRenderer3, "+", offset24, offset23, -1, true);
            } else {
               TextRenderer textRenderer4 = Mc.client.textRenderer;
               int offset25 = (int)(this.getWidget10() + this.getAmount15() - 16.5);
               int offset26 = (int)(offsetItem.offset() + this.getAmount14() + 37.5 + this.getAmount17());
               int offset27 = offset25;
               TextRenderer textRenderer5 = textRenderer4;
               context.drawText(textRenderer5, "-", offset27, offset26, -1, true);
            }
         }
      }

      this.getValue48((this.currentIsGlyph ? this.newGlyph : this.arrayList).size() * 20);
      context.disableScissor();
   }

   @Override
   public void computeEvent(double offset28, double offset29) {
      super.computeEvent(offset28, offset29);
      if (isMatrix2(offset28, offset29, this.getWidget10() + 8.0F, this.getAmount14() + 19.0F, 52.0, 19.0)) {
         this.currentIsGlyph = true;
         this.getValue47();
      }

      if (isMatrix2(offset28, offset29, this.getWidget10() + 54.0F, this.getAmount14() + 19.0F, 70.0, 19.0)) {
         this.currentIsGlyph = false;
         this.getValue47();
      }

      if (isMatrix2(offset28, offset29, this.getWidget10() + this.getAmount15() - 90.0F, this.getAmount14() + 3.0F, 70.0, 10.0)) {
         this.lastIsGlyph = true;
         this.text = "";
      }

      Iterator offset30 = Lists.newArrayList(this.currentIsGlyph ? this.newGlyph : this.arrayList).iterator();

      while (offset30.hasNext()) {
         OffsetItem offsetItem = (OffsetItem)offset30.next();
         if (!((int)(offsetItem.offset() + this.getAmount14() + 50.0F) + this.getAmount17() > this.getAmount14() + this.getAmount16())
            && isMatrix2(offset28, offset29, this.getWidget10() + this.getAmount15() - 20.0F, offsetItem.offset() + this.getAmount14() + 35.0F + this.getAmount17(), 10.0, 10.0)) {
            Stream offset31 = this.arrayList.stream();
            final OffsetItem offsetItem2 = offsetItem;
            Predicate predicate = new Predicate() {
               @Override
               public boolean test(Object offset32) {
                  return DrawBufferHelper.isOffset(offsetItem2, (OffsetItem)offset32);
               }
            };
            boolean otherIsOffset = offset31.anyMatch(predicate);
            if (this.currentIsGlyph && !otherIsOffset) {
               if (this.oldGlyph != null) {
                  Item offset33 = offsetItem.getItem();
                  if (offset33 instanceof BlockItem) {
                     List offset34 = this.oldGlyph;
                     Block block2 = ((BlockItem)offset33).getBlock();
                     if (!offset34.contains(block2)) {
                        List offset35 = this.oldGlyph;
                        Block block3 = ((BlockItem)offset33).getBlock();
                        offset35.add(block3);
                        this.setOffset();
                     }
                  }
               } else {
                  List offset36 = this.list;
                  Item offset37 = offsetItem.getItem();
                  if (!offset36.contains(offset37)) {
                     List movement121 = this.list;
                     Item movement122 = offsetItem.getItem();
                     movement121.add(movement122);
                     this.setOffset();
                  }
               }
            } else if (this.oldGlyph != null) {
               Item movement123 = offsetItem.getItem();
               if (movement123 instanceof BlockItem) {
                  List movement124 = this.oldGlyph;
                  Block block4 = ((BlockItem)movement123).getBlock();
                  movement124.remove(block4);
                  this.setOffset();
               }
            } else {
               List movement125 = this.list;
               Item movement126 = offsetItem.getItem();
               movement125.remove(movement126);
               this.setOffset();
            }
         }
      }
   }

   @Override
   public void setWidget(int movement127) {
      if (movement127 != 70 || !InputUtil.isKeyPressed(Mc.client.getWindow().getHandle(), 341) && !InputUtil.isKeyPressed(Mc.client.getWindow().getHandle(), 345)) {
         if (this.lastIsGlyph) {
            switch (movement127) {
               case 32:
                  this.text = this.text + " ";
                  break;
               case 256:
                  this.lastIsGlyph = false;
                  this.text = "Search";
                  this.setOffset2();
                  break;
               case 259:
                  this.text = createOffset3(this.text);
                  this.setOffset2();
                  if (Objects.equals(this.text, "")) {
                     this.lastIsGlyph = false;
                     this.text = "Search";
                  }
            }
         }
      } else {
         this.lastIsGlyph = !this.lastIsGlyph;
      }
   }

   @Override
   public void findItemStack(char itemStack92) {
      if (StringHelper.isValidChar(itemStack92) && this.lastIsGlyph) {
         this.text = this.text + itemStack92;
         this.setOffset2();
      }
   }

   private void setOffset() {
      this.arrayList.clear();
      int offset38 = 0;
      if (this.oldGlyph == null) {
         Iterator offset39 = Registries.ITEM.iterator();

         while (offset39.hasNext()) {
            Item offset40 = (Item)offset39.next();
            if (this.list.contains(offset40)) {
               ArrayList offset41 = this.arrayList;
               OffsetItem offsetItem = new OffsetItem(offset38, offset38 * 20, offset40.asItem(), offset40.getTranslationKey());
               offset41.add(offsetItem);
               offset38++;
            }
         }
      } else {
         Iterator offset42 = Registries.BLOCK.iterator();

         while (offset42.hasNext()) {
            Block block2 = (Block)offset42.next();
            if (this.oldGlyph.contains(block2)) {
               ArrayList offset43 = this.arrayList;
               OffsetItem offsetItem2 = new OffsetItem(offset38, offset38 * 20, block2.asItem(), block2.getTranslationKey());
               offset43.add(offsetItem2);
               offset38++;
            }
         }
      }
   }

   private void setOffset2() {
      this.newGlyph.clear();
      this.getValue47();
      int offset44 = 0;
      if (this.oldGlyph == null) {
         Iterator itemStack93 = Registries.ITEM.iterator();

         while (itemStack93.hasNext()) {
            Item offset45 = (Item)itemStack93.next();
            if (!this.text.equals("Search") && !this.text.isEmpty()) {
               String itemStack94 = offset45.getTranslationKey();
               String str = this.text;
               if (!itemStack94.contains(str)) {
                  itemStack94 = offset45.getName().getString().toLowerCase();
                  String offset46 = this.text.toLowerCase();
                  if (!itemStack94.contains(offset46)) {
                     continue;
                  }
               }
            }

            ArrayList offset47 = this.newGlyph;
            OffsetItem offsetItem = new OffsetItem(offset44, offset44 * 20, offset45, offset45.getTranslationKey());
            offset47.add(offsetItem);
            offset44++;
         }
      } else {
         Iterator offset48 = Registries.BLOCK.iterator();

         while (offset48.hasNext()) {
            Block block2 = (Block)offset48.next();
            if (!this.text.equals("Search") && !this.text.isEmpty()) {
               String offset49 = block2.getTranslationKey();
               String offset50 = this.text;
               if (!offset49.contains(offset50)) {
                  offset49 = block2.getName().getString().toLowerCase();
                  String offset51 = this.text.toLowerCase();
                  if (!offset49.contains(offset51)) {
                     continue;
                  }
               }
            }

            ArrayList offset52 = this.newGlyph;
            OffsetItem offsetItem2 = new OffsetItem(offset44, offset44 * 20, block2.asItem(), block2.getTranslationKey());
            offset52.add(offsetItem2);
            offset44++;
         }
      }
   }

   static boolean isOffset(OffsetItem offsetItem, OffsetItem offsetItem2) {
      return Objects.equals(offsetItem2.getKey(), offsetItem.getKey());
   }

   static boolean isOffset2(OffsetItem offsetItem, OffsetItem offsetItem2) {
      return Objects.equals(offsetItem2.getKey(), offsetItem.getKey());
   }
}
