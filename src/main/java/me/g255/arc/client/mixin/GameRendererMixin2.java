package me.g255.arc.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.ResourceFactory;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.LerpNauseaEvent;
import me.g255.arc.client.event.combat.UpdateTargetedEntity_1Event;
import me.g255.arc.client.event.combat.UpdateTargetedEntity_2Event;
import me.g255.arc.client.event.player.ShowFloatingItemEvent;
import me.g255.arc.client.event.render.BobViewEvent;
import me.g255.arc.client.event.render.GetFovEvent;
import me.g255.arc.client.event.render.RenderWorldEvent;
import me.g255.arc.client.event.render.RenderWorldEvent2;
import me.g255.arc.client.event.render.RenderWorld_2Event;
import me.g255.arc.client.event.render.ShouldRenderBlockOutlineEvent;
import me.g255.arc.client.event.render.TiltViewWhenHurtEvent;
import me.g255.arc.client.event.world.GetBlockInteractionRangeEvent;
import me.g255.arc.client.event.world.GetEntityInteractionRangeEvent;
import me.g255.arc.client.module.player.BlockPosBoxMultitask;
import me.g255.arc.client.module.player.GhostHand;
import me.g255.arc.client.module.render.AntiAliasing;
import me.g255.arc.client.module.render.AspectRatio;
import me.g255.arc.client.render.BoxRenderer;
import me.g255.arc.client.render.FramebufferFramebuffer;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.satin.ReloadableShaderEffectManager;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin2 {
   @Shadow
   @Final
   MinecraftClient client;
   @Shadow
   private float lastFovMultiplier;
   @Shadow
   private float fovMultiplier;
   @Shadow
   private float zoom;
   @Shadow
   private float zoomX;
   @Shadow
   private float zoomY;
   @Shadow
   private float viewDistance;
   @Shadow
   @Final
   private Camera camera;
   @Unique
   private BoxRenderer g;
   @Unique
   private final MatrixStack e = new MatrixStack();

   @Inject(
      method = "renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V",
      at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V", args = "ldc=hand"),
      locals = LocalCapture.CAPTURE_FAILEXCEPTION
   )
   private void onRenderWorld(
      RenderTickCounter renderTickCounter, CallbackInfo callbackInfo, @Local(ordinal = 1) Matrix4f matrix4f, @Local(ordinal = 1) float event540, @Local MatrixStack matrices
   ) {
      if (Mc.client.world != null && Mc.client.player != null) {
         Mc.client.getProfiler().push("Arc_render");
         if (this.g == null) {
            this.g = new BoxRenderer();
         }

         Render3DContext render3DContext = Render3DContext.renderMatrix31(matrices, this.g, event540, this.camera.getPos().x, this.camera.getPos().y, this.camera.getPos().z);
         RenderSystem.getModelViewStack().pushMatrix().mul(matrix4f);
         this.e.push();
         this.tiltViewWhenHurt(this.e, this.camera.getLastTickDelta());
         if ((Boolean)this.client.options.getBobView().getValue()) {
            this.bobView(this.e, this.camera.getLastTickDelta());
         }

         RenderSystem.getModelViewStack().mul(this.e.peek().getPositionMatrix().invert());
         this.e.pop();
         RenderSystem.applyModelViewMatrix();
         EventBusImpl.INSTANCE.computeEvent2(new RenderWorldEvent(matrices, event540));
         if (AntiAliasing.createSetting21().isEnabled()) {
            FramebufferFramebuffer.createFramebuffer7(AntiAliasing.createSetting21().getValue5(), () -> {
               this.g.createMatrix4();
               EventBusImpl.INSTANCE.createEvent5(render3DContext);
               this.g.renderMatrix13(matrices);
            });
         } else {
            this.g.createMatrix4();
            EventBusImpl.INSTANCE.createEvent5(render3DContext);
            this.g.renderMatrix13(matrices);
         }

         EventBusImpl.INSTANCE.computeEvent2(new RenderWorldEvent2(this.e, event540));
         RenderSystem.getModelViewStack().popMatrix();
         RenderSystem.applyModelViewMatrix();
         this.client.getProfiler().pop();
      }
   }

   @Inject(
      method = "renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;renderHand(Lnet/minecraft/client/render/Camera;FLorg/joml/Matrix4f;)V", shift = Shift.AFTER)
   )
   public void hookRenderWorld$2(
      RenderTickCounter renderTickCounter, CallbackInfo callbackInfo, @Local(ordinal = 1) Matrix4f matrix4f, @Local(ordinal = 1) float event541, @Local MatrixStack matrices
   ) {
      RenderWorld_2Event renderWorld2Event = new RenderWorld_2Event(matrices, event541);
      EventBusImpl.INSTANCE.computeEvent2(renderWorld2Event);
   }

   @WrapOperation(method = "renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;lerp(FFF)F"))
   private float hookLerpNausea(float event542, float event543, float event544, Operation operation) {
      LerpNauseaEvent lerpNauseaEvent = new LerpNauseaEvent();
      EventBusImpl.INSTANCE.computeEvent2(lerpNauseaEvent);
      return lerpNauseaEvent.isCancelled() ? 0.0F : (Float)operation.call(new Object[]{event542, event543, event544});
   }

   @Inject(method = "updateCrosshairTarget(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiler/Profiler;push(Ljava/lang/String;)V", shift = Shift.AFTER))
   private void hookUpdateTargetedEntity$1(float event545, CallbackInfo callbackInfo) {
      UpdateTargetedEntity_1Event updateTargetedEntity1Event = new UpdateTargetedEntity_1Event(event545, this.client.getCameraEntity());
      EventBusImpl.INSTANCE.computeEvent2(updateTargetedEntity1Event);
   }

   @Inject(method = "tiltViewWhenHurt(Lnet/minecraft/client/util/math/MatrixStack;F)V", at = @At("HEAD"), cancellable = true)
   private void hookTiltViewWhenHurt(MatrixStack matrices, float event546, CallbackInfo callbackInfo) {
      TiltViewWhenHurtEvent tiltViewWhenHurtEvent = new TiltViewWhenHurtEvent();
      EventBusImpl.INSTANCE.computeEvent2(tiltViewWhenHurtEvent);
      if (tiltViewWhenHurtEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "showFloatingItem(Lnet/minecraft/item/ItemStack;)V", at = @At("HEAD"), cancellable = true)
   private void hookShowFloatingItem(ItemStack stack, CallbackInfo callbackInfo) {
      ShowFloatingItemEvent showFloatingItemEvent = new ShowFloatingItemEvent(stack);
      EventBusImpl.INSTANCE.computeEvent2(showFloatingItemEvent);
      if (showFloatingItemEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "getBasicProjectionMatrix(D)Lorg/joml/Matrix4f;", at = @At("TAIL"), cancellable = true)
   public void getBasicProjectionMatrixHook(double event547, CallbackInfoReturnable callbackInfoReturnable) {
      if (AspectRatio.createModule13().isEnabled()) {
         MatrixStack matrices = new MatrixStack();
         matrices.peek().getPositionMatrix().identity();
         if (this.zoom != 1.0F) {
            matrices.translate(this.zoomX, -this.zoomY, 0.0F);
            matrices.scale(this.zoom, this.zoom, 1.0F);
         }

         matrices.peek()
            .getPositionMatrix()
            .mul(new Matrix4f().setPerspective((float)(event547 * (float) (Math.PI / 180.0)), (Float)AspectRatio.createModule13().ratio.getValue(), 0.05F, this.viewDistance * 4.0F));
         callbackInfoReturnable.setReturnValue(matrices.peek().getPositionMatrix());
      }
   }

   @Inject(method = "renderNausea(Lnet/minecraft/client/gui/DrawContext;F)V", at = @At("HEAD"), cancellable = true)
   private void hookRenderNausea(DrawContext context, float event548, CallbackInfo callbackInfo) {
      LerpNauseaEvent lerpNauseaEvent = new LerpNauseaEvent();
      EventBusImpl.INSTANCE.computeEvent2(lerpNauseaEvent);
      if (lerpNauseaEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "shouldRenderBlockOutline()Z", at = @At("HEAD"), cancellable = true)
   private void hookShouldRenderBlockOutline(CallbackInfoReturnable callbackInfoReturnable) {
      ShouldRenderBlockOutlineEvent shouldRenderBlockOutlineEvent = new ShouldRenderBlockOutlineEvent();
      EventBusImpl.INSTANCE.computeEvent2(shouldRenderBlockOutlineEvent);
      if (shouldRenderBlockOutlineEvent.isCancelled()) {
         callbackInfoReturnable.setReturnValue(false);
         callbackInfoReturnable.cancel();
      }
   }

   @Inject(
      method = "updateCrosshairTarget(F)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;findCrosshairTarget(Lnet/minecraft/entity/Entity;DDF)Lnet/minecraft/util/hit/HitResult;"),
      cancellable = true
   )
   private void hookUpdateTargetedEntity$2(float event549, CallbackInfo callbackInfo) {
      UpdateTargetedEntity_2Event updateTargetedEntity2Event = new UpdateTargetedEntity_2Event();
      EventBusImpl.INSTANCE.computeEvent2(updateTargetedEntity2Event);
      if (updateTargetedEntity2Event.isCancelled() && this.client.crosshairTarget != null && this.client.crosshairTarget.getType() == Type.BLOCK) {
         this.client.getProfiler().pop();
         callbackInfo.cancel();
      }
   }

   @Redirect(method = "updateCrosshairTarget(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;getEntityInteractionRange()D"))
   private double updateTargetedEntityModifySquaredMaxReach(ClientPlayerEntity event550) {
      GetEntityInteractionRangeEvent getEntityInteractionRangeEvent = new GetEntityInteractionRangeEvent();
      EventBusImpl.INSTANCE.computeEvent2(getEntityInteractionRangeEvent);
      return getEntityInteractionRangeEvent.isCancelled() ? getEntityInteractionRangeEvent.getEvent20() : event550.getEntityInteractionRange();
   }

   @Redirect(method = "updateCrosshairTarget(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;getBlockInteractionRange()D"))
   private double updateTargetedEntityModifySquaredMaxReach$1(ClientPlayerEntity event551) {
      GetBlockInteractionRangeEvent getBlockInteractionRangeEvent = new GetBlockInteractionRangeEvent();
      EventBusImpl.INSTANCE.computeEvent2(getBlockInteractionRangeEvent);
      return getBlockInteractionRangeEvent.isCancelled() ? getBlockInteractionRangeEvent.getEvent20() : event551.getBlockInteractionRange();
   }

   @Inject(method = "bobView(Lnet/minecraft/client/util/math/MatrixStack;F)V", at = @At("HEAD"), cancellable = true)
   private void hookBobView(MatrixStack matrices, float event552, CallbackInfo callbackInfo) {
      BobViewEvent bobViewEvent = new BobViewEvent(matrices, event552);
      EventBusImpl.INSTANCE.computeEvent2(bobViewEvent);
      if (bobViewEvent.isCancelled()) {
         callbackInfo.cancel();
         matrices.translate(0.0F, bobViewEvent.computeEvent20(), 0.0F);
      }
   }

   @Inject(method = "getFov(Lnet/minecraft/client/render/Camera;FZ)D", at = @At("HEAD"), cancellable = true)
   private void hookGetFov(Camera camera, float event553, boolean isEvent190, CallbackInfoReturnable callbackInfoReturnable) {
      GetFovEvent getFovEvent = new GetFovEvent();
      EventBusImpl.INSTANCE.computeEvent2(getFovEvent);
      if (getFovEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getFovEvent.getEvent());
      }
   }

   @Inject(method = "loadPrograms(Lnet/minecraft/resource/ResourceFactory;)V", at = @At("RETURN"))
   private void loadSatinPrograms(ResourceFactory resourceFactory, CallbackInfo callbackInfo) {
      ReloadableShaderEffectManager.INSTANCE.reload(resourceFactory);
   }

   @Inject(method = "findCrosshairTarget(Lnet/minecraft/entity/Entity;DDF)Lnet/minecraft/util/hit/HitResult;", at = @At("HEAD"), cancellable = true)
   public void findCrosshairTarget(Entity event554, double event555, double event556, float event557, CallbackInfoReturnable callbackInfoReturnable) {
      if (GhostHand.createSurroundBlock5().isEnabled()) {
         double shader34 = Math.max(event555, event556);
         double shader35 = MathHelper.square(shader34);
         Vec3d vec = event554.getCameraPosVec(event557);
         HitResult hitResult = raycast(event554, shader34, event557);
         double shader36 = hitResult.getPos().squaredDistanceTo(vec);
         if (hitResult.getType() != Type.MISS) {
            shader35 = shader36;
            shader34 = Math.sqrt(shader36);
         }

         Vec3d currentYaw = event554.getRotationVec(event557);
         Vec3d firstYaw = vec.add(currentYaw.x * shader34, currentYaw.y * shader34, currentYaw.z * shader34);
         Box box = event554.getBoundingBox().stretch(currentYaw.multiply(shader34)).expand(1.0, 1.0, 1.0);
         EntityHitResult entityHitResult = ProjectileUtil.raycast(event554, vec, firstYaw, box, entity -> !entity.isSpectator() && entity.canHit(), shader35);
         callbackInfoReturnable.setReturnValue(
            entityHitResult != null && entityHitResult.getPos().squaredDistanceTo(vec) < shader36 ? ensureTargetInRange(entityHitResult, vec, event556) : ensureTargetInRange(hitResult, vec, event555)
         );
      }
   }

   @Shadow
   private static HitResult ensureTargetInRange(HitResult hitResult, Vec3d vec, double matrix155) {
      return null;
   }

   @Shadow
   protected abstract void tiltViewWhenHurt(MatrixStack matrix156, float matrix157);

   @Shadow
   protected abstract void bobView(MatrixStack matrix158, float matrix159);

   @Unique
   private static HitResult raycast(Entity matrix160, double matrix161, float matrix162) {
      Vec3d vec = matrix160.getCameraPosVec(matrix162);
      Vec3d matrix163 = matrix160.getRotationVec(matrix162);
      Vec3d matrix164 = vec.add(matrix163.x * matrix161, matrix163.y * matrix161, matrix163.z * matrix161);
      return raycast(matrix160.getWorld(), new RaycastContext(vec, matrix164, ShapeType.OUTLINE, FluidHandling.NONE, matrix160));
   }

   @Unique
   private static BlockHitResult raycast(BlockView blockView, RaycastContext raycastContext) {
      Vec3d tempYaw = raycastContext.getStart();
      Vec3d newYaw = raycastContext.getEnd();
      return (BlockHitResult)raycast(tempYaw, newYaw, raycastContext, (context, blockPos) -> {
         BlockPos pos = (BlockPos)blockPos;
         BlockState state = blockView.getBlockState(pos);
         if (GhostHand.createSurroundBlock5().isEnabled() && GhostHand.createSurroundBlock5().isTarget4(state.getBlock())) {
            return null;
         }

         if (BlockPosBoxMultitask.createSetting74().isSetting29() && BlockPosBoxMultitask.list.contains(pos)) {
            return null;
         }

         RaycastContext raycastContext2 = (RaycastContext)context;
         FluidState fluidState = blockView.getFluidState(pos);
         Vec3d vec = raycastContext2.getStart();
         Vec3d distance8 = raycastContext2.getEnd();
         VoxelShape voxelShape = raycastContext2.getBlockShape(state, blockView, pos);
         BlockHitResult blockHitResult = raycastBlock(blockView, vec, distance8, pos, voxelShape, state);
         VoxelShape voxelShape2 = raycastContext2.getFluidShape(fluidState, blockView, pos);
         BlockHitResult blockHitResult2 = raycast(voxelShape2, vec, distance8, pos);
         double distance9 = blockHitResult == null ? Double.MAX_VALUE : raycastContext2.getStart().squaredDistanceTo(blockHitResult.getPos());
         double distance10 = blockHitResult2 == null ? Double.MAX_VALUE : raycastContext2.getStart().squaredDistanceTo(blockHitResult2.getPos());
         return distance9 <= distance10 ? blockHitResult : blockHitResult2;
      }, context -> {
         RaycastContext raycastContext2 = (RaycastContext)context;
         Vec3d vec = raycastContext2.getStart().subtract(raycastContext2.getEnd());
         return BlockHitResult.createMissed(raycastContext2.getEnd(), Direction.getFacing(vec.x, vec.y, vec.z), BlockPos.ofFloored(raycastContext2.getEnd()));
      });
   }

   @Unique
   private static BlockHitResult raycastBlock(BlockView blockView, Vec3d vec, Vec3d distance11, BlockPos pos, VoxelShape voxelShape, BlockState state) {
      BlockHitResult blockHitResult = raycast(voxelShape, vec, distance11, pos);
      if (blockHitResult != null) {
         BlockHitResult blockHitResult2 = raycast(state.getRaycastShape(blockView, pos), vec, distance11, pos);
         if (blockHitResult2 != null && blockHitResult2.getPos().subtract(vec).lengthSquared() < blockHitResult.getPos().subtract(vec).lengthSquared()) {
            return blockHitResult.withSide(blockHitResult2.getSide());
         }
      }

      return blockHitResult;
   }

   @Unique
   private static BlockHitResult raycast(VoxelShape voxelShape, Vec3d vec, Vec3d position46, BlockPos pos) {
      if (voxelShape.isEmpty()) {
         return null;
      }

      Vec3d position47 = position46.subtract(vec);
      return position47.lengthSquared() < 1.0E-7 ? null : raycast(voxelShape.getBoundingBoxes(), vec, position46, pos);
   }

   @Unique
   private static BlockHitResult raycast(Iterable iterable, Vec3d vec, Vec3d position48, BlockPos pos) {
      double[] position49 = new double[]{1.0};
      Direction direction = null;
      double position50 = position48.x - vec.x;
      double position51 = position48.y - vec.y;
      double position52 = position48.z - vec.z;

      for (Box box : (Iterable<Box>)iterable) {
         direction = traceCollisionSide(box.offset(pos), vec, position49, direction, position50, position51, position52);
      }

      if (direction == null) {
         return null;
      }

      double position53 = position49[0];
      return new BlockHitResult(vec.add(position53 * position50, position53 * position51, position53 * position52), direction, pos, false);
   }

   @Unique
   @Nullable
   private static Direction traceCollisionSide(Box box, Vec3d vec, double[] position54, @Nullable Direction direction, double position55, double position56, double position57) {
      return traceCollisionSide(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, vec, position54, direction, position55, position56, position57);
   }

   @Unique
   @Nullable
   private static Direction traceCollisionSide(
      double vector22,
      double vector23,
      double vector24,
      double vector25,
      double vector26,
      double vector27,
      Vec3d vec,
      double[] vector28,
      @Nullable Direction direction,
      double vector29,
      double vector30,
      double vector31
   ) {
      if (vector29 > 1.0E-7) {
         direction = traceCollisionSide(vector28, direction, vector29, vector30, vector31, vector22, vector23, vector26, vector24, vector27, Direction.WEST, vec.x, vec.y, vec.z);
      } else if (vector29 < -1.0E-7) {
         direction = traceCollisionSide(vector28, direction, vector29, vector30, vector31, vector25, vector23, vector26, vector24, vector27, Direction.EAST, vec.x, vec.y, vec.z);
      }

      if (vector30 > 1.0E-7) {
         direction = traceCollisionSide(vector28, direction, vector30, vector31, vector29, vector23, vector24, vector27, vector22, vector25, Direction.DOWN, vec.y, vec.z, vec.x);
      } else if (vector30 < -1.0E-7) {
         direction = traceCollisionSide(vector28, direction, vector30, vector31, vector29, vector26, vector24, vector27, vector22, vector25, Direction.UP, vec.y, vec.z, vec.x);
      }

      if (vector31 > 1.0E-7) {
         direction = traceCollisionSide(vector28, direction, vector31, vector29, vector30, vector24, vector22, vector25, vector23, vector26, Direction.NORTH, vec.z, vec.x, vec.y);
      } else if (vector31 < -1.0E-7) {
         direction = traceCollisionSide(vector28, direction, vector31, vector29, vector30, vector27, vector22, vector25, vector23, vector26, Direction.SOUTH, vec.z, vec.x, vec.y);
      }

      return direction;
   }

   @Unique
   @Nullable
   private static Direction traceCollisionSide(
      double[] nextSide,
      @Nullable Direction direction,
      double targetSide,
      double prevSide,
      double currentSide,
      double lastSide,
      double firstSide,
      double tempSide,
      double newSide,
      double oldSide,
      Direction otherDirection,
      double amount21,
      double amount22,
      double amount23
   ) {
      double amount24 = (lastSide - amount21) / targetSide;
      double vector32 = amount22 + amount24 * prevSide;
      double vector33 = amount23 + amount24 * currentSide;
      if (0.0 < amount24 && amount24 < nextSide[0] && firstSide - 1.0E-7 < vector32 && vector32 < tempSide + 1.0E-7 && newSide - 1.0E-7 < vector33 && vector33 < oldSide + 1.0E-7) {
         nextSide[0] = amount24;
         return otherDirection;
      } else {
         return direction;
      }
   }

   @Unique
   private static Object raycast(Vec3d vec, Vec3d vector34, Object vector35, BiFunction biFunction, Function function2) {
      if (vec.equals(vector34)) {
         return function2.apply(vector35);
      }

      double vector36 = MathHelper.lerp(-1.0E-7, vector34.x, vec.x);
      double vector37 = MathHelper.lerp(-1.0E-7, vector34.y, vec.y);
      double vector38 = MathHelper.lerp(-1.0E-7, vector34.z, vec.z);
      double vector39 = MathHelper.lerp(-1.0E-7, vec.x, vector34.x);
      double vector40 = MathHelper.lerp(-1.0E-7, vec.y, vector34.y);
      double vector41 = MathHelper.lerp(-1.0E-7, vec.z, vector34.z);
      int value80 = MathHelper.floor(vector39);
      int value81 = MathHelper.floor(vector40);
      int value82 = MathHelper.floor(vector41);
      Mutable mutable = new Mutable(value80, value81, value82);
      Object value83 = biFunction.apply(vector35, mutable);
      if (value83 != null) {
         return value83;
      }

      double amount25 = vector36 - vector39;
      double amount26 = vector37 - vector40;
      double amount27 = vector38 - vector41;
      int value84 = MathHelper.sign(amount25);
      int value85 = MathHelper.sign(amount26);
      int value86 = MathHelper.sign(amount27);
      double amount28 = value84 == 0 ? Double.MAX_VALUE : value84 / amount25;
      double amount29 = value85 == 0 ? Double.MAX_VALUE : value85 / amount26;
      double amount30 = value86 == 0 ? Double.MAX_VALUE : value86 / amount27;
      double amount31 = amount28 * (value84 > 0 ? 1.0 - MathHelper.fractionalPart(vector39) : MathHelper.fractionalPart(vector39));
      double amount32 = amount29 * (value85 > 0 ? 1.0 - MathHelper.fractionalPart(vector40) : MathHelper.fractionalPart(vector40));
      double amount33 = amount30 * (value86 > 0 ? 1.0 - MathHelper.fractionalPart(vector41) : MathHelper.fractionalPart(vector41));

      while (amount31 <= 1.0 || amount32 <= 1.0 || amount33 <= 1.0) {
         if (amount31 < amount32) {
            if (amount31 < amount33) {
               value80 += value84;
               amount31 += amount28;
            } else {
               value82 += value86;
               amount33 += amount30;
            }
         } else if (amount32 < amount33) {
            value81 += value85;
            amount32 += amount29;
         } else {
            value82 += value86;
            amount33 += amount30;
         }

         Object value87 = biFunction.apply(vector35, mutable.set(value80, value81, value82));
         if (value87 != null) {
            return value87;
         }
      }

      return function2.apply(vector35);
   }

}
