package me.g255.arc.client.module.misc;

import java.awt.Color;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collection;
import java.util.Iterator;
import java.util.Base64.Encoder;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Box;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.model.world.NamePos;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.KeybindSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.setting.StringSetting;
import me.g255.arc.client.utils.KeybindAction;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.eventbus.annotation.EventListener;
import java.security.Key;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.chat.StyleFormattingUtils;

public class Ping2 extends ClientModule {
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("Sound", "When someone ping play sound", true));
   Setting numberSetting1 = this.registerSetting(new NumberSetting("ExistTime", "Existence time for mark", 0.0F, 10.0F, 100.0F));
   Setting colorSetting1 = this.registerSetting(new ColorSetting("Color", "color", getDecimalFormat()));
   Setting settingSetting1_1;
   ConcurrentHashMap concurrentHashMap;

   public Ping2() {
      super("Ping", "Mark points for your friends", ModuleCategory.MOVEMENT25);
      StringSetting stringSetting = createStringSetting("EncryptKey", "");
      this.settingSetting1_1 = this.registerSetting(stringSetting);
      this.concurrentHashMap = new ConcurrentHashMap();
      Setting friend68 = this.registerSetting(new KeybindSetting("Ping", "Ping key", createSetting103(this.getConfigKey() + "-ping", this::createSetting29)));
      Managers.playerScreenManager.setMovement((KeybindAction)friend68.getValue());
   }

   // restored with CFR (compiles, call/field/constant fingerprint equals the deobf jar)
   public static SecretKeySpec createFriend2(String string) {
       try {
           Charset charset = StandardCharsets.UTF_8;
           byte[] byArray = string.getBytes(charset);
           return Ping2.bytesToString(Arrays.copyOf(MessageDigest.getInstance("SHA-256").digest(byArray), 16));
       }
       catch (Exception exception) {
           return null;
       }
   }

   @Override
   public void enable() {
      this.concurrentHashMap.clear();
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         Collection event1018 = this.concurrentHashMap.values();
         final Ping2 event1019 = this;
         Predicate predicate = new Predicate() {
            @Override
            public boolean test(Object tickPreEvent) {
               return event1019.isSetting7((NamePos)tickPreEvent);
            }
         };
         event1018.removeIf(predicate);
      }
   }

   public void createSetting30() {
      if (this.isEnabled()) {
         HitResult hitResult = client.getCameraEntity().raycast(256.0, 0.0F, false);
         if (hitResult instanceof BlockHitResult) {
            BlockPos pos = ((BlockHitResult)hitResult).getBlockPos();
            ClientPlayNetworkHandler setting486 = client.getNetworkHandler();
            int setting487 = pos.getX();
            int setting488 = pos.getY();
            int setting489 = pos.getZ();
            int setting490 = ((Color)this.colorSetting1.getValue()).getRGB();
            int setting491 = setting489;
            int setting492 = setting488;
            int setting493 = setting487;
            String str = this.createSetting28("EnemyHere{" + setting493 + "," + setting492 + "," + setting491 + "," + setting490 + "}");
            setting486.sendChatMessage(str);
         }
      }
   }

   @EventListener
   public void computeEvent26(Render3DContext render3DContext) {
      Iterator event1020 = this.concurrentHashMap.values().iterator();

      while (event1020.hasNext()) {
         NamePos namePos = (NamePos)event1020.next();
         render3DContext.boxRenderer
            .computeColor18(
               createSetting121(namePos.getPos().getX() + 0.25, namePos.getPos().getZ() + 0.25, namePos.getPos().getX() + 0.75, namePos.getPos().getZ() + 0.75),
               namePos.color(),
               namePos.color(),
               ShapeMode.Sides
            );
      }
   }

   @EventListener
   private void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null) {
         Packet event1021 = channelRead0Event.getPacket();
         if (event1021 instanceof GameMessageS2CPacket && ((GameMessageS2CPacket)event1021).content() != null) {
            MinecraftClient event1022 = client;
            final GameMessageS2CPacket gameMessageS2CPacket = (GameMessageS2CPacket)event1021;
            final Ping2 event1023 = this;
            Runnable runnable = new Runnable() {
               @Override
               public void run() {
                  event1023.computeSetting13(gameMessageS2CPacket);
               }
            };
            event1022.execute(runnable);
         }

         event1021 = channelRead0Event.getPacket();
         if (event1021 instanceof ChatMessageS2CPacket) {
            if (((ChatMessageS2CPacket)event1021).unsignedContent() != null) {
               MinecraftClient client2 = client;
               final ChatMessageS2CPacket chatMessageS2CPacket = (ChatMessageS2CPacket)event1021;
               final Ping2 event1024 = this;
               Runnable runnable2 = new Runnable() {
                  @Override
                  public void run() {
                     event1024.computeSetting12(chatMessageS2CPacket);
                  }
               };
               client2.execute(runnable2);
            } else {
               MinecraftClient client3 = client;
               final ChatMessageS2CPacket chatMessageS2CPacket2 = (ChatMessageS2CPacket)event1021;
               final Ping2 packet212 = this;
               Runnable runnable3 = new Runnable() {
                  @Override
                  public void run() {
                     packet212.computePacket2(chatMessageS2CPacket2);
                  }
               };
               client3.execute(runnable3);
            }
         }
      }
   }

   private void findPacket(String str) {
      if (str != null) {
         try {
            String setting494 = this.createSetting27(StyleFormattingUtils.createModule(str).replaceAll("<[^>]*> ", ""));
            if (setting494 == null) {
               return;
            }

            if (setting494.contains("EnemyHere")) {
               Pattern pattern = Pattern.compile("\\{(.*?)}");
               Matcher matcher = pattern.matcher(setting494);
               if (matcher.find()) {
                  String[] setting495 = matcher.group(1).split(",");
                  if (setting495.length == 3) {
                     if ((Boolean)this.booleanSetting1_1.getValue()) {
                        client.world.playSound(
                           (PlayerEntity)client.player, client.player.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 100.0F, 1.9F
                        );
                     }

                     String setting496 = setting495[0];
                     String setting497 = setting495[1];
                     String setting498 = setting495[2];
                     Pattern pattern2 = Pattern.compile("<(.*?)>");
                     Matcher matcher2 = pattern2.matcher(str);
                     if (!this.isSetting6(setting496)) {
                        return;
                     }

                     double setting499 = Double.parseDouble(setting496);
                     if (!this.isSetting6(setting497)) {
                        return;
                     }

                     double setting500 = Double.parseDouble(setting497);
                     if (!this.isSetting6(setting498)) {
                        return;
                     }

                     double setting501 = Double.parseDouble(setting498);
                     if (matcher2.find()) {
                        String setting502 = matcher2.group(1);
                        NamePos namePos = new NamePos(setting502, new Mutable(setting499, setting500, setting501), (Color)this.colorSetting1.getValue(), new StopwatchImpl());
                        this.concurrentHashMap.put(setting502, namePos);
                        ChatUtils.sendMessage(setting502 + " marked at §r(" + setting496 + ", " + setting497 + ", " + setting498 + ")");
                     } else {
                        String setting503 = UUID.randomUUID().toString();
                        NamePos namePos2 = new NamePos("Unknown", new Mutable(setting499, setting500, setting501), (Color)this.colorSetting1.getValue(), new StopwatchImpl());
                        this.concurrentHashMap.put(setting503, namePos2);
                        ChatUtils.sendMessage("Unknown marked at §r(" + setting496 + ", " + setting497 + ", " + setting498 + ")");
                     }
                  } else if (setting495.length == 4) {
                     if ((Boolean)this.booleanSetting1_1.getValue()) {
                        client.world.playSound(
                           (PlayerEntity)client.player, client.player.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 100.0F, 1.9F
                        );
                     }

                     String setting504 = setting495[0];
                     String setting505 = setting495[1];
                     String setting506 = setting495[2];
                     String setting507 = setting495[3];
                     Pattern pattern3 = Pattern.compile("<(.*?)>");
                     Matcher matcher3 = pattern3.matcher(str);
                     if (!this.isSetting6(setting504)) {
                        return;
                     }

                     double timestamp24 = Double.parseDouble(setting504);
                     if (!this.isSetting6(setting505)) {
                        return;
                     }

                     double timestamp25 = Double.parseDouble(setting505);
                     if (!this.isSetting6(setting506)) {
                        return;
                     }

                     double chat69 = Double.parseDouble(setting506);
                     if (!this.isSetting6(setting507)) {
                        return;
                     }

                     double chat70 = Double.parseDouble(setting507);
                     if (matcher3.find()) {
                        String chat71 = matcher3.group(1);
                        NamePos namePos3 = new NamePos(chat71, new Mutable(timestamp24, timestamp25, chat69), colorFromInt((int)chat70), new StopwatchImpl());
                        this.concurrentHashMap.put(chat71, namePos3);
                        ChatUtils.sendMessage(chat71 + " marked at §r(" + setting504 + ", " + setting505 + ", " + setting506 + ")");
                     } else {
                        String chat72 = UUID.randomUUID().toString();
                        NamePos namePos4 = new NamePos("Unknown", new Mutable(timestamp24, timestamp25, chat69), colorFromInt((int)chat70), new StopwatchImpl());
                        this.concurrentHashMap.put(chat72, namePos4);
                        ChatUtils.sendMessage("Unknown marked at §r(" + setting504 + ", " + setting505 + ", " + setting506 + ")");
                     }
                  }
               }
            }
         } catch (Exception exception) {
            exception.printStackTrace();
         }
      }
   }

   private boolean isSetting6(String str) {
      return str.matches("-?\\d+(\\.\\d+)?");
   }

   public String createSetting27(String str) {
      String setting508;
      try {
         Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
         SecretKeySpec secretKeySpec = createFriend2((String)this.settingSetting1_1.getValue());
         IvParameterSpec ivParameterSpec = new IvParameterSpec(new byte[16]);
         cipher.init(2, secretKeySpec, ivParameterSpec);
         setting508 = new String(cipher.doFinal(Base64.getDecoder().decode(str)), StandardCharsets.UTF_8);
      } catch (Exception exception2) {
         return null;
      }

      return setting508;
   }

   public String createSetting28(String str) {
      String setting509;
      try {
         Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
         SecretKeySpec secretKeySpec = createFriend2((String)this.settingSetting1_1.getValue());
         IvParameterSpec ivParameterSpec = new IvParameterSpec(new byte[16]);
         cipher.init(1, secretKeySpec, ivParameterSpec);
         Encoder setting510 = Base64.getEncoder();
         Cipher setting511 = cipher;
         Charset charset2 = StandardCharsets.UTF_8;
         byte[] setting512 = setting511.doFinal(str.getBytes(charset2));
         setting509 = setting510.encodeToString(setting512);
      } catch (Exception exception2) {
         return null;
      }

      return setting509;
   }

   void computePacket2(ChatMessageS2CPacket chatMessageS2CPacket) {
      this.findPacket(chatMessageS2CPacket.body().content());
   }

   void computeSetting12(ChatMessageS2CPacket chatMessageS2CPacket) {
      this.findPacket(chatMessageS2CPacket.unsignedContent().getString());
   }

   void computeSetting13(GameMessageS2CPacket gameMessageS2CPacket) {
      this.findPacket(gameMessageS2CPacket.content().getString());
   }

   boolean isSetting7(NamePos namePos) {
      return namePos.timer().hasElapsed((Float)this.numberSetting1.getValue() * 1000.0F);
   }

   private void createSetting29() {
      this.createSetting30();
   }

   private static Color getDecimalFormat() {
      return new Color(255, 255, 255, 100);
   }

   private static KeybindAction createSetting103(String str, Runnable runnable) {
      return new KeybindAction(str, -1, runnable);
   }

   private static SecretKeySpec bytesToString(byte[] setting513) {
      return new SecretKeySpec(setting513, "AES");
   }

   private static StringSetting createStringSetting(String str, String setting514) {
      return new StringSetting(str, setting514, "IDKWTFTHIS");
   }

   private static Box createSetting121(double setting515, double setting516, double setting517, double setting518) {
      return new Box(setting515, -60.0, setting516, setting517, 320.0, setting518);
   }

   private static Color colorFromInt(int setting519) {
      return new Color(setting519, true);
   }
}
