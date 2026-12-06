package com.liangforstudy.deaththekid.network;

import com.liangforstudy.deaththekid.client.ClientPacketHandler;
import com.liangforstudy.deaththekid.platform.PlatformNetwork;
import com.liangforstudy.deaththekid.server.MeisterModeHandler;

/**
 * Every packet of the mod's channel: client-to-server input (shots, skills, keybinds) and
 * server-to-client sync (mana, rank, pistol health). Registered once at common setup.
 */
public final class ModPackets {
    /** Bump whenever packets are added or changed, so mismatched clients and servers refuse to connect. */
    public static final String PROTOCOL_VERSION = "2";

    /** Keep this order: Forge numbers packets in registration order. */
    public static void register(PlatformNetwork network) {
        network.registerToClient("sync_kid_data", SyncKidDataPacket.class,
                SyncKidDataPacket::encode, SyncKidDataPacket::decode,
                packet -> ClientPacketHandler.handleKidDataSync(packet.data()));
        network.registerToServer("toggle_meister_mode", ToggleMeisterModePacket.class,
                ToggleMeisterModePacket::encode, ToggleMeisterModePacket::decode,
                (packet, player) -> MeisterModeHandler.toggle(player));
    }

    private ModPackets() {}
}
