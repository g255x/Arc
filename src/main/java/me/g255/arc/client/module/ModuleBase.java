package me.g255.arc.client.module;

import java.text.DecimalFormat;
import me.g255.arc.client.config.ConfigContainer;
import me.g255.arc.client.manager.TextManager;
import me.g255.arc.client.utils.chat.ChatUtils;

public class ModuleBase extends ConfigContainer {
   public static final DecimalFormat module12 = new DecimalFormat("0.0");
   public static final String module13 = "%s-module";
   private final String module14;
   private final String module15;
   private final ModuleCategory moduleCategory;
   private static String[] texts;

   public ModuleBase(String str, String module310, ModuleCategory moduleCategory2) {
      super(str);
      this.module15 = module310;
      this.moduleCategory = moduleCategory2;
      Object[] module311 = new Object[]{str.toLowerCase()};
      this.module14 = String.format("%s-module", module311);
   }

   public void createModule21(String str) {
      ChatUtils.createChat8("§s[%s]§f %s", this.module14, str);
   }

   protected void createModule22(String str, Object... value) {
      this.createModule21(String.format(str, value));
   }

   public void getChat7(String str) {
      ChatUtils.createChat8("§s[%s]§c %s", this.module14, str);
   }

   public void computeChat4(String str, Object... value) {
      this.getChat7(String.format(str, value));
   }

   @Override
   public String getConfigKey() {
      return this.module14;
   }

   public String getText3() {
      return this.module15;
   }

   public String computeSetting3() {
      return TextManager.computeConfig11(this.getConfigKey() + ".description");
   }

   public ModuleCategory getModuleCategory() {
      return this.moduleCategory;
   }

   public String getModuleInfo() {
      return "";
   }

   static {
      createValue(new String[2]);
   }

   public static void createValue(String[] tempText) {
      texts = tempText;
   }

   public static String[] createText() {
      return texts;
   }
}
