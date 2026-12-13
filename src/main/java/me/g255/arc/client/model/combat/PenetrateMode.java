package me.g255.arc.client.model.combat;

/**
 * 塞脚（{@code Penetrate}）在方块选择为重生锚时的放置模式。
 *
 * <ul>
 *   <li>{@link #Vanilla} 原版：沿用 hachimi 塞脚的 {@code BlockPosBlockItemHelper.avO}
 *       单次放置——一次交互一个包；</li>
 *   <li>{@link #Flood} 灌包：Arc_1「重生锚光环 → 塞锚」的抢帧手法——同一 tick
 *       连发多个 {@code PlayerInteractBlockC2SPacket}，跳过本地 use 冷却。</li>
 * </ul>
 */
public enum PenetrateMode {
   Vanilla,
   Flood;

   private static final PenetrateMode[] c = values();

   public static PenetrateMode[] a() {
      return c;
   }
}
