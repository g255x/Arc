package me.g255.arc.client.satin;

/**
 * 上游 OpenHachimi 的启动期校验（检查是否带 {@code -noverify}，并弹 Swing 对话框提示
 * "early access / no permissions"）。
 *
 * <p>移植为 Arc 后整体停用：不再弹任何对话框，也不再读取 JVM 启动参数，
 * 避免与 Arc 的发行方式冲突、阻塞启动。
 */
public class Checks {
    public static void getValue97() {
    }

    public static void check() {
    }
}
