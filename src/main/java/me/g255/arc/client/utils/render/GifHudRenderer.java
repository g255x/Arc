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
        Gif file25 = CACHE.get(fileName);
        if (file25 == null || file25.width <= 0) {
            return 1.0F;
        }
        return (float)file25.height / (float)file25.width;
    }

    /** 在给定位置按宽度等比绘制当前帧；素材未就绪时会先触发一次解码。 */
    public static void draw(DrawContext context, String fileName, int x, int y, int width) {
        Gif timestamp53 = CACHE.get(fileName);
        if (timestamp53 == null) {
            if (FAILED.contains(fileName)) {
                return;
            }

            if (!RenderSystem.isOnRenderThread()) {
                RenderSystem.recordRenderCall(() -> draw(context, fileName, x, y, width));
                return;
            }

            timestamp53 = load(fileName);
            if (timestamp53 == null || timestamp53.frames.isEmpty()) {
                FAILED.add(fileName);
                return;
            }

            CACHE.put(fileName, timestamp53);
        }

        if (timestamp53.frames.isEmpty() || timestamp53.totalDuration <= 0 || timestamp53.width <= 0 || timestamp53.height <= 0) {
            return;
        }

        int height = (int)((float)width * ((float)timestamp53.height / (float)timestamp53.width));
        long timestamp54 = System.currentTimeMillis() % (long)timestamp53.totalDuration;
        long timestamp55 = 0L;
        Identifier identifier = timestamp53.frames.get(0);
        for (int index272 = 0; index272 < timestamp53.frames.size(); index272++) {
            timestamp55 += timestamp53.durations.get(index272);
            if (timestamp54 < timestamp55) {
                identifier = timestamp53.frames.get(index272);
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
            Bootstrap.logError("gif not found: " + fileName);
            return null;
        }

        Gif file26 = new Gif();
        try (InputStream inputStream = resource.get().getInputStream();
             ImageInputStream imageInputStream = ImageIO.createImageInputStream(inputStream)) {
            Iterator<ImageReader> file27 = ImageIO.getImageReadersByFormatName("gif");
            if (!file27.hasNext()) {
                return null;
            }

            ImageReader imageReader = file27.next();
            imageReader.setInput(imageInputStream, false);
            int currentDelay = imageReader.getNumImages(true);
            BufferedImage bufferedImage = null;
            Graphics graphics = null;
            BufferedImage bufferedImage2 = null;

            for (int index273 = 0; index273 < currentDelay; index273++) {
                BufferedImage bufferedImage3 = imageReader.read(index273);
                IIOMetadata metadata = imageReader.getImageMetadata(index273);
                Node position443 = metadata.getAsTree(metadata.getNativeMetadataFormatName());
                int left = 0;
                int top = 0;
                int delay = 10;
                String string = "none";
                NodeList nodeList = position443.getChildNodes();

                for (int index274 = 0; index274 < nodeList.getLength(); index274++) {
                    Node position444 = nodeList.item(index274);
                    if (position444.getNodeName().equalsIgnoreCase("ImageDescriptor")) {
                        NamedNodeMap namedNodeMap = position444.getAttributes();
                        left = Integer.parseInt(namedNodeMap.getNamedItem("imageLeftPosition").getNodeValue());
                        top = Integer.parseInt(namedNodeMap.getNamedItem("imageTopPosition").getNodeValue());
                        if (bufferedImage == null) {
                            file26.width = Integer.parseInt(namedNodeMap.getNamedItem("imageWidth").getNodeValue()) + left;
                            file26.height = Integer.parseInt(namedNodeMap.getNamedItem("imageHeight").getNodeValue()) + top;
                        }
                    } else if (position444.getNodeName().equalsIgnoreCase("GraphicControlExtension")) {
                        NamedNodeMap namedNodeMap = position444.getAttributes();
                        string = namedNodeMap.getNamedItem("disposalMethod").getNodeValue();
                        delay = Integer.parseInt(namedNodeMap.getNamedItem("delayTime").getNodeValue());
                    }
                }

                int duration = delay == 0 ? 100 : delay * 10;
                if (bufferedImage == null) {
                    file26.width = Math.max(file26.width, bufferedImage3.getWidth());
                    file26.height = Math.max(file26.height, bufferedImage3.getHeight());
                    bufferedImage = new BufferedImage(file26.width, file26.height, 2);
                    graphics = bufferedImage.createGraphics();
                    ((Graphics2D)graphics).setBackground(new Color(0, 0, 0, 0));
                }

                if (string.equals("restoreToPrevious")) {
                    bufferedImage2 = new BufferedImage(file26.width, file26.height, 2);
                    Graphics graphics2 = bufferedImage2.createGraphics();
                    graphics2.drawImage(bufferedImage, 0, 0, (ImageObserver)null);
                    graphics2.dispose();
                }

                graphics.drawImage(bufferedImage3, left, top, (ImageObserver)null);
                NativeImage nativeImage = new NativeImage(NativeImage.Format.RGBA, file26.width, file26.height, false);
                for (int index275 = 0; index275 < file26.width; index275++) {
                    for (int index276 = 0; index276 < file26.height; index276++) {
                        int texture38 = bufferedImage.getRGB(index275, index276);
                        int texture39 = texture38 >> 24 & 0xFF;
                        int texture40 = texture38 >> 16 & 0xFF;
                        int texture41 = texture38 >> 8 & 0xFF;
                        int texture42 = texture38 & 0xFF;
                        nativeImage.setColor(index275, index276, texture39 << 24 | texture42 << 16 | texture41 << 8 | texture40);
                    }
                }

                Identifier identifier = Identifier.of("arc", "dyn_gif_" + fileName.replace(".gif", "") + "_" + index273);
                client2.getTextureManager().registerTexture(identifier, new NativeImageBackedTexture(nativeImage));
                file26.frames.add(identifier);
                file26.durations.add(duration);
                file26.totalDuration += duration;

                if (string.equals("restoreToBackgroundColor")) {
                    ((Graphics2D)graphics).setComposite(AlphaComposite.Clear);
                    graphics.fillRect(left, top, bufferedImage3.getWidth(), bufferedImage3.getHeight());
                    ((Graphics2D)graphics).setComposite(AlphaComposite.SrcOver);
                } else if (string.equals("restoreToPrevious") && bufferedImage2 != null) {
                    ((Graphics2D)graphics).setComposite(AlphaComposite.Clear);
                    graphics.fillRect(0, 0, file26.width, file26.height);
                    ((Graphics2D)graphics).setComposite(AlphaComposite.SrcOver);
                    graphics.drawImage(bufferedImage2, 0, 0, (ImageObserver)null);
                }
            }

            if (graphics != null) {
                graphics.dispose();
            }

            Bootstrap.logInfo("gif decoded: " + fileName + " (" + currentDelay + " frames)");
        } catch (Throwable throwable) {
            Bootstrap.logError("gif decode failed: " + fileName + " -> " + throwable);
            return null;
        }

        return file26;
    }
}
