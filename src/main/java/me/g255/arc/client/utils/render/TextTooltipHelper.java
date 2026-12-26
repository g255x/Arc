package me.g255.arc.client.utils.render;

import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;
import me.g255.arc.client.api.TextButtonPressHandler;
import me.g255.arc.client.gui.DrawTextPressableWidget;
import me.g255.arc.client.handler.MutableTextHandler;

public class TextTooltipHelper {
   private final Text text;
   private final TextButtonPressHandler unidentifiedInterface7;
   private Tooltip tooltip;
   private int widget9;
   private int widget10;
   private int widget11 = 150;
   private int widget12 = 20;
   private String widget13;
   private MutableTextHandler mutableTextHandler = DrawTextPressableWidget.otherFramebuffer;
   public static boolean prevIsWidget;

   public TextTooltipHelper(Text widget428, TextButtonPressHandler unidentifiedInterface72) {
      this.text = widget428;
      this.unidentifiedInterface7 = unidentifiedInterface72;
   }

   public TextTooltipHelper getWidget(int widget429, int widget430) {
      this.widget9 = widget429;
      this.widget10 = widget430;
      return this;
   }

   public TextTooltipHelper getValue12(int value187) {
      this.widget11 = value187;
      return this;
   }

   public TextTooltipHelper getValue7(int value188) {
      this.widget11 = value188;
      this.widget12 = 20;
      return this;
   }

   public TextTooltipHelper getValue8(int value189, int value190, int value191) {
      return this.getWidget(value189, value190).getValue7(value191);
   }

   public TextTooltipHelper getValue9(@Nullable Tooltip tooltip2) {
      this.tooltip = tooltip2;
      return this;
   }

   public TextTooltipHelper createWidget(MutableTextHandler mutableTextHandler2) {
      this.mutableTextHandler = mutableTextHandler2;
      return this;
   }

   public TextTooltipHelper createWidget2(String str) {
      this.widget13 = str;
      return this;
   }

   public DrawTextPressableWidget createWidget3() {
      DrawTextPressableWidget drawTextPressableWidget = new DrawTextPressableWidget(
         this.widget9, this.widget10, this.widget11, this.widget12, this.text, this.unidentifiedInterface7, this.mutableTextHandler, this.widget13
      );
      DrawTextPressableWidget widget431 = drawTextPressableWidget;
      Tooltip tooltip2 = this.tooltip;
      widget431.setTooltip(tooltip2);
      return drawTextPressableWidget;
   }
}
