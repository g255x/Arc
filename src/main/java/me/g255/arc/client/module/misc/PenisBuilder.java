package me.g255.arc.client.module.misc;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.ServerManager;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.player.StackSlotHelper;
import me.g255.arc.client.utils.world.PlacementUtils;

public class PenisBuilder extends ClientModule {
   Setting swapMode = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("Rotate", "Rotate before placing", true));
   public static boolean targetIsSurroundBlock;

   public PenisBuilder() {
      super("PenisBuilder", "Build a pillar in an instant", ModuleCategory.MOVEMENT25);
   }

   @Override
   protected void onDisable() {
      if (client.player != null) {
         StackSlotHelper stackSlotHelper = new StackSlotHelper(Items.OBSIDIAN, (SwapMode)this.swapMode.getValue()).findTargetSlot();
         if (stackSlotHelper.isSlotValid()) {
            int surroundBlock108 = Managers.inventoryTracker.getSelectedSlot();
            if ((Boolean)this.booleanSetting1_1.getValue()) {
               RotationUtils.getModule9(client.player.getYaw(), 90.0F);
            }

            stackSlotHelper.swapToSlot(surroundBlock108);
            int surroundBlock109 = 0;

            do {
               PositionAndOnGround positionAndOnGround = createPacket53(client.player.getX(), client.player.getY() + 0.41999998688698, client.player.getZ());
               Managers.serverManager.sendPacket('\uf560', positionAndOnGround);
               positionAndOnGround = createPacket53(client.player.getX(), client.player.getY() + 0.7531999805212, client.player.getZ());
               Managers.serverManager.sendPacket('\uf560', positionAndOnGround);
               positionAndOnGround = createPacket53(client.player.getX(), client.player.getY() + 1.0, client.player.getZ());
               Managers.serverManager.sendPacket('\uf560', positionAndOnGround);
               ClientPlayerEntity slot337 = client.player;
               Vec3d vec = client.player.getPos().add(0.0, 1.0, 0.0);
               slot337.setPosition(vec);
               BlockPos pos = client.player.getBlockPos().down();
               ClientPlayNetworkHandler network2 = client.getNetworkHandler();
               Hand hand = Hand.MAIN_HAND;
               ClientPlayNetworkHandler network3 = network2;
               Hand packet205 = hand;
               Vec3d packet206 = pos.toBottomCenterPos();
               Direction direction = Direction.UP;
               Vec3d packet207 = packet206;
               Hand packet208 = packet205;
               ClientPlayNetworkHandler network4 = network3;
               PlayerInteractBlockC2SPacket playerInteractBlockC2SPacket = createPacket46(packet208, createPacket52(packet207, direction, pos.down()));
               network4.sendPacket((Packet)playerInteractBlockC2SPacket);
               PlacementUtils.swingMode2.swingHand(Hand.MAIN_HAND);
            } while (++surroundBlock109 < 5);

            stackSlotHelper.swapToSlotWithMode(surroundBlock108);
            RotationUtils.getMovement6();
         }
      }

      this.disable();
   }

   private static BlockHitResult createPacket52(Vec3d vec, Direction direction, BlockPos pos) {
      return new BlockHitResult(vec, direction, pos, false);
   }

   private static PlayerInteractBlockC2SPacket createPacket46(Hand hand, BlockHitResult blockHitResult) {
      return new PlayerInteractBlockC2SPacket(hand, blockHitResult, 0);
   }

   private static PositionAndOnGround createPacket53(double packet209, double packet210, double packet211) {
      return new PositionAndOnGround(packet209, packet210, packet211, true);
   }
}
