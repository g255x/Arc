package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import me.g255.arc.client.utils.KeyCodeUtils;
import me.g255.arc.client.utils.KeybindAction;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.ColorSetting;
import java.util.function.IntFunction;
import java.util.function.Function;
import java.util.Arrays;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.setting.BlockListSetting;
import me.g255.arc.client.setting.EntityTypeSetting;
import me.g255.arc.client.setting.ItemListSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.SettingArgumentType;
import me.g255.arc.client.utils.chat.ChatUtils;

public class SettingCommand extends ClientCommand {
   private final ModuleBase moduleBase;

   public SettingCommand(ModuleBase moduleBase2) {
      super(moduleBase2.getText2(), moduleBase2.getText3(), literal(moduleBase2.getText2().toLowerCase()));
      this.moduleBase = moduleBase2;
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      RequiredArgumentBuilder module228 = argument("setting", SettingArgumentType.createModule15(this.moduleBase));
      RequiredArgumentBuilder module229 = argument("value", StringArgumentType.string());
      SuggestionProvider suggestionProvider = SettingCommand::executeSetting4;
      RequiredArgumentBuilder requiredArgumentBuilder = module229;
      module228 = module228;
      module229 = requiredArgumentBuilder.suggests(suggestionProvider);
      Command command2 = this::executeSetting3;
      requiredArgumentBuilder = module229;
      module228 = module228;
      requiredArgumentBuilder = (RequiredArgumentBuilder)requiredArgumentBuilder.executes(command2);
      module228 = module228;
      module229 = requiredArgumentBuilder;
      RequiredArgumentBuilder setting115 = argument("list", SettingCommandDefaultedRegistryIdentifierHelper.createSetting31());
      Command command3 = this::executeSetting2;
      requiredArgumentBuilder = setting115;
      RequiredArgumentBuilder requiredArgumentBuilder2 = module229;
      RequiredArgumentBuilder requiredArgumentBuilder3 = module228;
      ArgumentBuilder argumentBuilder = requiredArgumentBuilder.executes(command3);
      ArgumentBuilder argumentBuilder2 = requiredArgumentBuilder2.then(argumentBuilder);
      module228 = (RequiredArgumentBuilder)requiredArgumentBuilder3.then(argumentBuilder2);
      Command command4 = SettingCommand::executeSetting;
      ArgumentBuilder argumentBuilder3 = module228.executes(command4);
      LiteralArgumentBuilder literalArgumentBuilder2 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argumentBuilder3);
      Command command5 = this::executeModule2;
      literalArgumentBuilder2.executes(command5);
   }

   private int createSetting23(Setting setting116, String str, Object setting117) {
      if (setting116 instanceof ItemListSetting) {
         if (!(setting117 instanceof Item)) {
            ChatUtils.sendError("Not an item!");
            return 0;
         }

         if (str.equalsIgnoreCase("add")) {
            ((ItemListSetting)setting116).createSetting67((Item)setting117);
            ChatUtils.sendMessage("Added §s" + ((Item)setting117).getName().getString() + "§f to §7" + setting116.getLocalizedName());
         } else if (str.equalsIgnoreCase("del") || str.equalsIgnoreCase("remove")) {
            ((ItemListSetting)setting116).createEvent42((Item)setting117);
            ChatUtils.sendMessage("Removed §c" + ((Item)setting117).getName().getString() + "§f from §7" + setting116.getLocalizedName());
         }
      } else if (setting116 instanceof BlockListSetting) {
         if (setting117 instanceof Item) {
            setting117 = Block.getBlockFromItem((Item)setting117);
         }

         if (!(setting117 instanceof Block)) {
            ChatUtils.sendError("Not a block!");
            return 0;
         }

         if (str.equalsIgnoreCase("add")) {
            ((BlockListSetting)setting116).createSetting64((Block)setting117);
            ChatUtils.sendMessage("Added §s" + ((Block)setting117).getName().getString() + "§f to §7" + setting116.getLocalizedName());
         } else if (str.equalsIgnoreCase("del") || str.equalsIgnoreCase("remove")) {
            ((BlockListSetting)setting116).createEvent40((Block)setting117);
            ChatUtils.sendMessage("Removed §c" + ((Block)setting117).getName().getString() + "§f from §7" + setting116.getLocalizedName());
         }
      } else if (setting116 instanceof EntityTypeSetting) {
         if (!(setting117 instanceof EntityType)) {
            ChatUtils.sendError("Not an entity type!");
            return 0;
         }

         if (str.equalsIgnoreCase("add")) {
            ((EntityTypeSetting)setting116).createSetting124((EntityType)setting117);
            ChatUtils.sendMessage("Added §s" + ((EntityType)setting117).getName().getString() + "§f to §7" + setting116.getLocalizedName());
         } else if (str.equalsIgnoreCase("del") || str.equalsIgnoreCase("remove")) {
            ((EntityTypeSetting)setting116).createEvent71((EntityType)setting117);
            ChatUtils.sendMessage("Removed §c" + ((EntityType)setting117).getName().getString() + "§f from §7" + setting116.getLocalizedName());
         }
      }

      return 1;
   }

   private int createSetting24(Setting setting118, String str) {
      if (setting118 instanceof ItemListSetting) {
         List setting119 = (List)setting118.getValue();
         if (str.equalsIgnoreCase("list")) {
            if (setting119.isEmpty()) {
               ChatUtils.sendError("There are no items in the list!");
               return 1;
            }

            ArrayList arrayList = new ArrayList();
            Iterator setting120 = setting119.iterator();

            while (setting120.hasNext()) {
               Item setting121 = (Item)setting120.next();
               ArrayList setting122 = arrayList;
               String setting123 = setting121.getName().getString();
               setting122.add(setting123);
            }

            ChatUtils.sendMessage("§7" + setting118.getLocalizedName() + "§f: " + String.join(", ", arrayList));
         }
      } else if (setting118 instanceof BlockListSetting) {
         List setting124 = (List)setting118.getValue();
         if (str.equalsIgnoreCase("list")) {
            if (setting124.isEmpty()) {
               ChatUtils.sendError("There are no blocks in the list!");
               return 1;
            }

            ArrayList setting125 = new ArrayList();
            Iterator setting126 = setting124.iterator();

            while (setting126.hasNext()) {
               Block block2 = (Block)setting126.next();
               ArrayList setting127 = setting125;
               String setting128 = block2.getName().getString();
               setting127.add(setting128);
            }

            ChatUtils.sendMessage("§7" + setting118.getLocalizedName() + "§f: " + String.join(", ", setting125));
         }
      } else if (setting118 instanceof EntityTypeSetting) {
         List setting129 = (List)setting118.getValue();
         if (str.equalsIgnoreCase("list")) {
            if (setting129.isEmpty()) {
               ChatUtils.sendError("There are no entities in the list!");
               return 1;
            }

            ArrayList setting130 = new ArrayList();
            Iterator setting131 = setting129.iterator();

            while (setting131.hasNext()) {
               EntityType entityType = (EntityType)setting131.next();
               ArrayList setting132 = setting130;
               String setting133 = entityType.getName().getString();
               setting132.add(setting133);
            }

            ChatUtils.sendMessage("§7" + setting118.getLocalizedName() + "§f: " + String.join(", ", setting130));
         }
      }

      return 1;
   }

   private int getSetting4(Setting setting134, String str) {
      if (setting134 == null) {
         return 0;
      }

      if (str == null) {
         return 0;
      }

      try {
         if (setting134.getValue() instanceof Integer) {
            Integer integer = Integer.parseInt(str);
            if (integer.doubleValue() < ((NumberSetting)setting134).getSetting23().doubleValue()) {
               ChatUtils.sendError("Value less than min!");
               return 0;
            }

            if (integer.doubleValue() > ((NumberSetting)setting134).getSetting24().doubleValue()) {
               ChatUtils.sendError("Value greater than max!");
               return 0;
            }

            setting134.setValue(integer);
            Object[] setting135 = new Object[]{setting134.getLocalizedName(), integer.toString()};
            ChatUtils.createChat5("§7%s§f was set to §s%s", setting135);
         } else if (setting134.getValue() instanceof Float) {
            Float floatValue = Float.parseFloat(str);
            if (floatValue.doubleValue() < ((NumberSetting)setting134).getSetting23().doubleValue()) {
               ChatUtils.sendError("Value less than min!");
               return 0;
            }

            if (floatValue.doubleValue() > ((NumberSetting)setting134).getSetting24().doubleValue()) {
               ChatUtils.sendError("Value greater than max!");
               return 0;
            }

            setting134.setValue(floatValue);
            Object[] setting136 = new Object[]{setting134.getLocalizedName(), floatValue.toString()};
            ChatUtils.createChat5("§7%s§f was set to §s%s", setting136);
         } else if (setting134.getValue() instanceof Double) {
            Double doubleValue = Double.parseDouble(str);
            if (doubleValue < ((NumberSetting)setting134).getSetting23().doubleValue()) {
               ChatUtils.sendError("Value less than min!");
               return 0;
            }

            if (doubleValue > ((NumberSetting)setting134).getSetting24().doubleValue()) {
               ChatUtils.sendError("Value greater than max!");
               return 0;
            }

            setting134.setValue(doubleValue);
            Object[] setting137 = new Object[]{setting134.getLocalizedName(), doubleValue.toString()};
            ChatUtils.createChat5("§7%s§f was set to §s%s", setting137);
         }
      } catch (NumberFormatException numberFormatException) {
         ChatUtils.sendError("Not a number!");
      }

      if (setting134.getValue() instanceof Boolean) {
         Boolean boolean2 = this.createSetting25(str);
         if (boolean2 == null) {
            ChatUtils.sendError("Invalid value!");
            return 0;
         }

         setting134.setValue(boolean2);
         Object[] setting138 = new Object[]{setting134.getLocalizedName(), boolean2 ? "True" : "False"};
         ChatUtils.createChat5("§7%s§f was set to §s%s", setting138);
         return 1;
      }

      if (setting134.getValue() instanceof Enum) {
         Function function = new Function() {
            @Override
            public Object apply(Object setting139) {
               return ((Enum)setting139).name();
            }
         };
         IntFunction intFunction = SettingCommand::createModule2;
         String[] setting140 = (String[])Arrays.stream((Enum[])((Enum)setting134.getValue()).getDeclaringClass().getEnumConstants()).map(function).toArray(intFunction);
         int setting141 = -1;

         for (int index22 = 0; index22 < setting140.length; index22++) {
            if (setting140[index22].replace("_", "").equalsIgnoreCase(str)) {
               setting141 = index22;
               break;
            }
         }

         if (setting141 == -1) {
            ChatUtils.sendError("Not a valid mode!");
            return 0;
         }

         setting134.setValue(Enum.valueOf(((Enum)setting134.getValue()).getDeclaringClass(), setting140[setting141]));
         Object[] setting142 = new Object[]{setting134.getLocalizedName(), str};
         ChatUtils.createChat5("§7%s§f was set to mode §s%s", setting142);
         return 1;
      }

      Object setting143 = setting134.getValue();
      if (setting143 instanceof KeybindAction) {
         if (setting134.getText().equalsIgnoreCase("Keybind")) {
            ChatUtils.sendError("Use the 'bind' command to keybind modules!");
            return 0;
         }

         setting134.setValue(new KeybindAction(setting134.getConfigKey(), KeyCodeUtils.computeKey(str), ((KeybindAction)setting143).getRunnable()));
         Object[] setting144 = new Object[]{setting134.getLocalizedName(), str};
         ChatUtils.createChat5("§7%s§f was set to key §s%s", setting144);
         return 1;
      }

      if (setting134.getValue() instanceof String) {
         setting134.setValue(str);
         return 1;
      }

      if (setting134.getValue() instanceof Color) {
         try {
            Color color = ((ColorSetting)setting134).createConfig3(str);
            setting134.setValue(color);
            Object[] setting145 = new Object[]{setting134.getLocalizedName(), str};
            ChatUtils.createChat5("§7%s§f was set to §s%s", setting145);
         } catch (IllegalArgumentException illegalArgumentException) {
            ChatUtils.sendError("Invalid color!");
         }
      }

      return 1;
   }

   private Boolean createSetting25(String str) {
      if (str.equalsIgnoreCase("True") || str.equalsIgnoreCase("On")) {
         return true;
      } else {
         return !str.equalsIgnoreCase("False") && !str.equalsIgnoreCase("Off") ? null : false;
      }
   }

   private static String[] createModule2(int module230) {
      return new String[module230];
   }

   private int executeModule2(CommandContext commandContext) throws CommandSyntaxException {
      ModuleBase moduleBase2 = this.moduleBase;
      if (moduleBase2 instanceof ClientModule) {
         ((ClientModule)moduleBase2).getSetting2();
         Object[] module231 = new Object[]{"§7" + ((ClientModule)moduleBase2).getLocalizedModuleName() + "§f", null};
         boolean isModule106 = ((ClientModule)moduleBase2).isEnabled();
         Object[] module232 = module231;
         Object[] module233 = module231;
         Object[] module234;
         String str;
         if (isModule106) {
            module231 = module233;
            Object[] module235 = module232;
            str = "§senabled§f";
            module233 = module235;
            module234 = module231;
         } else {
            module231 = module233;
            Object[] chat18 = module232;
            str = "§cdisabled§f";
            module233 = chat18;
            module234 = module231;
         }

         String command43 = "%s is now %s";
         Object[] command44 = module234;
         module233[1] = str;
         ChatUtils.createChat5(command43, command44);
      }

      return 1;
   }

   private static int executeSetting(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Must provide a value!");
      return 1;
   }

   private int executeSetting2(CommandContext commandContext) throws CommandSyntaxException {
      Setting setting146 = SettingArgumentType.executeModule16(commandContext);
      if (!(setting146 instanceof BlockListSetting) && !(setting146 instanceof ItemListSetting) && !(setting146 instanceof EntityTypeSetting)) {
         return 0;
      }

      String str = StringArgumentType.getString(commandContext, "value");
      Object setting147 = SettingCommandDefaultedRegistryIdentifierHelper.executeSetting5(commandContext);
      return this.createSetting23(setting146, str, setting147);
   }

   private int executeSetting3(CommandContext commandContext) throws CommandSyntaxException {
      Setting setting148 = SettingArgumentType.executeModule16(commandContext);
      String str = StringArgumentType.getString(commandContext, "value");
      if (str.equalsIgnoreCase("list")) {
         return this.createSetting24(setting148, str);
      }

      if (str.equalsIgnoreCase("reset")) {
         setting148.computeValue8();
         Object[] setting149 = new Object[]{setting148.getLocalizedName()};
         ChatUtils.createChat5("§7%s§f was reset to default value", setting149);
         return 1;
      }

      if (str.equalsIgnoreCase("clear")) {
         if (setting148 instanceof ItemListSetting) {
            ((ItemListSetting)setting148).createEvent43();
         } else if (setting148 instanceof BlockListSetting) {
            ((BlockListSetting)setting148).createEvent41();
         } else if (setting148 instanceof EntityTypeSetting) {
            ((EntityTypeSetting)setting148).createEvent72();
         }

         Object[] setting150 = new Object[]{setting148.getLocalizedName()};
         ChatUtils.createChat5("§7%s§f was cleared", setting150);
         return 1;
      } else {
         return this.getSetting4(setting148, str);
      }
   }

   private static CompletableFuture executeSetting4(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
      Setting setting151 = SettingArgumentType.executeModule16(commandContext);
      if (setting151 instanceof BlockListSetting || setting151 instanceof ItemListSetting || setting151 instanceof EntityTypeSetting) {
         suggestionsBuilder.suggest("add");
         suggestionsBuilder.suggest("del");
         suggestionsBuilder.suggest("remove");
         suggestionsBuilder.suggest("clear");
         suggestionsBuilder.suggest("list");
      }

      return suggestionsBuilder.buildFuture();
   }
}
