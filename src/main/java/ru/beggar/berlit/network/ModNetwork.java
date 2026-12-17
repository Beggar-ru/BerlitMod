package ru.beggar.berlit.network;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public final class ModNetwork {

    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel("berlit");

    private ModNetwork() {}

    public static void init() {
        INSTANCE.registerMessage(MachineSyncHandler.class, PacketMachineSync.class, 0, Side.CLIENT);
        INSTANCE.registerMessage(SpawnerSyncHandler.class, PacketSpawnerSync.class, 1, Side.CLIENT);
        INSTANCE.registerMessage(PacketEncode.Handler.class, PacketEncode.class, 3, Side.SERVER);
        INSTANCE.registerMessage(PacketCraft.Handler.class, PacketCraft.class, 4, Side.SERVER);
        INSTANCE.registerMessage(ReplicatorSyncHandler.class, PacketReplicatorSync.class, 5, Side.CLIENT);
        INSTANCE.registerMessage(PacketReplicatorAction.Handler.class, PacketReplicatorAction.class, 6, Side.SERVER);
        INSTANCE.registerMessage(DigitalSyncHandler.class, PacketDigitalSync.class, 7, Side.CLIENT);
        INSTANCE.registerMessage(DigitalFilterSyncHandler.class, PacketDigitalFilterSync.class, 8, Side.CLIENT);
        INSTANCE.registerMessage(
            PacketDigitalFilterRequest.Handler.class,
            PacketDigitalFilterRequest.class,
            9,
            Side.SERVER);
        INSTANCE
            .registerMessage(PacketDigitalFilterToggle.Handler.class, PacketDigitalFilterToggle.class, 10, Side.SERVER);
        INSTANCE.registerMessage(PacketArmorSetting.Handler.class, PacketArmorSetting.class, 11, Side.SERVER);
        INSTANCE.registerMessage(PacketArmorSettingSync.Handler.class, PacketArmorSettingSync.class, 12, Side.CLIENT);
        INSTANCE.registerMessage(
            PacketConnectorSyncRequest.Handler.class,
            PacketConnectorSyncRequest.class,
            13,
            Side.SERVER);
        INSTANCE.registerMessage(PacketConnectorSync.Handler.class, PacketConnectorSync.class, 14, Side.CLIENT);
        INSTANCE.registerMessage(PacketConnectorName.Handler.class, PacketConnectorName.class, 15, Side.SERVER);
        INSTANCE.registerMessage(PacketHubRequest.Handler.class, PacketHubRequest.class, 16, Side.SERVER);
        INSTANCE.registerMessage(PacketHubSync.Handler.class, PacketHubSync.class, 17, Side.CLIENT);
        INSTANCE.registerMessage(
            PacketLevelMaintainerRequest.Handler.class,
            PacketLevelMaintainerRequest.class,
            18,
            Side.SERVER);
        INSTANCE
            .registerMessage(PacketLevelMaintainerSync.Handler.class, PacketLevelMaintainerSync.class, 19, Side.CLIENT);
        INSTANCE
            .registerMessage(PacketLevelMaintainerSet.Handler.class, PacketLevelMaintainerSet.class, 20, Side.SERVER);
    }
}
