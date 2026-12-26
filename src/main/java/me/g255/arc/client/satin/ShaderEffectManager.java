package me.g255.arc.client.satin;

import java.util.function.Consumer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.util.Identifier;

public interface ShaderEffectManager {
   static ShaderEffectManager getInstance() {
      return ReloadableShaderEffectManager.INSTANCE;
   }

   ManagedShaderEffect manage(Identifier shader163);

   ManagedShaderEffect manage(Identifier shader164, Consumer shader165);

   ManagedCoreShader manageCoreShader(Identifier shader166);

   ManagedCoreShader manageCoreShader(Identifier shader167, VertexFormat shader168);

   ManagedCoreShader manageCoreShader(Identifier shader169, VertexFormat shader170, Consumer shader171);
}
