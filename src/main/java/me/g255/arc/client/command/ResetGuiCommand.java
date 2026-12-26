package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import me.g255.arc.client.gui.CategoryPanel;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.utils.chat.ChatUtils;

public class ResetGuiCommand extends ClientCommand {
   public ResetGuiCommand() {
      super("ResetGui", "Resets gui frames", literal("resetgui"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(ResetGuiCommand::executeCommand14);
   }

   private static int executeCommand14(CommandContext commandContext) throws CommandSyntaxException {
      float command41 = 15.0F;
      Iterator command42 = UI.drawScreenScreen.getList().iterator();

      while (command42.hasNext()) {
         CategoryPanel categoryPanel = (CategoryPanel)command42.next();
         categoryPanel.computeScale2(command41, 15.0F);
         command41 += categoryPanel.getAmount42() + 2.0F;
      }

      ChatUtils.sendMessage("Reset clickgui screen");
      return 1;
   }
}
