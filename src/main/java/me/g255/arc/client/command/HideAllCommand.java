package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.utils.chat.ChatUtils;

public class HideAllCommand extends ClientCommand {
   public HideAllCommand() {
      super("HideAll", "Hides all modules from the arraylist", literal("hideall"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(HideAllCommand::executeModule);
   }

   private static int executeModule(CommandContext commandContext) throws CommandSyntaxException {
      Iterator module220 = Managers.moduleManager.createModule11().iterator();

      while (module220.hasNext()) {
         ModuleBase moduleBase = (ModuleBase)module220.next();
         if (moduleBase instanceof ClientModule && !((ClientModule)moduleBase).isHidden()) {
            ((ClientModule)moduleBase).setHidden(true);
         }
      }

      ChatUtils.sendMessage("All modules are hidden");
      return 1;
   }
}
