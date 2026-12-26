package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.WaypointManager;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.config.WaypointConfig;
import me.g255.arc.client.utils.world.RegistryKeyWorldUtils;

public class WaypointCommand extends ClientCommand {
   public static boolean isWaypoint;

   public WaypointCommand() {
      super("Waypoint", "Adds/Removes a waypoint", literal("waypoint"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      RequiredArgumentBuilder nextWaypoint = argument("add/del", StringArgumentType.string()).suggests(createCommand4("add", "del", "delete", "remove"));
      RequiredArgumentBuilder requiredArgumentBuilder = argument("waypoint", StringArgumentType.string());
      nextWaypoint = nextWaypoint;
      RequiredArgumentBuilder targetWaypoint = requiredArgumentBuilder;
      RequiredArgumentBuilder prevWaypoint = argument("x", DoubleArgumentType.doubleArg());
      RequiredArgumentBuilder currentWaypoint = argument("y", DoubleArgumentType.doubleArg());
      RequiredArgumentBuilder lastWaypoint = argument("z", DoubleArgumentType.doubleArg());
      Command command2 = WaypointCommand::executeWaypoint2;
      requiredArgumentBuilder = lastWaypoint;
      RequiredArgumentBuilder requiredArgumentBuilder2 = currentWaypoint;
      RequiredArgumentBuilder requiredArgumentBuilder3 = prevWaypoint;
      RequiredArgumentBuilder requiredArgumentBuilder4 = targetWaypoint;
      RequiredArgumentBuilder requiredArgumentBuilder5 = nextWaypoint;
      ArgumentBuilder argumentBuilder = requiredArgumentBuilder.executes(command2);
      nextWaypoint = (RequiredArgumentBuilder)requiredArgumentBuilder4.then(requiredArgumentBuilder3.then(requiredArgumentBuilder2.then(argumentBuilder)));
      command2 = WaypointCommand::executeWaypoint;
      ArgumentBuilder argumentBuilder2 = nextWaypoint.executes(command2);
      nextWaypoint = (RequiredArgumentBuilder)requiredArgumentBuilder5.then(argumentBuilder2);
      command2 = WaypointCommand::executeWaypoint4;
      ArgumentBuilder argumentBuilder3 = nextWaypoint.executes(command2);
      LiteralArgumentBuilder literalArgumentBuilder2 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argumentBuilder3);
      command2 = this::executeWaypoint3;
      literalArgumentBuilder2.executes(command2);
   }

   private int executeWaypoint3(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Invalid usage! Usage: " + this.createCommand5());
      return 1;
   }

   private static int executeWaypoint4(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Must provide waypoint name!");
      return 1;
   }

   private static int executeWaypoint(CommandContext commandContext) throws CommandSyntaxException {
      String str = StringArgumentType.getString(commandContext, "waypoint");
      String firstWaypoint = StringArgumentType.getString(commandContext, "add/del");
      if (firstWaypoint.equalsIgnoreCase("remove") || firstWaypoint.equalsIgnoreCase("del") || firstWaypoint.equalsIgnoreCase("delete")) {
         if (!Managers.unidentifiedHelper19.isConfig6(str)) {
            ChatUtils.sendError("Waypoint does not exist!");
            return 0;
         }

         ChatUtils.sendMessage("Removed waypoint with name §c" + str);
         Managers.unidentifiedHelper19.isConfig5(str);
      }

      return 1;
   }

   private static int executeWaypoint2(CommandContext commandContext) throws CommandSyntaxException {
      String str = StringArgumentType.getString(commandContext, "waypoint");
      double tempWaypoint = DoubleArgumentType.getDouble(commandContext, "x");
      double newWaypoint = DoubleArgumentType.getDouble(commandContext, "y");
      double oldWaypoint = DoubleArgumentType.getDouble(commandContext, "z");
      if (StringArgumentType.getString(commandContext, "add/del").equalsIgnoreCase("add")) {
         if (Managers.unidentifiedHelper19.isConfig6(str)) {
            ChatUtils.sendError("Waypoint already exist!");
            return 0;
         }

         ChatUtils.sendMessage("Added waypoint with name §s" + str);
         WaypointManager waypoint2 = Managers.unidentifiedHelper19;
         boolean targetIsWaypoint = client.isInSingleplayer();
         WaypointManager unidentifiedHelper192 = waypoint2;
         String waypoint3;
         if (targetIsWaypoint) {
            waypoint3 = "Singleplayer";
         } else {
            waypoint3 = Managers.serverManager.createPacket60();
         }

         unidentifiedHelper192.createConfig11(new WaypointConfig(str, waypoint3, RegistryKeyWorldUtils.computeWorld(), tempWaypoint, newWaypoint, oldWaypoint));
      }

      return 1;
   }
}
