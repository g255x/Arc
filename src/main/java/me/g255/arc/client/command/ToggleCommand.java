package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.utils.chat.ChatUtils;

public class ToggleCommand extends ClientCommand {
   public ToggleCommand() {
      super("Toggle", "Enables/Disables a module", literal("toggle"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      LiteralArgumentBuilder module236 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argument("module", CommandSourceHelper.createModule4()).executes(ToggleCommand::executeModule6));
      Command command2 = ToggleCommand::executeModule5;
      module236.executes(command2);
   }

   private static int executeModule5(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Must provide module to toggle!");
      return 1;
   }

   private static int executeModule6(CommandContext commandContext) throws CommandSyntaxException {
      ModuleBase moduleBase = CommandSourceHelper.executeModule7(commandContext);
      if (moduleBase instanceof ClientModule) {
         ((ClientModule)moduleBase).getSetting2();
         Object[] module237 = new Object[]{"§7" + ((ClientModule)moduleBase).getLocalizedModuleName() + "§f", null};
         boolean isModule107 = ((ClientModule)moduleBase).isEnabled();
         Object[] module238 = module237;
         Object[] module239 = module237;
         Object[] module240;
         String str;
         if (isModule107) {
            module237 = module239;
            Object[] module241 = module238;
            str = "§senabled§f";
            module239 = module241;
            module240 = module237;
         } else {
            module237 = module239;
            Object[] chat20 = module238;
            str = "§cdisabled§f";
            module239 = chat20;
            module240 = module237;
         }

         String chat21 = "%s is now %s";
         Object[] chat22 = module240;
         module239[1] = str;
         ChatUtils.createChat5(chat21, chat22);
      }

      return 1;
   }
}
