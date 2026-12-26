package me.g255.arc.client.manager;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientCommandSource;
import net.minecraft.command.CommandSource;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.Mc;
import me.g255.arc.client.command.BindCommand;
import me.g255.arc.client.command.BindsCommand;
import me.g255.arc.client.command.ClientCommand;
import me.g255.arc.client.command.ConfigCommand;
import me.g255.arc.client.command.ConnectCommand;
import me.g255.arc.client.command.CoordsCommand;
import me.g255.arc.client.command.CustomFontCommand;
import me.g255.arc.client.command.DebugCommand;
import me.g255.arc.client.command.DisableAllCommand;
import me.g255.arc.client.command.DisableCommand;
import me.g255.arc.client.command.DrawnCommand;
import me.g255.arc.client.command.EnableCommand;
import me.g255.arc.client.command.FriendCommand;
import me.g255.arc.client.command.HClipCommand;
import me.g255.arc.client.command.HelpCommand;
import me.g255.arc.client.command.HideAllCommand;
import me.g255.arc.client.command.KitCommand;
import me.g255.arc.client.command.LeaveCommand;
import me.g255.arc.client.command.LoadCommand;
import me.g255.arc.client.command.MacroCommand;
import me.g255.arc.client.command.ModulesCommand;
import me.g255.arc.client.command.NbtCommand;
import me.g255.arc.client.command.NotifyCommand;
import me.g255.arc.client.command.OpenFolderCommand;
import me.g255.arc.client.command.PeekCommand;
import me.g255.arc.client.command.PrefixCommand;
import me.g255.arc.client.command.QueueCommand;
import me.g255.arc.client.command.ReloadSoundCommand;
import me.g255.arc.client.command.ResetCommand;
import me.g255.arc.client.command.ResetGuiCommand;
import me.g255.arc.client.command.SaveCommand;
import me.g255.arc.client.command.SettingCommand;
import me.g255.arc.client.command.SkinGrabCommand;
import me.g255.arc.client.command.StatsCommand;
import me.g255.arc.client.command.ToggleCommand;
import me.g255.arc.client.command.VClipCommand;
import me.g255.arc.client.command.VanishCommand;
import me.g255.arc.client.command.WaypointCommand;
import me.g255.arc.client.command.YawCommand;
import me.g255.arc.client.event.OnKeyEvent;
import me.g255.arc.client.event.RefreshEvent;
import me.g255.arc.client.event.SetScreenEvent;
import me.g255.arc.client.event.network.SendMessageEvent;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.module.hud.RenderModule;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class CommandSourceChatScreenHelper {
   private final List list = new ArrayList();
   private final CommandDispatcher commandDispatcher = new CommandDispatcher();
   private final CommandSource commandSource = createChat9(Mc.client);
   String text;
   private String module4 = ".";
   private int module3 = 46;
   private static final String event102 = "Registered {} commands!";

   public CommandSourceChatScreenHelper() {
      EventBusImpl.INSTANCE.computeEvent3(this);
      this.setEvent6(
         new BindCommand(),
         new BindsCommand(),
         new ConfigCommand(),
         new ConnectCommand(),
         new CoordsCommand(),
         new DisableAllCommand(),
         new DisableCommand(),
         new EnableCommand(),
         new DrawnCommand(),
         new DebugCommand(),
         new CustomFontCommand(),
         new FriendCommand(),
         new HClipCommand(),
         new HelpCommand(),
         new HideAllCommand(),
         new KitCommand(),
         new LeaveCommand(),
         new LoadCommand(),
         new MacroCommand(),
         new ModulesCommand(),
         new NbtCommand(),
         new NotifyCommand(),
         new OpenFolderCommand(),
         new PeekCommand(),
         new PrefixCommand(),
         new QueueCommand(),
         new ResetCommand(),
         new ResetGuiCommand(),
         new SaveCommand(),
         new ReloadSoundCommand(),
         new SkinGrabCommand(),
         new StatsCommand(),
         new ToggleCommand(),
         new VanishCommand(),
         new VClipCommand(),
         new WaypointCommand(),
         new YawCommand()
      );
      Iterator waypoint4 = Managers.moduleManager.createModule11().iterator();

      while (waypoint4.hasNext()) {
         ModuleBase moduleBase = (ModuleBase)waypoint4.next();
         if (!(moduleBase instanceof RenderModule)) {
            this.setEvent7(new SettingCommand(moduleBase));
         }
      }

      Bootstrap.createValue15("Registered {} commands!", this.list.size());
      waypoint4 = this.list.iterator();

      while (waypoint4.hasNext()) {
         ClientCommand clientCommand = (ClientCommand)waypoint4.next();
         Iterator module267 = clientCommand.getList().iterator();

         while (module267.hasNext()) {
            LiteralArgumentBuilder literalArgumentBuilder = (LiteralArgumentBuilder)module267.next();
            clientCommand.buildCommand(literalArgumentBuilder);
            this.commandDispatcher.register(literalArgumentBuilder);
         }
      }
   }

   @EventListener(priority = 999)
   public void onSendMessage(SendMessageEvent sendMessageEvent) {
      String str = sendMessageEvent.getEvent48().trim();
      String event320 = str;
      String event321 = this.module4;
      if (event320.startsWith(event321)) {
         String event322 = str.substring(1);
         sendMessageEvent.cancel();
         Mc.client.inGameHud.getChatHud().addToMessageHistory(str);
         if (Mc.client.currentScreen instanceof ChatScreen) {
            this.text = event322;
            return;
         }

         CommandSourceChatScreenHelper commandSourceChatScreenHelper = this;

         try {
            commandSourceChatScreenHelper.commandDispatcher.execute(this.commandDispatcher.parse(event322, this.commandSource));
         } catch (Exception exception) {
         }
      }
   }

   @EventListener
   public void onSetScreen(SetScreenEvent setScreenEvent) {
      if (this.text != null) {
         String str = this.text;
         this.text = null;
         CommandSourceChatScreenHelper event323 = this;

         try {
            event323.commandDispatcher.execute(this.commandDispatcher.parse(str, this.commandSource));
         } catch (Exception exception) {
         }
      }
   }

   @EventListener
   public void onOnKey(OnKeyEvent onKeyEvent) {
      if (onKeyEvent.getEvent19() == 1 && onKeyEvent.getEvent18() == this.module3 && Mc.client.currentScreen == null) {
         onKeyEvent.cancel();
         MinecraftClient event324 = Mc.client;
         ChatScreen chatScreen = createChat();
         event324.setScreen((Screen)chatScreen);
      }
   }

   @EventListener
   public void onRefresh(RefreshEvent refreshEvent) {
      refreshEvent.setText(this.module4);
      refreshEvent.setCommandDispatcher(this.commandDispatcher);
      refreshEvent.setCommandSource(this.commandSource);
   }

   private void setEvent6(ClientCommand... value) {
      for (ClientCommand clientCommand : value) {
         this.setEvent7(clientCommand);
      }
   }

   private void setEvent7(ClientCommand clientCommand) {
      if (this.computeValue3(clientCommand.getText()) == null) {
         this.list.add(clientCommand);
      }
   }

   public List getList() {
      return this.list;
   }

   public ClientCommand computeValue3(String str) {
      Iterator oldIterator = this.list.iterator();

      while (oldIterator.hasNext()) {
         ClientCommand clientCommand = (ClientCommand)oldIterator.next();
         if (clientCommand.getText().equalsIgnoreCase(str)) {
            return clientCommand;
         }
      }

      return null;
   }

   public String getText2() {
      return this.module4;
   }

   public void computeValue4(String str, int value77) {
      this.module4 = str;
      this.module3 = value77;
   }

   public CommandDispatcher getCommandDispatcher() {
      return this.commandDispatcher;
   }

   public CommandSource getCommandSource() {
      return this.commandSource;
   }

   private static ChatScreen createChat() {
      return new ChatScreen("");
   }

   private static ClientCommandSource createChat9(MinecraftClient client2) {
      return new ClientCommandSource(null, client2);
   }
}
