package me.g255.arc.client.module.misc;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.render.MapRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.map.MapState;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.joml.Vector2d;
import me.g255.arc.client.event.render.RenderHookEvent;
import me.g255.arc.client.gui.StackComponentTypeShulkerBoxScreen;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.mixin.ContainerComponentMixin;
import me.g255.arc.client.model.ShulkerCompact;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Tooltips extends ClientModule {
   private static final ItemStack[] module67 = new ItemStack[27];
   public static Tooltips INSTANCE;
   Setting shulkers = this.registerSetting(new BooleanSetting("Shulkers", "Renders all the contents of shulkers in tooltips", true));
   Setting shulkersIcon = this.registerSetting(new BooleanSetting("ShulkersIcon", "Draw the first item in the Shulker Box on the Shulker Box", true));
   Setting multi = this.registerSetting(new BooleanSetting("Multi", " ", true, this::isMultiVisible));
   Setting shulkersPeek = this.registerSetting(new BooleanSetting("ShulkersPeek", "Peek the shulkerbox when you middle click", true));
   Setting module68 = this.registerSetting(new BooleanSetting("Maps", "Renders a preview of maps in tooltips", false));
   Setting shulkerScreen = this.registerSetting(new BooleanSetting("ShulkerScreen", "Renders all the contents of shulkers on screen", true));
   public Setting compact = this.registerSetting(new BooleanSetting("Compact", "Compact shulkers items", true, this::isCompactVisible));
   Setting allowRightSide = this.registerSetting(new BooleanSetting("AllowRightSide", "When the left side is full, render on the right side", true, this::isAllowRightSideVisible));
   Setting tooltips = this.registerSetting(new BooleanSetting("Tooltips", "Render item info when you hovering", true, this::isTooltipsVisible));
   private static final int setting64 = 2;
   private static final int setting65 = 20;
   private static final int setting66 = 18;
   private final Vector2d vector2d = new Vector2d();
   private int setting67;
   private int setting68;
   private int setting69;
   private int setting70;
   private int setting71;
   private int setting72;
   private float color4;
   private static final int color5 = new Color(0, 0, 0, 100).getRGB();
   private final ObjectList objectList = ObjectLists.synchronize(new ObjectArrayList());

   public Tooltips() {
      super("Tooltips", "Renders detailed tooltips showing items", ModuleCategory.MOVEMENT25);
      INSTANCE = this;
   }

   public static Tooltips createColor26() {
      return INSTANCE;
   }

   public boolean isWidget5() {
      boolean oldIsWidget;
      if (this.isEnabled() && (Boolean)this.shulkerScreen.getValue()) {
         oldIsWidget = true;
      } else {
         oldIsWidget = false;
      }

      return oldIsWidget;
   }

   public boolean isWidget6() {
      return (Boolean)this.shulkersIcon.getValue();
   }

   public boolean isItemStack5() {
      return (Boolean)this.shulkersPeek.getValue();
   }

   public void createItemStack6(DrawContext context2, ItemStack stack, int itemStack15, int itemStack16) {
      if (this.isEnabled() && this.isWidget6()) {
         Item itemStack17 = stack.getItem();
         if (itemStack17 instanceof BlockItem && ((BlockItem)itemStack17).getBlock() instanceof ShulkerBoxBlock) {
            ComponentMap componentMap = stack.getComponents();
            ComponentMap itemStack18 = componentMap;
            ComponentType componentType = DataComponentTypes.CONTAINER;
            if (itemStack18.contains(componentType)) {
               itemStack18 = componentMap;
               ComponentType componentType2 = DataComponentTypes.CONTAINER;
               DefaultedList defaultedList = ((ContainerComponentMixin)itemStack18.get(componentType2)).getStacks();
               ArrayList arrayList = new ArrayList();
               int scale9 = 0;
               Iterator scale10 = defaultedList.iterator();

               while (scale10.hasNext()) {
                  ItemStack scale11 = (ItemStack)scale10.next();
                  if (!scale11.isEmpty()) {
                     if (!(Boolean)this.multi.getValue()) {
                        context2.getMatrices().push();
                        context2.getMatrices().scale(0.5F, 0.5F, 1.0F);
                        context2.getMatrices().translate(0.0F, 0.0F, 100.0F);
                        int scale12 = itemStack15 * 2 + 17;
                        int scale13 = itemStack16 * 2 + 15;
                        int scale14 = scale12;
                        context2.drawItem(scale11, scale14, scale13);
                        context2.getMatrices().pop();
                        return;
                     }

                     ArrayList matrix216 = arrayList;
                     Item matrix217 = scale11.getItem();
                     if (!matrix216.contains(matrix217)) {
                        if (++scale9 == 5) {
                           return;
                        }

                        context2.getMatrices().push();
                        MatrixStack matrices = context2.getMatrices();
                        double matrix218 = itemStack15;
                        int matrix219 = scale9 % 2;
                        double matrix220 = matrix218;
                        MatrixStack matrices2 = matrices;
                        double matrix221;
                        if (matrix219 == 1) {
                           MatrixStack matrices3 = matrices2;
                           matrix220 = 0.5;
                           matrix221 = matrix220;
                           matrices2 = matrices3;
                        } else {
                           MatrixStack matrices4 = matrices2;
                           matrix220 = 8.5;
                           matrix221 = matrix220;
                           matrices2 = matrices4;
                        }

                        MatrixStack matrices5 = matrices2;
                        matrix218 = matrix221 + matrix220;
                        matrix220 = itemStack16;
                        matrix221 = matrix218;
                        matrices2 = matrices5;
                        double matrix222;
                        if (scale9 <= 2) {
                           MatrixStack matrices6 = matrices2;
                           matrix220 = -0.5;
                           matrix221 = matrix220;
                           matrix222 = matrix221;
                           matrices2 = matrices6;
                        } else {
                           MatrixStack matrices7 = matrices2;
                           matrix220 = 7.5;
                           matrix221 = matrix220;
                           matrix222 = matrix221;
                           matrices2 = matrices7;
                        }

                        MatrixStack matrices8 = matrices2;
                        double matrix223 = matrix221 + matrix220;
                        matrices8.translate(matrix222, matrix223, 100.0);
                        context2.getMatrices().scale(0.5F, 0.5F, 1.0F);
                        context2.drawItem(scale11, 0, 0);
                        context2.getMatrices().pop();
                        ArrayList event1045 = arrayList;
                        Item event1046 = scale11.getItem();
                        event1045.add(event1046);
                     }
                  }
               }
            }
         }
      }
   }

   @EventListener
   public void computeEvent53(RenderHookEvent renderHookEvent) {
      ItemStack stack = renderHookEvent.getStack();
      if (!stack.isEmpty()) {
         label40:
         if ((Boolean)this.shulkers.getValue()) {
            int event1047;
            if (!StackComponentTypeShulkerBoxScreen.isWidget4(stack)) {
               Item event1048 = stack.getItem();
               if (!(event1048 instanceof BlockItem) || !(((BlockItem)event1048).getBlock() instanceof ShulkerBoxBlock)) {
                  break label40;
               }

               StackComponentTypeShulkerBoxScreen.computeIndex4(stack, module67);
               renderHookEvent.cancel();
               renderHookEvent.context.getMatrices().push();
               renderHookEvent.context.getMatrices().translate(0.0F, 0.0F, 600.0F);
               MatrixStack event1049 = renderHookEvent.context.getMatrices();
               double event1050 = renderHookEvent.computeItemStack5() + 8.0;
               MatrixStack matrices = event1049;
               double event1051 = renderHookEvent.computeItemStack6() - 21.0;
               int event1052 = ColorHelper3.getInstance().createSetting91(170);
               double event1053 = event1051;
               RenderUtils.renderMatrix30(matrices, event1050, event1053, 150.0, 13.0, event1052);
               RenderUtils.createMatrix8(renderHookEvent.computeItemStack5() + 8.0, renderHookEvent.computeItemStack6() - 21.0, renderHookEvent.computeItemStack5() + 158.0, renderHookEvent.computeItemStack6() - 8.0);
               DrawContext context2 = renderHookEvent.getContext();
               String str = stack.getName().getString();
               DrawContext context3 = context2;
               float event1054 = renderHookEvent.computeItemStack5() + 11.0F;
               float event1055 = renderHookEvent.computeItemStack6() - 18.0F;
               float event1056 = event1054;
               RenderUtils.computeGlyph3(context3, str, event1056, event1055, -1);
               RenderUtils.createFramebuffer4();
               event1049 = renderHookEvent.context.getMatrices();
               event1050 = renderHookEvent.computeItemStack5() + 8.0;
               matrices = event1049;
               event1053 = renderHookEvent.computeItemStack6() - 8.0;
               RenderUtils.renderMatrix30(matrices, event1050, event1053, 150.0, 55.0, 1996488704);
               event1047 = 0;
               int event1057 = module67.length;
               DrawContext context4 = renderHookEvent.context;
               ItemStack event1058 = module67[0];
               int event1059 = renderHookEvent.computeItemStack5() + 0 % 9 * 16 + 9;
               int event1060 = renderHookEvent.computeItemStack6() + 0 / 9 * 16 - 5;
               int event1061 = event1059;
               ItemStack event1062 = event1058;
               context4.drawItem(event1062, event1061, event1060);
               ItemStack event1063 = module67[0];
               TextRenderer textRenderer2 = client.textRenderer;
               DrawContext context5 = renderHookEvent.context;
               int event1064 = renderHookEvent.computeItemStack5() + 0 % 9 * 16 + 9;
               event1052 = renderHookEvent.computeItemStack6() + 0 / 9 * 16 - 5;
               int event1065 = event1064;
               context5.drawItemInSlot(textRenderer2, event1063, event1065, event1052);
               event1047++;
            } else {
               StackComponentTypeShulkerBoxScreen.computeIndex4(stack, module67);
               renderHookEvent.cancel();
               renderHookEvent.context.getMatrices().push();
               renderHookEvent.context.getMatrices().translate(0.0F, 0.0F, 600.0F);
               MatrixStack matrices2 = renderHookEvent.context.getMatrices();
               double event1066 = renderHookEvent.computeItemStack5() + 8.0;
               MatrixStack matrices3 = matrices2;
               double event1067 = renderHookEvent.computeItemStack6() - 21.0;
               int event1068 = ColorHelper3.getInstance().createSetting91(170);
               double event1069 = event1067;
               RenderUtils.renderMatrix30(matrices3, event1066, event1069, 150.0, 13.0, event1068);
               RenderUtils.createMatrix8(renderHookEvent.computeItemStack5() + 8.0, renderHookEvent.computeItemStack6() - 21.0, renderHookEvent.computeItemStack5() + 158.0, renderHookEvent.computeItemStack6() - 8.0);
               DrawContext context6 = renderHookEvent.getContext();
               String event1070 = stack.getName().getString();
               DrawContext context7 = context6;
               float event1071 = renderHookEvent.computeItemStack5() + 11.0F;
               float event1072 = renderHookEvent.computeItemStack6() - 18.0F;
               float event1073 = event1071;
               RenderUtils.computeGlyph3(context7, event1070, event1073, event1072, -1);
               RenderUtils.createFramebuffer4();
               matrices2 = renderHookEvent.context.getMatrices();
               event1066 = renderHookEvent.computeItemStack5() + 8.0;
               matrices3 = matrices2;
               event1069 = renderHookEvent.computeItemStack6() - 8.0;
               RenderUtils.renderMatrix30(matrices3, event1066, event1069, 150.0, 55.0, 1996488704);
               event1047 = 0;
            }

            while (event1047 < module67.length) {
               DrawContext context8 = renderHookEvent.context;
               ItemStack event1074 = module67[event1047];
               int event1075 = renderHookEvent.computeItemStack5() + event1047 % 9 * 16 + 9;
               int event1076 = renderHookEvent.computeItemStack6() + event1047 / 9 * 16 - 5;
               int event1077 = event1075;
               ItemStack event1078 = event1074;
               context8.drawItem(event1078, event1077, event1076);
               ItemStack event1079 = module67[event1047];
               TextRenderer textRenderer3 = client.textRenderer;
               DrawContext context9 = renderHookEvent.context;
               int event1080 = renderHookEvent.computeItemStack5() + event1047 % 9 * 16 + 9;
               int event1081 = renderHookEvent.computeItemStack6() + event1047 / 9 * 16 - 5;
               int event1082 = event1080;
               context9.drawItemInSlot(textRenderer3, event1079, event1082, event1081);
               event1047++;
            }

            renderHookEvent.context.getMatrices().pop();
            return;
         }

         if ((Boolean)this.module68.getValue() && stack.getItem() instanceof FilledMapItem) {
            renderHookEvent.cancel();
            renderHookEvent.context.getMatrices().push();
            renderHookEvent.context.getMatrices().translate(0.0F, 0.0F, 600.0F);
            MatrixStack matrices4 = renderHookEvent.context.getMatrices();
            double event1083 = renderHookEvent.computeItemStack5() + 8.0;
            MatrixStack matrices5 = matrices4;
            double event1084 = renderHookEvent.computeItemStack6() - 21.0;
            int event1085 = ColorHelper3.getInstance().createSetting91(170);
            double event1086 = event1084;
            RenderUtils.renderMatrix30(matrices5, event1083, event1086, 128.0, 13.0, event1085);
            RenderUtils.createMatrix8(renderHookEvent.computeItemStack5() + 8.0, renderHookEvent.computeItemStack6() - 21.0, renderHookEvent.computeItemStack5() + 132.0, renderHookEvent.computeItemStack6() - 8.0);
            DrawContext context10 = renderHookEvent.getContext();
            String event1087 = stack.getName().getString();
            DrawContext context11 = context10;
            float event1088 = renderHookEvent.computeItemStack5() + 11.0F;
            float event1089 = renderHookEvent.computeItemStack6() - 18.0F;
            float event1090 = event1088;
            RenderUtils.computeGlyph3(context11, event1087, event1090, event1089, -1);
            RenderUtils.createFramebuffer4();
            matrices4 = renderHookEvent.getContext().getMatrices();
            float event1091 = renderHookEvent.computeItemStack6() - 8.0F;
            float event1092 = renderHookEvent.computeItemStack5() + 8.0F;
            matrices4.translate(event1092, event1091, 0.0F);
            ItemStack event1093 = stack;
            ComponentType componentType = DataComponentTypes.MAP_ID;
            MapIdComponent mapIdComponent = (MapIdComponent)event1093.get(componentType);
            MapIdComponent mapIdComponent2 = mapIdComponent;
            ClientWorld world2 = client.world;
            MapState mapState = FilledMapItem.getMapState(mapIdComponent2, (World)world2);
            if (mapState != null) {
               MapRenderer mapRenderer = client.gameRenderer.getMapRenderer();
               Immediate immediate = renderHookEvent.getContext().getVertexConsumers();
               MatrixStack matrices6 = renderHookEvent.getContext().getMatrices();
               mapRenderer.draw(matrices6, (VertexConsumerProvider)immediate, mapIdComponent, mapState, true, 1);
            }

            renderHookEvent.context.getMatrices().pop();
         }
      }
   }

   public void computeEvent54(DrawContext context2, double event1094, double event1095) {
      this.color4 = 1.0F;
      this.setting71 = 2;
      int event1096;
      if ((Boolean)this.allowRightSide.getValue()) {
         event1096 = 2;
      } else {
         event1096 = 2 + this.setting68;
      }

      this.setting72 = event1096 + 9;
      context2.getMatrices().push();
      MatrixStack matrix224 = context2.getMatrices();
      float matrix225 = this.color4;
      float matrix226 = this.color4;
      matrix224.scale(matrix226, matrix225, 1.0F);
      ObjectListIterator objectListIterator = this.getObjectList().iterator();

      label33:
      while (objectListIterator.hasNext()) {
         ShulkerCompact shulkerCompact = (ShulkerCompact)objectListIterator.next();
         this.setWidget3(shulkerCompact);
         if (this.setting72 >= context2.getScaledWindowHeight() / this.color4 && (Boolean)this.allowRightSide.getValue()) {
            this.setting72 = 2 + this.setting68 + 9;

            while (true) {
               float scale15 = 20.0F * this.color4;
               this.setting71 = (int)((context2.getScaledWindowWidth() - this.setting70 * scale15 - 2.0F) / this.color4);
               this.setColor2(context2, shulkerCompact, event1094, event1095);
               if (!objectListIterator.hasNext()) {
                  break label33;
               }

               shulkerCompact = (ShulkerCompact)objectListIterator.next();
               this.setWidget3(shulkerCompact);
               if (this.setting72 >= context2.getScaledWindowHeight() / this.color4 && (Boolean)this.allowRightSide.getValue()) {
               }
            }
         }

         this.setColor2(context2, shulkerCompact, event1094, event1095);
      }

      context2.draw();
      context2.getMatrices().pop();
      this.setting67 = this.setting72 - this.setting68;
      this.vector2d.set(0.0);
   }

   private void setColor2(DrawContext context2, ShulkerCompact shulkerCompact, double color142, double color143) {
      int color144 = this.setting70 * 18;
      int color145 = this.setting69 * 20;
      int color146 = color144 + 2 * this.setting70;
      int color147 = this.setting71;
      int color148 = this.setting72;
      int color149 = 0;
      if (this.setting72 * this.color4 < context2.getScaledWindowHeight()) {
         label39: {
            label38: {
               this.computeScale(context2, color147, color148, color146, shulkerCompact.color());
               RenderUtils.computeGlyph3(context2, shulkerCompact.shulker().getName().getString(), color147, color148 - 9, -1);
               Iterator color150 = shulkerCompact.stacks().iterator();
               if (color150.hasNext()) {
                  ItemStack stack = (ItemStack)color150.next();
                  if (shulkerCompact.compact() && stack.isEmpty()) {
                     break label38;
                  }

                  do {
                     int color151 = color147 + color149 % 9 * 20 + 2;
                     int itemStack19 = color148 + color149 / 9 * 18 + 2;
                     this.createSlot4(context2, stack, color151, itemStack19);
                     if (this.isFlag33(color142, color143, color151, itemStack19)) {
                        this.createSlot5(context2, stack, color142, color143);
                     }

                     color149++;
                     if (!color150.hasNext()) {
                        break;
                     }

                     stack = (ItemStack)color150.next();
                  } while (!shulkerCompact.compact() || !stack.isEmpty());
               }

               if (color149 != 0) {
                  break label39;
               }
            }

            if (shulkerCompact.compact()) {
               ItemStack vector74 = shulkerCompact.shulker();
               int vector75 = color147 + 2;
               int vector76 = this.setting72 + 2;
               int vector77 = vector75;
               ItemStack vector78 = vector74;
               context2.drawItem(vector78, vector77, vector76);
            }
         }

         if (this.vector2d.lengthSquared() != 0.0 && this.isFlag32(this.vector2d.x, this.vector2d.y, color146, color145)) {
            this.setWidget2(shulkerCompact);
         }
      }

      this.setting72 += color145 + 2 + 10;
   }

   public void setSlot(double slot338, double slot339, int slot340) {
      if (slot340 == 0) {
         this.vector2d.set(slot338, slot339);
      }
   }

   public void setSlot2(Slot slot341, double slot342) {
      if (slot342 != 0.0) {
         if (slot341 != null) {
            ItemStack slot343 = slot341.getStack();
            Item slot344 = Items.BUNDLE;
            if (slot343.isOf(slot344)) {
               return;
            }
         }

         float slot345 = Math.min(-this.setting67 + client.getWindow().getScaledHeight() / this.color4, 0.0F);
         this.setting68 = (int)MathHelper.clamp(this.setting68 + Math.ceil(slot342) * 10.0, slot345, 0.0);
      }
   }

   private void createSlot4(DrawContext context2, ItemStack stack, int slot346, int slot347) {
      context2.drawItem(stack, slot346, slot347);
      if (stack.getCount() > 999) {
         Object[] slot348 = new Object[]{stack.getCount() / 1000.0F};
         String str = "%.1fk".formatted(slot348);
         TextRenderer textRenderer2 = client.textRenderer;
         context2.drawItemInSlot(textRenderer2, stack, slot346, slot347, str);
      } else {
         TextRenderer textRenderer3 = client.textRenderer;
         context2.drawItemInSlot(textRenderer3, stack, slot346, slot347);
      }
   }

   private void createSlot5(DrawContext context2, ItemStack stack, double slot349, double slot350) {
      if ((Boolean)this.tooltips.getValue() && !stack.isEmpty()) {
         float slot351 = 1.0F / this.color4;
         context2.getMatrices().push();
         context2.getMatrices().scale(slot351, slot351, 1.0F);
         int slot352 = (int)slot349;
         int slot353 = (int)slot350;
         int scale16 = slot352;
         TextRenderer textRenderer2 = client.textRenderer;
         context2.drawItemTooltip(textRenderer2, stack, scale16, slot353);
         context2.getMatrices().pop();
      }
   }

   private void computeScale(DrawContext context2, int scale17, int scale18, int scale19, int scale20) {
      int itemStack20 = scale17 + scale19;
      int itemStack21 = scale18 + this.setting69 * 18 + 4;
      int widget264 = color5;
      int widget265 = itemStack21;
      int widget266 = itemStack20;
      context2.fill(scale17, scale18, widget266, widget265, widget264);
      itemStack20 = scale18 - 11;
      int widget267 = scale17 + scale19;
      int widget268 = itemStack20;
      context2.fill(scale17, widget268, widget267, scale18, scale20);
   }

   private void setWidget2(ShulkerCompact shulkerCompact) {
      int widget269 = client.player.currentScreenHandler.syncId;
      ClientPlayerInteractionManager widget270 = client.interactionManager;
      int widget271 = shulkerCompact.getSlot();
      ClientPlayerEntity widget272 = client.player;
      SlotActionType slotActionType = SlotActionType.PICKUP;
      int widget273 = widget271;
      widget270.clickSlot(widget269, widget273, 0, slotActionType, (PlayerEntity)widget272);
      this.vector2d.set(0.0);
   }

   private void setWidget3(ShulkerCompact shulkerCompact) {
      int slot354 = shulkerCompact.stacks().size();
      if (shulkerCompact.compact()) {
         slot354 = 0;
         Iterator slot355 = shulkerCompact.stacks().iterator();

         while (slot355.hasNext() && !((ItemStack)slot355.next()).isEmpty()) {
            slot354++;
         }

         slot354 = Math.max(1, slot354);
      }

      this.setting69 = (int)Math.ceil(slot354 / 9.0F);
      this.setting70 = MathHelper.clamp(slot354, 1, 9);
   }

   private boolean isFlag32(double amount85, double amount86, float amount87, float amount88) {
      amount85 /= this.color4;
      amount86 /= this.color4;
      boolean isFlag130;
      if (amount85 >= this.setting71 && amount85 <= this.setting71 + amount87 && amount86 >= this.setting72 && amount86 <= this.setting72 + amount88) {
         isFlag130 = true;
      } else {
         isFlag130 = false;
      }

      return isFlag130;
   }

   private boolean isFlag33(double amount89, double amount90, int value102, int value103) {
      amount89 /= this.color4;
      amount90 /= this.color4;
      boolean isWidget11;
      if (amount89 >= value102 && amount89 <= value102 + 20 && amount90 >= value103 && amount90 <= value103 + 18) {
         isWidget11 = true;
      } else {
         isWidget11 = false;
      }

      return isWidget11;
   }

   public void computeWidget9() {
      Screen screen2 = client.currentScreen;
      if (screen2 instanceof HandledScreen) {
         this.objectList.clear();
         Iterator widget274 = ((HandledScreen)screen2).getScreenHandler().slots.iterator();

         while (widget274.hasNext()) {
            Slot widget275 = (Slot)widget274.next();
            ShulkerCompact shulkerCompact = ShulkerCompact.computeModule2(widget275.getStack(), widget275.id);
            if (shulkerCompact != null) {
               this.objectList.add(shulkerCompact);
            }
         }
      }
   }

   public ObjectList getObjectList() {
      return this.objectList;
   }

   private Boolean isTooltipsVisible() {
      return (Boolean)this.shulkerScreen.getValue();
   }

   private Boolean isAllowRightSideVisible() {
      return (Boolean)this.shulkerScreen.getValue();
   }

   private Boolean isCompactVisible() {
      return (Boolean)this.shulkerScreen.getValue();
   }

   private Boolean isMultiVisible() {
      return (Boolean)this.shulkersIcon.getValue();
   }
}
