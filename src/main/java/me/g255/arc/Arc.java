package me.g255.arc;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Arc 模组主入口（通用侧）。
 *
 * <p>Arc 是纯客户端模组，服务端逻辑保持空实现；客户端初始化见
 * {@link me.g255.arc.client.Arc}。
 */
public class Arc implements ModInitializer {
    public static final String NAME = "Arc";
    public static final String ID = "arc";
    /** 运行时版本号，取自 fabric.mod.json，避免和 UI 显示两处维护 */
    public static final String VERSION = FabricLoader.getInstance()
            .getModContainer(ID)
            .map(container -> container.getMetadata().getVersion().getFriendlyString())
            .orElse("1.1.1");

    private static final Logger LOGGER = LogManager.getLogger(NAME);

    @Override
    public void onInitialize() {
        LOGGER.info("[{}] mod initialized", NAME);
    }
}
