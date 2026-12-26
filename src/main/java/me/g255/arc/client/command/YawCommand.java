package me.g255.arc.client.command;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.utils.chat.ChatUtils;

public class YawCommand extends ClientCommand {
   public static boolean isCommand2;

   public YawCommand() {
      super("Yaw", "Sets the player yaw", literal("yaw"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(argument("yaw", FloatArgumentType.floatArg()).executes(YawCommand::executeCommand28));
   }

   private static int executeCommand28(CommandContext commandContext) throws CommandSyntaxException {
      float command60 = FloatArgumentType.getFloat(commandContext, "yaw");
      client.player.setYaw(command60);
      client.player.setHeadYaw(command60);
      client.player.setBodyYaw(command60);
      ChatUtils.sendMessage("Set player yaw to §s" + command60);
      return 1;
   }
}
