package me.g255.arc.client.model.render;

import org.joml.Matrix4f;

public record GlyphMatrix4f(float x, float y, float red, float green, float blue, TextureWidthTextureHeight glyph, Matrix4f matrix4f, float alpha, DisableNormalMode mode) {
   public static boolean otherIsGlyph;

   public DisableNormalMode getMode() {
      return this.mode;
   }
}
