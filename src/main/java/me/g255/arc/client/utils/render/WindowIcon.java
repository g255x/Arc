package me.g255.arc.client.utils.render;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.Mc;
import me.g255.arc.client.mixin.NativeImageMixin;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.Window;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.system.MemoryUtil;

/**
 * Arc 窗口 / 任务栏图标。
 *
 * <p>MC 1.21 的图标走 {@code Icons} 枚举 + {@code ResourcePack#getRootResource}，
 * 也就是只从内置资源包的<b>根目录</b>读 {@code icons/icon_16x16.png} 等文件，
 * 模组资源包覆盖不到，所以这里在窗口创建后直接用 GLFW 设置。
 *
 * <p>图标文件放在模组 jar 根目录 {@code icons/}（与 MC 自带命名一致），
 * 通过 {@link Bootstrap#Od(String)} 从 classloader 读取。
 */
public final class WindowIcon {
    /** 与 {@code Icons.RELEASE} 使用的尺寸保持一致。 */
    private static final int[] SIZES = {16, 32, 48, 128, 256};

    private static boolean applied;

    private WindowIcon() {
    }

    /** 幂等：窗口就绪后调用一次即可，重复调用直接返回。 */
    public static void applyOnce() {
        if (applied) {
            return;
        }
        Window window = Mc.client != null ? Mc.client.getWindow() : null;
        if (window == null) {
            return;
        }

        List<NativeImage> images = new ArrayList<>();
        GLFWImage.Buffer buffer = null;
        try {
            for (int size : SIZES) {
                InputStream in = Bootstrap.createFile3("icons/icon_" + size + "x" + size + ".png");
                if (in == null) {
                    continue;
                }
                images.add(NativeImage.read(in));
            }
            if (images.isEmpty()) {
                applied = true;
                Bootstrap.logError("No window icon found in mod resources (icons/)");
                return;
            }

            buffer = GLFWImage.malloc(images.size());
            for (int index293 = 0; index293 < images.size(); index293++) {
                NativeImage image = images.get(index293);
                long pointer = ((NativeImageMixin) (Object) image).hookGetPointer();
                int width = image.getWidth();
                int height = image.getHeight();
                buffer.position(index293)
                        .width(width)
                        .height(height)
                        .pixels(MemoryUtil.memByteBuffer(pointer, width * height * 4));
            }
            GLFW.glfwSetWindowIcon(window.getHandle(), buffer);
            applied = true;
            Bootstrap.logInfo("Window icon applied (" + images.size() + " sizes)");
        } catch (Throwable throwable) {
            applied = true;
            Bootstrap.logError("Failed to apply window icon: " + throwable);
        } finally {
            if (buffer != null) {
                buffer.free();
            }
            for (NativeImage image : images) {
                image.close();
            }
        }
    }
}
