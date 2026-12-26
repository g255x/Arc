package me.g255.arc.client.module.movement;

import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.model.movement.VClipMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

/**
 * 纵向穿墙（移植自 ARC_1 的 {@code VClip}）。
 *
 * <p>开关打开后执行一次就自动关闭，不需要按键长按。三种模式：
 * <ul>
 *   <li>{@code Glitch}：先把 Y 取整、再分两段下移，用位置抖动把服务端判定拽过去；</li>
 *   <li>{@code Teleport}：直接抬升 {@code UpBlocks} 格并同步发包；</li>
 *   <li>{@code Jump}：模拟跳跃的两段位移（0.42 / 0.753）再抬 1 格，最像正常跳跃。</li>
 * </ul>
 */
public class VClip extends ClientModule {
   private final Setting mode = this.registerSetting(
      new EnumSetting("Mode", "How the vertical clip is performed", VClipMode.JUMP, VClipMode.values()));
   private final Setting upBlocks = this.registerSetting(
      new NumberSetting("UpBlocks", "Blocks to move up in Teleport mode", 0.0F, 5.0F, 50.0F));

   /** 打开后等下一个 tick 再执行，避免在启用流程里立刻把自己关掉引发重入 */
   private boolean pending;

   public VClip() {
      super("VClip", "Clips you vertically through blocks", ModuleCategory.MOVEMENT);
   }

   @Override
   public void onDisable() {
      this.pending = true;
   }

   @Override
   public void enable() {
      this.pending = false;
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (!this.pending || tickPreEvent.getEventPhase() != EventPhase.otherEVENT) {
         return;
      }

      if (!this.isEnabled() || client.player == null || client.world == null) {
         return;
      }

      this.pending = false;

      try {
         this.perform();
      } finally {
         this.disable();
      }
   }

   private void perform() {
      double x = client.player.getX();
      double y = client.player.getY();
      double z = client.player.getZ();
      VClipMode vClipMode = (VClipMode)this.mode.getValue();

      switch (vClipMode) {
         case Teleport -> {
            double target = y + ((Number)this.upBlocks.getValue()).doubleValue();
            client.player.setPosition(x, target, z);
            this.setPacket7(x, client.player.getY(), z, true);
         }
         case JUMP -> {
            this.setPacket7(x, y + 0.4199999868869781, z, false);
            this.setPacket7(x, y + 0.7531999805212017, z, false);
            client.player.setPosition(x, y + 1.0, z);
            this.setPacket7(x, client.player.getY(), z, true);
         }
         default -> {
            // Glitch：Y 取整 → 下移 0.005 → 再下移 1.5 格，制造位置差异让服务端放行
            double rounded = Math.round(y);
            boolean onGround = client.player.isOnGround();
            this.setPacket7(x, rounded, z, onGround);
            rounded -= 0.005;
            client.player.setPosition(x, rounded, z);
            this.setPacket7(x, rounded, z, onGround);
            rounded -= 1.5;
            client.player.setPosition(x, rounded, z);
            this.setPacket7(x, rounded, z, onGround);
         }
      }
   }

   private void setPacket7(double x, double y, double z, boolean onGround) {
      if (client.getNetworkHandler() == null) {
         return;
      }

      client.getNetworkHandler().sendPacket((Packet)new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, onGround));
   }
}
