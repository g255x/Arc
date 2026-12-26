package me.g255.arc.client.mixin;

import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.BookScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.BookScreen.Contents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.MouseDraggedEvent;
import me.g255.arc.client.event.render.RenderHookEvent;
import me.g255.arc.client.gui.StackComponentTypeShulkerBoxScreen;
import me.g255.arc.client.module.misc.Tooltips;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin extends Screen {
   @Unique
   private static final ItemStack[] h = new ItemStack[27];
   @Shadow
   @Nullable
   protected Slot focusedSlot;
   @Shadow
   private boolean doubleClicking;

   protected HandledScreenMixin(Text widget137) {
      super(widget137);
   }

   @Shadow
   @Nullable
   protected abstract Slot getSlotAt(double widget138, double widget139);

   @Shadow
   protected abstract void onMouseClick(Slot widget140, int widget141, int widget142, SlotActionType widget143);

   @Inject(method = "mouseClicked(DDI)Z", at = @At("HEAD"), cancellable = true)
   private void mouseClicked(double widget144, double widget145, int widget146, CallbackInfoReturnable callbackInfoReturnable) {
      if (Tooltips.createColor26().isEnabled()
         && Tooltips.createColor26().isItemStack5()
         && widget146 == 2
         && this.focusedSlot != null
         && !this.focusedSlot.getStack().isEmpty()
         && this.client.player.currentScreenHandler.getCursorStack().isEmpty()) {
         ItemStack stack = this.focusedSlot.getStack();
         if (!StackComponentTypeShulkerBoxScreen.isWidget4(stack)) {
            Item widget147 = stack.getItem();
            if (!(widget147 instanceof BlockItem) || !(((BlockItem)widget147).getBlock() instanceof ShulkerBoxBlock)) {
               if (stack.get(DataComponentTypes.WRITTEN_BOOK_CONTENT) != null || stack.get(DataComponentTypes.WRITABLE_BOOK_CONTENT) != null) {
                  this.close();
                  Mc.client.setScreen(new BookScreen(Contents.create(stack)));
                  callbackInfoReturnable.setReturnValue(true);
               }

               return;
            }
         }

         callbackInfoReturnable.setReturnValue(StackComponentTypeShulkerBoxScreen.isColor10(this.focusedSlot.getStack(), h));
      }
   }

   @Inject(method = "mouseDragged(DDIDD)Z", at = @At("TAIL"))
   private void hookMouseDragged(double event558, double event559, int event560, double event561, double event562, CallbackInfoReturnable callbackInfoReturnable) {
      MouseDraggedEvent mouseDraggedEvent = new MouseDraggedEvent();
      EventBusImpl.INSTANCE.computeEvent2(mouseDraggedEvent);
      if (event560 == 0 && !this.doubleClicking && mouseDraggedEvent.isCancelled()) {
         Slot event563 = this.getSlotAt(event558, event559);
         if (event563 != null && event563.hasStack() && hasShiftDown()) {
            this.onMouseClick(event563, event563.id, event560, SlotActionType.QUICK_MOVE);
         }
      }
   }

   @Inject(method = "tick()V", at = @At("HEAD"))
   private void tick(CallbackInfo callbackInfo) {
      if (Tooltips.createColor26().isWidget5()) {
         Tooltips.createColor26().computeWidget9();
      }
   }

   @Inject(method = "drawMouseoverTooltip(Lnet/minecraft/client/gui/DrawContext;II)V", at = @At("HEAD"), cancellable = true)
   private void renderHook(DrawContext context, int event564, int event565, CallbackInfo callbackInfo) {
      if (Tooltips.createColor26().isWidget5()) {
         Tooltips.createColor26().computeEvent54(context, event564, event565);
      }

      if (this.focusedSlot != null) {
         RenderHookEvent renderHookEvent = new RenderHookEvent(context, this.focusedSlot.getStack(), event564, event565);
         EventBusImpl.INSTANCE.computeEvent2(renderHookEvent);
         if (renderHookEvent.isCancelled()) {
            callbackInfo.cancel();
         }
      }
   }

   @Inject(method = "mouseClicked(DDI)Z", at = @At("HEAD"))
   private void mouseClickedHook(double event566, double event567, int event568, CallbackInfoReturnable callbackInfoReturnable) {
      if (Tooltips.createColor26().isWidget5()) {
         Tooltips.createColor26().setSlot(event566, event567, event568);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      if (Tooltips.createColor26().isWidget5()) {
         Tooltips.createColor26().setSlot2(this.focusedSlot, verticalAmount);
      }

      return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
   }
}
