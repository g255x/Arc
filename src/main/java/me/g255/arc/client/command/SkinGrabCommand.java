package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Iterator;
import net.minecraft.client.network.PlayerListEntry;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.Mc;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.player.PlayerListEntryPlayerHelper;

public class SkinGrabCommand extends ClientCommand {
   public static boolean y;

   public SkinGrabCommand() {
      super("SkinGrab", "Downloads player skins", literal("skingrab"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(argument("player", PlayerListEntryPlayerHelper.createCommand7()).executes(SkinGrabCommand::executeCommand33));
   }

   private static int executeCommand33(CommandContext commandContext) throws CommandSyntaxException {
      String str = PlayerListEntryPlayerHelper.executeCommand18(commandContext, "player");
      String command47 = null;
      Iterator command48 = Mc.client.player.networkHandler.getPlayerList().iterator();

      while (command48.hasNext()) {
         PlayerListEntry playerListEntry = (PlayerListEntry)command48.next();
         if (str.equals(playerListEntry.getProfile().getName())) {
            command47 = playerListEntry.getSkinTextures().textureUrl();
            break;
         }
      }

      if (command47 == null) {
         ChatUtils.sendError("Failed to find skin texture for " + str);
         return 0;
      }

      try {
         URL newTexture = new URL(command47);
         HttpURLConnection httpURLConnection = (HttpURLConnection)newTexture.openConnection();
         InputStream inputStream = httpURLConnection.getInputStream();
         FileOutputStream fileOutputStream = new FileOutputStream(Bootstrap.clientPaths.getPath().toString() + "/" + str + ".png");
         if (httpURLConnection.getResponseCode() != 200) {
            return 0;
         }

         fileOutputStream.write(inputStream.readAllBytes());
         ChatUtils.sendMessage(str + " skin downloaded to client folder");
      } catch (IOException iOException) {
         ChatUtils.sendError("Failed to download skin texture for " + str);
      }

      return 1;
   }
}
