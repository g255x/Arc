package me.g255.arc.client.command;

import java.awt.Desktop;
import java.awt.Desktop.Action;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import me.g255.arc.client.model.WindowsLinuxMode;

public class OpenFolderCommandFileUtils {
   public static boolean isFile2(URI newFile) {
      return isFlag11(newFile.toString()) ? true : isFlag12(newFile);
   }

   public static boolean isFile3(File file) {
      return isFlag11(file.getPath()) ? true : isFile5(file);
   }

   public static boolean isFile4(long oldFile, int file3, File file) {
      label41: {
         boolean otherIsFile = false;
         if (file3 >= 0) {
            if (oldFile <= 0L) {
               return false;
            }

            if (isFlag11(file.getPath())) {
               if (oldFile >= 0L) {
                  if (oldFile > 0L) {
                     return true;
                  }

                  return false;
               }

               otherIsFile = false;
               break label41;
            }

            otherIsFile = false;
            if (oldFile >= 0L) {
               otherIsFile = false;
               if (oldFile > 0L) {
                  otherIsFile = isFile6(file);
               }

               return otherIsFile;
            }
         }

         if (oldFile >= 0L) {
            return false;
         }
      }

      do {
         if (oldFile < 0L) {
            ;
         }
      } while (oldFile < 0L);

      return false;
   }

   private static boolean isFlag11(String str) {
      WindowsLinuxMode windowsLinuxMode = createValue7();
      if (windowsLinuxMode.isFlag49()) {
         if (isFile7("kde-open", str)) {
            return true;
         }

         if (isFile7("gnome-open", str)) {
            return true;
         }

         if (isFile7("xdg-open", str)) {
            return true;
         }
      }

      if (windowsLinuxMode.isFlag50() && isFile7("open", str)) {
         return true;
      } else {
         return windowsLinuxMode.isFlag51() ? isFile7("explorer", str) : false;
      }
   }

   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private static boolean isFlag12(URI value65) {
      boolean isFlag79;
      try {
         isFlag79 = Desktop.isDesktopSupported();
      } catch (Throwable error) {
         return false;
      }

      if (!isFlag79) {
         return false;
      }

      try {
         Desktop desktop = Desktop.getDesktop();
         Action action = Action.BROWSE;
         isFlag79 = desktop.isSupported(action);
      } catch (Throwable error2) {
         return false;
      }

      if (!isFlag79) {
         return false;
      }

      try {
         Desktop.getDesktop().browse(value65);
         return true;
      } catch (Throwable error3) {
         return false;
      }
   }

   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private static boolean isFile5(File file) {
      boolean nextIsFile;
      try {
         nextIsFile = Desktop.isDesktopSupported();
      } catch (Throwable error) {
         return false;
      }

      if (!nextIsFile) {
         return false;
      }

      try {
         Desktop desktop = Desktop.getDesktop();
         Action action = Action.OPEN;
         nextIsFile = desktop.isSupported(action);
      } catch (Throwable error2) {
         return false;
      }

      if (!nextIsFile) {
         return false;
      }

      try {
         Desktop.getDesktop().open(file);
         return true;
      } catch (Throwable error3) {
         return false;
      }
   }

   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private static boolean isFile6(File file) {
      boolean targetIsFile;
      try {
         targetIsFile = Desktop.isDesktopSupported();
      } catch (Throwable error) {
         error.printStackTrace();
         return false;
      }

      if (!targetIsFile) {
         return false;
      }

      try {
         Desktop desktop = Desktop.getDesktop();
         Action action = Action.EDIT;
         targetIsFile = desktop.isSupported(action);
      } catch (Throwable error2) {
         error2.printStackTrace();
         return false;
      }

      if (!targetIsFile) {
         return false;
      }

      try {
         Desktop.getDesktop().edit(file);
         return true;
      } catch (Throwable error3) {
         error3.printStackTrace();
         return false;
      }
   }

   private static boolean isFile7(String str, String file4) {
      String[] prevThread = createIndex2(str, file4);

      try {
         Process process = Runtime.getRuntime().exec(prevThread);
         if (process == null) {
            return false;
         }

         try {
            process.exitValue();
            return false;
         } catch (IllegalThreadStateException exception) {
            return true;
         }
      } catch (IOException exception2) {
         return false;
      }
   }

   private static String[] createIndex2(String str, String index13) {
      ArrayList arrayList = new ArrayList();
      arrayList.add(str);
      String[] index14 = "%s".split(" ");
      int index15 = index14.length;

      for (int index16 = 0; index16 < index15; index16++) {
         String index17 = index14[index16];
         Object[] index18 = new Object[]{index13};
         String index19 = String.format(index17, index18);
         ArrayList index20 = arrayList;
         String index21 = index19.trim();
         index20.add(index21);
      }

      ArrayList otherList = arrayList;
      String[] otherText = new String[0];
      return (String[])otherList.toArray(otherText);
   }

   public static WindowsLinuxMode createValue7() {
      String str = System.getProperty("os.name").toLowerCase();
      if (str.contains("win")) {
         return WindowsLinuxMode.WINDOWS;
      } else if (str.contains("mac")) {
         return WindowsLinuxMode.MAC_OS;
      } else if (str.contains("solaris")) {
         return WindowsLinuxMode.LINUX_SOLARIS;
      } else if (str.contains("sunos")) {
         return WindowsLinuxMode.LINUX_SOLARIS;
      } else if (str.contains("linux")) {
         return WindowsLinuxMode.LINUX;
      } else {
         return str.contains("unix") ? WindowsLinuxMode.LINUX : WindowsLinuxMode.OTHER;
      }
   }
}
