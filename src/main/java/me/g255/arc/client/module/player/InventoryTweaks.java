package me.g255.arc.client.module.player;

import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.MouseDraggedEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.Module5;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.TickStopwatch;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class InventoryTweaks extends Module5 {
   private static InventoryTweaks INSTANCE;
   private final TickStopwatch unidentifiedHelper22;
   Setting booleanSetting1_1;
   Setting numberSetting1;
   Setting booleanSetting2_1;
   public static boolean isSetting82;

   public InventoryTweaks() {
      super("InventoryTweaks", "Makes your inventory better", ModuleCategory.PLAYER);
      this.unidentifiedHelper22 = new TickStopwatch();
      this.booleanSetting1_1 = this.registerSetting(new BooleanSetting("FastDrop", "Drops items from the hotbar faster", false));
      this.numberSetting1 = this.registerSetting(new NumberSetting("FastDropDelay", "The delay for dropping items", 0, 0, 20, this::isNumberSetting1Visible));
      this.booleanSetting2_1 = this.registerSetting(new BooleanSetting("DragItemMove", "Allows you to hold down shift and drag move items.", true));
      INSTANCE = this;
   }

   public static InventoryTweaks createSetting129() {
      return INSTANCE;
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if ((Boolean)this.booleanSetting1_1.getValue() && client.options.dropKey.isPressed() && this.unidentifiedHelper22.hasElapsed((Number)this.numberSetting1.getValue())) {
            Managers.serverManager.sendPacket('\uf560', new PlayerActionC2SPacket(Action.DROP_ITEM, BlockPos.ORIGIN, Direction.DOWN));
            this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
         }
      }
   }

   @EventListener
   public void onMouseDragged(MouseDraggedEvent mouseDraggedEvent) {
      if ((Boolean)this.booleanSetting2_1.getValue()) {
         mouseDraggedEvent.cancel();
      }
   }

   private Boolean isNumberSetting1Visible() {
      return (Boolean)this.booleanSetting1_1.getValue();
   }
}
