package me.g255.arc.client.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.render.FontLoader;

public class CustomFontCommand extends ClientCommand {
   public static boolean targetIsCommand;

   public CustomFontCommand() {
      super("CustomFont", "Sets the client font", literal("customfont"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(argument("font name", StringArgumentType.string()).executes(CustomFontCommand::executeCommand8));
   }

   private static int executeCommand8(CommandContext commandContext) throws CommandSyntaxException {
      String str = StringArgumentType.getString(commandContext, "font name");
      if (str.equalsIgnoreCase("default")) {
         FontLoader.text = "assets/arc/font/default.ttf";
         FontLoader.createGlyph4();
         Bootstrap.clientPaths.setThread2();
         ChatUtils.sendMessage("Set client font to " + str + "!");
         return 0;
      }

      String command17;
      if (!str.endsWith(".ttf") && !str.endsWith(".otf")) {
         command17 = str + ".ttf";
      } else {
         command17 = str;
      }

      String oldChat = command17;
      Object[] chat2 = new Object[]{Bootstrap.clientPaths.getPath().toAbsolutePath() + "/Fonts", oldChat};
      String chat3 = String.format("%s/%s", chat2);
      String chat4 = chat3;
      String[] chat5 = new String[0];
      Path path = Path.of(chat4, chat5);
      LinkOption[] linkOptions = new LinkOption[0];
      if (!Files.exists(path, linkOptions)) {
         ChatUtils.sendError("Could not find font file: " + oldChat);
         return 0;
      } else {
         FontLoader.text = chat3;
         FontLoader.createGlyph4();
         Bootstrap.clientPaths.setThread2();
         ChatUtils.sendMessage("Set client font to " + str + "!");
         return 0;
      }
   }
}
