package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.concurrent.ExecutorService;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.utils.chat.ChatUtils;

public class QueueCommand extends ClientCommand {
   public static boolean newIsCommand;

   public QueueCommand() {
      super("Queue", "Checks the 2b2t queue", literal("queue"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(QueueCommand::executeCommand26);
   }

   private static int executeCommand26(CommandContext commandContext) throws CommandSyntaxException {
      ExecutorService command40 = Bootstrap.executorService;
      Runnable runnable = QueueCommand::createCommand9;
      command40.submit(runnable);
      return 1;
   }

   private static void createCommand9() {
      String str = Managers.fileManager.createItemStack5();
      if (str == null) {
         ChatUtils.sendError("Could not fetch 2b2t queue size!");
      } else {
         ChatUtils.sendMessage(str);
      }
   }
}
