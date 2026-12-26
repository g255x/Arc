package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.util.Formatting;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.utils.chat.ChatUtils;

public class DrawnCommand extends ClientCommand {
   public DrawnCommand() {
      super("Drawn", "Toggles the drawn state of the module", literal("drawn"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      RequiredArgumentBuilder module207 = argument("module", CommandSourceHelper.createModule4());
      Command command2 = DrawnCommand::executeModule4;
      ArgumentBuilder argumentBuilder = module207.executes(command2);
      LiteralArgumentBuilder literalArgumentBuilder2 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argumentBuilder);
      command2 = DrawnCommand::executeModule3;
      literalArgumentBuilder2.executes(command2);
   }

   private static int executeModule3(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Must provide module to draw!");
      return 1;
   }

   private static int executeModule4(CommandContext commandContext) throws CommandSyntaxException {
      ModuleBase moduleBase = CommandSourceHelper.executeModule7(commandContext);
      if (moduleBase instanceof ClientModule) {
         String str;
         String module208;
         if (!((ClientModule)moduleBase).isHidden()) {
            ((ClientModule)moduleBase).setHidden(true);
            String module209 = moduleBase.getLocalizedModuleName();
            str = "§chidden§f";
            module208 = module209;
         } else {
            ((ClientModule)moduleBase).setHidden(false);
            String module210 = moduleBase.getLocalizedModuleName();
            str = "§svisible§f";
            module208 = module210;
         }

         String module211 = str;
         String module212 = String.valueOf(Formatting.RESET);
         String module213 = module211;
         ChatUtils.sendMessage("§7" + module208 + "§f is now " + module213 + module212 + " in the Hud");
      }

      return 1;
   }
}
