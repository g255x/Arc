package me.g255.arc.client.module;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MutableCallSite;
import java.lang.invoke.MethodHandles.Lookup;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.spec.InvalidKeySpecException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Supplier;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import org.apache.commons.io.IOUtils;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.item.TippedArrowItem;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.event.OnGameJoinEvent;
import me.g255.arc.client.setting.BooleanSetting5;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.setting.StringSetting;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.player.NamedCounter;
import me.g255.arc.client.eventbus.annotation.EventListener;

public final class StackPotionContentsComponentManager extends Module3 {
   public static final HashMap setting20 = new HashMap();
   private static StackPotionContentsComponentManager INSTANCE;
   Setting textSetting1 = this.registerSetting(createStringSetting("Saved", "You cant see this setting", StackPotionContentsComponentManager::isTextSetting1Visible));
   Setting textSetting2 = this.registerSetting(createStringSetting("Name", "The name of the kit"));
   private static final Map setting22 = new HashMap();
   private static final Map setting24 = new HashMap();
   private static final Map setting26 = new HashMap();
   private static final long setting19 = 0L;
   private static final String[] setting21 = null;
   private static final String[] setting23 = null;
   private static final Map setting25 = new HashMap();

   public StackPotionContentsComponentManager() {
      super("Kit", "Save your kit", ModuleCategory.MOVEMENT25);
      INSTANCE = this;
      this.registerSetting(createSetting57("Load", "Load kit from file", this::createSetting43));
      this.registerSetting(createSetting57("Save", "Save kit from your inventory", this::getSetting7));
   }

   public static StackPotionContentsComponentManager createSetting37() {
      return INSTANCE;
   }

   private static String createSetting38(ItemStack stack) {
      Item setting824 = stack.getItem();
      String str = (String)setting22.get(setting824);
      if (str != null) {
         return str;
      }

      StringBuilder stringBuilder = new StringBuilder(stack.getItem().getTranslationKey());
      if (!isItemStack2(setting824)) {
         String itemStack66 = stringBuilder.toString();
         setting22.put(setting824, itemStack66);
         return itemStack66;
      }

      PotionContentsComponent potionContentsComponent = PotionContentsComponent.DEFAULT;
      ComponentType componentType = DataComponentTypes.POTION_CONTENTS;
      Iterator itemStack67 = ((PotionContentsComponent)stack.getOrDefault(componentType, potionContentsComponent)).getEffects().iterator();

      while (itemStack67.hasNext()) {
         StatusEffectInstance statusEffectInstance = (StatusEffectInstance)itemStack67.next();
         StringBuilder itemStack68 = stringBuilder.append(':');
         String itemStack69 = statusEffectInstance.getTranslationKey();
         itemStack68 = itemStack68.append(itemStack69).append('-');
         int itemStack70 = statusEffectInstance.getAmplifier();
         itemStack68.append(itemStack70);
      }

      return stringBuilder.toString();
   }

   private static boolean isItemStack2(Item itemStack71) {
      boolean isItemStack18;
      if (!(itemStack71 instanceof PotionItem) && !(itemStack71 instanceof TippedArrowItem)) {
         isItemStack18 = false;
      } else {
         isItemStack18 = true;
      }

      return isItemStack18;
   }

   public static NamedCounter computeIndex2(ItemStack stack) {
      return computeIndex3(createSetting38(stack), stack.getMaxCount(), false);
   }

   public static NamedCounter computeIndex3(String str, int index227, boolean newIsIndex) {
      if (newIsIndex) {
         int index228 = str.indexOf(58);
         if (index228 != -1) {
            int index229 = index228 + 1;
            int index230 = str.indexOf(58, index229);
            if (index230 != -1) {
               int index231 = index230 + 1;
               str = str.substring(index231);
            }
         }

         NamedCounter unidentifiedUtils6 = new NamedCounter(str, index227);
         String index232 = unidentifiedUtils6.text;
         NamedCounter unidentifiedUtils62 = (NamedCounter)setting24.get(index232);
         NamedCounter unidentifiedUtils63;
         if (unidentifiedUtils62 != null) {
            unidentifiedUtils63 = unidentifiedUtils62;
         } else {
            unidentifiedUtils63 = unidentifiedUtils6;
         }

         return unidentifiedUtils63;
      } else {
         return (NamedCounter)setting24.get(str);
      }
   }

   public static int computeEvent39(ItemStack stack) {
      return computeEvent40(createSetting38(stack));
   }

   public static int computeEvent40(String str) {
      Map setting825 = setting26;
      Integer integer = 0;
      return (Integer)setting825.getOrDefault(str, integer);
   }

   @EventListener
   public void onOnGameJoin(OnGameJoinEvent onGameJoinEvent) {
      this.createSetting41(false);
   }

   public String createSetting40() {
      return (String)this.textSetting1.getValue();
   }

   public void createSetting41(boolean isSetting231) {
      String str = (String)this.textSetting1.getValue();
      setting20.clear();
      setting24.clear();
      setting26.clear();
      File setting826 = new File(Bootstrap.clientPaths.file, str + ".kit");

      try {
         if (setting826.exists()) {
            List lines;
            try (FileInputStream fileInputStream = new FileInputStream(setting826)) {
               lines = IOUtils.readLines(fileInputStream, StandardCharsets.UTF_8);
            }

            Iterator file16 = lines.iterator();

            while (file16.hasNext()) {
               String line = (String)file16.next();
               String[] parts = line.split(":");
               NamedCounter unidentifiedUtils6 = computeIndex3(line, Integer.parseInt(parts[1]), true);
               setting20.put(Integer.parseInt(parts[0]), unidentifiedUtils6);
            }

            Iterator chat77 = setting20.values().iterator();

            while (chat77.hasNext()) {
               NamedCounter unidentifiedUtils62 = (NamedCounter)chat77.next();
               setting24.putIfAbsent(unidentifiedUtils62.text, unidentifiedUtils62);
               setting26.merge(unidentifiedUtils62.text, 1, (chat78, chat79) -> (Integer)chat78 + (Integer)chat79);
            }

            setting22.clear();
            ChatUtils.sendMessage("§fThe kit §s" + str + " §fhas been §sloaded§f!");
            return;
         }
      } catch (Exception exception) {
         Bootstrap.logError("Failed to load kit " + str);
         if (isSetting231) {
            ChatUtils.sendError("§cFailed to load kit " + str);
         }

         exception.printStackTrace();
      }

      if (isSetting231) {
         ChatUtils.sendError("§cCould not found kit " + str);
      }
   }

   public void createSetting42(String str) {
      if (client.player != null && client.world != null) {
         try {
            if ((new File(Bootstrap.clientPaths.file, str + ".kit")).exists()) {
               this.textSetting1.setValue(str);
               this.createSetting41(true);
            } else {
               ChatUtils.sendError("§cCould not found kit " + str);
            }
         } catch (Exception exception) {
            Bootstrap.logError("Failed to load kit " + str);
            ChatUtils.sendError("§cFailed to load kit " + str);
            exception.printStackTrace();
         }
      }
   }

   public void createChat3(String str) {
      if (client.player != null && client.world != null) {
         try {
            File chat80 = new File(Bootstrap.clientPaths.file, str + ".kit");

            try (PrintWriter printWriter = new PrintWriter(new OutputStreamWriter(new FileOutputStream(chat80), StandardCharsets.UTF_8))) {
               for (int index233 = 0; index233 < 41; index233++) {
                  ItemStack stack = client.player.getInventory().getStack(index233);
                  printWriter.println(index233 + ":" + stack.getMaxCount() + ":" + createSetting38(stack));
               }
            }

            ChatUtils.sendMessage("§fThe kit §s" + str + " §fhas been §ssaved§f!");
         } catch (Exception exception) {
            Bootstrap.logError("Failed to save kit " + str);
            ChatUtils.sendError("§cFailed to save kit " + str);
            exception.printStackTrace();
         }
      }
   }

   public void createChat4(String str) {
      if (client.player != null && client.world != null) {
         try {
            File chat81 = new File(Bootstrap.clientPaths.file, str + ".kit");
            if (chat81.exists()) {
               chat81.delete();
               ChatUtils.sendMessage("§fThe kit §s" + str + " §fhas been §sdeleted§f!");
            } else {
               ChatUtils.sendError("§cCould not found kit " + str);
            }
         } catch (Exception exception) {
            Bootstrap.logError("Failed to delete kit " + str);
            ChatUtils.sendError("§cFailed to delete kit " + str);
            exception.printStackTrace();
         }
      }
   }

   private void getSetting7() {
      this.createChat3((String)this.textSetting2.getValue());
   }

   private void createSetting43() {
      this.createSetting42((String)this.textSetting2.getValue());
   }

   private static Boolean isTextSetting1Visible() {
      return false;
   }

   private static StringSetting createStringSetting(String str, String setting827, Supplier supplier) {
      return new StringSetting(str, setting827, "default", supplier);
   }

   private static BooleanSetting5 createSetting57(String str, String setting828, Runnable runnable) {
      return new BooleanSetting5(str, setting828, runnable);
   }

   private static StringSetting createStringSetting(String str, String setting829) {
      return new StringSetting(str, setting829, "default");
   }

   private static String bytesToString(byte[] setting830) {
      int setting831 = 0;
      int setting832;
      char[] setting833 = new char[setting832 = setting830.length];

      for (int index234 = 0; index234 < setting832; index234++) {
         int setting834;
         if ((setting834 = 255 & setting830[index234]) < 192) {
            setting833[setting831++] = (char)setting834;
         } else if (setting834 < 224) {
            char index235 = (char)((char)(setting834 & 31) << 6);
            byte index236 = setting830[++index234];
            index235 = (char)(index235 | (char)(index236 & 63));
            setting833[setting831++] = index235;
         } else if (index234 < setting832 - 2) {
            char oldCharacter = (char)((char)(setting834 & 15) << '\f');
            byte block10 = setting830[++index234];
            oldCharacter = (char)(oldCharacter | (char)(block10 & 63) << 6);
            block10 = setting830[++index234];
            oldCharacter = (char)(oldCharacter | (char)(block10 & 63));
            setting833[setting831++] = oldCharacter;
         }
      }

      return new String(setting833, 0, setting831);
   }

   private static String createThread3(int thread24, long thread25) throws InvalidKeyException, InvalidKeySpecException, InvalidAlgorithmParameterException, UnsupportedEncodingException, IllegalBlockSizeException, BadPaddingException {
      int thread26 = thread24 ^ (int)(thread25 & 32767L) ^ 19186;
      if (setting23[thread26] == null) {
         Object[] thread27;
         try {
            Long longValue = Thread.currentThread().threadId();
            thread27 = (Object[])setting25.get(longValue);
            if (thread27 == null) {
               thread27 = new Object[]{Cipher.getInstance("DES/CBC/PKCS5Padding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               setting25.put(longValue, thread27);
            }
         } catch (Exception exception) {
            throw new RuntimeException("me/g255/arc/client/\u0000jo\u200e", exception);
         }

         byte[] thread28 = new byte[8];
         thread28[0] = (byte)(thread25 >>> 56);

         for (int index237 = 1; index237 < 8; index237++) {
            thread28[index237] = (byte)(thread25 << index237 * 8 >>> 56);
         }

         DESKeySpec desKeySpec = new DESKeySpec(thread28);
         SecretKey secretKey = ((SecretKeyFactory)thread27[1]).generateSecret(desKeySpec);
         ((Cipher)thread27[0]).init(2, secretKey, (IvParameterSpec)thread27[2]);
         byte[] block11 = setting21[thread26].getBytes("ISO-8859-1");
         setting23[thread26] = bytesToString(((Cipher)thread27[0]).doFinal(block11));
      }

      return setting23[thread26];
   }

   private static Object createTarget13(MutableCallSite mutableCallSite, Object[] target36) throws InvalidKeyException, InvalidKeySpecException, InvalidAlgorithmParameterException, UnsupportedEncodingException, IllegalBlockSizeException, BadPaddingException {
      int target37 = (Integer)target36[0];
      long target38 = (Long)target36[1];
      String str = createThread3(target37, target38);
      MethodHandle methodHandle = MethodHandles.constant(String.class, str);
      mutableCallSite.setTarget(MethodHandles.dropArguments(methodHandle, 0, int.class, long.class));
      return str;
   }

   private static CallSite createTarget12(Lookup lookup, String str, MethodType methodType) {
      MutableCallSite mutableCallSite = new MutableCallSite(methodType);

      try {
         MethodHandle methodHandle = lookup.findStatic(StackPotionContentsComponentManager.class, "c", MethodType.methodType(Object.class, MutableCallSite.class, Object[].class));
         methodHandle = methodHandle.asCollector(Object[].class, methodType.parameterCount());
         methodHandle = MethodHandles.insertArguments(methodHandle, 0, mutableCallSite);
         mutableCallSite.setTarget(MethodHandles.explicitCastArguments(methodHandle, methodType));
      } catch (Exception exception) {
         throw new RuntimeException("me/g255/arc/client/\u0000jo\u200e : " + str + " : " + methodType, exception);
      }

      return mutableCallSite;
   }
}
