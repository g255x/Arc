package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.player.PlayerListEntryPlayerHelper;

public class FriendCommand extends ClientCommand {
   public FriendCommand() {
      super("Friend", "Adds/Removes a friend from the player list", literal("friend"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      RequiredArgumentBuilder currentFriend = argument("add/del", StringArgumentType.string());
      String[] lastFriend = new String[]{"add", "del", "delete", "remove", "list"};
      currentFriend = (RequiredArgumentBuilder)currentFriend.suggests(createCommand4(lastFriend))
         .then(argument("friend_name", PlayerListEntryPlayerHelper.createCommand7()).executes(FriendCommand::executeFriend3));
      Command command2 = FriendCommand::executeFriend2;
      ArgumentBuilder argumentBuilder = currentFriend.executes(command2);
      LiteralArgumentBuilder literalArgumentBuilder2 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argumentBuilder);
      Command command3 = this::executeFriend;
      literalArgumentBuilder2.executes(command3);
   }

   private int executeFriend(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Invalid usage! Usage: " + this.createCommand5());
      return 1;
   }

   private static int executeFriend2(CommandContext commandContext) throws CommandSyntaxException {
      if (StringArgumentType.getString(commandContext, "add/del").equalsIgnoreCase("list")) {
         if (Managers.friendManager.computeEntries().isEmpty()) {
            ChatUtils.sendError("No friends in list!");
            return 0;
         } else {
            Collection collection = Managers.friendManager.computeEntries();
            ChatUtils.sendMessage("§7Friends: §f" + String.join(", ", collection));
            return 1;
         }
      } else {
         ChatUtils.sendError("Must provide player to friend!");
         return 1;
      }
   }

   private static int executeFriend3(CommandContext commandContext) throws CommandSyntaxException {
      String str = PlayerListEntryPlayerHelper.executeCommand18(commandContext, "friend_name");
      String firstFriend = StringArgumentType.getString(commandContext, "add/del");
      if (firstFriend.equalsIgnoreCase("add")) {
         if (Managers.friendManager.isColor22(str)) {
            ChatUtils.sendError("Player is already friended!");
            return 0;
         }

         ChatUtils.sendMessage("Added friend with name §s" + str);
         Managers.friendManager.computeFriend7(str);
      } else if (firstFriend.equalsIgnoreCase("remove") || firstFriend.equalsIgnoreCase("del") || firstFriend.equalsIgnoreCase("delete")) {
         if (!Managers.friendManager.isColor22(str)) {
            ChatUtils.sendError("Player is not friended!");
            return 0;
         }

         ChatUtils.sendMessage("Removed friend with name §c" + str);
         Managers.friendManager.createMovement15(str);
      }

      return 1;
   }
}
