package com.liangforstudy.deaththekid.network;

import com.liangforstudy.deaththekid.client.ClientPacketHandler;
import com.liangforstudy.deaththekid.platform.PlatformNetwork;
import com.liangforstudy.deaththekid.server.MeisterModeHandler;
import com.liangforstudy.deaththekid.skill.SkillCaster;
import com.liangforstudy.deaththekid.weapon.Shooter;
import com.liangforstudy.deaththekid.weapon.Trigger;

/**
 * Every packet of the mod's channel: client-to-server input (shots, skills, keybinds) and
 * server-to-client sync (mana, rank, pistol health). Registered once at common setup.
 */
public final class ModPackets {
    /** Bump whenever packets are added or changed, so mismatched clients and servers refuse to connect. */
    public static final String PROTOCOL_VERSION = "4";

    /** Keep this order: Forge numbers packets in registration order. */
    public static void register(PlatformNetwork network) {
        network.registerToClient("sync_kid_data", SyncKidDataPacket.class,
                SyncKidDataPacket::encode, SyncKidDataPacket::decode,
                packet -> ClientPacketHandler.handleKidDataSync(packet.data()));
        network.registerToServer("toggle_meister_mode", ToggleMeisterModePacket.class,
                ToggleMeisterModePacket::encode, ToggleMeisterModePacket::decode,
                (packet, player) -> MeisterModeHandler.toggle(player));
        network.registerToServer("cast_skill", CastSkillPacket.class,
                CastSkillPacket::encode, CastSkillPacket::decode,
                (packet, player) -> SkillCaster.onPacket(player, packet.slot()));
        network.registerToClient("skill_cooldowns", SkillCooldownsPacket.class,
                SkillCooldownsPacket::encode, SkillCooldownsPacket::decode,
                packet -> ClientPacketHandler.handleSkillCooldowns(packet.ticks()));
        network.registerToServer("fire", FirePacket.class,
                FirePacket::encode, FirePacket::decode,
                (packet, player) -> Trigger.byIndex(packet.trigger()).ifPresent(trigger -> Shooter.pull(player, trigger)));
    }

    private ModPackets() {}
}
