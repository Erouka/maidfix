package maidfix;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 车万女仆：酒狐修复 —— 独立附属模组。
 *
 * <p>包含两个可开关的功能：</p>
 * <ul>
 *   <li>主人不误伤女仆（{@link FriendlyFireHandler}）</li>
 *   <li>「法术战斗 / 远程法术」任务没有目标时游走（{@code maidfix.mixin.SpellTaskWanderMixin}）</li>
 * </ul>
 *
 * <p>构造参数用 FML 支持的注入类型 {@link ModContainer}（FMLModContainer 只允许一个公开构造器，
 * 且参数必须是 IEventBus / ModContainer / FMLModContainer / Dist 之一）。</p>
 */
@Mod(MaidFixMod.MOD_ID)
public final class MaidFixMod {

    public static final String MOD_ID = "maidfix";

    public MaidFixMod(ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, MaidFixConfig.SPEC);

        NeoForge.EVENT_BUS.addListener(FriendlyFireHandler::onIncomingDamage);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            maidfix.client.MaidFixClient.registerConfigScreen(container);
        }
    }
}
