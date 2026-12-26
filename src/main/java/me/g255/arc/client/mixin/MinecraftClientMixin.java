package me.g255.arc.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.RunArgs;
import net.minecraft.client.MinecraftClient.LoadingContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.Window;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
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
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.GetFramelimitEvent;
import me.g255.arc.client.event.InputEvents_isPreesedEvent;
import me.g255.arc.client.event.OnInitFinishedEvent;
import me.g255.arc.client.event.OnResolutionChangedEvent;
import me.g255.arc.client.event.ReloadResourcesEvent;
import me.g255.arc.client.event.RunEvent;
import me.g255.arc.client.event.SetScreenEvent;
import me.g255.arc.client.event.TickEvent2;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.combat.AttackEvent;
import me.g255.arc.client.event.combat.DoAttackEvent;
import me.g255.arc.client.event.player.DoItemUseEvent;
import me.g255.arc.client.event.player.IsUsingItemEvent;
import me.g255.arc.client.event.player.UpdateDeathEvent;
import me.g255.arc.client.event.render.HasOutlineEvent;
import me.g255.arc.client.model.player.ClientActionRequest;
import me.g255.arc.client.utils.SelectedSlotSyncEvent;
import me.g255.arc.client.gui.TextDrawScreen;
import me.g255.arc.client.utils.render.WindowIcon;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.satin.Checks;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin implements ClientActionRequest {
   @Unique
   private static final List i = new ArrayList();
   @Unique
   private static boolean titleScreenApplied;
   @Shadow
   public ClientWorld world;
   @Shadow
   public ClientPlayerEntity player;
   @Shadow
   @Nullable
   public ClientPlayerInteractionManager interactionManager;
   @Final
   @Shadow
   public GameOptions options;
   @Shadow
   @Nullable
   public Screen currentScreen;
   @Unique
   private boolean r;
   @Unique
   private boolean v;
   @Unique
   private boolean s;
   @Unique
   private boolean o;
   @Shadow
   @Final
   private Window window;

   @Shadow
   protected abstract void doItemUse();

   @Shadow
   protected abstract boolean doAttack();

   @Shadow
   public abstract void updateWindowTitle();

   @Override
   public void setTarget2() {
      this.r = true;
   }

   @Override
   public void setTarget3() {
      this.v = true;
   }

   @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/text/KeybindTranslations;setFactory(Ljava/util/function/Function;)V"))
   private void hookInit(RunArgs runArgs, CallbackInfo callbackInfo) {
      Checks.check();
      Bootstrap.createConfig2();
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   private void onInit(CallbackInfo callbackInfo) {
      Bootstrap.computeConfig2();
      WindowIcon.applyOnce();
   }

   @Inject(method = "run()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;render(Z)V", shift = Shift.BEFORE))
   private void hookRun(CallbackInfo callbackInfo) {
      RunEvent runEvent = new RunEvent();
      EventBusImpl.INSTANCE.computeEvent2(runEvent);
   }

   @Inject(method = "tick()V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/MinecraftClient;overlay:Lnet/minecraft/client/gui/screen/Overlay;", opcode = 180))
   private void hookTick(CallbackInfo callbackInfo) {
      TickEvent2 tickEvent2 = new TickEvent2();
      EventBusImpl.INSTANCE.computeEvent2(tickEvent2);
      // 启动阶段原版 TitleScreen 是在客户端构造期就设好的，那时 Bootstrap 尚未就绪，
      // 所以这里在首个 tick 补一次替换（之后全部走下面的 setScreen 注入）。
      if (!titleScreenApplied && Bootstrap.isThread && this.currentScreen instanceof TitleScreen && !TextDrawScreen.nextIsShader) {
         titleScreenApplied = true;
         ((MinecraftClient)(Object)this).setScreen(new TextDrawScreen(true));
         Bootstrap.logInfo("Custom title screen applied");
      }
   }

   @Inject(method = "onFinishedLoading(Lnet/minecraft/client/MinecraftClient$LoadingContext;)V", at = @At("HEAD"))
   private void hookOnInitFinished(LoadingContext loadingContext, CallbackInfo callbackInfo) {
      OnInitFinishedEvent onInitFinishedEvent = new OnInitFinishedEvent();
      EventBusImpl.INSTANCE.computeEvent2(onInitFinishedEvent);
   }

   @Inject(method = "getFramerateLimit()I", at = @At("HEAD"), cancellable = true)
   private void hookGetFramelimit(CallbackInfoReturnable callbackInfoReturnable) {
      if (this.world == null) {
         callbackInfoReturnable.setReturnValue(120);
      } else {
         GetFramelimitEvent getFramelimitEvent = new GetFramelimitEvent();
         EventBusImpl.INSTANCE.computeEvent2(getFramelimitEvent);
         if (getFramelimitEvent.isCancelled()) {
            callbackInfoReturnable.cancel();
            callbackInfoReturnable.setReturnValue(getFramelimitEvent.getEvent46());
         }
      }
   }

   @Inject(method = "tick()V", at = @At("HEAD"))
   private void hookTickPre(CallbackInfo callbackInfo) {
      this.s = false;
      this.o = false;
      if (this.player != null && this.world != null) {
         TickPreEvent tickPreEvent = new TickPreEvent();
         tickPreEvent.computeEvent63(EventPhase.EVENT);
         EventBusImpl.INSTANCE.computeEvent2(tickPreEvent);
         this.updateDeathEvent();
      }

      if (this.interactionManager != null) {
         if (this.r && !this.s) {
            this.doAttack();
         }

         if (this.v && !this.o) {
            this.doItemUse();
         }

         this.r = false;
         this.v = false;
      }
   }

   @Inject(method = "tick()V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/MinecraftClient;world:Lnet/minecraft/client/world/ClientWorld;", ordinal = 5))
   public void onSelectSlot(CallbackInfo callbackInfo) {
      EventBusImpl.INSTANCE.createEvent5(new SelectedSlotSyncEvent());
   }

   @Inject(method = "tick()V", at = @At("TAIL"))
   private void hookTickPost(CallbackInfo callbackInfo) {
      if (this.player != null && this.world != null) {
         TickPreEvent tickPreEvent = new TickPreEvent();
         tickPreEvent.computeEvent63(EventPhase.otherEVENT);
         EventBusImpl.INSTANCE.computeEvent2(tickPreEvent);
         this.updateDeathEvent();
      }
   }

   @Unique
   private void updateDeathEvent() {
      for (Entity event654 : this.world.getEntities()) {
         if (event654 instanceof LivingEntity) {
            if (((LivingEntity)event654).isDead() && !i.contains(((LivingEntity)event654).getId())) {
               UpdateDeathEvent updateDeathEvent2 = new UpdateDeathEvent((LivingEntity)event654);
               EventBusImpl.INSTANCE.computeEvent2(updateDeathEvent2);
               i.add(((LivingEntity)event654).getId());
            } else if (!((LivingEntity)event654).isDead()) {
               i.remove(Integer.valueOf(((LivingEntity)event654).getId()));
            }
         }
      }
   }

   @Inject(method = "setScreen(Lnet/minecraft/client/gui/screen/Screen;)V", at = @At("TAIL"))
   private void hookSetScreen(Screen screen2, CallbackInfo callbackInfo) {
      SetScreenEvent setScreenEvent = new SetScreenEvent(screen2);
      EventBusImpl.INSTANCE.computeEvent2(setScreenEvent);
   }

   /**
    * 主界面整体替换：任何切到原版 TitleScreen 的地方（启动、退出存档、/leave 等）
    * 都改走 Arc 的自定义主菜单。TextDrawScreen.e 为 true 时放行 —— 那是自定义菜单里
    * “点底部版本号看原版标题”的开关，属于上游设计，保留。
    */
   @Inject(method = "setScreen(Lnet/minecraft/client/gui/screen/Screen;)V", at = @At("HEAD"), cancellable = true)
   private void arc$useCustomTitleScreen(Screen screen2, CallbackInfo callbackInfo) {
      if (screen2 instanceof TitleScreen && !TextDrawScreen.nextIsShader && Bootstrap.isThread) {
         callbackInfo.cancel();
         if (!titleScreenApplied) {
            titleScreenApplied = true;
            Bootstrap.logInfo("Custom title screen applied (setScreen hook)");
         }
         ((MinecraftClient)(Object)this).setScreen(new TextDrawScreen(true));
      }
   }

   @Inject(method = "doItemUse()V", at = @At("HEAD"), cancellable = true)
   private void hookDoItemUse(CallbackInfo callbackInfo) {
      this.o = true;
      DoItemUseEvent doItemUseEvent = new DoItemUseEvent();
      EventBusImpl.INSTANCE.computeEvent2(doItemUseEvent);
      if (doItemUseEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @WrapOperation(method = "handleInputEvents()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/option/KeyBinding;isPressed()Z", ordinal = 2))
   public boolean handleInputEvents$isPreesed(KeyBinding keyBinding, Operation operation) {
      boolean isEvent199 = (Boolean)operation.call(new Object[]{keyBinding});
      if (!isEvent199) {
         InputEvents_isPreesedEvent inputEventsisPreesedEvent = new InputEvents_isPreesedEvent();
         EventBusImpl.INSTANCE.computeEvent2(inputEventsisPreesedEvent);
         if (inputEventsisPreesedEvent.isCancelled()) {
            return true;
         }
      }

      return isEvent199;
   }

   @WrapOperation(method = "handleInputEvents()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z", ordinal = 0))
   public boolean hookAttack(ClientPlayerEntity event655, Operation operation) {
      boolean isEvent200 = (Boolean)operation.call(new Object[]{event655});
      if (isEvent200) {
         AttackEvent attackEvent = new AttackEvent();
         EventBusImpl.INSTANCE.computeEvent2(attackEvent);
         if (attackEvent.isCancelled()) {
            if (!this.options.useKey.isPressed()) {
               this.interactionManager.stopUsingItem(this.player);
            }

            while (this.options.useKey.wasPressed()) {
            }

            return false;
         }
      }

      return isEvent200;
   }

   @Inject(method = "doAttack()Z", at = @At("HEAD"), cancellable = true)
   private void hookDoAttack(CallbackInfoReturnable callbackInfoReturnable) {
      this.s = true;
      DoAttackEvent doAttackEvent = new DoAttackEvent();
      EventBusImpl.INSTANCE.computeEvent2(doAttackEvent);
      if (doAttackEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(false);
      }
   }

   @Redirect(method = "handleBlockBreaking(Z)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"))
   private boolean hookIsUsingItem(ClientPlayerEntity event656) {
      IsUsingItemEvent isUsingItemEvent = new IsUsingItemEvent();
      EventBusImpl.INSTANCE.computeEvent2(isUsingItemEvent);
      return !isUsingItemEvent.isCancelled() && event656.isUsingItem();
   }

   @WrapOperation(method = "doItemUse()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;isBreakingBlock()Z"))
   private boolean hookIsBreakingBlock(ClientPlayerInteractionManager interaction, Operation operation) {
      IsUsingItemEvent isUsingItemEvent = new IsUsingItemEvent();
      EventBusImpl.INSTANCE.computeEvent2(isUsingItemEvent);
      return !isUsingItemEvent.isCancelled() && (Boolean)operation.call(new Object[]{interaction});
   }

   @Inject(method = "hasOutline(Lnet/minecraft/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
   private void hookHasOutline(Entity event657, CallbackInfoReturnable callbackInfoReturnable) {
      HasOutlineEvent hasOutlineEvent = new HasOutlineEvent(event657);
      EventBusImpl.INSTANCE.computeEvent2(hasOutlineEvent);
      if (hasOutlineEvent.isCancelled()) {
         callbackInfoReturnable.setReturnValue(false);
      }
   }

   @Inject(method = "reloadResources(ZLnet/minecraft/client/MinecraftClient$LoadingContext;)Ljava/util/concurrent/CompletableFuture;", at = @At("RETURN"))
   private void hookReloadResources(boolean isEvent201, LoadingContext loadingContext, CallbackInfoReturnable callbackInfoReturnable) {
      ReloadResourcesEvent reloadResourcesEvent = new ReloadResourcesEvent();
      EventBusImpl.INSTANCE.computeEvent2(reloadResourcesEvent);
   }

   @Inject(method = "onResolutionChanged()V", at = @At("TAIL"))
   private void hookOnResolutionChanged(CallbackInfo callbackInfo) {
      OnResolutionChangedEvent onResolutionChangedEvent = new OnResolutionChangedEvent(this.window);
      EventBusImpl.INSTANCE.computeEvent2(onResolutionChangedEvent);
   }
}
