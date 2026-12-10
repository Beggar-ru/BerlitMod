package ru.beggar.berlit.ae2;

/** Marker installed on AE2 grids that contain a Berlit ME Controller. */
public interface IBerlitInfiniteGrid {

    /** Practical "infinite" cap that still fits AE2's 24-bit per-connection channel counter. */
    int CHANNEL_LIMIT = 1_000_000;

    boolean berlit$isInfinite();
}
