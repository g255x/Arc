package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.StringSelection;
import java.text.DecimalFormat;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.player.PlayerListEntryPlayerHelper;

public class CoordsCommand extends ClientCommand {
   public static boolean nextIsCommand;

   public CoordsCommand() {
      super("Coords", "Sends player coordinates", literal("coords"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      LiteralArgumentBuilder command13 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argument("player", PlayerListEntryPlayerHelper.createCommand7()).executes(this::executeCommand17));
      Command command2 = this::executeCommand16;
      command13.executes(command2);
   }

   public String createCommand6() {
      DecimalFormat decimalFormat = getDecimalFormat();
      double command14 = client.player.getX();
      double command15 = client.player.getY();
      double command16 = client.player.getZ();
      return decimalFormat.format(command14) + ", " + decimalFormat.format(command15) + ", " + decimalFormat.format(command16);
   }

   private int executeCommand16(CommandContext commandContext) throws CommandSyntaxException {
      Clipboard clipboard2 = Toolkit.getDefaultToolkit().getSystemClipboard();
      StringSelection stringSelection = new StringSelection(this.createCommand6());
      clipboard2.setContents(stringSelection, (ClipboardOwner)null);
      ChatUtils.sendMessage("Copied player coordinates to clipboard!");
      return 1;
   }

   private int executeCommand17(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.computeChat("w " + PlayerListEntryPlayerHelper.executeCommand18(commandContext, "player") + " " + this.createCommand6());
      return 1;
   }

   private static DecimalFormat getDecimalFormat() {
      return new DecimalFormat("0.0");
   }
}
