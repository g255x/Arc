package me.g255.arc.client.satin;

import java.util.function.IntSupplier;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.JsonEffectShaderProgram;
import net.minecraft.client.texture.AbstractTexture;
import me.g255.arc.client.satin.uniform.SamplerUniformV2;

public final class ManagedSamplerUniformV2 extends ManagedSamplerUniformBase implements SamplerUniformV2 {
   public ManagedSamplerUniformV2(String str) {
      super(str);
   }

   @Override
   public void set(AbstractTexture abstractTexture) {
      this.set(abstractTexture::getGlId);
   }

   @Override
   public void set(Framebuffer framebuffer) {
      this.set(framebuffer::getColorAttachment);
   }

   @Override
   public void set(int framebuffer65) {
      this.set(() -> framebuffer65);
   }

   @Override
   protected void set(Object shader77) {
      this.set((IntSupplier)shader77);
   }

   @Override
   public void set(IntSupplier intSupplier) {
      SamplerAccess[] samplerAccesss = this.targets;
      if (samplerAccesss.length > 0 && this.cachedValue != intSupplier) {
         int shader78 = samplerAccesss.length;

         for (int index251 = 0; index251 < shader78; index251++) {
            ((JsonEffectShaderProgram)samplerAccesss[index251]).bindSampler(this.name, intSupplier);
         }

         this.cachedValue = intSupplier;
      }
   }
}
