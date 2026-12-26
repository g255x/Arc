package me.g255.arc.client.gui;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.utils.render.BufferVertexHelper;

public class ScreenDrawScreen extends Screen {
   public static BufferVertexHelper bufferVertexHelper;
   public static BufferVertexHelper bufferVertexHelper2;
   private final List list;
   private static final String currentModule = "CustomWindows";

   public ScreenDrawScreen(BufferVertexHelper... value) {
      super(Text.of("CustomWindows"));
      bufferVertexHelper = null;
      this.list = Arrays.stream(value).toList();
   }

   public static boolean isWidget3(double widget50, double widget51, double widget52, double widget53, double widget54, double widget55) {
      return widget50 >= widget52 && widget50 - widget54 <= widget52 && widget51 >= widget53 && widget51 - widget55 <= widget53;
   }

   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      if (this.client.player == null) {
         this.renderBackground(context, mouseX, mouseY, delta);
      }

      Stream targetMouse = this.list.stream();
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object widget56) {
            return ((BufferVertexHelper)widget56).isFlag29();
         }
      };
      targetMouse = targetMouse.filter(predicate);
      final int widget57 = mouseY;
      final int widget58 = mouseX;
      final DrawContext context2 = context;
      Consumer consumer = new Consumer() {
         @Override
         public void accept(Object widget59) {
            ScreenDrawScreen.getWidget7(context2, widget58, widget57, (BufferVertexHelper)widget59);
         }
      };
      targetMouse.forEach(consumer);
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      List widget60 = this.list;
      Consumer consumer = new Consumer() {
         @Override
         public void accept(Object widget61) {
            ScreenDrawScreen.getWidget6((BufferVertexHelper)widget61);
         }
      };
      widget60.forEach(consumer);
      return super.mouseReleased(mouseX, mouseY, button);
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      Stream widget62 = this.list.stream();
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object widget63) {
            return ((BufferVertexHelper)widget63).isFlag29();
         }
      };
      widget62 = widget62.filter(predicate);
      final double widget64 = mouseY;
      final double widget65 = mouseX;
      Consumer consumer = new Consumer() {
         @Override
         public void accept(Object widget66) {
            ScreenDrawScreen.getWidget5(widget65, widget64, (BufferVertexHelper)widget66);
         }
      };
      widget62.forEach(consumer);
      int widget67 = this.client.getWindow().getScaledWidth() / 2;
      float widget68 = this.list.size() * 20.0F / -2.0F - 23.0F;
      if (isWidget3(mouseX, mouseY, widget67 + widget68 + 1.0F, this.client.getWindow().getScaledHeight() - 23, 15.0, 15.0)) {
         UI.createSetting81().computeSetting();
      }

      widget68 += 23.0F;

      for (Iterator currentKey = this.list.iterator(); currentKey.hasNext(); widget68 += 20.0F) {
         BufferVertexHelper bufferVertexHelper3 = (BufferVertexHelper)currentKey.next();
         if (isWidget3(mouseX, mouseY, widget67 + widget68, this.client.getWindow().getScaledHeight() - 24, 17.0, 17.0)) {
            bufferVertexHelper3.getValue49(!bufferVertexHelper3.isFlag29());
         }
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      Stream lastKey = this.list.stream();
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object widget69) {
            return ((BufferVertexHelper)widget69).isFlag29();
         }
      };
      lastKey = lastKey.filter(predicate);
      final int widget70 = keyCode;
      Consumer consumer = new Consumer() {
         @Override
         public void accept(Object widget71) {
            ScreenDrawScreen.getWidget4(widget70, (BufferVertexHelper)widget71);
         }
      };
      lastKey.forEach(consumer);
      return super.keyPressed(keyCode, scanCode, modifiers);
   }

   public boolean charTyped(char widget72, int modifiers) {
      Stream widget73 = this.list.stream();
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object widget74) {
            return ((BufferVertexHelper)widget74).isFlag29();
         }
      };
      widget73 = widget73.filter(predicate);
      final char widget75 = widget72;
      Consumer consumer = new Consumer() {
         @Override
         public void accept(Object widget76) {
            ScreenDrawScreen.getMouse(widget75, (BufferVertexHelper)widget76);
         }
      };
      widget73.forEach(consumer);
      return super.charTyped(widget72, modifiers);
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      Stream widget77 = this.list.stream();
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object widget78) {
            return ((BufferVertexHelper)widget78).isFlag29();
         }
      };
      widget77 = widget77.filter(predicate);
      final double widget79 = verticalAmount;
      Consumer consumer = new Consumer() {
         @Override
         public void accept(Object widget80) {
            ScreenDrawScreen.createWidget7(widget79, (BufferVertexHelper)widget80);
         }
      };
      widget77.forEach(consumer);
      return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
   }

   static void createWidget7(double widget81, BufferVertexHelper bufferVertexHelper3) {
      bufferVertexHelper3.getWidget8((int)(widget81 * 5.0));
   }

   static void getMouse(char prevMouse, BufferVertexHelper bufferVertexHelper3) {
      bufferVertexHelper3.findItemStack(prevMouse);
   }

   static void getWidget4(int value74, BufferVertexHelper bufferVertexHelper3) {
      bufferVertexHelper3.setWidget(value74);
   }

   static void getWidget5(double amount11, double amount12, BufferVertexHelper bufferVertexHelper3) {
      bufferVertexHelper3.computeEvent(amount11, amount12);
   }

   static void getWidget6(BufferVertexHelper bufferVertexHelper3) {
      bufferVertexHelper3.getWidget9();
   }

   static void getWidget7(DrawContext context2, int value75, int value76, BufferVertexHelper bufferVertexHelper3) {
      if (bufferVertexHelper3 != bufferVertexHelper) {
         bufferVertexHelper3.setGlyph(context2, value75, value76);
      }
   }
}
