package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.item.ItemStack;
import me.g255.arc.client.gui.StackComponentTypeShulkerBoxScreen;

public class PeekCommand extends ClientCommand {
   private static final ItemStack[] nextCommand = new ItemStack[27];

   public PeekCommand() {
      super("Peek", "Shows the contents of held shulkers", literal("peek"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(PeekCommand::executeCommand29);
   }

   private static int executeCommand29(CommandContext commandContext) throws CommandSyntaxException {
      StackComponentTypeShulkerBoxScreen.isColor10(client.player.getMainHandStack(), nextCommand);
      return 1;
   }
}
