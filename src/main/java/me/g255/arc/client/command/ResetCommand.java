package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.chat.ChatUtils;

public class ResetCommand extends ClientCommand {
   public ResetCommand() {
      super("Reset", "Resets the settings of a module to default", literal("reset"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      LiteralArgumentBuilder module225 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argument("module", CommandSourceHelper.createModule4()).executes(ResetCommand::executeModule18));
      Command command2 = ResetCommand::at;
      module225.executes(command2);
   }

   private static int at(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Must provide module to reset!");
      return 1;
   }

   private static int executeModule18(CommandContext commandContext) throws CommandSyntaxException {
      ModuleBase moduleBase = CommandSourceHelper.executeModule7(commandContext);
      if (moduleBase == null) {
         ChatUtils.sendError("Invalid module!");
         return 0;
      }

      Iterator module226 = moduleBase.createSetting35().iterator();

      while (module226.hasNext()) {
         Setting module227 = (Setting)module226.next();
         if (!module227.getText().equalsIgnoreCase("Enabled") && !module227.getText().equalsIgnoreCase("Keybind") && !module227.getText().equalsIgnoreCase("Hidden")) {
            module227.computeValue8();
         }
      }

      ChatUtils.sendMessage("§7" + moduleBase.getLocalizedModuleName() + "§f settings were reset to default values");
      return 1;
   }
}
