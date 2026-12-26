package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import net.minecraft.client.MinecraftClient;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.player.PlayerListEntryPlayerHelper;

public class StatsCommand extends ClientCommand {
   public StatsCommand() {
      super("Stats", "Shows 2b2t player stats", literal("stats"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(argument("player", PlayerListEntryPlayerHelper.createCommand7()).executes(StatsCommand::executeCommand31));
   }

   private static int executeCommand31(CommandContext commandContext) throws CommandSyntaxException {
      ExecutorService command49 = Bootstrap.executorService;
      final CommandContext commandContext2 = commandContext;
      Runnable runnable = new Runnable() {
         @Override
         public void run() {
            StatsCommand.executeCommand32(commandContext2);
         }
      };
      command49.submit(runnable);
      return 1;
   }

   static void executeCommand32(CommandContext commandContext) {
      String str = PlayerListEntryPlayerHelper.executeCommand18(commandContext, "player");
      Map map = Managers.fileManager.createFile5(str);
      MinecraftClient command50 = client;
      Map command51 = map;
      final String command52 = str;
      final Map command53 = command51;
      Runnable runnable = new Runnable() {
         @Override
         public void run() {
            StatsCommand.createChat13(command53, command52);
         }
      };
      command50.executeSync(runnable);
   }

   static void createChat13(Map map, String str) {
      if (map == null) {
         ChatUtils.sendError("Could not find player 2b2t stats!");
      } else {
         ChatUtils.sendMessage(str + "'s Stats");
         Iterator chat19 = map.entrySet().iterator();

         while (chat19.hasNext()) {
            Entry entry = (Entry)chat19.next();
            ChatUtils.createChat6("§7" + (String)entry.getKey() + ": §f" + (String)entry.getValue());
         }
      }
   }
}
