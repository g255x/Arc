package me.g255.arc.client.gui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.module.ColorHelper3;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Arc 的鸣谢页（主菜单左下角版本号点进来）。
 *
 * <p>结构照原版 {@code CreditsAndAttributionScreen}：主页是标题 + 三个分栏按钮
 * （鸣谢名单 / 著作权说明 / 许可协议），底部一个「完成」；进分栏后只有「返回」。
 *
 * <p>鸣谢名单读 {@code assets/arc/thanks/list.json}（数组或单个对象都兼容），
 * 每人一张卡片：头像 / 名字 / 描述，从左到右、从上到下排列。
 *
 * <p>头像放在 {@code assets/arc/thanks/} 下（不是 {@code textures/} 子目录，资源扫描
 * 不会自动加载），所以这里自己读字节、面积平均缩到 128×128、注册成动态纹理后交给 GPU 用。
 */
public class ThanksScreen extends Screen {
    private static final int VIEW_MAIN = 0;
    private static final int VIEW_THANKS = 1;
    private static final int VIEW_COPYRIGHT = 2;
    private static final int VIEW_LICENSE = 3;

    private static final String REPO_URL = "https://github.com/g255x/Arc";

    /** 跟随游戏语言：只有中文客户端用中文，其余一律英文。 */
    private static boolean chinese() {
        // 与主界面/模块文案保持同一裁决：设置里的 Chinese 开关
        ColorHelper3 settings = ColorHelper3.getInstance();
        return settings != null && settings.chinese();
    }

    private static String getSetting39(String setting198, String setting199) {
        return chinese() ? setting198 : setting199;
    }

    private static String mainTitle() {
        return getSetting39("鸣谢与著作权说明", "Credits & Attribution");
    }

    /**
     * 仓库链接那行：和原版一样用 {@link Style} 表达超链接，
     * 前半段普通文本，后半段带 {@code ClickEvent.OpenUrl} + 下划线 + hover 提示。
     * 下划线由 {@code TextRenderer} 按 style 自己画，不需要手动画线。
     */
    private static Text repoLink() {
        Style style = Style.EMPTY
                .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, REPO_URL))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal(REPO_URL)))
                .withUnderline(true);
        return Text.literal(getSetting39("本项目采用 GPL-3.0 许可  ", "This project is licensed under GPL-3.0  "))
                .append(Text.literal(REPO_URL).setStyle(style));
    }

    private static final int COLOR_TITLE = 0xFFFFFFFF;
    private static final int COLOR_SECTION = 0xFFFFD166;
    private static final int COLOR_BODY = 0xFFC8CDD4;
    private static final int COLOR_DIM = 0xFF8A9099;

    private static final int CARD_W = 150;
    private static final int CARD_H = 96;
    private static final int CARD_GAP = 12;
    private static final int AVATAR = 40;

    /**
     * 动态头像纹理的边长。
     *
     * <p>直接拿 40×40 采样原图会漏掉绝大部分像素（锯齿、色斑），而且 GUI scale≥3 时
     * 40 纹素还要被放大成 80/120 设备像素。这里解码成 128×128 纹理交给 GPU 线性缩小，
     * 既清晰又不吃 CPU。
     */
    private static final int AVATAR_TEX = 128;

    private static final String[] PROJECTS = new String[]{
            "[MIT] Deepseek Client - Developed by beyond627",
            "[MIT] Frog Client v1.04 - Developed by IDhammaI",
            "[GNU] LeavesHack - Developed by Leaves_awa",
            "[GNU] Alien-Nightly - Developed by ItzLuminous & NotXiguaJerry",
            "[MIT] Astra-Daily - Developed by G255 & エロ死刑!£ ぬ & 时空_infrasound",
            "[???] Forever - Developed by kiss_O_o & saobiHoPRC",
            "[???] OpenHachimi - Developed by Hachimi.me"
    };

    /** GPL-3.0 许可摘要（完整文本见项目根目录 LICENSE） */
    private static final String[] LICENSE_LINES = new String[]{
            "GNU General Public License v3.0",
            "",
            "Copyright (c) 2026 G255",
            "",
            "This program is free software: you can redistribute it and/or",
            "modify it under the terms of the GNU General Public License as",
            "published by the Free Software Foundation, either version 3 of",
            "the License, or (at your option) any later version.",
            "",
            "This program is distributed in the hope that it will be useful,",
            "but WITHOUT ANY WARRANTY; without even the implied warranty of",
            "MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the",
            "GNU General Public License for more details.",
            "",
            "You should have received a copy of the GNU General Public",
            "License along with this program. If not, see",
            "https://www.gnu.org/licenses/gpl-3.0.txt",
            "",
            "Full text: LICENSE"
    };

    /** 只加载一次，页面来回开不用反复读盘 */
    private static List<Contributor> contributors;
    private static boolean loadAttempted;

    private final Screen parent;
    private int lastWidget = VIEW_MAIN;
    private int scrollOffset;
    private int contentHeight;
    /** 「开源及协议」那一行在屏幕上的矩形 */
    private int linkY;
    private int linkH;

    public ThanksScreen(Screen parent) {
        super(Text.literal(mainTitle()));
        this.parent = parent;
    }

    // ---------------------------------------------------------------- 数据

    private static final class Contributor {
        final String name;
        final String description;
        final Identifier texture;
        /** 注册到贴图管理器的动态头像纹理；null = 解码/注册失败，界面上退回首字母 */
        Identifier avatarId;
        boolean registered;

        Contributor(String name, String description, String profile) {
            this.name = name == null ? "" : name;
            this.description = description == null ? "" : description;
            Identifier id = null;
            if (profile != null && !profile.isEmpty()) {
                try {
                    id = Identifier.of("arc", "thanks/" + profile);
                } catch (Exception ignored) {
                    id = null;
                }
            }
            this.texture = id;
        }
    }

    private static boolean customMenu() {
        ColorHelper3 settings = ColorHelper3.getInstance();
        return settings != null && settings.isEvent23();
    }

    private void ensureLoaded() {
        if (loadAttempted) {
            return;
        }
        contributors = new ArrayList<>();
        if (this.client == null) {
            return;
        }
        Identifier listId = Identifier.of("arc", "thanks/list.json");
        var resource = this.client.getResourceManager().getResource(listId);
        if (resource.isEmpty()) {
            return;
        }
        try (InputStreamReader reader = new InputStreamReader(resource.get().getInputStream(), StandardCharsets.UTF_8)) {
            JsonElement root = JsonParser.parseReader(reader);
            if (root.isJsonArray()) {
                JsonArray array = root.getAsJsonArray();
                for (JsonElement element : array) {
                    this.addContributor(element);
                }
            } else if (root.isJsonObject()) {
                this.addContributor(root);
            }
        } catch (Exception exception) {
            Bootstrap.logError("thanks/list.json parse failed: " + exception);
            return;
        }
        // 只有真的读到条目才锁定；否则下次进页面重试——手改 JSON 不用重启客户端
        if (!contributors.isEmpty()) {
            loadAttempted = true;
        }
        for (Contributor contributor : contributors) {
            this.measureTexture(contributor);
        }
    }

    private void addContributor(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            return;
        }
        JsonObject object = element.getAsJsonObject();
        String name = optString(object, "name");
        String description = optString(object, "description");
        String profile = optString(object, "profile");
        if (name.isEmpty() && profile.isEmpty()) {
            return;
        }
        contributors.add(new Contributor(name, description, profile));
    }

    private static String optString(JsonObject object, String key) {
        if (!object.has(key) || object.get(key).isJsonNull()) {
            return "";
        }
        try {
            return object.get(key).getAsString();
        } catch (Exception ignored) {
            return "";
        }
    }

    /**
     * 把头像解码成 {@link #AVATAR_TEX} 边长的动态纹理并注册到贴图管理器。
     *
     * <p>走 {@code NativeImageBackedTexture} + {@code drawTexture} 那条路；
     * 万一某张图解不出来，仍然退回首字母。
     */
    private void measureTexture(Contributor contributor) {
        if (contributor.texture == null || this.client == null || contributor.registered) {
            return;
        }
        var resource = this.client.getResourceManager().getResource(contributor.texture);
        if (resource.isEmpty()) {
            return;
        }
        byte[] texture6;
        try (var stream = resource.get().getInputStream()) {
            texture6 = stream.readAllBytes();
        } catch (Throwable throwable) {
            return;
        }
        // PNG 走 MC 自带的 NativeImage；JPEG 它读不了（会抛异常），退回 ImageIO 解一遍。
        int[] texture7 = scaleByNativeImage(texture6);
        if (texture7 == null) {
            texture7 = scaleByImageIo(texture6);
        }
        if (texture7 == null) {
            Bootstrap.logError("avatar decode failed: " + contributor.texture);
            return;
        }
        try {
            NativeImage image = new NativeImage(AVATAR_TEX, AVATAR_TEX, false);
            for (int y = 0; y < AVATAR_TEX; ++y) {
                for (int x = 0; x < AVATAR_TEX; ++x) {
                    int texture8 = texture7[y * AVATAR_TEX + x];
                    int texture9 = (texture8 >>> 24) & 0xFF;
                    int texture10 = (texture8 >>> 16) & 0xFF;
                    int texture11 = (texture8 >>> 8) & 0xFF;
                    int texture12 = texture8 & 0xFF;
                    // NativeImage 要 ABGR
                    image.setColor(x, y, (texture9 << 24) | (texture12 << 16) | (texture11 << 8) | texture10);
                }
            }
            Identifier id = Identifier.of("arc", "thanks_avatar_" + Integer.toHexString(contributor.texture.hashCode()));
            NativeImageBackedTexture texture = new NativeImageBackedTexture(image);
            // 双线性过滤：128→40 GUI 单位（scale 2/3 时是 80/120 设备像素）缩小时不会出锯齿
            texture.setFilter(true, false);
            this.client.getTextureManager().registerTexture(id, texture);
            contributor.avatarId = id;
        } catch (Throwable throwable) {
            Bootstrap.logError("avatar texture failed: " + contributor.texture + " -> " + throwable);
        }
        contributor.registered = true;
    }

    /** 用 MC 的 NativeImage 解码（PNG）。失败返回 null。 */
    private int[] scaleByNativeImage(byte[] texture13) {
        try (NativeImage image = NativeImage.read(new ByteArrayInputStream(texture13))) {
            int texture14 = image.getWidth();
            int texture15 = image.getHeight();
            if (texture14 <= 0 || texture15 <= 0) {
                return null;
            }
            // NativeImage.getColor 返回 ABGR，这里换成 ARGB 后交给面积平均
            return this.resample((x, y) -> {
                int color57 = image.getColor(x, y);
                int color58 = (color57 >>> 24) & 0xFF;
                int color59 = (color57 >>> 16) & 0xFF;
                int color60 = (color57 >>> 8) & 0xFF;
                int color61 = color57 & 0xFF;
                return (color58 << 24) | (color61 << 16) | (color60 << 8) | color59;
            }, texture14, texture15);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** 退回 ImageIO 解码（JPEG 用这条）。BufferedImage.getRGB 本身就是 ARGB。失败返回 null。 */
    private int[] scaleByImageIo(byte[] color62) {
        try {
            java.awt.image.BufferedImage image = javax.imageio.ImageIO.read(new ByteArrayInputStream(color62));
            if (image == null) {
                return null;
            }
            int color63 = image.getWidth();
            int color64 = image.getHeight();
            if (color63 <= 0 || color64 <= 0) {
                return null;
            }
            return this.resample(image::getRGB, color63, color64);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** 取一个像素的 ARGB。 */
    @FunctionalInterface
    private interface PixelSource {
        int createColor35(int x, int y);
    }

    /** 面积平均（box filter）缩放到 {@link #AVATAR_TEX} 边长。 */
    private int[] resample(PixelSource src, int otherBox, int nextBox) {
        int targetBox = AVATAR_TEX;
        int[] prevBox = new int[targetBox * targetBox];
        for (int index50 = 0; index50 < targetBox; ++index50) {
            int currentBox = index50 * nextBox / targetBox;
            int lastBox = Math.max(currentBox + 1, (index50 + 1) * nextBox / targetBox);
            for (int index51 = 0; index51 < targetBox; ++index51) {
                int firstBox = index51 * otherBox / targetBox;
                int tempBox = Math.max(firstBox + 1, (index51 + 1) * otherBox / targetBox);
                long newBox = 0L;
                long timestamp10 = 0L;
                long timestamp11 = 0L;
                long timestamp12 = 0L;
                int count = 0;
                for (int index52 = currentBox; index52 < lastBox; ++index52) {
                    for (int index53 = firstBox; index53 < tempBox; ++index53) {
                        int index54 = src.createColor35(index53, index52);
                        newBox += (index54 >>> 24) & 0xFF;
                        timestamp10 += (index54 >>> 16) & 0xFF;
                        timestamp11 += (index54 >>> 8) & 0xFF;
                        timestamp12 += index54 & 0xFF;
                        ++count;
                    }
                }
                if (count == 0) {
                    continue;
                }
                prevBox[index50 * targetBox + index51] = (int) ((newBox / count) << 24 | (timestamp10 / count) << 16 | (timestamp11 / count) << 8 | (timestamp12 / count));
            }
        }
        return prevBox;
    }

    // ---------------------------------------------------------------- 布局

    private int perRow() {
        int usable = Math.max(CARD_W, this.width - 48);
        return Math.max(1, (usable + CARD_GAP) / (CARD_W + CARD_GAP));
    }

    private int cardRows() {
        int count = contributors == null ? 0 : contributors.size();
        return count == 0 ? 0 : (count + this.perRow() - 1) / this.perRow();
    }

    private void setView(int newView) {
        this.lastWidget = newView;
        this.scrollOffset = 0;
        this.clearAndInit();
    }

    // ---------------------------------------------------------------- 按钮

    @Override
    protected void init() {
        this.ensureLoaded();
        // 上次可能因为资源还没同步而没注册上，这里补一次（成功的会跳过）
        if (contributors != null) {
            for (Contributor contributor : contributors) {
                this.measureTexture(contributor);
            }
        }
        this.scrollOffset = 0;
        int texture16 = this.width / 2;
        int buttonW = 200;
        int buttonH = 20;
        int texture17 = 6;
        int doneY = this.height - 40;

        if (this.lastWidget == VIEW_MAIN) {
            // 和原版 CreditsAndAttributionScreen 一样：按钮组在屏幕上方约 15% 处，底部单独一个「完成」
            int y = Math.max(80, this.height * 15 / 100);
            this.addDrawableChild(DrawTextPressableWidget.createWidget11(Text.literal(getSetting39("鸣谢名单", "Credits")),
                    widget -> this.setView(VIEW_THANKS)).createWidget2(null).getValue8(texture16 - buttonW / 2, y, buttonW).createWidget3());
            this.addDrawableChild(DrawTextPressableWidget.createWidget11(Text.literal(getSetting39("著作权说明", "Copyright")),
                    widget -> this.setView(VIEW_COPYRIGHT)).createWidget2(null).getValue8(texture16 - buttonW / 2, y + buttonH + texture17, buttonW).createWidget3());
            this.addDrawableChild(DrawTextPressableWidget.createWidget11(Text.literal(getSetting39("许可协议", "License")),
                    widget -> this.setView(VIEW_LICENSE)).createWidget2(null).getValue8(texture16 - buttonW / 2, y + (buttonH + texture17) * 2, buttonW).createWidget3());
            this.addDrawableChild(DrawTextPressableWidget.createWidget11(Text.literal(getSetting39("完成", "Done")),
                    widget -> this.close()).createWidget2(null).getValue8(texture16 - 100, doneY, 200).createWidget3());
        } else {
            // 分栏页只有「返回」，回主页面
            this.addDrawableChild(DrawTextPressableWidget.createWidget11(Text.literal(getSetting39("返回", "Back")),
                    widget -> this.setView(VIEW_MAIN)).createWidget2(null).getValue8(texture16 - 100, doneY, 200).createWidget3());
        }
    }

    // ---------------------------------------------------------------- 渲染

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // 保留极光背景，再压一层暗色蒙版（原版 credits 那种「背景变暗」的观感）
        if (customMenu()) {
            // 先喂鼠标位置给背景（平滑插值），背景才会跟着鼠标做视差
            TextDrawScreen.getColor21(mouseX, mouseY, this.width, this.height);
            TextDrawScreen.getValue73(context, this.width, this.height);
        }
        context.fill(0, 0, this.width, this.height, 0x88101218);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);

        switch (this.lastWidget) {
            case VIEW_THANKS -> this.renderThanks(context);
            case VIEW_COPYRIGHT -> this.renderCopyright(context, mouseX, mouseY);
            case VIEW_LICENSE -> this.renderLicense(context);
            default -> this.renderMain(context);
        }
    }

    private void renderMain(DrawContext context) {
        int centerX = this.width / 2;
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(mainTitle()), centerX, 30, COLOR_TITLE);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Arc " + me.g255.arc.Arc.VERSION), centerX, 46, COLOR_DIM);
    }

    private void renderThanks(DrawContext context) {
        int centerX = this.width / 2;
        // 底部留给「返回」按钮，内容区裁剪，避免卡片压到按钮上
        context.enableScissor(0, 0, this.width, Math.max(0, this.height - 56));
        int y = 24 - this.scrollOffset;
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(getSetting39("鸣谢名单", "Credits")), centerX, y, COLOR_TITLE);
        y += 26;

        int perRow = this.perRow();
        int cardsWidth = perRow * CARD_W + (perRow - 1) * CARD_GAP;
        int startX = centerX - cardsWidth / 2;

        if (contributors == null || contributors.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal(getSetting39("（list.json 里还没有条目）", "(no entries in list.json)")), centerX, y + 8, COLOR_DIM);
            y += 30;
        } else {
            for (int index55 = 0; index55 < contributors.size(); ++index55) {
                int row = index55 / perRow;
                int color65 = index55 % perRow;
                this.drawCard(context, contributors.get(index55), startX + color65 * (CARD_W + CARD_GAP), y + row * (CARD_H + CARD_GAP));
            }
            y += this.cardRows() * (CARD_H + CARD_GAP);
        }
        context.disableScissor();
        this.contentHeight = y + 60;
    }

    private void renderCopyright(DrawContext context, int mouseX, int mouseY) {
        int centerX = this.width / 2;
        context.enableScissor(0, 0, this.width, Math.max(0, this.height - 56));
        int y = 24 - this.scrollOffset;
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(getSetting39("著作权说明", "Copyright")), centerX, y, COLOR_TITLE);
        y += 26;

        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(getSetting39("开源及协议", "Open Source & License")), centerX, y, COLOR_SECTION);
        y += 16;
        Text color66 = repoLink();
        int linkWidth = this.textRenderer.getWidth(color66);
        int linkX = centerX - linkWidth / 2;
        // 原版就是这样画的：白字 + style 自带下划线，不做 hover 变色
        context.drawTextWithShadow(this.textRenderer, color66, linkX, y, 0xFFFFFFFF);
        this.linkY = y;
        this.linkH = this.textRenderer.fontHeight + 2;
        y += 26;

        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(getSetting39("涉及到的开源项目", "Open Source Projects")), centerX, y, COLOR_SECTION);
        y += 16;
        for (String project : PROJECTS) {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(project), centerX, y, COLOR_BODY);
            y += 12;
        }
        context.disableScissor();
        this.contentHeight = y + 60;
    }

    private void renderLicense(DrawContext context) {
        int centerX = this.width / 2;
        context.enableScissor(0, 0, this.width, Math.max(0, this.height - 56));
        int y = 20 - this.scrollOffset;
        for (String line : LICENSE_LINES) {
            if (line.isEmpty()) {
                y += 6;
                continue;
            }
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(line), centerX, y, COLOR_BODY);
            y += 11;
        }
        context.disableScissor();
        this.contentHeight = y + 60;
    }

    private void drawCard(DrawContext context, Contributor contributor, int x, int y) {
        context.fill(x, y, x + CARD_W, y + CARD_H, 0x66000000);
        context.fill(x, y, x + CARD_W, y + 1, 0x334FC3F7);
        context.fill(x, y + CARD_H - 1, x + CARD_W, y + CARD_H, 0x334FC3F7);

        int avatarX = x + (CARD_W - AVATAR) / 2;
        int avatarY = y + 8;
        context.fill(avatarX - 1, avatarY - 1, avatarX + AVATAR + 1, avatarY + AVATAR + 1, 0x40FFFFFF);
        if (contributor.avatarId != null) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            // 11 参数重载：目标宽高 AVATAR×AVATAR，取样整张 128×128
            context.drawTexture(
                    contributor.avatarId,
                    avatarX, avatarY, AVATAR, AVATAR,
                    0.0F, 0.0F, AVATAR_TEX, AVATAR_TEX,
                    AVATAR_TEX, AVATAR_TEX);
            RenderSystem.disableBlend();
        } else {
            // 解码失败时至少画个首字母，不是一块空白
            String initial = contributor.name.isEmpty() ? "?" : contributor.name.substring(0, 1).toUpperCase();
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(initial),
                    avatarX + AVATAR / 2, avatarY + AVATAR / 2 - 4, 0xFFFFFFFF);
        }

        int nameY = avatarY + AVATAR + 6;
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(contributor.name),
                x + CARD_W / 2, nameY, COLOR_TITLE);
        if (!contributor.description.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(contributor.description),
                    x + CARD_W / 2, nameY + 11, COLOR_DIM);
        }
    }

    // ---------------------------------------------------------------- 输入

    private boolean isInsideLink(double mouseX, double mouseY, int y) {
        int linkWidth = this.textRenderer.getWidth(repoLink());
        int linkX = this.width / 2 - linkWidth / 2;
        return mouseX >= linkX - 6 && mouseX <= linkX + linkWidth + 6
                && mouseY >= y - 2 && mouseY <= y + this.textRenderer.fontHeight + 2;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.lastWidget == VIEW_COPYRIGHT && this.isInsideLink(mouseX, mouseY, this.linkY)) {
            // 原版点带 ClickEvent 的文本就是走 handleTextClick
            this.handleTextClick(Style.EMPTY.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, REPO_URL)));
            return true;
        }
        if (button == 1) {
            if (this.lastWidget == VIEW_MAIN) {
                this.close();
            } else {
                this.setView(VIEW_MAIN);
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int max = Math.max(0, this.contentHeight - (this.height - 70));
        this.scrollOffset = (int) Math.max(0, Math.min(max, this.scrollOffset - verticalAmount * 18));
        return true;
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
