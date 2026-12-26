package me.g255.arc.client.manager;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.function.Function;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.RenderLayer.MultiPhaseParameters;
import net.minecraft.client.render.RenderLayer.MultiPhase;
import net.minecraft.client.render.RenderLayer.OutlineMode;
import net.minecraft.client.render.RenderLayer.MultiPhaseParameters.Builder;
import net.minecraft.client.render.RenderPhase.Cull;
import net.minecraft.client.render.RenderPhase.DepthTest;
import net.minecraft.client.render.RenderPhase.ShaderProgram;
import net.minecraft.client.render.RenderPhase.Target;
import net.minecraft.client.render.RenderPhase.TextureBase;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;
import me.g255.arc.client.Mc;
import me.g255.arc.client.mixin.RenderLayerMultiPhaseMixin;
import me.g255.arc.client.mixin.RenderLayerMultiPhaseParametersMixin;
import me.g255.arc.client.model.render.RenderHandler2;
import me.g255.arc.client.render.FramebufferFramebuffer3;
import me.g255.arc.client.render.RenderLayerTextureBaseManager;
import me.g255.arc.client.satin.ManagedShaderEffect;
import me.g255.arc.client.satin.ShaderEffectManager;

public class FramebufferBuilderHelper {
   private final OutlineVertexConsumerProvider outlineVertexConsumerProvider = new OutlineVertexConsumerProvider(
      VertexConsumerProvider.immediate(new BufferAllocator(256))
   );
   private final Function function;
   private final Target target;
   private final ManagedShaderEffect managedShaderEffect;
   private final ManagedShaderEffect managedShaderEffect2;
   private final ManagedShaderEffect managedShaderEffect3;
   private final FramebufferFramebuffer3 framebufferFramebuffer3 = new FramebufferFramebuffer3();

   public FramebufferBuilderHelper() {
      this.managedShaderEffect2 = ShaderEffectManager.getInstance().manage(Identifier.of("arc", "shaders/post/menu.json"));
      this.managedShaderEffect = ShaderEffectManager.getInstance().manage(Identifier.of("arc", "shaders/post/outline.json"));
      this.managedShaderEffect3 = ShaderEffectManager.getInstance().manage(Identifier.of("arc", "shaders/post/blur.json"));
      this.target = new Target("shader_target", FramebufferBuilderHelper::createShader17, FramebufferBuilderHelper::createTarget9);
      final FramebufferBuilderHelper framebufferBuilderHelper = this;
      this.function = this.createShader15(new Function() {
         @Override
         public Object apply(Object shader26) {
            return framebufferBuilderHelper.createShader16((TextureBase)shader26);
         }
      });
   }

   public void createShader14(ManagedShaderEffect managedShaderEffect4, Runnable runnable, Runnable runnable2) {
      Framebuffer framebuffer = Mc.client.getFramebuffer();
      RenderSystem.assertOnRenderThreadOrInit();
      if (this.framebufferFramebuffer3.textureWidth != framebuffer.textureWidth || this.framebufferFramebuffer3.textureHeight != framebuffer.textureHeight) {
         int shader27 = framebuffer.textureHeight;
         int shader28 = framebuffer.textureWidth;
         this.framebufferFramebuffer3.resize(shader28, shader27, false);
      }

      GlStateManager._glBindFramebuffer(36009, this.framebufferFramebuffer3.fbo);
      this.framebufferFramebuffer3.beginWrite(false);
      runnable2.run();
      this.framebufferFramebuffer3.endWrite();
      GlStateManager._glBindFramebuffer(36009, framebuffer.fbo);
      framebuffer.beginWrite(false);
      PostEffectProcessor postEffectProcessor = managedShaderEffect4.getShaderEffect();
      if (postEffectProcessor != null) {
         ((RenderHandler2)postEffectProcessor).createFramebuffer("bufIn", this.framebufferFramebuffer3);
         Framebuffer framebuffer2 = postEffectProcessor.getSecondaryTarget("bufOut");
         runnable.run();
         this.framebufferFramebuffer3.clear(false);
         framebuffer.beginWrite(false);
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA, SrcFactor.ZERO, DstFactor.ONE);
         RenderSystem.backupProjectionMatrix();
         int shader29 = framebuffer2.textureHeight;
         int framebuffer25 = framebuffer2.textureWidth;
         framebuffer2.draw(framebuffer25, shader29, false);
         RenderSystem.restoreProjectionMatrix();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
      }
   }

   public OutlineVertexConsumerProvider getOutlineVertexConsumerProvider() {
      return this.outlineVertexConsumerProvider;
   }

   public VertexConsumerProvider createFramebuffer3(VertexConsumerProvider vertexConsumerProvider, Color color) {
      final Color framebuffer26 = color;
      final VertexConsumerProvider vertexConsumerProvider2 = vertexConsumerProvider;
      final FramebufferBuilderHelper framebufferBuilderHelper = this;
      return new VertexConsumerProvider() {
         public VertexConsumer getBuffer(RenderLayer vertexConsumerProvider) {
            return framebufferBuilderHelper.computeShader5(vertexConsumerProvider2, framebuffer26, vertexConsumerProvider);
         }
      };
   }

   private Function createShader15(Function function2) {
      return new RenderLayerTextureBaseManager(function2);
   }

   public ManagedShaderEffect getManagedShaderEffect() {
      return this.managedShaderEffect;
   }

   public ManagedShaderEffect getManagedShaderEffect2() {
      return this.managedShaderEffect2;
   }

   public ManagedShaderEffect getManagedShaderEffect3() {
      return this.managedShaderEffect3;
   }

   VertexConsumer computeShader5(VertexConsumerProvider vertexConsumerProvider, Color color, RenderLayer renderLayer) {
      VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(renderLayer);
      if (renderLayer instanceof MultiPhase
         && ((RenderLayerMultiPhaseParametersMixin)(Object)((RenderLayerMultiPhaseMixin)(Object)renderLayer).hookGetPhases()).hookGetOutlineMode() != OutlineMode.NONE) {
         this.outlineVertexConsumerProvider.setColor(color.getRed(), color.getGreen(), color.getBlue(), 255);
         MultiPhaseParameters multiPhaseParameters = ((RenderLayerMultiPhaseMixin)(Object)renderLayer).hookGetPhases();
         TextureBase textureBase = ((RenderLayerMultiPhaseParametersMixin)(Object)multiPhaseParameters).hookGetTexture();
         RenderLayer renderLayer2 = (RenderLayer)this.function.apply(textureBase);
         return this.outlineVertexConsumerProvider.getBuffer(renderLayer2);
      }

      return vertexConsumer;
   }

   RenderLayer createShader16(TextureBase textureBase) {
      VertexFormat shader30 = VertexFormats.POSITION_TEXTURE_COLOR;
      DrawMode shader31 = DrawMode.QUADS;
      Builder shader32 = MultiPhaseParameters.builder();
      ShaderProgram shaderProgram = RenderPhase.OUTLINE_PROGRAM;
      shader32 = shader32.program(shaderProgram);
      Cull shader33 = RenderPhase.DISABLE_CULLING;
      shader32 = shader32.cull(shader33).texture(textureBase);
      DepthTest depthTest2 = RenderPhase.ALWAYS_DEPTH_TEST;
      shader32 = shader32.depthTest(depthTest2);
      Target target2 = this.target;
      shader32 = shader32.target(target2);
      OutlineMode outlineMode = OutlineMode.IS_OUTLINE;
      MultiPhaseParameters multiPhaseParameters = shader32.build(outlineMode);
      DrawMode drawMode = shader31;
      VertexFormat vertexFormat = shader30;
      return RenderLayer.of("arc_overlay", vertexFormat, drawMode, 1536, multiPhaseParameters);
   }

   private static void createTarget9() {
   }

   private static void createShader17() {
   }
}
