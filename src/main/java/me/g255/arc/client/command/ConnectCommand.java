package me.g255.arc.client.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.network.ServerInfo.ServerType;
import net.minecraft.client.resource.language.I18n;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.ServerManager;
import me.g255.arc.client.utils.chat.ChatUtils;

public class ConnectCommand extends ClientCommand {
   public static boolean otherIsCommand;

   public ConnectCommand() {
      super("Connect", "Connects you to a server", literal("connect"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      ((LiteralArgumentBuilder)literalArgumentBuilder.then(argument("server", StringArgumentType.string()))).executes(ConnectCommand::executeCommand9);
   }

   private static int executeCommand9(CommandContext commandContext) throws CommandSyntaxException {
      String str = StringArgumentType.getString(commandContext, "server");
      if (client.currentScreen instanceof ConnectScreen) {
         ChatUtils.sendError("Attempt to connect while already connecting");
         return 0;
      } else {
         client.disconnect();
         client.loadBlockList();
         ServerManager command10 = Managers.serverManager;
         ServerAddress command11 = ServerAddress.parse(str);
         Object[] command12 = new Object[0];
         ServerAddress serverAddress = command11;
         ServerManager serverManager2 = command10;
         ServerInfo serverInfo = new ServerInfo(I18n.translate("selectServer.defaultName", command12), str, ServerType.OTHER);
         serverManager2.computeEvent73(serverAddress, serverInfo);
         return 1;
      }
   }
}
