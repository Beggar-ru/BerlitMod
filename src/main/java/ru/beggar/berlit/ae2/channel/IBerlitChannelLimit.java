package ru.beggar.berlit.ae2.channel;

/**
 * Implemented by Berlit grid hosts that define their own channel capacity (cables, wireless connectors,
 * the wireless hub). The GridNode/GridConnection mixins use it instead of AE2's 8/32 defaults.
 */
public interface IBerlitChannelLimit {

    /** Number of channels this node/connection can carry. */
    int getChannelCapacity();
}
