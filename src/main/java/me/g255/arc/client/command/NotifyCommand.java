package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.utils.chat.ChatUtils;

public class NotifyCommand extends ClientCommand {
   public static boolean lastIsModule;

   public NotifyCommand() {
      super("Notify", "Notifies in chat when a module is toggled", literal("notify"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(argument("module", CommandSourceHelper.createModule4()).executes(NotifyCommand::executeModule19));
   }

   private static int executeModule19(CommandContext commandContext) throws CommandSyntaxException {
      ModuleBase moduleBase = CommandSourceHelper.executeModule7(commandContext);
      if (moduleBase instanceof ClientModule) {
         boolean isModule105;
         if (!((ClientModule)moduleBase).isModule4()) {
            isModule105 = true;
         } else {
            isModule105 = false;
         }

         ((ClientModule)moduleBase).getModule(isModule105);
         if (((ClientModule)moduleBase).isModule4()) {
            ChatUtils.sendMessage("Added §7" + ((ClientModule)moduleBase).getLocalizedModuleName() + "§f notifications to chat");
         } else {
            ChatUtils.sendMessage("Removed §7" + ((ClientModule)moduleBase).getLocalizedModuleName() + "§f notifications from chat");
         }

         return 1;
      } else {
         ChatUtils.sendError("Invalid module!");
         return 0;
      }
   }
}
