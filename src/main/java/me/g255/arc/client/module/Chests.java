package me.g255.arc.client.module;

import java.util.Iterator;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Property;
import me.g255.arc.client.utils.world.CollisionUtils;

public class Chests extends DrawRenderModule {
   public Chests() {
      super("Chests", "");
   }

   @Override
   public void onPreRender() {
      int entity15 = 0;
      int entity16 = 0;
      Iterator entity17 = CollisionUtils.getPosition9().iterator();

      while (entity17.hasNext()) {
         BlockEntity blockEntity = (BlockEntity)entity17.next();
         if (blockEntity instanceof ChestBlockEntity) {
            BlockState state2 = blockEntity.getCachedState();
            EnumProperty enumProperty = ChestBlock.CHEST_TYPE;
            if (state2.contains((Property)enumProperty)) {
               EnumProperty enumProperty2 = ChestBlock.CHEST_TYPE;
               if ((ChestType)state2.get((Property)enumProperty2) == ChestType.SINGLE) {
                  entity15++;
               } else {
                  entity16++;
               }
            }
         }
      }

      Object[] prevBlock = new Object[]{entity15 + entity16 / 2};
      this.text = String.format("Chests §f%d", prevBlock);
      super.onPreRender();
   }
}
