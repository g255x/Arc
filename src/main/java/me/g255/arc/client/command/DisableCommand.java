package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.utils.chat.ChatUtils;

public class DisableCommand extends ClientCommand {
   public DisableCommand() {
      super("Disable", "Disables a module", literal("disable"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      LiteralArgumentBuilder module201 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argument("module", CommandSourceHelper.createModule4()).executes(DisableCommand::executeModule12));
      Command command2 = DisableCommand::executeModule11;
      module201.executes(command2);
   }

   private static int executeModule11(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Must provide module to disable!");
      return 1;
   }

   private static int executeModule12(CommandContext commandContext) throws CommandSyntaxException {
      ModuleBase moduleBase = CommandSourceHelper.executeModule7(commandContext);
      if (moduleBase instanceof ClientModule) {
         ((ClientModule)moduleBase).disable();
         Object[] module202 = new Object[]{"§7" + ((ClientModule)moduleBase).getLocalizedModuleName() + "§f", null};
         boolean isModule103 = ((ClientModule)moduleBase).isEnabled();
         Object[] module203 = module202;
         Object[] module204 = module202;
         Object[] module205;
         String str;
         if (isModule103) {
            module202 = module204;
            Object[] module206 = module203;
            str = "§senabled§f";
            module204 = module206;
            module205 = module202;
         } else {
            module202 = module204;
            Object[] chat6 = module203;
            str = "§cdisabled§f";
            module204 = chat6;
            module205 = module202;
         }

         String chat7 = "%s is now %s";
         Object[] chat8 = module205;
         module204[1] = str;
         ChatUtils.createChat5(chat7, chat8);
      }

      return 1;
   }
}
