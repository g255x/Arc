package me.g255.arc.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.Arrays;
import net.minecraft.block.Block;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.BookScreen;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.client.gui.screen.ingame.BookScreen.Contents;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryWrapper.WrapperLookup;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.Mc;
import me.g255.arc.client.mixin.ContainerComponentMixin;

public class StackComponentTypeShulkerBoxScreen extends ShulkerBoxScreen {
   private final Identifier id = Identifier.of("textures/gui/container/shulker_box.png");
   private final ItemStack[] stacks;
   private final ItemStack stack;

   public StackComponentTypeShulkerBoxScreen(ItemStack shulkerStack, ItemStack[] stacks2) {
      super(
         new ShulkerBoxScreenHandler(Bootstrap.isMouse2() ? 999 : 0, Mc.client.player.getInventory(), new SimpleInventory(stacks2)),
         Mc.client.player.getInventory(),
         shulkerStack.getName()
      );
      this.stacks = stacks2;
      this.stack = shulkerStack;
   }

   public static Color createColor21(ItemStack color42) {
      Item color43 = color42.getItem();
      if (color43 instanceof BlockItem) {
         Block block2 = ((BlockItem)color43).getBlock();
         if (block2 instanceof ShulkerBoxBlock) {
            DyeColor dyeColor = ((ShulkerBoxBlock)block2).getColor();
            if (dyeColor == null) {
               return Color.WHITE;
            }

            int color44 = dyeColor.getEntityColor();
            return new Color(color44);
         }
      }

      return Color.WHITE;
   }

   public static boolean isColor10(ItemStack color45, ItemStack[] stacks2) {
      if (!isWidget4(color45)) {
         Item color46 = color45.getItem();
         if (!(color46 instanceof BlockItem) || !(((BlockItem)color46).getBlock() instanceof ShulkerBoxBlock)) {
            return false;
         }
      }

      computeIndex4(color45, stacks2);
      MinecraftClient widget82 = Mc.client;
      StackComponentTypeShulkerBoxScreen stackComponentTypeShulkerBoxScreen = new StackComponentTypeShulkerBoxScreen(color45, stacks2);
      widget82.setScreen((Screen)stackComponentTypeShulkerBoxScreen);
      return true;
   }

   public static boolean isWidget4(ItemStack widget83) {
      ComponentType componentType = DataComponentTypes.CONTAINER;
      ContainerComponentMixin containerComponentMixin = (ContainerComponentMixin)widget83.get(componentType);
      if (containerComponentMixin != null && !containerComponentMixin.getStacks().isEmpty()) {
         return true;
      }

      NbtComponent nbtComponent = NbtComponent.DEFAULT;
      ComponentType componentType2 = DataComponentTypes.BLOCK_ENTITY_DATA;
      NbtCompound nbtCompound = ((NbtComponent)widget83.getOrDefault(componentType2, nbtComponent)).getNbt();
      return nbtCompound != null && nbtCompound.contains("Items", 9);
   }

   public static void computeIndex4(ItemStack index45, ItemStack[] stacks2) {
      ItemStack index46 = ItemStack.EMPTY;
      Arrays.fill(stacks2, index46);
      ComponentMap componentMap = index45.getComponents();
      ComponentType componentType = DataComponentTypes.CONTAINER;
      if (componentMap.contains(componentType)) {
         ComponentType componentType2 = DataComponentTypes.CONTAINER;
         DefaultedList defaultedList = ((ContainerComponentMixin)componentMap.get(componentType2)).getStacks();
         int index47 = 0;
         if (0 < defaultedList.size()) {
            while (true) {
               if (index47 < stacks2.length) {
                  int index48 = index47;
                  stacks2[index47] = (ItemStack)defaultedList.get(index48);
               }

               do {
                  if (++index47 >= defaultedList.size()) {
                     return;
                  }
               } while (index47 < 0);
            }
         }
      } else {
         ComponentType componentType3 = DataComponentTypes.BLOCK_ENTITY_DATA;
         if (componentMap.contains(componentType3)) {
            ComponentType componentType4 = DataComponentTypes.BLOCK_ENTITY_DATA;
            NbtComponent nbtComponent = (NbtComponent)componentMap.get(componentType4);
            if (nbtComponent.contains("Items")) {
               NbtList nbtList = (NbtList)nbtComponent.getNbt().get("Items");

               for (int index49 = 0; index49 < nbtList.size(); index49++) {
                  int oldSlot = index49;
                  byte slot2 = nbtList.getCompound(oldSlot).getByte("Slot");
                  if (slot2 >= 0 && slot2 < stacks2.length) {
                     DynamicRegistryManager slot3 = Mc.client.player.getRegistryManager();
                     int widget84 = index49;
                     NbtCompound nbtCompound = nbtList.getCompound(widget84);
                     stacks2[slot2] = ItemStack.fromNbtOrEmpty((WrapperLookup)slot3, nbtCompound);
                  }
               }
            }
         }
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 2 && this.focusedSlot != null && !this.focusedSlot.getStack().isEmpty() && Mc.client.player.currentScreenHandler.getCursorStack().isEmpty()
         )
       {
         ItemStack widget85 = this.focusedSlot.getStack();
         if (isWidget4(widget85)) {
            return isColor10(this.focusedSlot.getStack(), this.stacks);
         }

         Item widget86 = widget85.getItem();
         if (widget86 instanceof BlockItem && ((BlockItem)widget86).getBlock() instanceof ShulkerBoxBlock) {
            return isColor10(this.focusedSlot.getStack(), this.stacks);
         }

         ComponentType componentType = DataComponentTypes.WRITTEN_BOOK_CONTENT;
         if (widget85.get(componentType) == null) {
            ComponentType componentType2 = DataComponentTypes.WRITABLE_BOOK_CONTENT;
            if (widget85.get(componentType2) == null) {
               return true;
            }
         }

         this.close();
         MinecraftClient widget87 = Mc.client;
         BookScreen bookScreen = new BookScreen(Contents.create(widget85));
         widget87.setScreen((Screen)bookScreen);
         return true;
      } else {
         return true;
      }
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      return false;
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode != 256 && !Mc.client.options.inventoryKey.matchesKey(keyCode, scanCode)) {
         return false;
      }

      this.close();
      return true;
   }

   public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 256) {
         this.close();
         return true;
      } else {
         return false;
      }
   }

   protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
      Color color = createColor21(this.stack);
      RenderSystem.setShader(GameRenderer::getPositionTexProgram);
      RenderSystem.setShaderColor(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
      int shader6 = (this.width - this.backgroundWidth) / 2;
      int shader7 = (this.height - this.backgroundHeight) / 2;
      int shader8 = this.backgroundHeight;
      int shader9 = this.backgroundWidth;
      Identifier shader10 = this.id;
      context.drawTexture(shader10, shader6, shader7, 0, 0, shader9, shader8);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }
}
