package me.g255.arc.client.module.render;

import java.awt.Color;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL32C;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.event.OnResolutionChangedEvent;
import me.g255.arc.client.event.render.RenderEvent3;
import me.g255.arc.client.event.render.RenderPreEvent;
import me.g255.arc.client.event.render.RenderWorldEvent;
import me.g255.arc.client.event.render.RenderWorld_2Event;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.player.Freecam;
import me.g255.arc.client.render.BoxRenderer;
import me.g255.arc.client.render.ColorManager;
import me.g255.arc.client.render.FramebufferFramebuffer;
import me.g255.arc.client.render.FramebufferFramebuffer2;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.ChamsFramebufferHelper;
import me.g255.arc.client.utils.render.MatrixModelPartUtils;
import me.g255.arc.client.utils.render.MatrixUtils;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.render.RenderUtils2;
import me.g255.arc.client.utils.render.Vec3dGameRendererHelper;
import me.g255.arc.client.utils.world.BoxEntityUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Chams extends ClientModule {
   public static Chams INSTANCE;
   Setting renderDistance = this.registerSetting(new NumberSetting("RenderDistance", "The shader render range", 0.0F, 256.0F, 512.0F));
   Setting shape = this.registerSetting(new EnumSetting("Shape", "How the shapes are rendered.", ShapeMode.SIDE, ShapeMode.values()));
   Setting side = this.registerSetting(new ColorSetting("Side", "The side color.", createTexture(25)));
   Setting line = this.registerSetting(new ColorSetting("Line", "The line color.", createTexture(127)));
   Setting shine = this.registerSetting(new BooleanSetting("Shine", "Enables model shine", false));
   Setting texture = this.registerSetting(new BooleanSetting("Texture", "Enables entity model textures", true));
   Setting throughWalls = this.registerSetting(new BooleanSetting("ThroughWalls", "Renders chams through walls", true, this::isThroughWallsVisible));
   Setting players = this.registerSetting(new BooleanSetting("Players", "Render chams on other players", true));
   Setting crystal71 = this.registerSetting(new BooleanSetting("Self", "Render chams on the player", true));
   Setting monsters = this.registerSetting(new BooleanSetting("Monsters", "Render chams on monsters", true));
   Setting animals = this.registerSetting(new BooleanSetting("Animals", "Render chams on animals", true));
   Setting crystals = this.registerSetting(new BooleanSetting("Crystals", "Render chams on crystals", true));
   Setting bloom = this.registerSetting(new BooleanSetting("Bloom", "Adds a bloom glow effect to wireframe mode", false));
   Setting bloomShape = this.registerSetting(new EnumSetting("BloomShape", "How the shapes are rendered.", ShapeMode.SIDE, ShapeMode.values(), this::isBloomShapeVisible));
   Setting intensity = this.registerSetting(new NumberSetting("Intensity", "The brightness multiplier of the bloom glow.", 0.1, 1.5, 20.0, this::isIntensityVisible));
   Setting blurLevel = this.registerSetting(new NumberSetting("BlurLevel", "How many blur iterations to apply. Higher = wider glow.", 1, 3, 5, this::isBlurLevelVisible));
   Setting blurOffset = this.registerSetting(new NumberSetting("BlurOffset", "The spread offset of the bloom blur.", 1.0, 4.25, 10.0, this::isBlurOffsetVisible));
   Set set = new HashSet();
   public static boolean isCrystal41;
   private static final int crystal72 = 6;
   private final ChamsFramebufferHelper[] chamsFramebufferHelpers = new ChamsFramebufferHelper[6];
   private ColorManager colorManager;
   private ColorManager colorManager2;
   private ColorManager colorManager3;
   public BoxRenderer boxRenderer;
   private MatrixStack matrices;
   private boolean isSetting85 = false;
   private boolean otherIsMatrix = false;
   private boolean nextIsMatrix = false;
   public static boolean targetIsMatrix;

   public Chams() {
      super("Chams", "Renders entity models through walls", ModuleCategory.RENDER);
      INSTANCE = this;
   }

   @Override
   public void enable() {
      this.set.clear();
   }

   @EventListener(priority = 1)
   public void onRenderWorld(RenderWorldEvent renderWorldEvent) {
      if ((Boolean)this.throughWalls.getValue() && (Boolean)this.texture.getValue()) {
         final RenderWorldEvent renderWorldEvent2 = renderWorldEvent;
         final Chams chams = this;
         FramebufferFramebuffer2.setFramebuffer4(new Runnable() {
            @Override
            public void run() {
               chams.setEvent2(renderWorldEvent2);
            }
         });
      }
   }

   @EventListener
   public void onRenderEvent3(RenderEvent3 renderEvent3) {
      if (!isCrystal41 && !Shaders.isCrystal43 && (Boolean)this.crystals.getValue()) {
         if (!(Boolean)this.texture.getValue() || (Boolean)this.throughWalls.getValue()) {
            renderEvent3.cancel();
         }

         EndCrystalEntity endCrystalEntity2 = renderEvent3.endCrystalEntity;
         this.set.add(endCrystalEntity2);
      }
   }

   @EventListener
   public void onRenderPre(RenderPreEvent renderPreEvent) {
      if (!isCrystal41 && !Shaders.isCrystal43 && this.isDistance2(renderPreEvent.living)) {
         if (!(Boolean)this.texture.getValue() || (Boolean)this.throughWalls.getValue()) {
            renderPreEvent.cancel();
         }

         LivingEntity living2 = renderPreEvent.living;
         this.set.add(living2);
      }
   }

   @EventListener
   public void setEvent(Render3DContext render3DContext) {
      if (this.shape.getValue() != ShapeMode.otherSIDE) {
         BoxRenderer boxRenderer2 = render3DContext.boxRenderer;
         if ((Boolean)this.bloom.getValue() && !this.isFramebuffer()) {
            this.renderMatrix3(render3DContext.matrices);
         }

         if ((Boolean)this.shine.getValue()) {
            boxRenderer2.renderMatrix13(render3DContext.matrices);
            boxRenderer2.createMatrix4();
            Vec3dGameRendererHelper.currentIsMatrix = true;
         }

         Iterator color173 = this.set.iterator();

         while (color173.hasNext()) {
            Entity color174 = (Entity)color173.next();
            MatrixModelPartUtils.getColor22(render3DContext, color174, (Color)this.side.getValue(), (Color)this.line.getValue(), (ShapeMode)this.shape.getValue());
            if (this.isFramebuffer()) {
               MatrixModelPartUtils.getColor22(
                  Render3DContext.renderMatrix31(render3DContext.matrices, this.boxRenderer, render3DContext.newMatrix, render3DContext.oldMatrix, render3DContext.matrix2, render3DContext.matrix3),
                  color174,
                  (Color)this.side.getValue(),
                  (Color)this.line.getValue(),
                  (ShapeMode)this.bloomShape.getValue()
               );
               Render3DContext.renderMatrix31(render3DContext.matrices, boxRenderer2, render3DContext.newMatrix, render3DContext.oldMatrix, render3DContext.matrix2, render3DContext.matrix3);
            }
         }

         if ((Boolean)this.shine.getValue()) {
            boxRenderer2.renderMatrix13(render3DContext.matrices);
            Vec3dGameRendererHelper.currentIsMatrix = false;
            boxRenderer2.createMatrix4();
         }

         if (this.isFramebuffer()) {
            this.computeFramebuffer();
         }
      }

      this.set.clear();
   }

   private void renderMatrix(float matrix230, MatrixStack matrices2) {
      matrices2.push();
      isCrystal41 = true;
      Camera camera = client.gameRenderer.getCamera();
      Vec3d vec = camera.getPos();
      double matrix231 = vec.getX();
      double matrix232 = vec.getY();
      double matrix233 = vec.getZ();
      Immediate immediate = client.getBufferBuilders().getEntityVertexConsumers();
      Iterator matrix234 = this.set.iterator();

      while (matrix234.hasNext()) {
         Entity position400 = (Entity)matrix234.next();
         if (!RenderUtils.isBoxVisible(position400.getBoundingBox())) {
            Entity position401 = position400;
            ClientPlayerEntity position402 = client.player;
            if (!position401.hasPassengerDeep((Entity)position402)) {
               continue;
            }
         }

         BlockPos pos = position400.getBlockPos();
         ClientWorld world2 = client.world;
         int position403 = pos.getY();
         if ((world2.isOutOfHeightLimit(position403) || client.worldRenderer.isRenderingReady(pos))
            && (
               position400 != camera.getFocusedEntity()
                  || camera.isThirdPerson()
                  || camera.getFocusedEntity() instanceof LivingEntity && ((LivingEntity)camera.getFocusedEntity()).isSleeping()
            )
            && (!(position400 instanceof ClientPlayerEntity) || camera.getFocusedEntity() == position400)) {
            if (position400.age == 0) {
               double position404 = position400.getX();
               position400.lastRenderX = position404;
               double position405 = position400.getY();
               position400.lastRenderY = position405;
               double entity90 = position400.getZ();
               position400.lastRenderZ = entity90;
            }

            this.renderMatrix2(position400, matrix231, matrix232, matrix233, matrix230, matrices2, immediate);
         }
      }

      if (Bootstrap.isMouse3()) {
         immediate.draw();
      }

      isCrystal41 = false;
      matrices2.pop();
   }

   private void renderMatrix2(Entity matrix235, double matrix236, double matrix237, double matrix238, float matrix239, MatrixStack matrices2, VertexConsumerProvider vertexConsumerProvider) {
      double matrix240 = MathHelper.lerp(matrix239, matrix235.lastRenderX, matrix235.getX());
      double matrix241 = MathHelper.lerp(matrix239, matrix235.lastRenderY, matrix235.getY());
      double matrix242 = MathHelper.lerp(matrix239, matrix235.lastRenderZ, matrix235.getZ());
      float matrix243 = MathHelper.lerp(matrix239, matrix235.prevYaw, matrix235.getYaw());
      EntityRenderDispatcher matrix244 = client.getEntityRenderDispatcher();
      double matrix245 = matrix240 - matrix236;
      double matrix246 = matrix241 - matrix237;
      double matrix247 = matrix242 - matrix238;
      int matrix248 = client.getEntityRenderDispatcher().getLight(matrix235, matrix239);
      double matrix249 = matrix247;
      double distance137 = matrix246;
      double distance138 = matrix245;
      matrix244.render(matrix235, distance138, distance137, matrix249, matrix243, matrix239, matrices2, vertexConsumerProvider, matrix248);
   }

   public boolean isDistance2(Entity distance139) {
      if (client.player.distanceTo(distance139) > (Float)this.renderDistance.getValue()) {
         return false;
      }

      if (distance139 instanceof PlayerEntity) {
         if (distance139 != client.player) {
            return (Boolean)this.players.getValue();
         }

         boolean isDistance24;
         if (!(Boolean)this.crystal71.getValue() || client.options.getPerspective().isFirstPerson() && !Freecam.createSetting110().isEnabled()) {
            isDistance24 = false;
         } else {
            isDistance24 = true;
         }

         return isDistance24;
      } else {
         boolean firstIsEntity;
         if ((!BoxEntityUtils.isDamage8(distance139) || !(Boolean)this.monsters.getValue())
            && (!BoxEntityUtils.isTarget7(distance139) && !BoxEntityUtils.isEntity18(distance139) || !(Boolean)this.animals.getValue())) {
            firstIsEntity = false;
         } else {
            firstIsEntity = true;
         }

         return firstIsEntity;
      }
   }

   public void renderMatrix3(MatrixStack matrices2) {
      if (this.isEnabled() && (Boolean)this.bloom.getValue()) {
         this.matrices = matrices2;
         if (this.boxRenderer == null) {
            this.boxRenderer = new BoxRenderer();
         }

         this.boxRenderer.createMatrix4();
         this.otherIsMatrix = true;
      }
   }

   public boolean isFramebuffer() {
      return this.otherIsMatrix;
   }

   public void computeFramebuffer() {
      if (this.otherIsMatrix) {
         this.otherIsMatrix = false;
         this.boxRenderer.createMatrix5();
         this.createFramebuffer2();
         int framebuffer37 = client.getFramebuffer().fbo;
         if (AntiAliasing.createSetting21().isEnabled()) {
            framebuffer37 = FramebufferFramebuffer.tempFramebuffer;
         }

         this.chamsFramebufferHelpers[0].computeFramebuffer3();
         GL32C.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
         GL32C.glClear(16384);
         this.chamsFramebufferHelpers[0].computeFramebuffer4();
         this.boxRenderer.renderMatrix13(this.matrices);
         RenderUtils2.getFramebuffer2(framebuffer37);
         int event1427 = MinecraftClient.getInstance().getFramebuffer().textureWidth;
         int event1428 = MinecraftClient.getInstance().getFramebuffer().textureHeight;
         int event1429 = event1427;
         GL32C.glViewport(0, 0, event1429, event1428);
         this.nextIsMatrix = true;
         this.matrices = null;
      }
   }

   @EventListener
   private void onOnResolutionChanged(OnResolutionChangedEvent onResolutionChangedEvent) {
      int event1430 = 0;

      do {
         if (this.chamsFramebufferHelpers[event1430] != null) {
            this.chamsFramebufferHelpers[event1430].computeFramebuffer6();
         }
      } while (++event1430 < 6);
   }

   @EventListener
   public void onRenderWorld_2(RenderWorld_2Event renderWorld2Event) {
      if (this.nextIsMatrix) {
         this.nextIsMatrix = false;
         int event1431 = Math.min(5, (Integer)this.blurLevel.getValue());
         double event1432 = (Double)this.blurOffset.getValue();
         MatrixUtils.getVector2();
         this.createEvent9(this.chamsFramebufferHelpers[1], this.chamsFramebufferHelpers[0].framebuffer6, this.colorManager, event1432);

         for (int event1433 = 1; event1433 < event1431; event1433++) {
            this.createEvent9(this.chamsFramebufferHelpers[event1433 + 1], this.chamsFramebufferHelpers[event1433].framebuffer6, this.colorManager, event1432);
         }

         for (int framebuffer38 = event1431; framebuffer38 >= 2; framebuffer38--) {
            this.createEvent9(this.chamsFramebufferHelpers[framebuffer38 - 1], this.chamsFramebufferHelpers[framebuffer38].framebuffer6, this.colorManager2, event1432);
         }

         this.createEvent9(this.chamsFramebufferHelpers[0], this.chamsFramebufferHelpers[1].framebuffer6, this.colorManager2, event1432);
         MinecraftClient.getInstance().getFramebuffer().beginWrite(true);
         this.colorManager3.createShader21();
         RenderUtils2.setTexture(this.chamsFramebufferHelpers[0].framebuffer6);
         this.colorManager3.getValue53("uTexture");
         this.colorManager3.computeColor21("uIntensity", (Double)this.intensity.getValue());
         GL32C.glEnable(3042);
         GL32C.glBlendFunc(770, 1);
         MatrixUtils.getVector3();
         GL32C.glBlendFunc(770, 771);
         MatrixUtils.getVector4();
      }
   }

   private void createFramebuffer2() {
      if (!this.isSetting85) {
         this.isSetting85 = true;
         this.colorManager = new ColorManager("blur.vert", "blur_down.frag");
         this.colorManager2 = new ColorManager("blur.vert", "blur_up.frag");
         this.colorManager3 = new ColorManager("passthrough.vert", "bloom_composite.frag");
         int framebuffer39 = 0;

         do {
            this.chamsFramebufferHelpers[framebuffer39] = new ChamsFramebufferHelper(1.0 / Math.pow(2.0, framebuffer39));
         } while (++framebuffer39 < 6);
      }
   }

   private void createEvent9(ChamsFramebufferHelper chamsFramebufferHelper, int event1434, ColorManager colorManager4, double event1435) {
      chamsFramebufferHelper.computeFramebuffer3();
      chamsFramebufferHelper.computeFramebuffer4();
      colorManager4.createShader21();
      RenderUtils2.setTexture(event1434);
      colorManager4.getValue53("uTexture");
      colorManager4.computeMatrix13("uHalfTexelSize", 0.5 / chamsFramebufferHelper.framebuffer8, 0.5 / chamsFramebufferHelper.framebuffer9);
      colorManager4.computeColor21("uOffset", event1435);
      MatrixUtils.getVector3();
   }

   void setEvent2(RenderWorldEvent renderWorldEvent) {
      this.renderMatrix(renderWorldEvent.computeEvent81(), renderWorldEvent.getMatrices());
   }

   private Boolean isBlurOffsetVisible() {
      return (Boolean)this.bloom.getValue();
   }

   private Boolean isBlurLevelVisible() {
      return (Boolean)this.bloom.getValue();
   }

   private Boolean isIntensityVisible() {
      return (Boolean)this.bloom.getValue();
   }

   private Boolean isBloomShapeVisible() {
      return (Boolean)this.bloom.getValue();
   }

   private Boolean isThroughWallsVisible() {
      return (Boolean)this.texture.getValue();
   }

   private static Color createTexture(int texture26) {
      return new Color(255, 255, 255, texture26);
   }
}
