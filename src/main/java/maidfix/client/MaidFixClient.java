package maidfix.client;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/**
 * 客户端专用的配置界面注册：让「模组列表 → 车万女仆：酒狐修复 → 配置」按钮
 * 打开 NeoForge 自动生成的配置页（两个开关直接可点）。
 */
public final class MaidFixClient {

    private MaidFixClient() {
    }

    public static void registerConfigScreen(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (IConfigScreenFactory) (modContainer, parent) -> new ConfigurationScreen(modContainer, parent));
    }
}
