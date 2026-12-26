package me.g255.arc.client.module.combat;

import java.time.Instant;
import java.util.BitSet;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.encryption.NetworkEncryptionUtils.SecureRandomUtil;
import net.minecraft.network.message.LastSeenMessageList.Acknowledgment;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.text.Text;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.OnGameJoinEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.ServerManager;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.player.PlayerWorldOtherClientPlayerEntity;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.player.StackPlayerUtils2;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoLog extends ClientModule {
   private final Stopwatch stopwatch = new StopwatchImpl();
   Setting health = this.registerSetting(new NumberSetting("Health", "Disconnects when player reaches this health", 0.1F, 5.0F, 19.0F));
   Setting healthTotems = this.registerSetting(new BooleanSetting("HealthTotems", "Totem check for health config", true));
   Setting onRender = this.registerSetting(new BooleanSetting("OnRender", "Disconnects when a player enters render distance", false));
   Setting noTotems = this.registerSetting(new BooleanSetting("NoTotems", "Disconnects when player has no totems in the inventory", false));
   Setting totems = this.registerSetting(new NumberSetting("Totems", "The number of totems before disconnecting", 0, 1, 5));
   Setting spawnInvincibility = this.registerSetting(new BooleanSetting("SpawnInvincibility", "Accounts for spawn invincibility for logout", false));
   Setting invincibilityTime = this.registerSetting(new NumberSetting("InvincibilityTime", "The spawn invincibility time ", 0.1F, 2.9F, 5.0F, this::isInvincibilityTimeVisible));
   Setting illegalDisconnect = this.registerSetting(new BooleanSetting("IllegalDisconnect", "Disconnects from the server using invalid packets", false));
   Setting yCheck = this.registerSetting(new BooleanSetting("YCheck", "Disconnects when player current altitude is lower than the set value", false));
   Setting targetTotem = this.registerSetting(new NumberSetting("MinY", "The number of height before disconnecting", -100, 0, 500));
   Setting autoDisable = this.registerSetting(new BooleanSetting("AutoDisable", "Automatically disables", true));

   public AutoLog() {
      super("AutoLog", "Automatically disconnects from server during combat", ModuleCategory.COMBAT);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if (!(Boolean)this.spawnInvincibility.getValue() || this.stopwatch.hasElapsed((Float)this.invincibilityTime.getValue() * 1000.0F)) {
            if ((Boolean)this.yCheck.getValue() && client.player.getY() < ((Integer)this.targetTotem.getValue()).intValue()) {
               this.computeEvent50("[AutoLog] Your current altitude is" + client.player.getY());
            } else {
               if ((Boolean)this.onRender.getValue()) {
                  Stream event764 = client.world.getPlayers().stream();
                  final AutoLog autoLog = this;
                  Predicate predicate = new Predicate() {
                     @Override
                     public boolean test(Object tickPreEvent) {
                        return autoLog.isFriend7((AbstractClientPlayerEntity)tickPreEvent);
                     }
                  };
                  AbstractClientPlayerEntity totem18 = (AbstractClientPlayerEntity)event764.filter(predicate).findFirst().orElse(null);
                  if (totem18 != null) {
                     Object[] totem19 = new Object[]{totem18.getName().getString()};
                     this.computeEvent50("[AutoLog] %s came into render distance.", totem19);
                     return;
                  }
               }

               float totem20;
               label39: {
                  totem20 = client.player.getHealth() + client.player.getAbsorptionAmount();
                  int totem21 = StackPlayerUtils2.computeSlot20(Items.TOTEM_OF_UNDYING);
                  if (totem21 <= (Integer)this.totems.getValue()) {
                     if (totem20 <= (Float)this.health.getValue()) {
                        if ((Boolean)this.healthTotems.getValue()) {
                           Object[] totem22 = new Object[]{totem21, (int)totem20};
                           this.computeEvent50("[AutoLog] logged out with %d totems and %d hearts remaining.", totem22);
                           return;
                        }
                        break label39;
                     }

                     if ((Boolean)this.noTotems.getValue()) {
                        Object[] totem23 = new Object[]{totem21};
                        this.computeEvent50("[AutoLog] logged out with %d totems remaining.", totem23);
                     }
                  } else if (totem20 <= (Float)this.health.getValue() && !(Boolean)this.healthTotems.getValue()) {
                     break label39;
                  }

                  return;
               }

               Object[] totem24 = new Object[]{(int)totem20};
               this.computeEvent50("[AutoLog] logged out with %d hearts remaining.", totem24);
            }
         }
      }
   }

   @EventListener
   public void onOnGameJoin(OnGameJoinEvent onGameJoinEvent) {
      this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
   }

   private void computeEvent50(String str, Object... value) {
      if ((Boolean)this.illegalDisconnect.getValue()) {
         ChatMessageC2SPacket chatMessageC2SPacket = createPacket33(Instant.now(), SecureRandomUtil.nextLong(), createPacket34(getColor()));
         Managers.serverManager.sendPacket('\uf560', chatMessageC2SPacket);
         if ((Boolean)this.autoDisable.getValue()) {
            this.disable();
         }
      } else if (client.getNetworkHandler() == null) {
         client.world.disconnect();
         if ((Boolean)this.autoDisable.getValue()) {
            this.disable();
         }
      } else {
         str = String.format(str, value);
         ClientConnection friend13 = client.getNetworkHandler().getConnection();
         Text friend14 = Text.of(str);
         friend13.disconnect(friend14);
         if ((Boolean)this.autoDisable.getValue()) {
            this.disable();
         }
      }
   }

   boolean isFriend7(AbstractClientPlayerEntity friend15) {
      boolean targetIsFriend;
      if (friend15 != client.player && !Managers.friendManager.isColor23(friend15.getName()) && !(friend15 instanceof PlayerWorldOtherClientPlayerEntity)) {
         targetIsFriend = true;
      } else {
         targetIsFriend = false;
      }

      return targetIsFriend;
   }

   private Boolean isInvincibilityTimeVisible() {
      return (Boolean)this.spawnInvincibility.getValue();
   }

   private static BitSet getColor() {
      return new BitSet(2);
   }

   private static ChatMessageC2SPacket createPacket33(Instant instant, long packet100, Acknowledgment acknowledgment) {
      return new ChatMessageC2SPacket("§", instant, packet100, null, acknowledgment);
   }

   private static Acknowledgment createPacket34(BitSet bitSet) {
      return new Acknowledgment(1, bitSet);
   }
}
