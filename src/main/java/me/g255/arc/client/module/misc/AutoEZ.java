package me.g255.arc.client.module.misc;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import me.g255.arc.client.event.player.UpdateDeathEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.combat.AutoEZBotCustomMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.setting.StringSetting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoEZ extends ClientModule {
   private static final String module52 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
   public final List list = List.of(
      new String[]{
         "呐呐~杂鱼哥哥不会这样就被捉弄的不会说话了吧♡",
         "嘻嘻~杂鱼哥哥不会以为竖个大拇哥就能欺负我了吧~不会吧♡不会吧♡",
         "杂鱼哥哥怎么可能欺负得了别人呢~只能欺负自己哦♡~",
         "哥哥真是好欺负啊♡嘻嘻~",
         "哎♡~杂鱼说话就是无趣唉~",
         "吼？杂鱼酱一天天这么悠闲的吗？果然是废柴杂鱼♡嘻嘻",
         "嗯~难道杂鱼酱脑子里只知道被小女孩辱骂吗？真是又弱又笨诶♡~嘻嘻",
         "不是我想笑！是你的回复太好笑了才让我忍不住的！要负起责任来啊杂鱼！",
         "杂鱼杂鱼连这种小事都做不到吗？",
         "呐呐~杂鱼哥哥发这个是想教育我吗~嘻嘻~怎么可能啊♡",
         "什么嘛~废柴哥哥会想这种事情啊~唔呃",
         "把你肮脏的目光拿开啦~很恶心哦♡",
         "咱的期待就是被你这样的笨蛋破坏了~♡"
      }
   );
   public final List nextIndex = List.of(
      new String[]{
         "鼠标明天到，触摸板打的",
         "转人工",
         "收徒",
         "不收徒",
         "有真人吗",
         "墨镜上车",
         "接单",
         "征婚",
         "4399?",
         "暂时不考虑打职业",
         "bot?",
         "叫你家大人来打",
         "假肢上门安装",
         "浪费我的网费",
         "不收残疾人",
         "下课",
         "自己找差距",
         "不接代",
         "这样的治好了也流口水",
         "人机?",
         "人机怎么调难度啊",
         "领养",
         "纳亲",
         "正视差距",
         "近亲繁殖?",
         "我玩的是新手教程?",
         "下次记得晚点玩",
         "随便玩玩,不带妹",
         "扣1上车"
      }
   );
   Setting type = this.registerSetting(new EnumSetting("Type", "Ez meesage type", AutoEZBotCustomMode.AUTOEZBOTCUSTOMMODE, AutoEZBotCustomMode.values()));
   Setting message = this.registerSetting(createStringSetting("Message", "Custom ez message", this::isMessageVisible));
   Setting range = this.registerSetting(new NumberSetting("Range", "Ez enemies within range", 0.0F, 10.0F, 30.0F));
   Setting random = this.registerSetting(new NumberSetting("Random", "Add random characters after the message", 0, 3, 20));
   Random random2_1 = new Random();

   public AutoEZ() {
      super("AutoEZ", "Say ez when enemy died", ModuleCategory.MOVEMENT25);
   }

   @EventListener
   public void createFriend3(UpdateDeathEvent updateDeathEvent) {
      LivingEntity living = updateDeathEvent.getLiving();
      if (living instanceof PlayerEntity && (PlayerEntity)living != client.player && !Managers.friendManager.isColor21((PlayerEntity)living)) {
         if ((Float)this.range.getValue() > 0.0F && client.player.distanceTo((Entity)living) > (Float)this.range.getValue()) {
            return;
         }

         String str = this.createChat14((Integer)this.random.getValue());
         if (!str.isEmpty()) {
            str = " " + str;
         }

         switch ((AutoEZBotCustomMode)this.type.getValue()) {
            case AUTOEZBOTCUSTOMMODE:
               ClientPlayNetworkHandler network2 = client.getNetworkHandler();
               List chat45 = this.nextIndex;
               Random random2 = this.random2_1;
               int chat46 = this.nextIndex.size() - 1;
               int chat47 = random2.nextInt(chat46);
               String chat48 = (String)chat45.get(chat47) + " " + ((PlayerEntity)living).getName().getString() + str;
               network2.sendChatMessage(chat48);
               break;
            case Custom:
               ClientPlayNetworkHandler network3 = client.getNetworkHandler();
               String chat49 = (String)this.message.getValue();
               String chat50 = ((PlayerEntity)living).getName().getString();
               String chat51 = chat49.replaceAll("%player%", chat50) + str;
               network3.sendChatMessage(chat51);
               break;
            case Mesugaki:
               ClientPlayNetworkHandler chat52 = client.getNetworkHandler();
               List chat53 = this.list;
               Random chat54 = this.random2_1;
               int chat55 = this.list.size() - 1;
               int chat56 = chat54.nextInt(chat55);
               String chat57 = (String)chat53.get(chat56) + " " + ((PlayerEntity)living).getName().getString() + str;
               chat52.sendChatMessage(chat57);
         }
      }
   }

   private String createChat14(int chat58) {
      StringBuilder stringBuilder = new StringBuilder(chat58);

      for (int index152 = 0; index152 < chat58; index152++) {
         Random chat59 = this.random2_1;
         int chat60 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".length();
         int index153 = chat59.nextInt(chat60);
         StringBuilder index154 = stringBuilder;
         char index155 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".charAt(index153);
         index154.append(index155);
      }

      return stringBuilder.toString();
   }

   private Boolean isMessageVisible() {
      boolean isSetting160;
      if (this.type.getValue() == AutoEZBotCustomMode.Custom) {
         isSetting160 = true;
      } else {
         isSetting160 = false;
      }

      return isSetting160;
   }

   private static StringSetting createStringSetting(String str, String setting476, Supplier supplier) {
      return new StringSetting(str, setting476, "EZ %player%", supplier);
   }
}
