package ru.beggar.berlit.ae2.wireless;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

import appeng.api.AEApi;
import appeng.api.exceptions.FailedConnection;
import appeng.api.networking.IGridConnection;
import appeng.api.networking.IGridNode;

/**
 * Server-side pairing and AE2 link maintenance for wireless connectors and hubs.
 *
 * <p>
 * A wireless link is a real AE2 {@link IGridConnection} between the two endpoint grid nodes. AE2 does
 * not require its connections to be adjacent, so the two networks merge exactly as if a cable ran
 * between them. All links are re-created lazily when chunks load again.
 * </p>
 */
public final class WirelessLinkManager {

    private static final Map<UUID, Target> SELECTED = new HashMap<UUID, Target>();

    private WirelessLinkManager() {}

    private static final class Target {

        private final int dim;
        private final int x;
        private final int y;
        private final int z;

        private Target(int dim, int x, int y, int z) {
            this.dim = dim;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    /** Handles one right-click of the wireless linker on a connector or hub. */
    public static void handleLink(EntityPlayer player, World world, int x, int y, int z) {
        if (player == null || world == null || world.isRemote) return;
        final TileEntity clicked = world.getTileEntity(x, y, z);
        if (!(clicked instanceof TileEntityWirelessConnector) && !(clicked instanceof TileEntityWirelessHub)) {
            return;
        }

        final UUID playerId = player.getUniqueID();
        if (player.isSneaking()) {
            SELECTED.remove(playerId);
            send(player, "berlit.wireless.chat.cleared");
            return;
        }

        final int dim = world.provider.dimensionId;
        Target selected = SELECTED.get(playerId);
        if (selected == null) {
            SELECTED.put(playerId, new Target(dim, x, y, z));
            send(player, "berlit.wireless.chat.selected", x, y, z);
            return;
        }

        if (selected.dim == dim && selected.x == x && selected.y == y && selected.z == z) {
            SELECTED.remove(playerId);
            send(player, "berlit.wireless.chat.cleared");
            return;
        }

        if (selected.dim != dim) {
            SELECTED.remove(playerId);
            send(player, "berlit.wireless.chat.cross_dimension");
            return;
        }

        final TileEntity first = getLoadedTile(world, selected.x, selected.y, selected.z);
        if (!(first instanceof TileEntityWirelessConnector) && !(first instanceof TileEntityWirelessHub)) {
            SELECTED.put(playerId, new Target(dim, x, y, z));
            send(player, "berlit.wireless.chat.first_missing", x, y, z);
            return;
        }

        final boolean firstConnector = first instanceof TileEntityWirelessConnector;
        final boolean secondConnector = clicked instanceof TileEntityWirelessConnector;
        if (!firstConnector && !secondConnector) {
            SELECTED.remove(playerId);
            send(player, "berlit.wireless.chat.hub_hub");
            return;
        }

        if (firstConnector && secondConnector) {
            final TileEntityWirelessConnector a = (TileEntityWirelessConnector) first;
            final TileEntityWirelessConnector b = (TileEntityWirelessConnector) clicked;
            final boolean already = a.getPartnerType() == TileEntityWirelessConnector.PARTNER_CONNECTOR
                && a.isPartnerAt(dim, b.xCoord, b.yCoord, b.zCoord)
                && b.getPartnerType() == TileEntityWirelessConnector.PARTNER_CONNECTOR
                && b.isPartnerAt(dim, a.xCoord, a.yCoord, a.zCoord);
            if (!already) {
                unlinkConnector(a);
                unlinkConnector(b);
                a.setPartner(TileEntityWirelessConnector.PARTNER_CONNECTOR, dim, b.xCoord, b.yCoord, b.zCoord);
                b.setPartner(TileEntityWirelessConnector.PARTNER_CONNECTOR, dim, a.xCoord, a.yCoord, a.zCoord);
                ensureLink(a, b);
                send(
                    player,
                    "berlit.wireless.chat.linked_connectors",
                    a.xCoord,
                    a.yCoord,
                    a.zCoord,
                    b.xCoord,
                    b.yCoord,
                    b.zCoord);
            } else {
                ensureLink(a, b);
                send(player, "berlit.wireless.chat.already");
            }
            SELECTED.remove(playerId);
            return;
        }

        final TileEntityWirelessConnector connector = firstConnector ? (TileEntityWirelessConnector) first
            : (TileEntityWirelessConnector) clicked;
        final TileEntityWirelessHub hub = firstConnector ? (TileEntityWirelessHub) clicked
            : (TileEntityWirelessHub) first;
        linkConnectorToHub(connector, hub);
        send(player, "berlit.wireless.chat.linked_hub", connector.xCoord, connector.yCoord, connector.zCoord);
        SELECTED.remove(playerId);
    }

    private static void linkConnectorToHub(TileEntityWirelessConnector connector, TileEntityWirelessHub hub) {
        final World world = connector.getWorldObj();
        if (world == null) return;
        final int dim = world.provider.dimensionId;

        unlinkConnector(connector);
        connector.setPartner(TileEntityWirelessConnector.PARTNER_HUB, dim, hub.xCoord, hub.yCoord, hub.zCoord);
        hub.addOrUpdateConnector(dim, connector.xCoord, connector.yCoord, connector.zCoord, connector.getCustomName());
        ensureLink(connector, hub);
    }

    /** Removes all links of one connector (its old partner or hub is updated when loaded). */
    public static void unlinkConnector(TileEntityWirelessConnector connector) {
        if (connector == null || !connector.hasPartner()) return;
        final World world = connector.getWorldObj();
        if (world == null) {
            connector.clearPartner();
            return;
        }

        final int dim = worldDim(world);
        final int px = connector.getPartnerX();
        final int py = connector.getPartnerY();
        final int pz = connector.getPartnerZ();
        final TileEntity partner = getLoadedTile(world, px, py, pz);

        if (connector.getPartnerType() == TileEntityWirelessConnector.PARTNER_CONNECTOR) {
            if (partner instanceof TileEntityWirelessConnector) {
                final TileEntityWirelessConnector other = (TileEntityWirelessConnector) partner;
                destroyLink(connector, other);
                if (other.getPartnerType() == TileEntityWirelessConnector.PARTNER_CONNECTOR
                    && other.isPartnerAt(dim, connector.xCoord, connector.yCoord, connector.zCoord)) {
                    other.clearPartner();
                }
            }
        } else if (connector.getPartnerType() == TileEntityWirelessConnector.PARTNER_HUB) {
            if (partner instanceof TileEntityWirelessHub) {
                final TileEntityWirelessHub hub = (TileEntityWirelessHub) partner;
                destroyLink(connector, hub);
                hub.removeConnector(dim, connector.xCoord, connector.yCoord, connector.zCoord);
            }
        }
        connector.clearPartner();
    }

    public static void onConnectorBroken(TileEntityWirelessConnector connector) {
        unlinkConnector(connector);
    }

    public static void onHubBroken(TileEntityWirelessHub hub) {
        if (hub == null) return;
        final World world = hub.getWorldObj();
        if (world != null) {
            final int dim = worldDim(world);
            for (TileEntityWirelessHub.LinkEntry entry : new ArrayList<TileEntityWirelessHub.LinkEntry>(
                hub.getLinks())) {
                final TileEntity tile = getLoadedTile(world, entry.x, entry.y, entry.z);
                if (tile instanceof TileEntityWirelessConnector) {
                    final TileEntityWirelessConnector connector = (TileEntityWirelessConnector) tile;
                    if (connector.getPartnerType() == TileEntityWirelessConnector.PARTNER_HUB
                        && connector.isPartnerAt(dim, hub.xCoord, hub.yCoord, hub.zCoord)) {
                        destroyLink(connector, hub);
                        connector.clearPartner();
                    }
                }
            }
        }
        hub.clearLinks();
    }

    public static void onConnectorRenamed(TileEntityWirelessConnector connector) {
        validateConnector(connector);
    }

    /** Re-creates the link if the partner is loaded and still points back. */
    public static void validateConnector(TileEntityWirelessConnector connector) {
        if (connector == null || !connector.hasPartner()) return;
        final World world = connector.getWorldObj();
        if (world == null || world.isRemote) return;
        final int dim = worldDim(world);
        if (connector.getPartnerDim() != dim) {
            connector.clearPartner();
            return;
        }

        final int px = connector.getPartnerX();
        final int py = connector.getPartnerY();
        final int pz = connector.getPartnerZ();
        if (!isChunkLoaded(world, px, pz)) return;

        final TileEntity partner = world.getTileEntity(px, py, pz);
        if (connector.getPartnerType() == TileEntityWirelessConnector.PARTNER_CONNECTOR) {
            if (!(partner instanceof TileEntityWirelessConnector)) {
                connector.clearPartner();
                return;
            }
            final TileEntityWirelessConnector other = (TileEntityWirelessConnector) partner;
            if (other.getPartnerType() != TileEntityWirelessConnector.PARTNER_CONNECTOR
                || !other.isPartnerAt(dim, connector.xCoord, connector.yCoord, connector.zCoord)) {
                destroyLink(connector, other);
                connector.clearPartner();
                return;
            }
            ensureLink(connector, other);
        } else if (connector.getPartnerType() == TileEntityWirelessConnector.PARTNER_HUB) {
            if (!(partner instanceof TileEntityWirelessHub)) {
                connector.clearPartner();
                return;
            }
            final TileEntityWirelessHub hub = (TileEntityWirelessHub) partner;
            hub.addOrUpdateConnector(
                dim,
                connector.xCoord,
                connector.yCoord,
                connector.zCoord,
                connector.getCustomName());
            ensureLink(connector, hub);
        } else {
            connector.clearPartner();
        }
    }

    /** Shows live names and removes entries whose connector is gone or no longer points at this hub. */
    public static void validateHub(TileEntityWirelessHub hub) {
        if (hub == null) return;
        final World world = hub.getWorldObj();
        if (world == null || world.isRemote) return;
        final int dim = worldDim(world);

        final Iterator<TileEntityWirelessHub.LinkEntry> iterator = hub.getLinks()
            .iterator();
        while (iterator.hasNext()) {
            final TileEntityWirelessHub.LinkEntry entry = iterator.next();
            if (entry.dim != dim) {
                iterator.remove();
                hub.markDirty();
                continue;
            }
            if (!isChunkLoaded(world, entry.x, entry.z)) continue;

            final TileEntity tile = world.getTileEntity(entry.x, entry.y, entry.z);
            if (!(tile instanceof TileEntityWirelessConnector)) {
                iterator.remove();
                hub.markDirty();
                continue;
            }
            final TileEntityWirelessConnector connector = (TileEntityWirelessConnector) tile;
            if (connector.getPartnerType() != TileEntityWirelessConnector.PARTNER_HUB
                || !connector.isPartnerAt(dim, hub.xCoord, hub.yCoord, hub.zCoord)) {
                iterator.remove();
                hub.markDirty();
                continue;
            }
            hub.updateConnectorName(dim, entry.x, entry.y, entry.z, connector.getCustomName());
            ensureLink(connector, hub);
        }
    }

    /** Creates the real AE2 connection between two endpoints if it does not exist yet. */
    public static void ensureLink(TileEntityWirelessEndpoint a, TileEntityWirelessEndpoint b) {
        if (a == null || b == null) return;
        final IGridNode nodeA = a.getLinkNode();
        final IGridNode nodeB = b.getLinkNode();
        if (nodeA == null || nodeB == null || nodeA == nodeB) return;

        for (IGridConnection connection : nodeA.getConnections()) {
            if (connection.getOtherSide(nodeA) == nodeB) return;
        }
        try {
            AEApi.instance()
                .createGridConnection(nodeA, nodeB);
        } catch (FailedConnection ignored) {
            // Security or grid state rejected the link; the next validation tick retries.
        }
    }

    private static void destroyLink(TileEntityWirelessEndpoint a, TileEntityWirelessEndpoint b) {
        if (a == null || b == null) return;
        final IGridNode nodeA = a.getLinkNode();
        final IGridNode nodeB = b.getLinkNode();
        if (nodeA == null || nodeB == null) return;

        final List<IGridConnection> connections = new ArrayList<IGridConnection>();
        for (IGridConnection connection : nodeA.getConnections()) {
            connections.add(connection);
        }
        for (IGridConnection connection : connections) {
            if (connection.getOtherSide(nodeA) == nodeB) {
                connection.destroy();
                break;
            }
        }
    }

    private static boolean isChunkLoaded(World world, int x, int z) {
        return world.getChunkProvider()
            .chunkExists(x >> 4, z >> 4);
    }

    private static TileEntity getLoadedTile(World world, int x, int y, int z) {
        if (world == null || !isChunkLoaded(world, x, z)) return null;
        return world.getTileEntity(x, y, z);
    }

    private static int worldDim(World world) {
        return world.provider.dimensionId;
    }

    private static void send(EntityPlayer player, String key, Object... args) {
        player.addChatMessage(new ChatComponentTranslation(key, args));
    }
}
