package maidfix;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 两个功能的开关，都会在「模组列表 → 车万女仆：酒狐修复 → 配置」里显示。
 *
 * <p>配置项名字保持扁平（不 push 分组），这样 NeoForge 自动生成的配置界面
 * 翻译键就是 {@code maidfix.configuration.<name>}，比较直观。</p>
 */
public final class MaidFixConfig {

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLE_FRIENDLY_FIRE_FIX;
    public static final ModConfigSpec.BooleanValue ENABLE_SPELL_TASK_WANDER;
    public static final ModConfigSpec.BooleanValue WANDER_ONLY_WHEN_NO_TARGET;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.translation("maidfix.configuration");

        ENABLE_FRIENDLY_FIRE_FIX = builder
                .comment("开启后，主人（以及同队且关闭友伤的玩家）对女仆造成的伤害完全无效：不掉血、不播受击音、不打断动作。",
                        "Makes damage from the maid's owner (and allied players) completely ineffective.")
                .define("enableFriendlyFireFix", true);

        ENABLE_SPELL_TASK_WANDER = builder
                .comment("开启后，「法术战斗 / 远程法术」任务在没有目标时会像原版任务一样在活动范围内游走。",
                        "Lets maids on the spell-combat tasks wander around when they have no target.")
                .define("enableSpellTaskWander", true);

        WANDER_ONLY_WHEN_NO_TARGET = builder
                .comment("只在完全没有攻击目标时才游走；有目标时保持原位，避免施法间隙乱走。",
                        "Only wander when there is no attack target at all; stay in place while fighting.")
                .define("wanderOnlyWhenNoTarget", true);

        SPEC = builder.build();
    }

    private MaidFixConfig() {
    }
}
