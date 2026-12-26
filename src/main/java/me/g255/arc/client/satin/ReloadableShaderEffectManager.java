package me.g255.arc.client.satin;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.resource.ResourceFactory;
import net.minecraft.util.Identifier;
import me.g255.arc.client.event.OnResolutionChangedEvent;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public final class ReloadableShaderEffectManager implements ShaderEffectManager {
   public static final ReloadableShaderEffectManager INSTANCE = new ReloadableShaderEffectManager();
   private final Set managedShaders = new ReferenceOpenHashSet();

   public ReloadableShaderEffectManager() {
      EventBusImpl.INSTANCE.computeEvent3(this);
   }

   @EventListener
   public void onOnResolutionChanged(OnResolutionChangedEvent onResolutionChangedEvent) {
      this.onResolutionChanged(onResolutionChangedEvent.getWindow().getFramebufferWidth(), onResolutionChangedEvent.getWindow().getFramebufferHeight());
   }

   @Override
   public ManagedShaderEffect manage(Identifier id) {
      return this.manage(id, new Consumer() {
         @Override
         public void accept(Object id) {
            ReloadableShaderEffectManager.lambda$manage$0((ManagedShaderEffect)id);
         }
      });
   }

   @Override
   public ManagedShaderEffect manage(Identifier id, Consumer consumer) {
      ResettableManagedShaderEffect resettableManagedShaderEffect = new ResettableManagedShaderEffect(id, consumer);
      this.managedShaders.add(resettableManagedShaderEffect);
      return resettableManagedShaderEffect;
   }

   @Override
   public ManagedCoreShader manageCoreShader(Identifier id) {
      return this.manageCoreShader(id, VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL);
   }

   @Override
   public ManagedCoreShader manageCoreShader(Identifier id, VertexFormat vertexFormat) {
      return this.manageCoreShader(id, vertexFormat, new Consumer() {
         @Override
         public void accept(Object id) {
            ReloadableShaderEffectManager.lambda$manageCoreShader$0((ManagedCoreShader)id);
         }
      });
   }

   @Override
   public ManagedCoreShader manageCoreShader(Identifier id, VertexFormat vertexFormat, Consumer consumer) {
      ResettableManagedCoreShader resettableManagedCoreShader = new ResettableManagedCoreShader(id, vertexFormat, consumer);
      this.managedShaders.add(resettableManagedCoreShader);
      return resettableManagedCoreShader;
   }

   public void reload(ResourceFactory resourceFactory) {
      Iterator shader131 = this.managedShaders.iterator();

      while (shader131.hasNext()) {
         ((ResettableManagedShaderBase)shader131.next()).initializeOrLog(resourceFactory);
      }
   }

   public void onResolutionChanged(int shader132, int shader133) {
      this.runShaderSetup(shader132, shader133);
   }

   private void runShaderSetup(int shader134, int shader135) {
      if (!this.managedShaders.isEmpty()) {
         for (ResettableManagedShaderBase resettableManagedShaderBase : (Iterable<ResettableManagedShaderBase>)this.managedShaders) {
            if (resettableManagedShaderBase.isInitialized()) {
               resettableManagedShaderBase.setup(shader134, shader135);
            }
         }
      }
   }

   static void lambda$manageCoreShader$0(ManagedCoreShader managedCoreShader) {
   }

   static void lambda$manage$0(ManagedShaderEffect managedShaderEffect) {
   }
}
