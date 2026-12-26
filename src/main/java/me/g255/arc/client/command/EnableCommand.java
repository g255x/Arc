package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.utils.chat.ChatUtils;

public class EnableCommand extends ClientCommand {
   public EnableCommand() {
      super("Enable", "Enables a module", literal("enable"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      LiteralArgumentBuilder module214 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argument("module", CommandSourceHelper.createModule4()).executes(EnableCommand::executeModule9));
      Command command2 = EnableCommand::executeModule8;
      module214.executes(command2);
   }

   private static int executeModule8(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Must provide module to enable!");
      return 1;
   }

   private static int executeModule9(CommandContext commandContext) throws CommandSyntaxException {
      ModuleBase moduleBase = CommandSourceHelper.executeModule7(commandContext);
      if (moduleBase instanceof ClientModule) {
         ((ClientModule)moduleBase).computeSetting();
         Object[] module215 = new Object[]{"§7" + ((ClientModule)moduleBase).getLocalizedModuleName() + "§f", null};
         boolean isModule104 = ((ClientModule)moduleBase).isEnabled();
         Object[] module216 = module215;
         Object[] module217 = module215;
         Object[] module218;
         String str;
         if (isModule104) {
            module215 = module217;
            Object[] module219 = module216;
            str = "§senabled§f";
            module217 = module219;
            module218 = module215;
         } else {
            module215 = module217;
            Object[] chat9 = module216;
            str = "§cdisabled§f";
            module217 = chat9;
            module218 = module215;
         }

         String chat10 = "%s is now %s";
         Object[] chat11 = module218;
         module217[1] = str;
         ChatUtils.createChat5(chat10, chat11);
      }

      return 1;
   }
}
