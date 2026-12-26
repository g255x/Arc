package me.g255.arc.client.model;

public enum WindowsLinuxMode {
   WINDOWS,
   LINUX,
   MAC_OS,
   LINUX_SOLARIS,
   OTHER;

   private static final WindowsLinuxMode[] value3 = createValue58();

   public boolean isFlag49() {
      boolean isFlag100;
      if (this != LINUX && this != LINUX_SOLARIS) {
         isFlag100 = false;
      } else {
         isFlag100 = true;
      }

      return isFlag100;
   }

   public boolean isFlag50() {
      boolean isFlag101;
      if (this == MAC_OS) {
         isFlag101 = true;
      } else {
         isFlag101 = false;
      }

      return isFlag101;
   }

   public boolean isFlag51() {
      boolean isFlag102;
      if (this == WINDOWS) {
         isFlag102 = true;
      } else {
         isFlag102 = false;
      }

      return isFlag102;
   }

   private static WindowsLinuxMode[] createValue58() {
      return new WindowsLinuxMode[]{WINDOWS, LINUX, MAC_OS, LINUX_SOLARIS, OTHER};
   }
}
