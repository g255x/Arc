package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.Iterator;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.utils.chat.ChatUtils;

public class BindsCommand extends ClientCommand {
   public static boolean nextIsModule;

   public BindsCommand() {
      super("Binds", "show keybinds of modules", literal("binds"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(BindsCommand::executeCommand36);
   }

   private static int executeCommand36(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendMessage("§s[Keybinding]");
      ArrayList arrayList = new ArrayList();
      Iterator module185 = Managers.moduleManager.createModule11().iterator();

      StringBuilder stringBuilder;
      int module186;
      label59:
      while (true) {
         if (!module185.hasNext()) {
            module185 = arrayList.iterator();
            module186 = 0;
            stringBuilder = new StringBuilder();
            break;
         }

         ModuleBase moduleBase = (ModuleBase)module185.next();
         if (moduleBase instanceof ClientModule) {
            label57:
            while (true) {
               if (((ClientModule)moduleBase).computeSetting2().createValue35() != -1) {
                  ArrayList module187 = arrayList;
                  String str = "§7" + ((ClientModule)moduleBase).getLocalizedModuleName() + "§s " + ((ClientModule)moduleBase).computeSetting2().createConfig6();
                  module187.add(str);
               }

               while (module185.hasNext()) {
                  moduleBase = (ModuleBase)module185.next();
                  if (moduleBase instanceof ClientModule) {
                     continue label57;
                  }
               }

               module185 = arrayList.iterator();
               module186 = 0;
               new StringBuilder();
               if (!module185.hasNext()) {
                  return 1;
               }

               stringBuilder = new StringBuilder((String)module185.next());
               if (++module186 >= 3 || !module185.hasNext()) {
                  ChatUtils.createChat6(stringBuilder.toString());
                  module186 = 0;
               }
               break label59;
            }
         }
      }

      while (module185.hasNext()) {
         if (module186 == 0) {
            stringBuilder = new StringBuilder((String)module185.next());
         } else {
            StringBuilder tempChat = stringBuilder.append("§f, ");
            String newChat = (String)module185.next();
            tempChat.append(newChat);
         }

         if (++module186 >= 3 || !module185.hasNext()) {
            ChatUtils.createChat6(stringBuilder.toString());
            module186 = 0;
         }
      }

      return 1;
   }
}
