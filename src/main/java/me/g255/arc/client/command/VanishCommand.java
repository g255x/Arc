package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import me.g255.arc.client.mixin.EntityMixin;
import me.g255.arc.client.utils.chat.ChatUtils;

public class VanishCommand extends ClientCommand {
   private Entity entity;

   public VanishCommand() {
      super("Vanish", "Desyncs the riding entity", literal("vanish"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      RequiredArgumentBuilder command54 = argument("mount", StringArgumentType.string());
      String[] command55 = new String[]{"mount", "remount"};
      ArgumentBuilder argumentBuilder = command54.suggests(createCommand4(command55)).executes(this::executeCommand2);
      LiteralArgumentBuilder literalArgumentBuilder2 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argumentBuilder);
      Command command2 = this::executeCommand;
      literalArgumentBuilder2.executes(command2);
   }

   private int executeCommand(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Invalid usage! Usage: " + this.createCommand5());
      return 1;
   }

   private int executeCommand2(CommandContext commandContext) throws CommandSyntaxException {
      String str = StringArgumentType.getString(commandContext, "mount");
      if (str.equalsIgnoreCase("dismount")) {
         if (client.player.isRiding() && client.player.getVehicle() != null) {
            if (this.entity != null) {
               ChatUtils.sendError("Entity vanished, must remount before mounting!");
               return 0;
            }

            this.entity = client.player.getVehicle();
            client.player.dismountVehicle();
            ClientWorld command56 = client.world;
            int chat23 = this.entity.getId();
            RemovalReason removalReason = RemovalReason.DISCARDED;
            int chat24 = chat23;
            command56.removeEntity(chat24, removalReason);
         }
      } else if (str.equalsIgnoreCase("remount")) {
         if (this.entity == null) {
            ChatUtils.sendError("No vanished entity!");
            return 0;
         }

         ((EntityMixin)this.entity).hookUnsetRemoved();
         Entity chat25 = this.entity;
         client.world.addEntity(chat25);
         Entity chat26 = this.entity;
         client.player.startRiding(chat26, true);
         this.entity = null;
      }

      return 1;
   }
}
