package me.g255.arc.client.module.render;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import me.g255.arc.client.event.player.SelectedSlotXEvent;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.SmoothedValue;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class BetterHotbar extends ClientModule {
   private static BetterHotbar INSTANCE;
   Setting animation = this.registerSetting(new BooleanSetting("Animation", "", true));
   Setting length = this.registerSetting(new NumberSetting("Length", "Timer for the animation", 0, 300, 350));
   Setting easing = this.registerSetting(new EnumSetting("Easing", "Animation easing", Easing.CUBIC_OUT, Easing.values()));
   SmoothedValue unidentifiedHelper9_1 = new SmoothedValue();

   public BetterHotbar() {
      super("BetterHotbar", "Some renders for hotbar", ModuleCategory.RENDER);
      INSTANCE = this;
   }

   public static BetterHotbar createSetting130() {
      return INSTANCE;
   }

   @EventListener
   public void computeEvent98(SelectedSlotXEvent selectedSlotXEvent) {
      if ((Boolean)this.animation.getValue()) {
         selectedSlotXEvent.cancel();
         double event1404 = this.unidentifiedHelper9_1.createAmount(selectedSlotXEvent.getValue88(), ((Integer)this.length.getValue()).intValue(), (Easing)this.easing.getValue());
         DrawContext event1405 = selectedSlotXEvent.getContext();
         Identifier event1406 = selectedSlotXEvent.computeIdentifier();
         int event1407 = (int)event1404;
         int event1408 = selectedSlotXEvent.getValue87();
         int event1409 = selectedSlotXEvent.computeValue11();
         int event1410 = selectedSlotXEvent.getValue89();
         int event1411 = event1408;
         int event1412 = event1407;
         Identifier id = event1406;
         event1405.drawGuiTexture(id, event1412, event1411, event1410, event1409);
      }
   }
}
