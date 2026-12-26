package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.utils.KeyCodeUtils;
import me.g255.arc.client.utils.chat.ChatUtils;

public class BindCommand extends ClientCommand {
   public BindCommand() {
      super("Bind", "Keybinds a module", literal("bind"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      RequiredArgumentBuilder module180 = argument("module", CommandSourceHelper.createModule4());
      RequiredArgumentBuilder module181 = argument("key", StringArgumentType.string());
      Command command2 = BindCommand::executeModule15;
      RequiredArgumentBuilder requiredArgumentBuilder = module181;
      RequiredArgumentBuilder requiredArgumentBuilder2 = module180;
      ArgumentBuilder argumentBuilder = requiredArgumentBuilder.executes(command2);
      module180 = (RequiredArgumentBuilder)requiredArgumentBuilder2.then(argumentBuilder);
      command2 = BindCommand::executeModule14;
      ArgumentBuilder argumentBuilder2 = module180.executes(command2);
      LiteralArgumentBuilder literalArgumentBuilder2 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argumentBuilder2);
      command2 = this::executeModule13;
      literalArgumentBuilder2.executes(command2);
   }

   private int executeModule13(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Invalid usage! Usage: " + this.createCommand5());
      return 1;
   }

   private static int executeModule14(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Must provide a module to keybind!");
      return 1;
   }

   private static int executeModule15(CommandContext commandContext) throws CommandSyntaxException {
      ModuleBase moduleBase = CommandSourceHelper.executeModule7(commandContext);
      if (moduleBase instanceof ClientModule) {
         String str = StringArgumentType.getString(commandContext, "key");
         if (str == null) {
            ChatUtils.sendError("Invalid key!");
            return 0;
         } else if (str.equalsIgnoreCase("none")) {
            ((ClientModule)moduleBase).setKeybind(-1);
            Object[] module182 = new Object[]{moduleBase.getLocalizedModuleName(), "NONE"};
            ChatUtils.createChat5("§7%s§f is now bound to §s%s", module182);
            return 1;
         } else {
            int module183 = KeyCodeUtils.computeKey(str);
            if (module183 == -1) {
               ChatUtils.sendError("Failed to parse key!");
               return 0;
            } else {
               ((ClientModule)moduleBase).setKeybind(module183);
               Object[] module184 = new Object[]{moduleBase.getLocalizedModuleName(), str.toUpperCase()};
               ChatUtils.createChat5("§7%s§f is now bound to §s%s", module184);
               return 1;
            }
         }
      } else {
         ChatUtils.sendError("Module must be a toggleable module!");
         return 0;
      }
   }
}
