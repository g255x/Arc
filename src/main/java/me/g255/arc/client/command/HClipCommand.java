package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.utils.chat.ChatUtils;

public class HClipCommand extends ClientCommand {
   public static boolean x;

   public HClipCommand() {
      super("HClip", "Horizontally clips the player", literal("hclip"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      LiteralArgumentBuilder command21 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argument("distance", DoubleArgumentType.doubleArg()).executes(HClipCommand::executeCommand5));
      Command command2 = HClipCommand::executeCommand4;
      command21.executes(command2);
   }

   private static int executeCommand4(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Must provide distance!");
      return 1;
   }

   private static int executeCommand5(CommandContext commandContext) throws CommandSyntaxException {
      double command22 = DoubleArgumentType.getDouble(commandContext, "distance");
      double command23 = Math.toRadians(client.player.getYaw() + 90.0F);
      double command24 = Math.cos(command23) * command22;
      double command25 = Math.sin(command23) * command22;
      Managers.vec3dPlayerHelper.setPosition4(command24, command25);
      ChatUtils.sendMessage("Horizontally clipped §s" + command22 + "§f blocks");
      return 1;
   }
}
