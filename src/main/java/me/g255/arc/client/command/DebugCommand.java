package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.setting.Setting;

public class DebugCommand extends ClientCommand {
   public DebugCommand() {
      super("Debug", "Only used for dev", literal("debug"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(DebugCommand::executeCommand7);
   }

   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public static void createCommand() {
      FileWriter fileWriter;
      try {
         String[] command18 = new String[]{"src", "main", "resources", "assets", "arc", "lang", "en_us.json"};
         Path path = Paths.get("..", command18);
         Path command19 = path;
         LinkOption[] linkOptions = new LinkOption[0];
         if (!Files.exists(command19, linkOptions)) {
            return;
         }

         Files.deleteIfExists(path);
         fileWriter = createCommand2(path.toFile());
         fileWriter.write("{\n  \"client-name\": \"Arc\"");
         Iterator module196 = Managers.moduleManager.createModule11().iterator();

         while (module196.hasNext()) {
            ModuleBase moduleBase = (ModuleBase)module196.next();
            String str = moduleBase.getConfigKey();
            String module197 = ",\n  \"" + str + "\": \"" + moduleBase.getText2() + "\"";
            fileWriter.write(module197);
            str = moduleBase.getConfigKey();
            module197 = ",\n  \"" + str + ".description\": \"" + moduleBase.getText3() + "\"";
            fileWriter.write(module197);
            Iterator module198 = moduleBase.createSetting35().iterator();

            while (module198.hasNext()) {
               Setting module199 = (Setting)module198.next();
               str = module199.getConfigKey();
               module197 = ",\n  \"" + str + "\": \"" + module199.getText() + "\"";
               fileWriter.write(module197);
               str = module199.getConfigKey();
               module197 = ",\n  \"" + str + ".description\": \"" + module199.getText2() + "\"";
               fileWriter.write(module197);
            }
         }
      } catch (Exception exception2) {
         exception2.printStackTrace();
         return;
      }

      FileWriter fileWriter2 = fileWriter;

      try {
         fileWriter2.write("\n}");
         fileWriter.close();
      } catch (Exception exception3) {
         exception3.printStackTrace();
      }
   }

   private static int executeCommand7(CommandContext commandContext) throws CommandSyntaxException {
      createCommand();
      return 1;
   }

   private static FileWriter createCommand2(File command20) throws IOException {
      return new FileWriter(command20, true);
   }
}
