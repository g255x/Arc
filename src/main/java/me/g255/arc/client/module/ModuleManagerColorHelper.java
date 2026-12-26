package me.g255.arc.client.module;

import baritone.api.BaritoneAPI;
import java.awt.Color;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.UnknownEvent3;
import me.g255.arc.client.event.movement.MoveToWorldEvent;
import me.g255.arc.client.event.network.AddMessageEvent;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class ModuleManagerColorHelper extends Module3 {
   public ModuleManagerColorHelper() {
      super("Baritone", "Configure baritone", ModuleCategory.CLIENT);
   }

   Setting numberSetting1 = this.registerSetting(new NumberSetting("Range", "Baritone block reach distance", 0.0F, 4.0F, 5.0F));
   Setting booleanSetting1 = this.registerSetting(new BooleanSetting("Place", "Allow baritone to place blocks", true));
   Setting booleanSetting2 = this.registerSetting(new BooleanSetting("Break", "Allow baritone to break blocks", true));
   Setting booleanSetting3 = this.registerSetting(new BooleanSetting("Sprint", "Allow baritone to sprint", true));
   Setting booleanSetting4 = this.registerSetting(new BooleanSetting("UseInventory", "Allow baritone to use player inventory", false));
   Setting booleanSetting5 = this.registerSetting(new BooleanSetting("Vines", "Allow baritone to climb vines", true));
   Setting booleanSetting6 = this.registerSetting(new BooleanSetting("JumpAt256", "Allow baritone to jump at 256 blocks", false));
   Setting booleanSetting7 = this.registerSetting(new BooleanSetting("WaterBucketFall", "Allow baritone to use waterbuckets when falling", false));
   Setting booleanSetting8 = this.registerSetting(new BooleanSetting("Parkour", "Allow baritone to jump between blocks", true));
   Setting booleanSetting9 = this.registerSetting(new BooleanSetting("ParkourPlace", "Allow baritone to jump and place blocks", false));
   Setting booleanSetting10 = this.registerSetting(new BooleanSetting("ParkourAscend", "Allow baritone to jump up blocks", true));
   Setting booleanSetting11 = this.registerSetting(new BooleanSetting("DiagonalAscend", "Allow baritone to jump up blocks diagonally", false));
   Setting booleanSetting12 = this.registerSetting(new BooleanSetting("DiagonalDescend", "Allow baritone to move down blocks diagonally", false));
   Setting booleanSetting13 = this.registerSetting(new BooleanSetting("MineDownward", "Allow baritone to mine down", true));
   Setting booleanSetting14 = this.registerSetting(new BooleanSetting("LegitMine", "Uses baritone legit mine", false));
   Setting booleanSetting15 = this.registerSetting(new BooleanSetting("LogOnArrival", "Logout when you arrive at destination", false));
   Setting booleanSetting16 = this.registerSetting(new BooleanSetting("FreeLook", "Allows you to look around freely while using baritone", true));
   Setting booleanSetting17 = this.registerSetting(new BooleanSetting("AntiCheat", "Uses NCP placements and breaks", false));
   Setting booleanSetting18 = this.registerSetting(new BooleanSetting("Strict-Liquid", "Uses strick liquid checks", false));
   Setting booleanSetting19 = this.registerSetting(new BooleanSetting("CensorCoords", "Censors goal coordinates in chat", false));
   Setting booleanSetting20 = this.registerSetting(new BooleanSetting("CensorCommands", "Censors baritone commands in chat", false));
   Setting booleanSetting21 = this.registerSetting(new BooleanSetting("ChatControl", "Allows you to type baritone commands in chat without prefix", true));
   Setting booleanSetting22 = this.registerSetting(new BooleanSetting("Debug", "Debugs in the chat", false));
   Setting colorSetting1 = this.registerSetting(createColorSetting("GoalColor", "The color of the goal box", Color.GREEN));
   Setting colorSetting2 = this.registerSetting(createColorSetting("CurrentPathColor", "The color of the path", Color.RED));
   Setting colorSetting3 = this.registerSetting(createColorSetting("NextPathColor", "The color of the path", Color.MAGENTA));

   @EventListener
   public void createSetting22(UnknownEvent3 unknownEvent3) {
      if (unknownEvent3.getEventPhase() == EventPhase.otherEVENT && unknownEvent3.getSetting().getConfigContainer() == this) {
         BaritoneAPI.getSettings().blockReachDistance.value = (Float)this.numberSetting1.getValue();
         BaritoneAPI.getSettings().allowPlace.value = (Boolean)this.booleanSetting1.getValue();
         BaritoneAPI.getSettings().allowBreak.value = (Boolean)this.booleanSetting2.getValue();
         BaritoneAPI.getSettings().allowSprint.value = (Boolean)this.booleanSetting3.getValue();
         BaritoneAPI.getSettings().allowInventory.value = (Boolean)this.booleanSetting4.getValue();
         BaritoneAPI.getSettings().allowVines.value = (Boolean)this.booleanSetting5.getValue();
         BaritoneAPI.getSettings().allowJumpAt256.value = (Boolean)this.booleanSetting6.getValue();
         BaritoneAPI.getSettings().allowWaterBucketFall.value = (Boolean)this.booleanSetting7.getValue();
         BaritoneAPI.getSettings().allowParkour.value = (Boolean)this.booleanSetting8.getValue();
         BaritoneAPI.getSettings().allowParkourAscend.value = (Boolean)this.booleanSetting10.getValue();
         BaritoneAPI.getSettings().allowParkourPlace.value = (Boolean)this.booleanSetting9.getValue();
         BaritoneAPI.getSettings().allowDiagonalAscend.value = (Boolean)this.booleanSetting11.getValue();
         BaritoneAPI.getSettings().allowDiagonalDescend.value = (Boolean)this.booleanSetting12.getValue();
         BaritoneAPI.getSettings().allowDownward.value = (Boolean)this.booleanSetting13.getValue();
         BaritoneAPI.getSettings().legitMine.value = (Boolean)this.booleanSetting14.getValue();
         BaritoneAPI.getSettings().disconnectOnArrival.value = (Boolean)this.booleanSetting15.getValue();
         BaritoneAPI.getSettings().freeLook.value = (Boolean)this.booleanSetting16.getValue();
         BaritoneAPI.getSettings().antiCheatCompatibility.value = (Boolean)this.booleanSetting17.getValue();
         BaritoneAPI.getSettings().strictLiquidCheck.value = (Boolean)this.booleanSetting18.getValue();
         BaritoneAPI.getSettings().censorCoordinates.value = (Boolean)this.booleanSetting19.getValue();
         BaritoneAPI.getSettings().censorRanCommands.value = (Boolean)this.booleanSetting20.getValue();
         BaritoneAPI.getSettings().chatControl.value = (Boolean)this.booleanSetting21.getValue();
         BaritoneAPI.getSettings().chatDebug.value = (Boolean)this.booleanSetting22.getValue();
         BaritoneAPI.getSettings().colorGoalBox.value = (Color)this.colorSetting1.getValue();
         BaritoneAPI.getSettings().colorCurrentPath.value = (Color)this.colorSetting2.getValue();
         BaritoneAPI.getSettings().colorMostRecentConsidered.value = (Color)this.colorSetting2.getValue();
         BaritoneAPI.getSettings().colorNextPath.value = (Color)this.colorSetting3.getValue();
      }
   }

   @EventListener
   public void computeSetting8(AddMessageEvent addMessageEvent) {
      this.computeSetting9();
   }

   @EventListener
   public void onMoveToWorld(MoveToWorldEvent moveToWorldEvent) {
      this.computeSetting9();
   }

   private void computeSetting9() {
      this.numberSetting1.setValue((Float)BaritoneAPI.getSettings().blockReachDistance.value);
      this.booleanSetting1.setValue((Boolean)BaritoneAPI.getSettings().allowPlace.value);
      this.booleanSetting2.setValue((Boolean)BaritoneAPI.getSettings().allowBreak.value);
      this.booleanSetting3.setValue((Boolean)BaritoneAPI.getSettings().allowSprint.value);
      this.booleanSetting4.setValue((Boolean)BaritoneAPI.getSettings().allowInventory.value);
      this.booleanSetting5.setValue((Boolean)BaritoneAPI.getSettings().allowVines.value);
      this.booleanSetting6.setValue((Boolean)BaritoneAPI.getSettings().allowJumpAt256.value);
      this.booleanSetting7.setValue((Boolean)BaritoneAPI.getSettings().allowWaterBucketFall.value);
      this.booleanSetting8.setValue((Boolean)BaritoneAPI.getSettings().allowParkour.value);
      this.booleanSetting10.setValue((Boolean)BaritoneAPI.getSettings().allowParkourAscend.value);
      this.booleanSetting9.setValue((Boolean)BaritoneAPI.getSettings().allowParkourPlace.value);
      this.booleanSetting11.setValue((Boolean)BaritoneAPI.getSettings().allowDiagonalAscend.value);
      this.booleanSetting12.setValue((Boolean)BaritoneAPI.getSettings().allowDiagonalDescend.value);
      this.booleanSetting13.setValue((Boolean)BaritoneAPI.getSettings().allowDownward.value);
      this.booleanSetting14.setValue((Boolean)BaritoneAPI.getSettings().legitMine.value);
      this.booleanSetting15.setValue((Boolean)BaritoneAPI.getSettings().disconnectOnArrival.value);
      this.booleanSetting16.setValue((Boolean)BaritoneAPI.getSettings().freeLook.value);
      this.booleanSetting17.setValue((Boolean)BaritoneAPI.getSettings().antiCheatCompatibility.value);
      this.booleanSetting18.setValue((Boolean)BaritoneAPI.getSettings().strictLiquidCheck.value);
      this.booleanSetting19.setValue((Boolean)BaritoneAPI.getSettings().censorCoordinates.value);
      this.booleanSetting20.setValue((Boolean)BaritoneAPI.getSettings().censorRanCommands.value);
      this.booleanSetting21.setValue((Boolean)BaritoneAPI.getSettings().chatControl.value);
      this.booleanSetting22.setValue((Boolean)BaritoneAPI.getSettings().chatDebug.value);
      this.colorSetting1.setValue((Color)BaritoneAPI.getSettings().colorGoalBox.value);
      this.colorSetting2.setValue((Color)BaritoneAPI.getSettings().colorCurrentPath.value);
      this.colorSetting2.setValue((Color)BaritoneAPI.getSettings().colorMostRecentConsidered.value);
      this.colorSetting3.setValue((Color)BaritoneAPI.getSettings().colorNextPath.value);
   }

   private static ColorSetting createColorSetting(String str, String setting525, Color color) {
      return new ColorSetting(str, setting525, color, false, false);
   }
}
