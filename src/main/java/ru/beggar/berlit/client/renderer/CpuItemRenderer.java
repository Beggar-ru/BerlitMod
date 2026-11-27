package ru.beggar.berlit.client.renderer;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ru.beggar.berlit.ae2.BlockCraftingCpuBlock;

/**
 * Draws CPU blocks as normal 3D cubes wherever an item form is visible.
 *
 * <p>
 * AE2's {@code WorldRender.renderInventoryBlock} is intentionally empty, because AE2 registers its
 * own item renderer for its blocks. Berlit's CPU parts are registered with a plain {@code ItemBlock},
 * so without this renderer the held and dropped item would fall through to that empty handler and
 * disappear. The inventory slot needs the same cube, but the first-person and entity paths are just as
 * important.
 */
@SideOnly(Side.CLIENT)
public class CpuItemRenderer implements IItemRenderer {

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.INVENTORY || type == ItemRenderType.EQUIPPED
            || type == ItemRenderType.EQUIPPED_FIRST_PERSON
            || type == ItemRenderType.ENTITY;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return true;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        if (!handleRenderType(item, type)) return;

        RenderBlocks renderer = (RenderBlocks) data[0];
        Block block = Block.getBlockFromItem(item.getItem());
        if (block == null) return;

        // Forge already shifts equipped blocks by -0.5 before calling us, while renderBlockAsItem
        // centres its cube by itself. Cancel that one shift so the held cube sits exactly where a
        // vanilla block would; the entity and inventory paths do not get the helper shift.
        boolean equipped = type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
        if (equipped) {
            GL11.glPushMatrix();
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        }

        BlockCraftingCpuBlock.renderingItem = true;
        try {
            renderer.renderBlockAsItem(block, item.getItemDamage(), 1.0F);
        } finally {
            BlockCraftingCpuBlock.renderingItem = false;
            if (equipped) GL11.glPopMatrix();
        }
    }
}
