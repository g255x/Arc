package me.g255.arc.client.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import me.g255.arc.client.Bootstrap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * HUD 动图：解码 assets/arc/gif/*.gif，逐帧注册成动态纹理后按帧延迟轮播。
 *
 * <p>解码逻辑照搬 Arc_1 AnimatedGif：用 ImageIO 的 gif reader 读帧，
 * 自己维护 canvas 处理 offset 与 disposal（restoreToBackgroundColor / restoreToPrevious），
 * 每帧画完转成 NativeImage（ABGR）注册成 NativeImageBackedTexture。
 *
 * <p>与上游不同的两点：
 * <ul>
 *   <li>解析结果按文件名缓存，反复开关不会重复解码、也不会泄漏纹理；</li>
 *   <li>解码失败的文件记进 FAILED，避免每帧重试。</li>
 * </ul>
 */
public final class GifHudRenderer {
    private static final Map<String, Gif> CACHE = new HashMap<>();
    private static final Set<String> FAILED = new HashSet<>();

    private GifHudRenderer() {
    }

    private static final class Gif {
        final List<Identifier> frames = new ArrayList<>();
        final List<Integer> durations = new ArrayList<>();
        int totalDuration;
        int width;
        int height;
    }

    /** 宽高比（高/宽），未解码时返回 1.0；用于 HUD 编辑器计算元素包围盒。 */
    public static float aspect(String fileName) {
        Gif gif = CACHE.get(fileName);
        if (gif == null || gif.width <= 0) {
            return 1.0F;
        }
        return (float)gif.height / (float)gif.width;
    }

    /** 在给定位置按宽度等比绘制当前帧；素材未就绪时会先触发一次解码。 */
    public static void draw(DrawContext context, String fileName, int x, int y, int width) {
        Gif gif = CACHE.get(fileName);
        if (gif == null) {
            if (FAILED.contains(fileName)) {
                return;
            }

            if (!RenderSystem.isOnRenderThread()) {
                RenderSystem.recordRenderCall(() -> draw(context, fileName, x, y, width));
                return;
            }

            gif = load(fileName);
            if (gif == null || gif.frames.isEmpty()) {
                FAILED.add(fileName);
                return;
            }

            CACHE.put(fileName, gif);
        }

        if (gif.frames.isEmpty() || gif.totalDuration <= 0 || gif.width <= 0 || gif.height <= 0) {
            return;
        }

        int height = (int)((float)width * ((float)gif.height / (float)gif.width));
        long l = System.currentTimeMillis() % (long)gif.totalDuration;
        long l2 = 0L;
        Identifier identifier = gif.frames.get(0);
        for (int i = 0; i < gif.frames.size(); i++) {
            l2 += gif.durations.get(i);
            if (l < l2) {
                identifier = gif.frames.get(i);
                break;
            }
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        context.drawTexture(identifier, x, y, 0.0F, 0.0F, width, height, width, height);
        RenderSystem.disableBlend();
    }

    private static Gif load(String fileName) {
        MinecraftClient client2 = MinecraftClient.getInstance();
        if (client2 == null) {
            return null;
        }

        var resource = client2.getResourceManager().getResource(Identifier.of("arc", "gif/" + fileName));
        if (resource.isEmpty()) {
            Bootstrap.Ob("gif not found: " + fileName);
            return null;
        }

        Gif gif = new Gif();
        try (InputStream inputStream = resource.get().getInputStream();
             ImageInputStream imageInputStream = ImageIO.createImageInputStream(inputStream)) {
            Iterator<ImageReader> iterator2 = ImageIO.getImageReadersByFormatName("gif");
            if (!iterator2.hasNext()) {
                return null;
            }

            ImageReader imageReader = iterator2.next();
            imageReader.setInput(imageInputStream, false);
            int n = imageReader.getNumImages(true);
            BufferedImage bufferedImage = null;
            Graphics graphics = null;
            BufferedImage bufferedImage2 = null;

            for (int i = 0; i < n; i++) {
                BufferedImage bufferedImage3 = imageReader.read(i);
                IIOMetadata metadata = imageReader.getImageMetadata(i);
                Node tree = metadata.getAsTree(metadata.getNativeMetadataFormatName());
                int left = 0;
                int top = 0;
                int delay = 10;
                String string = "none";
                NodeList nodeList = tree.getChildNodes();

                for (int j = 0; j < nodeList.getLength(); j++) {
                    Node node = nodeList.item(j);
                    if (node.getNodeName().equalsIgnoreCase("ImageDescriptor")) {
                        NamedNodeMap namedNodeMap = node.getAttributes();
                        left = Integer.parseInt(namedNodeMap.getNamedItem("imageLeftPosition").getNodeValue());
                        top = Integer.parseInt(namedNodeMap.getNamedItem("imageTopPosition").getNodeValue());
                        if (bufferedImage == null) {
                            gif.width = Integer.parseInt(namedNodeMap.getNamedItem("imageWidth").getNodeValue()) + left;
                            gif.height = Integer.parseInt(namedNodeMap.getNamedItem("imageHeight").getNodeValue()) + top;
                        }
                    } else if (node.getNodeName().equalsIgnoreCase("GraphicControlExtension")) {
                        NamedNodeMap namedNodeMap = node.getAttributes();
                        string = namedNodeMap.getNamedItem("disposalMethod").getNodeValue();
                        delay = Integer.parseInt(namedNodeMap.getNamedItem("delayTime").getNodeValue());
                    }
                }

                int duration = delay == 0 ? 100 : delay * 10;
                if (bufferedImage == null) {
                    gif.width = Math.max(gif.width, bufferedImage3.getWidth());
                    gif.height = Math.max(gif.height, bufferedImage3.getHeight());
                    bufferedImage = new BufferedImage(gif.width, gif.height, 2);
                    graphics = bufferedImage.createGraphics();
                    ((Graphics2D)graphics).setBackground(new Color(0, 0, 0, 0));
                }

                if (string.equals("restoreToPrevious")) {
                    bufferedImage2 = new BufferedImage(gif.width, gif.height, 2);
                    Graphics graphics2 = bufferedImage2.createGraphics();
                    graphics2.drawImage(bufferedImage, 0, 0, (ImageObserver)null);
                    graphics2.dispose();
                }

                graphics.drawImage(bufferedImage3, left, top, (ImageObserver)null);
                NativeImage nativeImage = new NativeImage(NativeImage.Format.RGBA, gif.width, gif.height, false);
                for (int px = 0; px < gif.width; px++) {
                    for (int py = 0; py < gif.height; py++) {
                        int argb = bufferedImage.getRGB(px, py);
                        int a = argb >> 24 & 0xFF;
                        int r = argb >> 16 & 0xFF;
                        int g = argb >> 8 & 0xFF;
                        int b = argb & 0xFF;
                        nativeImage.setColor(px, py, a << 24 | b << 16 | g << 8 | r);
                    }
                }

                Identifier identifier = Identifier.of("arc", "dyn_gif_" + fileName.replace(".gif", "") + "_" + i);
                client2.getTextureManager().registerTexture(identifier, new NativeImageBackedTexture(nativeImage));
                gif.frames.add(identifier);
                gif.durations.add(duration);
                gif.totalDuration += duration;

                if (string.equals("restoreToBackgroundColor")) {
                    ((Graphics2D)graphics).setComposite(AlphaComposite.Clear);
                    graphics.fillRect(left, top, bufferedImage3.getWidth(), bufferedImage3.getHeight());
                    ((Graphics2D)graphics).setComposite(AlphaComposite.SrcOver);
                } else if (string.equals("restoreToPrevious") && bufferedImage2 != null) {
                    ((Graphics2D)graphics).setComposite(AlphaComposite.Clear);
                    graphics.fillRect(0, 0, gif.width, gif.height);
                    ((Graphics2D)graphics).setComposite(AlphaComposite.SrcOver);
                    graphics.drawImage(bufferedImage2, 0, 0, (ImageObserver)null);
                }
            }

            if (graphics != null) {
                graphics.dispose();
            }

            Bootstrap.NZ("gif decoded: " + fileName + " (" + n + " frames)");
        } catch (Throwable throwable) {
            Bootstrap.Ob("gif decode failed: " + fileName + " -> " + throwable);
            return null;
        }

        return gif;
    }
}
