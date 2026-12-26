package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.utils.chat.ChatUtils;

public class OpenFolderCommand extends ClientCommand {
   public static boolean tempIsCommand;

   public OpenFolderCommand() {
      super("OpenFolder", "Opens the client configurations folder", literal("openfolder"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(OpenFolderCommand::executeCommand23);
   }

   private static int executeCommand23(CommandContext commandContext) throws CommandSyntaxException {
      try {
         OpenFolderCommandFileUtils.isFile3(Bootstrap.clientPaths.getPath().toFile());
      } catch (Exception exception) {
         exception.printStackTrace();
         ChatUtils.sendError("Failed to open client folder!");
      }

      return 1;
   }
}
