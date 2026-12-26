package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.utils.chat.ChatUtils;

public class DisableAllCommand extends ClientCommand {
   public DisableAllCommand() {
      super("DisableAll", "Disables all enabled modules", literal("disableall"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(DisableAllCommand::executeModule20);
   }

   private static int executeModule20(CommandContext commandContext) throws CommandSyntaxException {
      Iterator module200 = Managers.moduleManager.createModule11().iterator();

      while (module200.hasNext()) {
         ModuleBase moduleBase = (ModuleBase)module200.next();
         if (moduleBase instanceof ClientModule && ((ClientModule)moduleBase).isEnabled()) {
            ((ClientModule)moduleBase).disable();
         }
      }

      ChatUtils.sendMessage("All modules are disabled");
      return 1;
   }
}
