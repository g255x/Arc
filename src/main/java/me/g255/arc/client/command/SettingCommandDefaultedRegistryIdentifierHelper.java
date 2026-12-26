package me.g255.arc.client.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.DefaultedRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import me.g255.arc.client.setting.BlockListSetting;
import me.g255.arc.client.setting.EntityTypeSetting;
import me.g255.arc.client.setting.ItemListSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.SettingArgumentType;

public class SettingCommandDefaultedRegistryIdentifierHelper implements ArgumentType {
   public static SettingCommandDefaultedRegistryIdentifierHelper createSetting31() {
      return new SettingCommandDefaultedRegistryIdentifierHelper();
   }

   public static Object executeSetting5(CommandContext commandContext) {
      return commandContext.getArgument("list", Object.class);
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      String str = stringReader.readString();
      DefaultedRegistry setting152 = Registries.ITEM;
      Identifier id = Identifier.of("minecraft", str);
      Item command45 = (Item)setting152.get(id);
      if (command45 != Items.AIR) {
         return command45;
      } else {
         setting152 = Registries.BLOCK;
         Identifier newEntity = Identifier.of("minecraft", str);
         Block block2 = (Block)setting152.get(newEntity);
         if (block2 != Blocks.AIR) {
            return block2;
         } else {
            setting152 = Registries.ENTITY_TYPE;
            Identifier command46 = Identifier.of("minecraft", str);
            EntityType entityType = (EntityType)setting152.get(command46);
            if (!str.equalsIgnoreCase("pig") && entityType == EntityType.PIG) {
               throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherParseException().createWithContext(stringReader, null);
            } else {
               return entityType;
            }
         }
      }
   }

   public CompletableFuture listSuggestions(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
      Setting setting153 = SettingArgumentType.executeModule16(commandContext);
      String str = StringArgumentType.getString(commandContext, "value");
      if (!str.equalsIgnoreCase("add") && !str.equalsIgnoreCase("remove") && !str.equalsIgnoreCase("del")) {
         return suggestionsBuilder.buildFuture();
      }

      if (setting153 instanceof ItemListSetting) {
         Iterator setting154 = Registries.ITEM.iterator();

         while (setting154.hasNext()) {
            Item setting155 = (Item)setting154.next();
            suggestionsBuilder.suggest(Registries.ITEM.getId(setting155).getPath());
         }
      }

      if (setting153 instanceof BlockListSetting) {
         Iterator setting156 = Registries.BLOCK.iterator();

         while (setting156.hasNext()) {
            Block block2 = (Block)setting156.next();
            suggestionsBuilder.suggest(Registries.BLOCK.getId(block2).getPath());
         }
      }

      if (setting153 instanceof EntityTypeSetting) {
         Iterator setting157 = Registries.ENTITY_TYPE.iterator();

         while (setting157.hasNext()) {
            EntityType entityType = (EntityType)setting157.next();
            suggestionsBuilder.suggest(Registries.ENTITY_TYPE.getId(entityType).getPath());
         }
      }

      return suggestionsBuilder.buildFuture();
   }
}
