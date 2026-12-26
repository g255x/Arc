package me.g255.arc.client.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.MinecraftClient;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.api.JsonConfigCodec;
import me.g255.arc.client.api.ConfigKeyProvider;
import me.g255.arc.client.manager.TextManager;
import me.g255.arc.client.setting.BlockListSetting;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.BooleanSetting4;
import me.g255.arc.client.setting.BooleanSetting5;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.ItemListSetting;
import me.g255.arc.client.setting.KeybindSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.setting.StringSetting;
import me.g255.arc.client.utils.KeybindAction;

public class ConfigContainer implements ConfigKeyProvider, JsonConfigCodec {
   public static MinecraftClient client;
   public static Random random2 = ThreadLocalRandom.current();
   protected final String otherSetting;
   private final Map map;
   private static boolean otherIsSetting;

   public ConfigContainer(String str) {
      LinkedHashMap linkedHashMap = new LinkedHashMap();
      this.map = Collections.synchronizedMap(linkedHashMap);
      this.otherSetting = str;
   }

   public Setting registerSetting(Setting setting158) {
      setting158.setConfigContainer(this);
      Map setting159 = this.map;
      String str = setting158.getConfigKey();
      setting159.put(str, setting158);
      return setting158;
   }

   protected void setSetting(int setting160, long setting161, Setting... value) {
      int setting162 = value.length;

      for (int index24 = 0; index24 < setting162; index24++) {
         Setting setting163 = value[index24];
         this.registerSetting(setting163);
      }
   }

   public void getSetting5(Setting setting164) {
      Map setting165 = this.map;
      String str = setting164.getConfigKey();
      setting165.remove(str);
   }

   protected void createSetting33(Setting... value) {
      int setting166 = value.length;

      for (int index25 = 0; index25 < setting166; index25++) {
         Setting setting167 = value[index25];
         this.getSetting5(setting167);
      }
   }

   @Override
   public JsonObject encodeConfigValue(int setting168, int setting169, char setting170) {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("name", this.getText2());
      jsonObject.addProperty("id", this.getConfigKey());
      JsonArray jsonArray = new JsonArray();
      Iterator setting171 = this.createSetting35().iterator();

      while (setting171.hasNext()) {
         Object setting172 = setting171.next();
         if (!(setting172 instanceof BooleanSetting5) && !(setting172 instanceof KeybindSetting)) {
            char setting173 = 8590;
            char setting174 = '겾';
            short setting175 = 25681;
            jsonArray.add(((Setting)setting172).encodeConfigValue(setting175, setting174, setting173));
         }
      }

      jsonObject.add("configs", jsonArray);
      return jsonObject;
   }

   public Setting computeSetting14(JsonObject jsonObject) {
      if (jsonObject.has("configs")) {
         JsonElement jsonElement = jsonObject.get("configs");
         if (!jsonElement.isJsonArray()) {
            return null;
         }

         Iterator setting176 = jsonElement.getAsJsonArray().iterator();

         while (setting176.hasNext()) {
            Object setting177 = setting176.next();
            if (((JsonElement)setting177).isJsonObject()) {
               JsonObject jsonObject2 = ((JsonElement)setting177).getAsJsonObject();
               JsonElement jsonElement2 = jsonObject2.get("id");
               if (jsonElement2 != null) {
                  Setting setting178 = this.createSetting34(jsonElement2.getAsString());
                  if (setting178 != null) {
                     MinecraftClient setting179 = client;
                     final JsonObject jsonObject3 = jsonObject2;
                     final Setting setting180 = setting178;
                     Runnable runnable = new Runnable() {
                        @Override
                        public void run() {
                           ConfigContainer.getSetting6(setting180, jsonObject3);
                        }
                     };
                     setting179.executeSync(runnable);
                  }
               }
            }
         }
      }

      return null;
   }

   public String getText2() {
      return this.otherSetting;
   }

   public String getLocalizedModuleName() {
      return TextManager.computeConfig11(this.getConfigKey());
   }

   @Override
   public String getConfigKey() {
      Object[] setting181 = new Object[]{this.otherSetting.toLowerCase()};
      return String.format("%s-container", setting181);
   }

   public Setting createSetting34(String str) {
      return (Setting)this.map.get(str);
   }

   public Collection createSetting35() {
      return this.map.values();
   }

   @Override
   public Object decodeConfigValue(JsonObject jsonObject) {
      return this.computeSetting14(jsonObject);
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   static void getSetting6(Setting setting182, JsonObject jsonObject) {
      Setting setting183 = setting182;

      int setting184;
      try {
         Objects.requireNonNull(setting183);
         setting184 = setting182 == null
            ? -1
            : (
               0 <= 0 && setting182 instanceof BooleanSetting4
                  ? 0
                  : (
                     0 <= 1 && setting182 instanceof BooleanSetting
                        ? 1
                        : (
                           0 <= 2 && setting182 instanceof ColorSetting
                              ? 2
                              : (
                                 0 <= 3 && setting182 instanceof EnumSetting
                                    ? 3
                                    : (
                                       0 <= 4 && setting182 instanceof ItemListSetting
                                          ? 4
                                          : (
                                             0 <= 5 && setting182 instanceof BlockListSetting
                                                ? 5
                                                : (
                                                   0 <= 6 && setting182 instanceof NumberSetting
                                                      ? 6
                                                      : (0 <= 7 && setting182 instanceof StringSetting ? 7 : (0 <= 8 && setting182 instanceof KeybindSetting ? 8 : 9))
                                                )
                                          )
                                    )
                              )
                        )
                  )
            );
      } catch (Exception exception2) {
         Object[] setting185 = new Object[]{setting182.getText()};
         Bootstrap.createFile2("Couldn't parse Json for {}!", setting185);
         exception2.printStackTrace();
         return;
      }

      switch (setting184) {
         case 0:
            try {
               Boolean isSetting105 = ((BooleanSetting4)setting182).computeConfig(jsonObject);
               if (isSetting105 != ((BooleanSetting4)setting182).getValue()) {
                  if (client.world == null || client.player == null) {
                     ((BooleanSetting4)setting182).computeModule(isSetting105);
                  } else if (isSetting105) {
                     ((BooleanSetting4)setting182).computeModule3();
                  } else {
                     ((BooleanSetting4)setting182).computeModule4();
                  }
               }
            } catch (Exception exception3) {
               Object[] setting186 = new Object[]{setting182.getText()};
               Bootstrap.createFile2("Couldn't parse Json for {}!", setting186);
               exception3.printStackTrace();
            }
            break;
         case 1:
            try {
               Boolean isSetting106 = ((BooleanSetting)setting182).computeConfig(jsonObject);
               ((BooleanSetting)setting182).computeModule(isSetting106);
            } catch (Exception exception4) {
               Object[] setting187 = new Object[]{setting182.getText()};
               Bootstrap.createFile2("Couldn't parse Json for {}!", setting187);
               exception4.printStackTrace();
            }
            break;
         case 2:
            try {
               Color color = ((ColorSetting)setting182).computeConfig4(jsonObject);
               ((ColorSetting)setting182).setValue(color);
            } catch (Exception exception5) {
               Object[] setting188 = new Object[]{setting182.getText()};
               Bootstrap.createFile2("Couldn't parse Json for {}!", setting188);
               exception5.printStackTrace();
            }
            break;
         case 3:
            try {
               Enum enumValue = ((EnumSetting)setting182).computeSetting33(jsonObject);
               if (enumValue != null) {
                  ((EnumSetting)setting182).setValue(enumValue);
               }
            } catch (Exception exception6) {
               Object[] setting189 = new Object[]{setting182.getText()};
               Bootstrap.createFile2("Couldn't parse Json for {}!", setting189);
               exception6.printStackTrace();
            }
            break;
         case 4:
            try {
               List list = ((ItemListSetting)setting182).createConfig15(jsonObject);
               ((ItemListSetting)setting182).setValue(list);
            } catch (Exception exception7) {
               Object[] setting190 = new Object[]{setting182.getText()};
               Bootstrap.createFile2("Couldn't parse Json for {}!", setting190);
               exception7.printStackTrace();
            }
            break;
         case 5:
            try {
               List setting191 = ((BlockListSetting)setting182).createConfig5(jsonObject);
               ((BlockListSetting)setting182).setValue(setting191);
            } catch (Exception exception8) {
               Object[] setting192 = new Object[]{setting182.getText()};
               Bootstrap.createFile2("Couldn't parse Json for {}!", setting192);
               exception8.printStackTrace();
            }
            break;
         case 6:
            try {
               Number number = ((NumberSetting)setting182).abs(jsonObject);
               ((NumberSetting)setting182).computeConfig10(number);
            } catch (Exception exception9) {
               Object[] setting193 = new Object[]{setting182.getText()};
               Bootstrap.createFile2("Couldn't parse Json for {}!", setting193);
               exception9.printStackTrace();
            }
            break;
         case 7:
            try {
               String str = ((StringSetting)setting182).computeConfig22(jsonObject);
               ((StringSetting)setting182).setValue(str);
            } catch (Exception exception10) {
               Object[] setting194 = new Object[]{setting182.getText()};
               Bootstrap.createFile2("Couldn't parse Json for {}!", setting194);
               exception10.printStackTrace();
            }
            break;
         case 8:
            try {
               KeybindAction unidentifiedHelper17 = ((KeybindSetting)setting182).createSetting59(jsonObject);
               ((KeybindSetting)setting182).computeSetting20(unidentifiedHelper17.createValue35());
            } catch (Exception exception11) {
               Object[] setting195 = new Object[]{setting182.getText()};
               Bootstrap.createFile2("Couldn't parse Json for {}!", setting195);
               exception11.printStackTrace();
            }
      }
   }

   static {
      createColor4();
   }

   public static void createColor4() {
      otherIsSetting = false;
   }

   public static boolean isFlag7() {
      return false;
   }

   public static boolean isFlag9() {
      isFlag7();
      return true;
   }
}
