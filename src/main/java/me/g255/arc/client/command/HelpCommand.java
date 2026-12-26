package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.utils.chat.ChatUtils;

public class HelpCommand extends ClientCommand {
   public static boolean prevIsCommand;

   public HelpCommand() {
      super("Help", "Displays command functionality", literal("help"));
   }

   private static String createChat11(ClientCommand clientCommand) {
      if (clientCommand.createCommand5().isEmpty()) {
         Object[] value64 = new Object[]{clientCommand.getText(), clientCommand.getText2()};
         return String.format("§s%s §7%s", value64);
      } else {
         Object[] command26;
         Object[] command27 = command26 = new Object[]{clientCommand.getText(), null, null};
         Object[] command28 = command27;
         command26[1] = clientCommand.createCommand5();
         command28[2] = clientCommand.getText2();
         return String.format("§s%s §f%s §7%s", command27);
      }
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      LiteralArgumentBuilder setting113 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argument("command", HelpCommandHelper.createCommand10()).executes(HelpCommand::executeSetting7));
      Command command2 = HelpCommand::executeSetting6;
      setting113.executes(command2);
   }

   private static int executeSetting6(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.createChat6("§s[Commands Help]");
      Iterator setting114 = Managers.commandSourceChatScreenHelper.getList().iterator();

      while (setting114.hasNext()) {
         ClientCommand clientCommand = (ClientCommand)setting114.next();
         if (!(clientCommand instanceof SettingCommand)) {
            ChatUtils.createChat6(createChat11(clientCommand));
         }
      }

      return 1;
   }

   private static int executeSetting7(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendMessage(createChat11(HelpCommandHelper.executeCommand27(commandContext)));
      return 1;
   }
}
