package ru.beggar.berlit.ae2.cable;

import ru.beggar.berlit.ae2.channel.IBerlitChannelLimit;

/** Implemented by the Berlit ME cables; the grid mixins use it for channel capacities and routing rules. */
public interface IBerlitCable extends IBerlitChannelLimit {

    /** True for the high-capacity trunk cable that only connects to controllers and other cables. */
    boolean isTrunkCable();

    /** Requests a client update of the cable bus (connection shape, power and used channels). */
    void markForUpdate();
}
