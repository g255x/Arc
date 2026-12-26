package me.g255.arc.client.mixin;

import net.minecraft.client.font.FontStorage;
import net.minecraft.client.font.GlyphRenderer;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(TextRenderer.class)
public interface TextRendererMixin {
   @Accessor("validateAdvance")
   boolean hookGetValidateAdvance();

   @Invoker("getFontStorage")
   FontStorage hookGetFontStorage(Identifier glyph52);

   @Invoker("drawGlyph")
   void hookDrawGlyph(
      GlyphRenderer glyph53,
      boolean tempIsGlyph,
      boolean newIsGlyph,
      float glyph54,
      float glyph55,
      float glyph56,
      Matrix4f glyph57,
      VertexConsumer glyph58,
      float glyph59,
      float glyph60,
      float glyph61,
      float matrix189,
      int matrix190
   );

   @Invoker("drawLayer")
   float hookDrawLayer(
      String matrix191, float matrix192, float matrix193, int matrix194, boolean isMatrix4, Matrix4f matrix195, VertexConsumerProvider matrix196, TextLayerType matrix197, int matrix198, int matrix199
   );
}
