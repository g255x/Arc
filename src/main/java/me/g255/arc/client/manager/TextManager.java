package me.g255.arc.client.manager;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.event.OnInitFinishedEvent;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

/**
 * 客户端文案解析。
 *
 * <p>为什么不再直接把 key 丢给 {@code Text.translatable}：游戏语言是 zh_cn 时，
 * 我们自己的 zh_cn.json 会被原版语言系统直接命中，设置里的 Chinese 开关就失效了。
 * 所以这里自带两份词表（en_us / zh_cn），开关打开取中文表、关闭取英文表，
 * 与游戏语言解耦；两份表都没有的 key 才回落到 {@code Text.translatable}（原版文案）。
 */
public class TextManager {
   public static final Map a_ = new HashMap();
   private static final Map EN = new HashMap();
   private static final Map ZH = new HashMap();
   private static boolean tablesAttempted;
   private static final long a = 0L;

   public TextManager() {
      EventBusImpl.INSTANCE.rD(this);
   }

   @EventListener
   public void onOnInitFinished(OnInitFinishedEvent onInitFinishedEvent) {
      a_.clear();
   }

   /** 设置里的 Chinese 开关 */
   private static boolean chinese() {
      ColorHelper3 settings = ColorHelper3.auO();
      return settings != null && settings.chinese();
   }

   private static void loadTables() {
      if (tablesAttempted) {
         return;
      }

      tablesAttempted = true;

      MinecraftClient client2 = MinecraftClient.getInstance();
      if (client2 == null) {
         tablesAttempted = false;
         return;
      }

      readTable(client2, "en_us.json", EN);
      readTable(client2, "zh_cn.json", ZH);
   }

   private static void readTable(MinecraftClient client2, String str, Map map) {
      try {
         var resource = client2.getResourceManager().getResource(Identifier.of("arc", "lang/" + str));
         if (resource.isEmpty()) {
            return;
         }

         try (InputStreamReader reader = new InputStreamReader(resource.get().getInputStream(), StandardCharsets.UTF_8)) {
            JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject();
            for (var entry : jsonObject.entrySet()) {
               map.put(entry.getKey(), entry.getValue().getAsString());
            }
         }
      } catch (Throwable throwable) {
         // 词表读坏了就退回原版语言，不影响游戏
      }
   }

   public static String aip(String str) {
      loadTables();

      boolean flag = chinese();
      Object obj = (flag ? ZH : EN).get(str);
      if (obj != null) {
         return (String)obj;
      }

      String str2 = (flag ? "zh|" : "en|") + str;
      if (a_.containsKey(str2)) {
         return (String)a_.get(str2);
      }

      String str3 = Text.translatable(str).getString();
      a_.put(str2, str3);
      return str3;
   }

   /**
    * 枚举选项的显示名：中文模式下查 {@code arc-enum-<名字>} 词表，
    * 查不到（或英文模式）就原样返回，绝不把 key 漏到界面上。
    */
   public static String bip(String str) {
      if (str == null || str.isEmpty() || !chinese()) {
         return str;
      }

      loadTables();
      Object obj = ZH.get("arc-enum-" + normalizeEnumName(str));
      return obj != null ? (String)obj : str;
   }

   /**
    * 带枚举类型的显示名。混淆过的枚举常量（a_ / b / c）只靠名字无法区分含义，
    * 所以先查 {@code arc-enum-<枚举类名>-<常量名>}，再退回通用词表，最后用调用方给的兜底文本。
    */
   public static String bip(Enum enumValue, String fallback) {
      if (enumValue == null) {
         return fallback == null ? "" : fallback;
      }

      if (!chinese()) {
         return fallback == null ? enumValue.name() : fallback;
      }

      loadTables();
      String name = normalizeEnumName(enumValue.name());
      String className = normalizeEnumName(enumValue.getDeclaringClass().getSimpleName());
      Object obj = ZH.get("arc-enum-" + className + "-" + name);
      if (obj == null) {
         obj = ZH.get("arc-enum-" + name);
      }
      return obj != null ? (String)obj : (fallback == null ? enumValue.name() : fallback);
   }

   private static String normalizeEnumName(String str) {
      String str2 = str.toLowerCase().replace('_', '-');
      while (str2.endsWith("-")) {
         str2 = str2.substring(0, str2.length() - 1);
      }
      return str2;
   }
}
