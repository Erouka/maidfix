package maidfix.mixin;

import net.neoforged.fml.ModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * 只在该模组对应的目标模组存在时才应用 mixin：
 * <ul>
 *   <li>万法皆通（touhou_little_maid_spell）没装 → 跳过法术任务游走 mixin，不报错；</li>
 *   <li>车万女仆是本模组的必需依赖，误伤逻辑走事件、不用 mixin。</li>
 * </ul>
 */
public final class MaidFixMixinPlugin implements IMixinConfigPlugin {

    @Override
    public void onLoad(String mixinPackage) {
        // nothing to do
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.endsWith(".SpellTaskWanderMixin")) {
            ModList modList = ModList.get();
            // 目标类不存在时这个回调根本不会被调用；ModList 还没就绪时按“应用”处理即可。
            return modList == null || modList.isLoaded("touhou_little_maid_spell");
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
        // nothing to do
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        // nothing to do
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        // nothing to do
    }
}
