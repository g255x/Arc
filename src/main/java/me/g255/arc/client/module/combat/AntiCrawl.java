package me.g255.arc.client.module.combat;

import java.util.Iterator;
import java.util.List;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.combat.AntiCrawlCrawlingMiningMode;
import me.g255.arc.client.model.combat.AntiCrawlWhitelistBlacklistMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.player.BlockPosBoxMultitask;
import me.g255.arc.client.setting.BlockListSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BlockUtils;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AntiCrawl extends ClientModule {
   Setting selection = this.registerSetting(new EnumSetting("Selection", "How to use the blocks setting", AntiCrawlWhitelistBlacklistMode.ANTICRAWLWHITELISTBLACKLISTMODE, AntiCrawlWhitelistBlacklistMode.values()));
   Setting whitelist = this.registerSetting(new BlockListSetting("Whitelist", "Valid block whitelist", Blocks.OBSIDIAN, Blocks.ENDER_CHEST, Blocks.CRYING_OBSIDIAN, Blocks.NETHERITE_BLOCK));
   Setting blacklist = this.registerSetting(new BlockListSetting("Blacklist", "Valid block blacklist", Blocks.FIRE));
   Setting whileSetting = this.registerSetting(new EnumSetting("While", "Mining in some case", AntiCrawlCrawlingMiningMode.Crawling, AntiCrawlCrawlingMiningMode.values()));
   Setting priority = this.registerSetting(new NumberSetting("Priority", "Priority of anti crawl mining", 0, 10, 10));
   public static boolean nextIsSurroundBlock;

   public AntiCrawl() {
      super("AntiCrawl", "Auto mine target blocks", ModuleCategory.COMBAT);
   }

   @Override
   public void enable() {
      BlockPosBoxMultitask speedMine = BlockPosBoxMultitask.createSetting74();
      if (speedMine != null) {
         speedMine.setAntiCrawlTarget(null);
      }
   }

   @EventListener
   public void setMineTarget2(TickEntitiesPreEvent tickEntitiesPreEvent) {
      BlockPosBoxMultitask blockPosBoxMultitask = BlockPosBoxMultitask.createSetting74();
      if (blockPosBoxMultitask == null) {
         return;
      }

      this.scanCrawlTarget(blockPosBoxMultitask);
   }

   private void scanCrawlTarget(BlockPosBoxMultitask blockPosBoxMultitask) {
      Iterator mineTarget4 = WorldUtils.createPosition9().iterator();

      while (mineTarget4.hasNext()) {
         BlockPos pos = (BlockPos)mineTarget4.next();
         if (BlockUtils.isPosition24(pos) && CollisionUtils.isBox4(client.player, new Box(pos))) {
            return;
         }

         if (this.whileSetting.getValue() == AntiCrawlCrawlingMiningMode.Always
            || client.player.isCrawling()
            || this.whileSetting.getValue() == AntiCrawlCrawlingMiningMode.Smart) {
            Iterator mineTarget5 = WorldUtils.createVector14().iterator();

            while (mineTarget5.hasNext()) {
               BlockPos mineTarget6 = (BlockPos)mineTarget5.next();
               if (this.isTarget5(mineTarget6)) {
                  ClientWorld mineTarget7 = client.world;
                  BlockPos mineTarget8 = mineTarget6.down();
                  if (mineTarget7.isAir(mineTarget8) && blockPosBoxMultitask.isSetting25(mineTarget6, (Integer)this.priority.getValue())) {
                     blockPosBoxMultitask.setAntiCrawlTarget(mineTarget6);
                     return;
                  }
               }
            }
         }

         if (this.whileSetting.getValue() == AntiCrawlCrawlingMiningMode.Always || client.player.isCrawling()) {
            Iterator mineTarget9 = WorldUtils.createVector14().iterator();

            while (mineTarget9.hasNext()) {
               BlockPos mineTarget10 = (BlockPos)mineTarget9.next();
               if (this.isTarget5(mineTarget10) && blockPosBoxMultitask.isSetting25(mineTarget10, (Integer)this.priority.getValue())) {
                  blockPosBoxMultitask.setAntiCrawlTarget(mineTarget10);
                  return;
               }
            }
         } else if (this.whileSetting.getValue() == AntiCrawlCrawlingMiningMode.Mining) {
            Iterator mineTarget11 = WorldUtils.createVector14().iterator();

            while (mineTarget11.hasNext()) {
               BlockPos mineTarget12 = (BlockPos)mineTarget11.next();
               if (this.isTarget5(mineTarget12) && Managers.breakManager.isDistance9(mineTarget12.down()) && blockPosBoxMultitask.isSetting25(mineTarget12, (Integer)this.priority.getValue())) {
                  blockPosBoxMultitask.setAntiCrawlTarget(mineTarget12);
                  return;
               }
            }
         }
      }
   }

   public boolean isTarget5(BlockPos pos) {
      if (!CollisionUtils.isBox4(client.player, new Box(pos))) {
         return false;
      }

      Block block2 = client.world.getBlockState(pos).getBlock();
      if (block2 instanceof AirBlock) {
         return false;
      }

      if (!block2.getDefaultState().getFluidState().isEmpty()) {
         return false;
      }

      if (this.selection.getValue() == AntiCrawlWhitelistBlacklistMode.Blacklist) {
         boolean isPosition73;
         if (!((List)this.blacklist.getValue()).contains(block2)) {
            isPosition73 = true;
         } else {
            isPosition73 = false;
         }

         return isPosition73;
      } else {
         return this.selection.getValue() == AntiCrawlWhitelistBlacklistMode.Whitelist ? ((List)this.whitelist.getValue()).contains(block2) : true;
      }
   }
}
