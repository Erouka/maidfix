package maidfix;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * 补丁 1：主人（以及同队且关闭友伤的玩家）打不到自己的女仆。
 *
 * <p>TLM 自己的 {@code EntityMaid#hurt} 对友方玩家只做 1/5（最多 2 点）的削弱，
 * 这里在 NeoForge 的受伤事件上直接取消，等于「不掉血、不受击、不打断」。</p>
 */
public final class FriendlyFireHandler {

    private FriendlyFireHandler() {
    }

    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!MaidFixConfig.ENABLE_FRIENDLY_FIRE_FIX.getAsBoolean()) {
            return;
        }
        if (!(event.getEntity() instanceof EntityMaid maid)) {
            return;
        }
        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof Player player && maid.isAlliedTo(player)) {
            event.setCanceled(true);
        }
    }
}
