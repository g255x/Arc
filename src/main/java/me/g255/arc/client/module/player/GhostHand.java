package me.g255.arc.client.module.player;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import me.g255.arc.client.model.player.GhostHandIgnoreTargetMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BlockListSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.Setting;

public class GhostHand extends ClientModule {
   private static GhostHand INSTANCE;
   Setting mode = this.registerSetting(new EnumSetting("Mode", "mode", GhostHandIgnoreTargetMode.IGNORE, GhostHandIgnoreTargetMode.values()));
   Setting targetList = this.registerSetting(new BlockListSetting("TargetList", "Valid block whitelist", this::isTargetListVisible, Blocks.CHEST));
   Setting ignoreList = this.registerSetting(new BlockListSetting("IgnoreList", "Valid block blacklist", this::isIgnoreListVisible, Blocks.BEDROCK));
   public static boolean prevIsSurroundBlock;

   public GhostHand() {
      super("GhostHand", "Wall hack", ModuleCategory.PLAYER);
      INSTANCE = this;
   }

   public static GhostHand createSurroundBlock5() {
      return INSTANCE;
   }

   public boolean isTarget4(Block block2) {
      switch ((GhostHandIgnoreTargetMode)this.mode.getValue()) {
         case IGNORE:
            if (((List)this.ignoreList.getValue()).contains(block2)) {
               return true;
            }
            break;
         case TARGET:
            if (!((List)this.targetList.getValue()).contains(block2)) {
               return true;
            }
      }

      return false;
   }

   private Boolean isIgnoreListVisible() {
      boolean lastIsTarget;
      if (this.mode.getValue() == GhostHandIgnoreTargetMode.IGNORE) {
         lastIsTarget = true;
      } else {
         lastIsTarget = false;
      }

      return lastIsTarget;
   }

   private Boolean isTargetListVisible() {
      boolean firstIsTarget;
      if (this.mode.getValue() == GhostHandIgnoreTargetMode.TARGET) {
         firstIsTarget = true;
      } else {
         firstIsTarget = false;
      }

      return firstIsTarget;
   }
}
