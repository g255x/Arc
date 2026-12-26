package me.g255.arc.client;

import net.fabricmc.api.ClientModInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import me.g255.arc.client.utils.StallWatchdog;

/**
 * Arc 客户端主类（Fabric client entrypoint）。
 *
 * <p>真正的初始化逻辑仍在 {@link Bootstrap}：它由 {@code MinecraftClientMixin} 在
 * {@code MinecraftClient} 构造期间调用，因为 {@code ClientPaths} 需要
 * {@code MinecraftClient#runDirectory} 已经就绪，而那时 client entrypoint 已经执行完毕。
 * 所以这里只做入口标记与早期日志，不重复触发 Bootstrap。
 */
public class Arc implements ClientModInitializer {
    public static final String nextTick = "Arc";
    public static final String otherTick = "arc";

    private static final Logger LOGGER = LogManager.getLogger(nextTick);

    @Override
    public void onInitializeClient() {
        LOGGER.info("[{}] client entrypoint loaded", nextTick);
        // 卡死自证：3 秒没 tick 就把线程栈写到 logs/arc-stall-*.txt
        StallWatchdog.start();
    }
}
