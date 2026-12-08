package com.liangforstudy.deaththekid.skill;

import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.platform.Platform;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

/** Server side of casting: the key's packet and {@code /dtk cast} both end in {@link #cast}. */
public final class SkillCaster {

    /** A cast packet arrived. Unknown slots, and all but the first packet in a tick, are dropped. */
    public static void onPacket(ServerPlayer player, int slot) {
        Optional<Skill> skill = Skill.bySlot(slot);
        if (skill.isEmpty()) return;
        boolean first = Platform.kidData(player)
                .map(data -> data.claimCastTick(player.server.getTickCount())).orElse(false);
        if (first) cast(player, skill.get());
    }

    /** Casts the skill if the server's checks allow it; otherwise says why and re-syncs the client. */
    public static CastResult cast(Player player, Skill skill) {
        Optional<KidData> maybe = Platform.kidData(player);
        if (maybe.isEmpty()) return CastResult.NOT_ALLOWED;
        KidData data = maybe.get();

        CastResult result = SkillRules.tryPay(skill, data, player.isAlive(), player.isSpectator());
        if (result == CastResult.SUCCESS) {
            SkillActions.of(skill).accept(player);
        } else {
            player.displayClientMessage(Component.translatable(result.messageKey(),
                    Component.translatable(skill.nameKey())), true);
            data.markDirty(); // the client may be out of date: full sync at the end of this tick
        }
        return result;
    }

    private SkillCaster() {}
}
