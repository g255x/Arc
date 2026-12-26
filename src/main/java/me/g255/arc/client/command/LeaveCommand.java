package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import me.g255.arc.client.mixin.MinecraftClientMixin2;
import me.g255.arc.client.utils.chat.ChatUtils;

public class LeaveCommand extends ClientCommand {
   public static boolean currentIsCommand;

   public LeaveCommand() {
      super("Leave", "Leaves the game without disconnecting from the server", literal("leave"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(LeaveCommand::executeCommand22);
   }

   private static int executeCommand22(CommandContext commandContext) throws CommandSyntaxException {
      if (client.isInSingleplayer()) {
         ChatUtils.sendError("Not connected to a server!");
         return 0;
      } else {
         client.getNetworkHandler().unloadWorld();
         client.world = null;
         client.player = null;
         ((MinecraftClientMixin2)client).hookSetWorld(null);
         MinecraftClient command35 = client;
         TitleScreen titleScreen = new TitleScreen();
         command35.setScreenAndRender((Screen)titleScreen);
         return 1;
      }
   }
}
