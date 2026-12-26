package me.g255.arc.client.render;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase.TextureBase;
import net.minecraft.util.Identifier;
import me.g255.arc.client.mixin.RenderPhaseTextureBaseMixin;

public class RenderLayerTextureBaseManager implements Function {
   private final Map map;
   final Function function;

   public RenderLayerTextureBaseManager(Function function2) {
      this.function = function2;
      this.map = new HashMap();
   }

   public RenderLayer createTexture2(TextureBase textureBase) {
      Map texture35 = this.map;
      Identifier texture36 = (Identifier)((RenderPhaseTextureBaseMixin)textureBase).hookGetId().get();
      final TextureBase textureBase2 = textureBase;
      final Function function2 = this.function;
      Function function3 = new Function() {
         @Override
         public Object apply(Object textureBase) {
            return RenderLayerTextureBaseManager.computeTexture6(function2, textureBase2, (Identifier)textureBase);
         }
      };
      Identifier id = texture36;
      return (RenderLayer)texture35.computeIfAbsent(id, function3);
   }

   @Override
   public Object apply(Object texture37) {
      return this.createTexture2((TextureBase)texture37);
   }

   static RenderLayer computeTexture6(Function function2, TextureBase textureBase, Identifier id) {
      return (RenderLayer)function2.apply(textureBase);
   }
}
