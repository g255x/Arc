package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.item.ItemStack;
import me.g255.arc.client.utils.chat.ChatUtils;

public class NbtCommand extends ClientCommand {
   public static boolean firstIsCommand;

   public NbtCommand() {
      super("Nbt", "Displays all nbt tags on the held item", literal("nbt"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(NbtCommand::executeCommand13);
   }

   private static int executeCommand13(CommandContext commandContext) throws CommandSyntaxException {
      ItemStack stack = client.player.getMainHandStack();
      if (!stack.getComponents().isEmpty()) {
         ChatUtils.sendError("No Nbt tags on this item!");
         return 0;
      } else {
         ChatUtils.sendMessage(stack.getComponents().toString());
         return 1;
      }
   }
}
