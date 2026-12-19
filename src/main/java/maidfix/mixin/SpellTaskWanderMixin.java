package maidfix.mixin;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import maidfix.MaidFixConfig;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 补丁 2：让「法术战斗 / 远程法术」任务在没有目标时也会游走。
 *
 * <p>TLM 的 MaidBrain 只有在 {@code IMaidTask#enableLookAndRandomWalk()} 返回 true 时
 * 才会挂上「看向附近生物 + RandomStroll 随机游走」（优先级 20）。万法皆通把这两个
 * 法术任务的该开关写死成 false，于是没有目标时女仆只会站着。</p>
 *
 * <p>这里在方法头接管返回值：</p>
 * <ul>
 *   <li>开关关掉 → 不干预，保持万法皆通原本的“站桩”；</li>
 *   <li>{@code wanderOnlyWhenNoTarget = true}（默认）→ 只有完全没有攻击目标时才允许游走；
 *       有目标时返回 false，施法间隙也不会乱走；</li>
 *   <li>{@code wanderOnlyWhenNoTarget = false} → 一直允许游走（等同直接改 jar 的效果）。</li>
 * </ul>
 *
 * <p>用 {@code targets} 字符串写目标类，这样万法皆通缺失时也不会因为类字面量而报错，
 * 是否应用由 {@link MaidFixMixinPlugin} 决定。</p>
 */
@Mixin(targets = "com.github.yimeng261.maidspell.task.SpellCombatMeleeTask", remap = false)
public abstract class SpellTaskWanderMixin {

    @Inject(method = "enableLookAndRandomWalk", at = @At("HEAD"), cancellable = true, remap = false)
    private void maidfix$enableWanderOnlyWhenIdle(EntityMaid maid, CallbackInfoReturnable<Boolean> cir) {
        if (!MaidFixConfig.ENABLE_SPELL_TASK_WANDER.getAsBoolean()) {
            return;
        }
        boolean onlyWhenNoTarget = MaidFixConfig.WANDER_ONLY_WHEN_NO_TARGET.getAsBoolean();
        if (!onlyWhenNoTarget) {
            cir.setReturnValue(true);
            return;
        }
        boolean noTarget = maid.getBrain() == null
                || !maid.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET);
        cir.setReturnValue(noTarget);
    }
}
