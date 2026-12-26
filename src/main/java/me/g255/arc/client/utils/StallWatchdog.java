package me.g255.arc.client.utils;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import me.g255.arc.client.Bootstrap;

/**
 * 卡死自证看门狗。
 *
 * <p>"未响应"发生时 Java 层什么都记不下来，事后无法定位。这里开一个守护线程，
 * 只要渲染线程持续 3 秒没走 tick（且当前在存档里），就把所有线程栈写到
 * {@code logs/arc-stall-<时间戳>.txt}，下次卡住直接看文件就知道卡在谁身上。
 *
 * <p>只写文件、不阻塞、不影响正常游戏。
 */
public final class StallWatchdog {
   private static final long CHECK_INTERVAL = 1000L;
   private static final long MIN_STALL = 3000L;
   private static final long MAX_STALL = 30000L;

   private static volatile long lastBeat = System.currentTimeMillis();
   private static volatile boolean started;

   private StallWatchdog() {
   }

   /** 每个游戏刻调用一次 */
   public static void setTimestamp() {
      lastBeat = System.currentTimeMillis();
   }

   public static void start() {
      if (started) {
         return;
      }

      started = true;
      Thread thread = new Thread(StallWatchdog::setTimestamp2, "Arc-StallWatchdog");
      thread.setDaemon(true);
      thread.start();
   }

   private static void setTimestamp2() {
      while (true) {
         try {
            Thread.sleep(CHECK_INTERVAL);
         } catch (InterruptedException interruptedException) {
            return;
         }

         long stall = System.currentTimeMillis() - lastBeat;
         if (stall < MIN_STALL || stall > MAX_STALL) {
            continue;
         }

         // 只在存档里判定：主菜单/暂停界面本来就没有 tick
         if (MinecraftClient.getInstance().world == null) {
            lastBeat = System.currentTimeMillis();
            continue;
         }

         createTimestamp5(stall);
         lastBeat = System.currentTimeMillis();
      }
   }

   private static void createTimestamp5(long stall) {
      try {
         StringBuilder timestamp61 = new StringBuilder(16384);
         timestamp61.append("=== Arc stall ").append(stall).append("ms ===").append('\n');
         for (Map.Entry<Thread, StackTraceElement[]> entry : Thread.getAllStackTraces().entrySet()) {
            Thread thread = entry.getKey();
            timestamp61.append('\n').append('"').append(thread.getName()).append("\" state=")
               .append(thread.getState()).append('\n');
            for (StackTraceElement element : entry.getValue()) {
               timestamp61.append("    at ").append(element).append('\n');
            }
         }

         Path dir = Path.of("logs");
         Files.createDirectories(dir);
         Path file = dir.resolve("arc-stall-" + System.currentTimeMillis() + ".txt");
         Files.writeString(file, timestamp61.toString(), StandardCharsets.UTF_8);
         Bootstrap.logError("Stall " + stall + "ms detected, stack dump: " + file.toAbsolutePath());
      } catch (Throwable throwable) {
         // 看门狗自身绝不能影响游戏
      }
   }
}
