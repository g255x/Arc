package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.module.StackPotionContentsComponentManager;
import me.g255.arc.client.utils.chat.ChatUtils;

public class KitCommand extends ClientCommand {
   public static boolean prevIsModule;

   public KitCommand() {
      super("Kit", "Loads/Creates/Removes a kit", literal("kit"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      RequiredArgumentBuilder command31 = argument("create/del/load", StringArgumentType.string());
      String[] command32 = new String[]{"create", "del", "load", "delete", "remove", "list", "save", "saved"};
      command31 = (RequiredArgumentBuilder)command31.suggests(createCommand4(command32)).then(argument("kit_name", StringArgumentType.string()).executes(KitCommand::executeCommand12));
      Command command2 = this::executeCommand11;
      ArgumentBuilder argumentBuilder = command31.executes(command2);
      LiteralArgumentBuilder literalArgumentBuilder2 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argumentBuilder);
      Command command3 = this::executeCommand10;
      literalArgumentBuilder2.executes(command3);
   }

   private int executeCommand10(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Invalid usage! Usage: " + this.createCommand5());
      return 1;
   }

   private int executeCommand11(CommandContext commandContext) throws CommandSyntaxException {
      String str = StringArgumentType.getString(commandContext, "create/del/load");
      if (!str.equalsIgnoreCase("list") && !str.equalsIgnoreCase("saved")) {
         ChatUtils.sendError("Invalid usage! Usage: " + this.createCommand5());
         return 1;
      }

      ChatUtils.sendMessage("Kit list");
      ArrayList arrayList = new ArrayList();
      File[] files = Bootstrap.clientPaths.file.listFiles();
      int command33 = files.length;

      for (int index11 = 0; index11 < command33; index11++) {
         File chat12 = files[index11];
         if (chat12.getName().endsWith(".data")) {
            String chat13 = chat12.getName().replace(".data", "");
            String chat14 = chat13;
            String chat15 = StackPotionContentsComponentManager.createSetting37().createSetting40();
            String index12;
            if (chat14.equalsIgnoreCase(chat15)) {
               index12 = "§s";
            } else {
               index12 = "§7";
            }

            ArrayList tempFile = arrayList;
            String lastItemStack = index12 + chat13;
            tempFile.add(lastItemStack);
         }
      }

      Iterator otherIterator = arrayList.iterator();
      command33 = 0;
      StringBuilder stringBuilder = new StringBuilder();

      while (otherIterator.hasNext()) {
         if (command33 == 0) {
            stringBuilder = new StringBuilder((String)otherIterator.next());
         } else {
            StringBuilder chat16 = stringBuilder.append("§f, ");
            String chat17 = (String)otherIterator.next();
            chat16.append(chat17);
         }

         if (++command33 >= 3 || !otherIterator.hasNext()) {
            ChatUtils.createChat6(stringBuilder.toString());
            command33 = 0;
         }
      }

      return 1;
   }

   private static int executeCommand12(CommandContext commandContext) throws CommandSyntaxException {
      String str = StringArgumentType.getString(commandContext, "kit_name");
      String command34 = StringArgumentType.getString(commandContext, "create/del/load");
      if (command34.equalsIgnoreCase("create") || command34.equalsIgnoreCase("save")) {
         StackPotionContentsComponentManager.createSetting37().createChat3(str);
      } else if (command34.equalsIgnoreCase("remove") || command34.equalsIgnoreCase("del") || command34.equalsIgnoreCase("delete")) {
         StackPotionContentsComponentManager.createSetting37().createChat4(str);
      } else if (command34.equalsIgnoreCase("load")) {
         StackPotionContentsComponentManager.createSetting37().createSetting42(str);
      }

      return 1;
   }
}
