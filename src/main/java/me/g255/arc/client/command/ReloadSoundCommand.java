package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.utils.chat.ChatUtils;

public class ReloadSoundCommand extends ClientCommand {
   public static boolean oldIsCommand;

   public ReloadSoundCommand() {
      super("ReloadSound", "Reloads the Minecraft sound system", literal("reloadsound"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(ReloadSoundCommand::executeCommand30);
   }

   private static int executeCommand30(CommandContext commandContext) throws CommandSyntaxException {
      client.getSoundManager().reloadSounds();
      ChatUtils.sendMessage("Reloaded the SoundSystem");
      return 1;
   }
}
