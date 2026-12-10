package ru.beggar.berlit.client.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ru.beggar.berlit.armor.ArmorSet;

/**
 * Custom infinity armour model. The supplied 128x128 model sheets are 2x versions of the classic
 * 64x64 biped layout, so the UV offsets stay at 64x64 while the actual texture is high resolution.
 *
 * <p>
 * The base shell is drawn with the armour texture, then an emissive overlay (eyes/gems) is drawn with
 * additive blending. While the chestplate is worn and the player is flying, two flat wing planes are
 * drawn from the wing sheet and a second additive pass adds their glow.
 */
@SideOnly(Side.CLIENT)
public class ModelArmorInfinity extends ModelBiped {

    private static final ResourceLocation BASE = new ResourceLocation("berlit", "textures/models/infinity_armor.png");
    private static final ResourceLocation EYES = new ResourceLocation(
        "berlit",
        "textures/models/infinity_armor_eyes.png");
    private static final ResourceLocation WING = new ResourceLocation(
        "berlit",
        "textures/models/infinity_armor_wing.png");
    private static final ResourceLocation WING_GLOW = new ResourceLocation(
        "berlit",
        "textures/models/infinity_armor_wingglow.png");

    private static final ModelArmorInfinity ARMOR = new ModelArmorInfinity(1.0F, false);
    private static final ModelArmorInfinity LEGS = new ModelArmorInfinity(0.5F, true);

    private final ModelBiped glow;
    private final ModelRenderer[] baseWings;
    private final ModelRenderer[] glowWings;

    private boolean wingsVisible;
    private boolean fullSet;

    public ModelArmorInfinity(float expand, boolean legs) {
        super(expand, 0, 64, 64);
        buildParts(this, expand, legs ? 32 : 0);

        this.glow = new ModelBiped(expand, 0, 64, 64);
        buildParts(this.glow, expand, legs ? 32 : 0);

        this.baseWings = createWings(this);
        this.glowWings = createWings(this.glow);
    }

    public static ModelBiped getModel(EntityLivingBase entity, ItemStack stack, int armorSlot) {
        ModelArmorInfinity model = armorSlot == 2 ? LEGS : ARMOR;
        model.update(entity, stack, armorSlot);
        return model;
    }

    private static void buildParts(ModelBiped model, float expand, int legoffset) {
        model.bipedHead = part(model, 0, legoffset, -4.0F, -8.0F, -4.0F, 8, 8, 8, expand, 0.0F, 0.0F, 0.0F);
        model.bipedHeadwear = part(model, 32, legoffset, -4.0F, -8.0F, -4.0F, 8, 8, 8, expand * 0.5F, 0.0F, 0.0F, 0.0F);
        model.bipedBody = part(model, 16, 16 + legoffset, -4.0F, 0.0F, -2.0F, 8, 12, 4, expand, 0.0F, 0.0F, 0.0F);
        model.bipedRightArm = part(model, 40, 16 + legoffset, -3.0F, -2.0F, -2.0F, 4, 12, 4, expand, -5.0F, 2.0F, 0.0F);
        model.bipedLeftArm = part(model, 40, 16 + legoffset, -1.0F, -2.0F, -2.0F, 4, 12, 4, expand, 5.0F, 2.0F, 0.0F);
        model.bipedLeftArm.mirror = true;
        model.bipedRightLeg = part(model, 0, 16 + legoffset, -2.0F, 0.0F, -2.0F, 4, 12, 4, expand, -1.9F, 12.0F, 0.0F);
        model.bipedLeftLeg = part(model, 0, 16 + legoffset, -2.0F, 0.0F, -2.0F, 4, 12, 4, expand, 1.9F, 12.0F, 0.0F);
        model.bipedLeftLeg.mirror = true;
        model.bipedCloak = new ModelRenderer(model, 0, 0);
        model.bipedCloak.showModel = false;
        model.bipedEars = new ModelRenderer(model, 24, 0);
        model.bipedEars.showModel = false;
    }

    private static ModelRenderer part(ModelBiped model, int u, int v, float x, float y, float z, int width, int height,
        int depth, float expand, float rotationX, float rotationY, float rotationZ) {
        ModelRenderer renderer = new ModelRenderer(model, u, v);
        renderer.addBox(x, y, z, width, height, depth, expand);
        renderer.setRotationPoint(rotationX, rotationY, rotationZ);
        return renderer;
    }

    private static ModelRenderer[] createWings(ModelBiped model) {
        ModelRenderer left = new ModelRenderer(model, 0, 0);
        left.mirror = true;
        left.addBox(0.0F, -11.6F, 0.0F, 0, 32, 32);
        left.setRotationPoint(-1.5F, 0.0F, 2.0F);
        left.rotateAngleY = (float) (Math.PI * 0.4D);
        model.bipedBody.addChild(left);

        ModelRenderer right = new ModelRenderer(model, 0, 0);
        right.addBox(0.0F, -11.6F, 0.0F, 0, 32, 32);
        right.setRotationPoint(1.5F, 0.0F, 2.0F);
        right.rotateAngleY = (float) (-Math.PI * 0.4D);
        model.bipedBody.addChild(right);
        return new ModelRenderer[] { left, right };
    }

    private void update(EntityLivingBase entity, ItemStack stack, int armorSlot) {
        boolean hat = armorSlot == 0;
        boolean chest = armorSlot == 1;
        boolean legsSlot = armorSlot == 2;
        boolean foot = armorSlot == 3;

        this.fullSet = entity instanceof EntityPlayer && ArmorSet.isFullSet((EntityPlayer) entity);
        this.wingsVisible = chest && fullSet
            && entity instanceof EntityPlayer
            && ((EntityPlayer) entity).capabilities.isFlying;

        setVisibility(this, hat, chest, legsSlot, foot, wingsVisible);
        setVisibility(glow, hat, chest, legsSlot, foot, wingsVisible);
        showWings(baseWings, wingsVisible);
        showWings(glowWings, wingsVisible);

        this.isSneak = entity.isSneaking();
        this.isRiding = entity.isRiding();
        this.isChild = entity.isChild();
        this.heldItemRight = 0;
        this.aimedBow = false;
        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            this.heldItemRight = player.getEquipmentInSlot(0) != null ? 1 : 0;
            this.aimedBow = player.getItemInUseCount() > 0 && player.getEquipmentInSlot(0) != null
                && player.getEquipmentInSlot(0)
                    .getItemUseAction() == net.minecraft.item.EnumAction.bow;
        }
    }

    private static void setVisibility(ModelBiped model, boolean hat, boolean chest, boolean legs, boolean foot,
        boolean wings) {
        model.bipedHead.showModel = hat;
        model.bipedHeadwear.showModel = hat;
        model.bipedBody.showModel = chest || wings;
        model.bipedRightArm.showModel = chest && !wings;
        model.bipedLeftArm.showModel = chest && !wings;
        model.bipedRightLeg.showModel = legs || foot;
        model.bipedLeftLeg.showModel = legs || foot;
        model.bipedCloak.showModel = false;
        model.bipedEars.showModel = false;
    }

    private static void showWings(ModelRenderer[] wings, boolean visible) {
        if (wings == null) return;
        for (ModelRenderer wing : wings) {
            if (wing != null) wing.showModel = visible;
        }
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        if (wingsVisible) {
            bind(WING);
            GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
            GL11.glDisable(GL11.GL_CULL_FACE);
            super.render(entity, f, f1, f2, f3, f4, f5);
            renderGlow(entity, f, f1, f2, f3, f4, f5, WING_GLOW);
            GL11.glPopAttrib();
        } else {
            bind(BASE);
            super.render(entity, f, f1, f2, f3, f4, f5);
            renderGlow(entity, f, f1, f2, f3, f4, f5, EYES);
        }
    }

    private void renderGlow(Entity entity, float f, float f1, float f2, float f3, float f4, float f5,
        ResourceLocation texture) {
        copyAngles(this, glow);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glDepthMask(false);

        float time = Minecraft.getMinecraft().theWorld == null ? 0.0F
            : Minecraft.getMinecraft().theWorld.getWorldTime();
        float pulse = (float) (Math.sin(time / 10.0D) * 0.5D + 0.5D);
        GL11.glColor4f(fullSet ? 0.95F : 0.84F, 1.0F, 0.95F, 0.25F + 0.55F * pulse);
        bind(texture);
        glow.render(entity, f, f1, f2, f3, f4, f5);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopAttrib();
    }

    private static void copyAngles(ModelBiped source, ModelBiped target) {
        target.bipedHead.rotateAngleX = source.bipedHead.rotateAngleX;
        target.bipedHead.rotateAngleY = source.bipedHead.rotateAngleY;
        target.bipedHead.rotateAngleZ = source.bipedHead.rotateAngleZ;
        target.bipedHeadwear.rotateAngleX = source.bipedHeadwear.rotateAngleX;
        target.bipedHeadwear.rotateAngleY = source.bipedHeadwear.rotateAngleY;
        target.bipedHeadwear.rotateAngleZ = source.bipedHeadwear.rotateAngleZ;
        target.bipedBody.rotateAngleX = source.bipedBody.rotateAngleX;
        target.bipedBody.rotateAngleY = source.bipedBody.rotateAngleY;
        target.bipedBody.rotateAngleZ = source.bipedBody.rotateAngleZ;
        target.bipedRightArm.rotateAngleX = source.bipedRightArm.rotateAngleX;
        target.bipedRightArm.rotateAngleY = source.bipedRightArm.rotateAngleY;
        target.bipedRightArm.rotateAngleZ = source.bipedRightArm.rotateAngleZ;
        target.bipedLeftArm.rotateAngleX = source.bipedLeftArm.rotateAngleX;
        target.bipedLeftArm.rotateAngleY = source.bipedLeftArm.rotateAngleY;
        target.bipedLeftArm.rotateAngleZ = source.bipedLeftArm.rotateAngleZ;
        target.bipedRightLeg.rotateAngleX = source.bipedRightLeg.rotateAngleX;
        target.bipedRightLeg.rotateAngleY = source.bipedRightLeg.rotateAngleY;
        target.bipedRightLeg.rotateAngleZ = source.bipedRightLeg.rotateAngleZ;
        target.bipedLeftLeg.rotateAngleX = source.bipedLeftLeg.rotateAngleX;
        target.bipedLeftLeg.rotateAngleY = source.bipedLeftLeg.rotateAngleY;
        target.bipedLeftLeg.rotateAngleZ = source.bipedLeftLeg.rotateAngleZ;
        target.isSneak = source.isSneak;
        target.isRiding = source.isRiding;
        target.isChild = source.isChild;
        target.heldItemRight = source.heldItemRight;
        target.aimedBow = source.aimedBow;
    }

    private static void bind(ResourceLocation texture) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(texture);
    }
}
