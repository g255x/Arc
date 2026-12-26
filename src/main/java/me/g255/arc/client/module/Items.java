package me.g255.arc.client.module;

import java.util.Iterator;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.module.hud.RenderModule;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Items extends RenderModule {
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("HideEmpty", "", true));
   Setting booleanSetting2_1 = this.registerSetting(new BooleanSetting("Crystal", "", true));
   Setting booleanSetting3 = this.registerSetting(new BooleanSetting("XP", "", true));
   Setting booleanSetting4 = this.registerSetting(new BooleanSetting("Pearl", "", true));
   Setting booleanSetting5 = this.registerSetting(new BooleanSetting("Obsidian", "", true));
   Setting booleanSetting6 = this.registerSetting(new BooleanSetting("E-GApple", "", true));
   Setting booleanSetting7 = this.registerSetting(new BooleanSetting("GApple", "", true));
   Setting booleanSetting8 = this.registerSetting(new BooleanSetting("Totem", "", true));
   Setting booleanSetting9 = this.registerSetting(new BooleanSetting("Web", "", true));
   Setting booleanSetting10 = this.registerSetting(new BooleanSetting("Anchor", "", true));
   Setting booleanSetting11 = this.registerSetting(new BooleanSetting("Glowstone", "", true));
   Setting booleanSetting12 = this.registerSetting(new BooleanSetting("Piston", "", true));
   Setting booleanSetting13 = this.registerSetting(new BooleanSetting("RedStone", "", true));
   Setting booleanSetting14 = this.registerSetting(new BooleanSetting("EnderChest", "", true));
   Setting booleanSetting15 = this.registerSetting(new BooleanSetting("Firework", "", true));
   Setting numberSetting1_1 = this.registerSetting(new NumberSetting("Offset", "", 0, 18, 30));
   float prevAnchor;
   int nextAnchor;
   int targetAnchor;
   ItemStack stack = new ItemStack(net.minecraft.item.Items.END_CRYSTAL);
   ItemStack oldAnchor = new ItemStack(net.minecraft.item.Items.EXPERIENCE_BOTTLE);
   ItemStack anchor2 = new ItemStack(net.minecraft.item.Items.ENDER_PEARL);
   ItemStack anchor3 = new ItemStack(net.minecraft.item.Items.OBSIDIAN);
   ItemStack anchor4 = new ItemStack(net.minecraft.item.Items.ENCHANTED_GOLDEN_APPLE);
   ItemStack anchor5 = new ItemStack(net.minecraft.item.Items.GOLDEN_APPLE);
   ItemStack anchor6 = new ItemStack(net.minecraft.item.Items.TOTEM_OF_UNDYING);
   ItemStack anchor7 = new ItemStack(net.minecraft.item.Items.COBWEB);
   ItemStack anchor8 = new ItemStack(net.minecraft.item.Items.RESPAWN_ANCHOR);
   ItemStack currentAnchor = new ItemStack(net.minecraft.item.Items.GLOWSTONE);
   ItemStack lastAnchor = new ItemStack(net.minecraft.item.Items.PISTON);
   ItemStack firstAnchor = new ItemStack(net.minecraft.item.Items.REDSTONE_BLOCK);
   ItemStack tempAnchor = new ItemStack(net.minecraft.item.Items.ENDER_CHEST);
   ItemStack newAnchor = new ItemStack(net.minecraft.item.Items.FIREWORK_ROCKET);

   public Items() {
      super("Items", "");
   }

   @EventListener
   public void setCrystal(TickEntitiesPreEvent tickEntitiesPreEvent) {
      this.prevAnchor = 0.0F;
      if ((Boolean)this.booleanSetting2_1.getValue()) {
         ItemStack crystal406 = this.stack;
         int crystal407 = this.computeSetting26(net.minecraft.item.Items.END_CRYSTAL);
         crystal406.setCount(crystal407);
      }

      if ((Boolean)this.booleanSetting3.getValue()) {
         ItemStack crystal408 = this.oldAnchor;
         int crystal409 = this.computeSetting26(net.minecraft.item.Items.EXPERIENCE_BOTTLE);
         crystal408.setCount(crystal409);
      }

      if ((Boolean)this.booleanSetting4.getValue()) {
         ItemStack surroundBlock96 = this.anchor2;
         int surroundBlock97 = this.computeSetting26(net.minecraft.item.Items.ENDER_PEARL);
         surroundBlock96.setCount(surroundBlock97);
      }

      if ((Boolean)this.booleanSetting5.getValue()) {
         ItemStack surroundBlock98 = this.anchor3;
         int surroundBlock99 = this.computeSetting26(net.minecraft.item.Items.OBSIDIAN);
         surroundBlock98.setCount(surroundBlock99);
      }

      if ((Boolean)this.booleanSetting6.getValue()) {
         ItemStack surroundBlock100 = this.anchor4;
         int surroundBlock101 = this.computeSetting26(net.minecraft.item.Items.ENCHANTED_GOLDEN_APPLE);
         surroundBlock100.setCount(surroundBlock101);
      }

      if ((Boolean)this.booleanSetting7.getValue()) {
         ItemStack totem56 = this.anchor5;
         int totem57 = this.computeSetting26(net.minecraft.item.Items.GOLDEN_APPLE);
         totem56.setCount(totem57);
      }

      if ((Boolean)this.booleanSetting8.getValue()) {
         ItemStack totem58 = this.anchor6;
         int totem59 = this.computeSetting26(net.minecraft.item.Items.TOTEM_OF_UNDYING);
         totem58.setCount(totem59);
      }

      if ((Boolean)this.booleanSetting9.getValue()) {
         ItemStack anchor45 = this.anchor7;
         int anchor46 = this.computeSetting26(net.minecraft.item.Items.COBWEB);
         anchor45.setCount(anchor46);
      }

      if ((Boolean)this.booleanSetting10.getValue()) {
         ItemStack anchor47 = this.anchor8;
         int anchor48 = this.computeSetting26(net.minecraft.item.Items.RESPAWN_ANCHOR);
         anchor47.setCount(anchor48);
      }

      if ((Boolean)this.booleanSetting11.getValue()) {
         ItemStack anchor49 = this.currentAnchor;
         int anchor50 = this.computeSetting26(net.minecraft.item.Items.GLOWSTONE);
         anchor49.setCount(anchor50);
      }

      if ((Boolean)this.booleanSetting12.getValue()) {
         ItemStack setting457 = this.lastAnchor;
         int setting458 = this.computeWidget13();
         setting457.setCount(setting458);
      }

      if ((Boolean)this.booleanSetting13.getValue()) {
         ItemStack setting459 = this.firstAnchor;
         int setting460 = this.computeSetting26(net.minecraft.item.Items.REDSTONE_BLOCK);
         setting459.setCount(setting460);
      }

      if ((Boolean)this.booleanSetting14.getValue()) {
         ItemStack setting461 = this.tempAnchor;
         int setting462 = this.computeSetting26(net.minecraft.item.Items.ENDER_CHEST);
         setting461.setCount(setting462);
      }

      if ((Boolean)this.booleanSetting15.getValue()) {
         ItemStack setting463 = this.newAnchor;
         int setting464 = this.computeSetting26(net.minecraft.item.Items.FIREWORK_ROCKET);
         setting463.setCount(setting464);
      }

      if (this.prevAnchor > 16.0F && (Integer)this.numberSetting1_1.getValue() > 16) {
         this.prevAnchor = this.prevAnchor - ((Integer)this.numberSetting1_1.getValue() - 16);
      }
   }

   @Override
   public void onPreRender() {
   }

   @Override
   public void render(DrawContext context) {
      this.nextAnchor = (int)(this.add() - ((Integer)this.numberSetting1_1.getValue()).intValue());
      this.targetAnchor = (int)this.computeSetting21();
      if ((Boolean)this.booleanSetting2_1.getValue()) {
         this.computeSetting27(this.stack, context);
      }

      if ((Boolean)this.booleanSetting3.getValue()) {
         this.computeSetting27(this.oldAnchor, context);
      }

      if ((Boolean)this.booleanSetting4.getValue()) {
         this.computeSetting27(this.anchor2, context);
      }

      if ((Boolean)this.booleanSetting5.getValue()) {
         this.computeSetting27(this.anchor3, context);
      }

      if ((Boolean)this.booleanSetting6.getValue()) {
         this.computeSetting27(this.anchor4, context);
      }

      if ((Boolean)this.booleanSetting7.getValue()) {
         this.computeSetting27(this.anchor5, context);
      }

      if ((Boolean)this.booleanSetting8.getValue()) {
         this.computeSetting27(this.anchor6, context);
      }

      if ((Boolean)this.booleanSetting9.getValue()) {
         this.computeSetting27(this.anchor7, context);
      }

      if ((Boolean)this.booleanSetting10.getValue()) {
         this.computeSetting27(this.anchor8, context);
      }

      if ((Boolean)this.booleanSetting11.getValue()) {
         this.computeSetting27(this.currentAnchor, context);
      }

      if ((Boolean)this.booleanSetting12.getValue()) {
         this.computeSetting27(this.lastAnchor, context);
      }

      if ((Boolean)this.booleanSetting13.getValue()) {
         this.computeSetting27(this.firstAnchor, context);
      }

      if ((Boolean)this.booleanSetting14.getValue()) {
         this.computeSetting27(this.tempAnchor, context);
      }

      if ((Boolean)this.booleanSetting15.getValue()) {
         this.computeSetting27(this.newAnchor, context);
      }
   }

   @Override
   public float getCornerOffsetX() {
      return this.prevAnchor + super.getCornerOffsetX();
   }

   @Override
   public float getCornerOffsetY() {
      return 16.0F + super.getCornerOffsetY();
   }

   public int computeWidget12(Item widget224) {
      int widget225 = 0;
      Iterator widget226 = client.player.playerScreenHandler.slots.iterator();

      while (widget226.hasNext()) {
         ItemStack widget227 = ((Slot)widget226.next()).getStack();
         if (widget227.getItem() == widget224) {
            widget225 += widget227.getCount();
         }
      }

      return widget225;
   }

   private int computeWidget13() {
      int widget228 = 0;
      Iterator widget229 = client.player.playerScreenHandler.slots.iterator();

      while (widget229.hasNext()) {
         ItemStack widget230 = ((Slot)widget229.next()).getStack();
         if (widget230.getItem() == net.minecraft.item.Items.PISTON || widget230.getItem() == net.minecraft.item.Items.STICKY_PISTON) {
            widget228 += widget230.getCount();
         }
      }

      return Math.max(widget228, 0);
   }

   private int computeSetting26(Item setting465) {
      int setting466 = this.computeWidget12(setting465);
      if (setting466 == 0) {
         if ((Boolean)this.booleanSetting1_1.getValue()) {
            return setting466;
         }

         this.prevAnchor = this.prevAnchor + ((Integer)this.numberSetting1_1.getValue()).intValue();
         return 114514;
      } else {
         this.prevAnchor = this.prevAnchor + ((Integer)this.numberSetting1_1.getValue()).intValue();
         return setting466;
      }
   }

   private void computeSetting27(ItemStack setting467, DrawContext context) {
      if (setting467.getCount() != 0) {
         this.nextAnchor = this.nextAnchor + (Integer)this.numberSetting1_1.getValue();
         if (setting467.getCount() == 114514) {
            int setting468 = this.targetAnchor;
            int setting469 = this.nextAnchor;
            context.drawItem(setting467, setting469, setting468);
         } else {
            int setting470 = this.targetAnchor;
            int setting471 = this.nextAnchor;
            context.drawItem(setting467, setting471, setting470);
            context.getMatrices().push();
            context.getMatrices().translate(0.0F, 0.0F, 200.0F);
            this.getColor16(context, String.valueOf(setting467.getCount()), this.nextAnchor + 17 - RenderUtils.getTextWidth(String.valueOf(setting467.getCount())), this.targetAnchor + 9, -1);
            context.getMatrices().pop();
         }
      }
   }
}
