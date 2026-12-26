package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.utils.chat.ChatUtils;

public class VClipCommand extends ClientCommand {
   public VClipCommand() {
      super("VClip", "Vertically clips the player", literal("vclip"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      LiteralArgumentBuilder command57 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argument("distance", DoubleArgumentType.doubleArg()).executes(VClipCommand::executeCommand35));
      Command command2 = VClipCommand::executeCommand34;
      command57.executes(command2);
   }

   private static int executeCommand34(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Must provide distance!");
      return 1;
   }

   private static int executeCommand35(CommandContext commandContext) throws CommandSyntaxException {
      double command58 = DoubleArgumentType.getDouble(commandContext, "distance");
      double command59 = Managers.vec3dPlayerHelper.computePosition();
      if (Math.abs(command59) != 256.0) {
         Managers.vec3dPlayerHelper.setPosition5(command59 + command58);
         ChatUtils.sendMessage("Vertically clipped §s" + command58 + "§f blocks");
      }

      return 1;
   }
}
