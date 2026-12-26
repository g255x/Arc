package me.g255.arc.client;

public class Thread extends java.lang.Thread {
   public Thread() {
      this.setName("Arc-ShutdownHook");
   }

   @Override
   public void run() {
      Bootstrap.logInfo("Saving configurations and shutting down!");
      Bootstrap.clientPaths.findConfig();
      Bootstrap.clientPaths.setThread2();
      if (Bootstrap.isThread) {
         Bootstrap.clientPaths.setModule2();
      }
   }
}
