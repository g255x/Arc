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
   private final CommandSource commandSource = a(Mc.client);
   String text;
   private String text2 = ".";
   private int f = 46;
   private static final String c = "Registered {} commands!";

   public CommandSourceChatScreenHelper() {
      EventBusImpl.INSTANCE.rD(this);
      this.adE(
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
      Iterator iterator2 = Managers.moduleManager.XM().iterator();

      while (iterator2.hasNext()) {
         ModuleBase moduleBase = (ModuleBase)iterator2.next();
         if (!(moduleBase instanceof RenderModule)) {
            this.adF(new SettingCommand(moduleBase));
         }
      }

      Bootstrap.Oa("Registered {} commands!", this.list.size());
      iterator2 = this.list.iterator();

      while (iterator2.hasNext()) {
         ClientCommand clientCommand = (ClientCommand)iterator2.next();
         Iterator iterator3 = clientCommand.getList().iterator();

         while (iterator3.hasNext()) {
            LiteralArgumentBuilder literalArgumentBuilder = (LiteralArgumentBuilder)iterator3.next();
            clientCommand.aet(literalArgumentBuilder);
            this.commandDispatcher.register(literalArgumentBuilder);
         }
      }
   }

   @EventListener(priority = 999)
   public void onSendMessage(SendMessageEvent sendMessageEvent) {
      String str = sendMessageEvent.auZ().trim();
      String temp = str;
      String str2 = this.text2;
      if (temp.startsWith(str2)) {
         String str3 = str.substring(1);
         sendMessageEvent.aim();
         Mc.client.inGameHud.getChatHud().addToMessageHistory(str);
         if (Mc.client.currentScreen instanceof ChatScreen) {
            this.text = str3;
            return;
         }

         CommandSourceChatScreenHelper commandSourceChatScreenHelper = this;

         try {
            commandSourceChatScreenHelper.commandDispatcher.execute(this.commandDispatcher.parse(str3, this.commandSource));
         } catch (Exception exception) {
         }
      }
   }

   @EventListener
   public void onSetScreen(SetScreenEvent setScreenEvent) {
      if (this.text != null) {
         String str = this.text;
         this.text = null;
         CommandSourceChatScreenHelper temp = this;

         try {
            temp.commandDispatcher.execute(this.commandDispatcher.parse(str, this.commandSource));
         } catch (Exception exception) {
         }
      }
   }

   @EventListener
   public void onOnKey(OnKeyEvent onKeyEvent) {
      if (onKeyEvent.KD() == 1 && onKeyEvent.KC() == this.f && Mc.client.currentScreen == null) {
         onKeyEvent.aim();
         MinecraftClient temp = Mc.client;
         ChatScreen chatScreen = a();
         temp.setScreen((Screen)chatScreen);
      }
   }

   @EventListener
   public void onRefresh(RefreshEvent refreshEvent) {
      refreshEvent.setText(this.text2);
      refreshEvent.setCommandDispatcher(this.commandDispatcher);
      refreshEvent.setCommandSource(this.commandSource);
   }

   private void adE(ClientCommand... value) {
      for (ClientCommand clientCommand : value) {
         this.adF(clientCommand);
      }
   }

   private void adF(ClientCommand clientCommand) {
      if (this.adH(clientCommand.getText()) == null) {
         this.list.add(clientCommand);
      }
   }

   public List getList() {
      return this.list;
   }

   public ClientCommand adH(String str) {
      Iterator iterator2 = this.list.iterator();

      while (iterator2.hasNext()) {
         ClientCommand clientCommand = (ClientCommand)iterator2.next();
         if (clientCommand.getText().equalsIgnoreCase(str)) {
            return clientCommand;
         }
      }

      return null;
   }

   public String getText2() {
      return this.text2;
   }

   public void adJ(String str, int n) {
      this.text2 = str;
      this.f = n;
   }

   public CommandDispatcher getCommandDispatcher() {
      return this.commandDispatcher;
   }

   public CommandSource getCommandSource() {
      return this.commandSource;
   }

   private static ChatScreen a() {
      return new ChatScreen("");
   }

   private static ClientCommandSource a(MinecraftClient client2) {
      return new ClientCommandSource(null, client2);
   }
}
