package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.utils.chat.ChatUtils;

public class ConfigCommand extends ClientCommand {
   public static boolean isCommand;

   public ConfigCommand() {
      super("Config", "Creates a new configuration preset", literal("config"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      RequiredArgumentBuilder module192 = argument("save/load", StringArgumentType.string()).suggests(createCommand4("save", "load"));
      RequiredArgumentBuilder requiredArgumentBuilder = argument("config_name", StringArgumentType.string());
      module192 = module192;
      RequiredArgumentBuilder module193 = (RequiredArgumentBuilder)requiredArgumentBuilder.then(
         argument("visual/module/all", StringArgumentType.string()).suggests(createCommand4("visual", "module", "all")).executes(ConfigCommand::executeModule17)
      );
      Command command2 = ConfigCommand::executeCommand21;
      requiredArgumentBuilder = module193;
      RequiredArgumentBuilder requiredArgumentBuilder2 = module192;
      ArgumentBuilder argumentBuilder = requiredArgumentBuilder.executes(command2);
      module192 = (RequiredArgumentBuilder)requiredArgumentBuilder2.then(argumentBuilder);
      command2 = ConfigCommand::executeCommand20;
      ArgumentBuilder argumentBuilder2 = module192.executes(command2);
      LiteralArgumentBuilder literalArgumentBuilder2 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argumentBuilder2);
      command2 = this::executeCommand19;
      literalArgumentBuilder2.executes(command2);
   }

   private int executeCommand19(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Invalid usage! Usage: " + this.createCommand5());
      return 1;
   }

   private static int executeCommand20(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Must provide a config name!");
      return 1;
   }

   private static int executeCommand21(CommandContext commandContext) throws CommandSyntaxException {
      String str = StringArgumentType.getString(commandContext, "save/load");
      String command9 = StringArgumentType.getString(commandContext, "config_name");
      if (str.equalsIgnoreCase("save")) {
         Bootstrap.clientPaths.createConfig19(command9, "all");
         ChatUtils.sendMessage("Saved config: §s" + command9);
      } else if (str.equalsIgnoreCase("load") && Bootstrap.clientPaths.isConfig11(command9, "all")) {
         ChatUtils.sendMessage("Loaded config: §s" + command9);
      }

      return 1;
   }

   private static int executeModule17(CommandContext commandContext) throws CommandSyntaxException {
      String str = StringArgumentType.getString(commandContext, "save/load");
      String module194 = StringArgumentType.getString(commandContext, "config_name");
      String module195 = StringArgumentType.getString(commandContext, "visual/module/all");
      if (str.equalsIgnoreCase("save")) {
         Bootstrap.clientPaths.createConfig19(module194, module195);
         ChatUtils.sendMessage("Saved config: §s" + module194);
      } else if (str.equalsIgnoreCase("load") && Bootstrap.clientPaths.isConfig11(module194, module195)) {
         ChatUtils.sendMessage("Loaded config: §s" + module194);
      }

      return 1;
   }
}
