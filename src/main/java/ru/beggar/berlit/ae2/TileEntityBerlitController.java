package ru.beggar.berlit.ae2;

import appeng.tile.networking.TileController;

/**
 * Marker controller tile. It behaves exactly like AE2's controller, but the grid mixins recognise it
 * and lift the per-face channel cap; the controller validator also allows a 10x10x10 frame.
 */
public class TileEntityBerlitController extends TileController {
}
