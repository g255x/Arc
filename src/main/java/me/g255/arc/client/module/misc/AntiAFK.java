package me.g255.arc.client.module.misc;

import java.util.function.Supplier;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import me.g255.arc.client.event.OnGameJoinEvent;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.module.Module5;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.setting.StringSetting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AntiAFK extends Module5 {
   private final Stopwatch stopwatch = new StopwatchImpl();
   private final Stopwatch stopwatch2 = new StopwatchImpl();
   Setting aFKTime = this.registerSetting(new NumberSetting("AFKTime", "The time before attempting actions", 5.0F, 20.0F, 120.0F));
   Setting message = this.registerSetting(new BooleanSetting("Message", "Messages in chat to prevent AFK kick", true));
   Setting tabComplete = this.registerSetting(new BooleanSetting("TabComplete", "Uses tab complete in chat to prevent AFK kick", true));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Rotates the player to prevent AFK kick", true));
   Setting setting58 = this.registerSetting(new BooleanSetting("Jump", "Jumps to prevent AFK kick", true));
   Setting autoReply = this.registerSetting(new BooleanSetting("AutoReply", "Replies to players messaging you in chat", false));
   Setting reply = this.registerSetting(createStringSetting("Reply", "The reply message for AutoReply", this::isReplyVisible));
   Setting delay = this.registerSetting(new NumberSetting("Delay", "The delay between actions", 5.0F, 100.0F, 1000.0F));
   public static boolean isSetting55;

   public AntiAFK() {
      super("AntiAFK", "Prevents the player from being kicked for AFK", ModuleCategory.MOVEMENT25);
   }

   @Override
   public void onDisable() {
      this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
   }

   @EventListener
   public void onOnGameJoin(OnGameJoinEvent onGameJoinEvent) {
      this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
   }

   @EventListener
   public void getEvent36(TickEntitiesPreEvent tickEntitiesPreEvent) {
      KeyBinding[] keyBindings = client.options.allKeys;
      int event961 = keyBindings.length;

      for (int index151 = 0; index151 < event961; index151++) {
         if (keyBindings[index151].isPressed()) {
            this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
            break;
         }
      }

      if (this.stopwatch.hasElapsed((Float)this.aFKTime.getValue() * 1000.0F) && this.stopwatch2.hasElapsed((Number)this.delay.getValue())) {
         if ((Boolean)this.setting58.getValue() && client.player.isOnGround()) {
            client.player.jump();
         }

         if ((Boolean)this.rotate.getValue()) {
            float nextJump = client.player.getYaw();
            float targetJump = random2.nextFloat(90.0F);
            boolean isJump = random2.nextBoolean();
            float prevJump = targetJump;
            float currentJump = nextJump;
            float lastJump;
            if (isJump) {
               prevJump = 1.0F;
               currentJump = prevJump;
               lastJump = currentJump;
            } else {
               prevJump = -1.0F;
               currentJump = prevJump;
               lastJump = currentJump;
            }

            nextJump = lastJump + currentJump * prevJump;
            targetJump = client.player.getPitch();
            float player20 = random2.nextFloat(90.0F);
            isJump = random2.nextBoolean();
            prevJump = player20;
            currentJump = targetJump;
            lastJump = nextJump;
            float player21;
            if (isJump) {
               prevJump = 1.0F;
               currentJump = prevJump;
               lastJump = currentJump;
               player21 = lastJump;
            } else {
               prevJump = -1.0F;
               currentJump = prevJump;
               lastJump = currentJump;
               player21 = lastJump;
            }

            prevJump = lastJump + currentJump * prevJump;
            this.getMovement3(player21, prevJump);
         }

         this.stopwatch2.resetStopwatch(29432, 5265492, (byte)40);
      }
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      Packet event962 = channelRead0Event.getPacket();
      if (event962 instanceof ChatMessageS2CPacket
         && (Boolean)this.autoReply.getValue()
         && ((ChatMessageS2CPacket)event962).body().content().split(" ")[1].startsWith("whispers:")) {
         ChatUtils.computeChat("r " + (String)this.reply.getValue());
      }
   }

   private Boolean isReplyVisible() {
      return (Boolean)this.autoReply.getValue();
   }

   private static StringSetting createStringSetting(String str, String setting472, Supplier supplier) {
      return new StringSetting(str, setting472, "I am currently AFK.", supplier);
   }
}
