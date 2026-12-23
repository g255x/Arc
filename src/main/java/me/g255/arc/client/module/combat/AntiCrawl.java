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
   Setting selection = this.registerSetting(new EnumSetting("Selection", "How to use the blocks setting", AntiCrawlWhitelistBlacklistMode.All, AntiCrawlWhitelistBlacklistMode.values()));
   Setting whitelist = this.registerSetting(new BlockListSetting("Whitelist", "Valid block whitelist", Blocks.OBSIDIAN, Blocks.ENDER_CHEST, Blocks.CRYING_OBSIDIAN, Blocks.NETHERITE_BLOCK));
   Setting blacklist = this.registerSetting(new BlockListSetting("Blacklist", "Valid block blacklist", Blocks.FIRE));
   Setting whileSetting = this.registerSetting(new EnumSetting("While", "Mining in some case", AntiCrawlCrawlingMiningMode.Crawling, AntiCrawlCrawlingMiningMode.values()));
   Setting priority = this.registerSetting(new NumberSetting("Priority", "Priority of anti crawl mining", 0, 10, 10));
   public static boolean el;

   public AntiCrawl() {
      super("AntiCrawl", "Auto mine target blocks", ModuleCategory.COMBAT);
   }

   @Override
   public void awe() {
      BlockPosBoxMultitask speedMine = BlockPosBoxMultitask.alv();
      if (speedMine != null) {
         speedMine.setAntiCrawlTarget(null);
      }
   }

   @EventListener
   public void ahH(TickEntitiesPreEvent tickEntitiesPreEvent) {
      BlockPosBoxMultitask blockPosBoxMultitask = BlockPosBoxMultitask.alv();
      if (blockPosBoxMultitask == null) {
         return;
      }

      this.scanCrawlTarget(blockPosBoxMultitask);
   }

   private void scanCrawlTarget(BlockPosBoxMultitask blockPosBoxMultitask) {
      Iterator iterator2 = WorldUtils.MY().iterator();

      while (iterator2.hasNext()) {
         BlockPos pos = (BlockPos)iterator2.next();
         if (BlockUtils.TP(pos) && CollisionUtils.aiy(client.player, new Box(pos))) {
            return;
         }

         if (this.whileSetting.atx() == AntiCrawlCrawlingMiningMode.Always
            || client.player.isCrawling()
            || this.whileSetting.atx() == AntiCrawlCrawlingMiningMode.Smart) {
            Iterator iterator3 = WorldUtils.Na().iterator();

            while (iterator3.hasNext()) {
               BlockPos pos2 = (BlockPos)iterator3.next();
               if (this.ahI(pos2)) {
                  ClientWorld temp = client.world;
                  BlockPos pos3 = pos2.down();
                  if (temp.isAir(pos3) && blockPosBoxMultitask.alH(pos2, (Integer)this.priority.atx())) {
                     blockPosBoxMultitask.setAntiCrawlTarget(pos2);
                     return;
                  }
               }
            }
         }

         if (this.whileSetting.atx() == AntiCrawlCrawlingMiningMode.Always || client.player.isCrawling()) {
            Iterator iterator4 = WorldUtils.Na().iterator();

            while (iterator4.hasNext()) {
               BlockPos pos4 = (BlockPos)iterator4.next();
               if (this.ahI(pos4) && blockPosBoxMultitask.alH(pos4, (Integer)this.priority.atx())) {
                  blockPosBoxMultitask.setAntiCrawlTarget(pos4);
                  return;
               }
            }
         } else if (this.whileSetting.atx() == AntiCrawlCrawlingMiningMode.Mining) {
            Iterator iterator5 = WorldUtils.Na().iterator();

            while (iterator5.hasNext()) {
               BlockPos pos5 = (BlockPos)iterator5.next();
               if (this.ahI(pos5) && Managers.breakManager.Ru(pos5.down()) && blockPosBoxMultitask.alH(pos5, (Integer)this.priority.atx())) {
                  blockPosBoxMultitask.setAntiCrawlTarget(pos5);
                  return;
               }
            }
         }
      }
   }

   public boolean ahI(BlockPos pos) {
      if (!CollisionUtils.aiy(client.player, new Box(pos))) {
         return false;
      }

      Block block2 = client.world.getBlockState(pos).getBlock();
      if (block2 instanceof AirBlock) {
         return false;
      }

      if (!block2.getDefaultState().getFluidState().isEmpty()) {
         return false;
      }

      if (this.selection.atx() == AntiCrawlWhitelistBlacklistMode.Blacklist) {
         boolean flag;
         if (!((List)this.blacklist.atx()).contains(block2)) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      } else {
         return this.selection.atx() == AntiCrawlWhitelistBlacklistMode.Whitelist ? ((List)this.whitelist.atx()).contains(block2) : true;
      }
   }
}
