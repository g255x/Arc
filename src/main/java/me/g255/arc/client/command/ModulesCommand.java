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

public class ModulesCommand extends ClientCommand {
   public static boolean currentIsModule;

   public ModulesCommand() {
      super("Modules", "Displays all client modules", literal("modules"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(ModulesCommand::executeModule10);
   }

   private static int executeModule10(CommandContext commandContext) throws CommandSyntaxException {
      ArrayList arrayList = new ArrayList();
      Iterator module221 = Managers.moduleManager.createModule11().iterator();

      while (module221.hasNext()) {
         ModuleBase moduleBase = (ModuleBase)module221.next();
         String str;
         if (moduleBase instanceof ClientModule && ((ClientModule)moduleBase).isEnabled()) {
            str = "§s";
         } else {
            str = "§f";
         }

         String module222 = str;
         ArrayList module223 = arrayList;
         String module224 = module222 + moduleBase.getLocalizedModuleName();
         module223.add(module224);
      }

      ChatUtils.createChat6(" §7Modules:§f " + String.join(", ", arrayList));
      return 1;
   }
}
