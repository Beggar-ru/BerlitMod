package ru.beggar.berlit;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import ru.beggar.berlit.armor.ArmorAbilityHandler;
import ru.beggar.berlit.armor.ItemInfinityArmor;
import ru.beggar.berlit.block.BlockMatterGenerator;
import ru.beggar.berlit.block.BlockMolecularTransformer;
import ru.beggar.berlit.block.BlockProcessingMachine;
import ru.beggar.berlit.block.BlockReplicator;
import ru.beggar.berlit.block.BlockSpawner;
import ru.beggar.berlit.block.BlockSpawnerT2;
import ru.beggar.berlit.block.BlockSuperChest;
import ru.beggar.berlit.block.BlockTestGenerator;
import ru.beggar.berlit.gui.GuiHandler;
import ru.beggar.berlit.item.ItemAccelerator;
import ru.beggar.berlit.item.ItemComponent;
import ru.beggar.berlit.item.ItemEntityCard;
import ru.beggar.berlit.item.ItemMatter;
import ru.beggar.berlit.item.ItemSpawnerCore;
import ru.beggar.berlit.item.ItemStackUpgrade;
import ru.beggar.berlit.machine.MachineRecipes;
import ru.beggar.berlit.machine.MachineType;
import ru.beggar.berlit.matter.MatterType;
import ru.beggar.berlit.network.ModNetwork;
import ru.beggar.berlit.recipe.MolecularRecipes;
import ru.beggar.berlit.recipe.ReplicatorRecipes;
import ru.beggar.berlit.spawner.EntityRegistry;
import ru.beggar.berlit.spawner.UpgradeRegistry;
import ru.beggar.berlit.tileentity.TileEntityMatterGenerator;
import ru.beggar.berlit.tileentity.TileEntityMolecularTransformer;
import ru.beggar.berlit.tileentity.TileEntityReplicator;
import ru.beggar.berlit.tileentity.TileEntitySpawner;
import ru.beggar.berlit.tileentity.TileEntitySpawnerT2;
import ru.beggar.berlit.tileentity.TileEntitySuperChest;
import ru.beggar.berlit.tileentity.TileEntityTestGenerator;

@Mod(
    modid = Berlit.MODID,
    name = Berlit.MOD_NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "after:appliedenergistics2;after:AdvancedSolarPanel")
public class Berlit {

    public static final String MODID = "berlit";
    public static final String MOD_NAME = "Berlit";
    public static final Logger LOG = LogManager.getLogger(MODID);

    /** Creative inventory tab, redstone dust as the tab icon. */
    public static final CreativeTabs TAB = new CreativeTabs(MODID) {

        @Override
        public Item getTabIconItem() {
            return Items.redstone;
        }
    };

    @Mod.Instance(MODID)
    public static Berlit instance;

    public static BlockMolecularTransformer molecularTransformer;
    public static BlockReplicator replicator;
    public static BlockTestGenerator testGenerator;
    public static BlockSpawner spawner;
    public static BlockSpawnerT2 spawnerT2;
    public static ru.beggar.berlit.block.BlockDigitalSpawner digitalSpawner;
    public static ItemEntityCard entityCard;
    public static ItemInfinityArmor infinityHelmet;
    public static ItemInfinityArmor infinityChest;
    public static ItemInfinityArmor infinityLegs;
    public static ItemInfinityArmor infinityBoots;
    public static ItemAccelerator acceleratorT2;
    public static ItemAccelerator acceleratorT3;
    public static ItemComponent quantumCoreT1;
    public static ItemComponent quantumCoreT2;
    public static ItemComponent reinforcedPlate;
    public static ItemSpawnerCore spawnerCore1;
    public static ItemSpawnerCore spawnerCore2;
    public static ItemSpawnerCore spawnerCore3;
    public static BlockProcessingMachine macerator;
    public static BlockProcessingMachine compressor;
    public static BlockProcessingMachine metalExtruder;
    public static BlockProcessingMachine metalRoller;
    public static BlockProcessingMachine electricFurnace;
    public static BlockSuperChest superChest;
    public static int molecularTransformerRenderId = -1;
    public static ru.beggar.berlit.ae2.BlockAvaritiaAssembler avaritiaAssembler;
    public static ru.beggar.berlit.ae2.BlockDigitalCraftingMachine digitalAvaritiaAssembler;
    public static ru.beggar.berlit.ae2.BlockDigitalCraftingMachine digitalNeutronCompressor;
    public static ru.beggar.berlit.ae2.BlockCraftingStorageCustom[] craftingStorages;
    public static ru.beggar.berlit.ae2.BlockCraftingCoProcessor[] craftingProcessors;
    public static ru.beggar.berlit.ae2.iface.BlockBigInterface[] bigInterfaces;
    public static ru.beggar.berlit.ae2.iface.ItemBigInterfacePart bigInterfacePart;
    public static ru.beggar.berlit.ae2.BlockFastAssembler fastAssembler;
    public static ru.beggar.berlit.ae2.BlockBerlitController berlitController;
    public static ru.beggar.berlit.ae2.BlockPatternEncoder patternEncoder;
    public static net.minecraft.item.Item digitalPattern;
    public static final java.util.Map<MachineType, net.minecraft.block.Block> digitalMachineBlocks = new java.util.EnumMap<MachineType, net.minecraft.block.Block>(
        MachineType.class);
    public static ru.beggar.berlit.machine.BlockNeutronCompressor neutronCompressor;
    public static ru.beggar.berlit.machine.BlockCobbleGenerator cobbleGenerator;
    public static ru.beggar.berlit.machine.BlockCobbleGenerator cobbleGeneratorMk2;
    public static ru.beggar.berlit.machine.BlockCobbleGenerator cobbleGeneratorMk3;
    public static ru.beggar.berlit.machine.BlockMolecularFarm molecularFarm;
    public static ru.beggar.berlit.item.ItemEasterCoin easterCoin;
    public static ru.beggar.berlit.item.ItemGarlic garlic;
    public static ru.beggar.berlit.item.ItemGreenJacket greenJacket;
    public static ru.beggar.berlit.block.BlockGarlicCrop garlicCrop;
    public static ru.beggar.berlit.block.BlockNetherStar netherStarBlock;
    public static ru.beggar.berlit.ae2.ItemInfinityCell infinityCell;
    public static net.minecraft.item.Item infinityFluidCell;
    public static ru.beggar.berlit.ae2.cable.ItemBerlitCable cables;
    public static ru.beggar.berlit.ae2.wireless.BlockWirelessConnector[] wirelessConnectors;
    public static ru.beggar.berlit.ae2.wireless.BlockWirelessHub wirelessHub;
    public static ru.beggar.berlit.ae2.wireless.ItemWirelessLinker wirelessLinker;
    public static ru.beggar.berlit.ae2.level.BlockLevelMaintainer levelMaintainer;
    public static ItemStackUpgrade stackUpgrade;
    public static BlockMatterGenerator[] matterGenerators;
    public static ItemMatter[] matterItems;
    public static ru.beggar.berlit.ae2.ItemAvaritiaPattern avaritiaPattern;
    public static ru.beggar.berlit.ae2.ItemSingularityPattern singularityPattern;
    public static ru.beggar.berlit.ae2.BlockSingularityEncoder singularityEncoder;
    public static final java.util.Map<MachineType, BlockProcessingMachine> machineBlocks = new java.util.EnumMap<MachineType, BlockProcessingMachine>(
        MachineType.class);

    @SidedProxy(clientSide = "ru.beggar.berlit.ClientProxy", serverSide = "ru.beggar.berlit.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    // preInit "Run before anything else. Read your config, create blocks, items, etc, and register them with the
    // GameRegistry." (Remove if not needed)
    public void preInit(FMLPreInitializationEvent event) {
        EntityRegistry.init();
        UpgradeRegistry.init();

        molecularTransformer = new BlockMolecularTransformer();
        GameRegistry.registerBlock(molecularTransformer, "berlit.molecular_transformer");
        GameRegistry.registerTileEntity(TileEntityMolecularTransformer.class, "berlit:molecular_transformer");

        replicator = new BlockReplicator();
        GameRegistry.registerBlock(replicator, "berlit.replicator");
        GameRegistry.registerTileEntity(TileEntityReplicator.class, "berlit:replicator");

        // Hidden legacy block: keeps existing worlds valid and preserves the numeric block IDs of
        // every block registered after it. It has no recipe, creative tab entry or NEI page.
        testGenerator = new BlockTestGenerator();
        GameRegistry.registerBlock(testGenerator, "berlit.test_generator");
        GameRegistry.registerTileEntity(TileEntityTestGenerator.class, "berlit:test_generator");

        matterGenerators = new BlockMatterGenerator[MatterType.values().length];
        matterItems = new ItemMatter[MatterType.values().length];
        for (MatterType type : MatterType.values()) {
            matterGenerators[type.ordinal()] = new BlockMatterGenerator(type);
            GameRegistry.registerBlock(matterGenerators[type.ordinal()], "berlit.matter_generator_" + type.getId());
            matterItems[type.ordinal()] = new ItemMatter(type);
            GameRegistry.registerItem(matterItems[type.ordinal()], "matter_" + type.getId());
        }
        GameRegistry.registerTileEntity(TileEntityMatterGenerator.class, "berlit:matter_generator");

        spawner = new BlockSpawner();
        GameRegistry.registerBlock(spawner, "berlit.spawner");
        GameRegistry.registerTileEntity(TileEntitySpawner.class, "berlit:spawner");

        spawnerT2 = new BlockSpawnerT2();
        GameRegistry.registerBlock(spawnerT2, "berlit.spawner_t2");
        GameRegistry.registerTileEntity(TileEntitySpawnerT2.class, "berlit:spawner_t2");

        entityCard = new ItemEntityCard();
        GameRegistry.registerItem(entityCard, "entity_card");

        infinityHelmet = new ItemInfinityArmor("infinity_helmet", 0);
        GameRegistry.registerItem(infinityHelmet, "infinity_helmet");
        infinityChest = new ItemInfinityArmor("infinity_chest", 1);
        GameRegistry.registerItem(infinityChest, "infinity_chest");
        infinityLegs = new ItemInfinityArmor("infinity_legs", 2);
        GameRegistry.registerItem(infinityLegs, "infinity_legs");
        infinityBoots = new ItemInfinityArmor("infinity_boots", 3);
        GameRegistry.registerItem(infinityBoots, "infinity_boots");

        acceleratorT2 = new ItemAccelerator(ItemAccelerator.TIER_2);
        GameRegistry.registerItem(acceleratorT2, "accelerator_t2");

        acceleratorT3 = new ItemAccelerator(ItemAccelerator.TIER_3);
        GameRegistry.registerItem(acceleratorT3, "accelerator_t3");

        quantumCoreT1 = new ItemComponent("quantum_core_t1");
        GameRegistry.registerItem(quantumCoreT1, "quantum_core_t1");

        quantumCoreT2 = new ItemComponent("quantum_core_t2");
        GameRegistry.registerItem(quantumCoreT2, "quantum_core_t2");

        reinforcedPlate = new ItemComponent("reinforced_plate");
        GameRegistry.registerItem(reinforcedPlate, "reinforced_plate");

        spawnerCore1 = new ItemSpawnerCore(1);
        GameRegistry.registerItem(spawnerCore1, "spawner_core_t1");

        spawnerCore2 = new ItemSpawnerCore(2);
        GameRegistry.registerItem(spawnerCore2, "spawner_core_t2");

        spawnerCore3 = new ItemSpawnerCore(3);
        GameRegistry.registerItem(spawnerCore3, "spawner_core_t3");

        macerator = new BlockProcessingMachine(MachineType.MACERATOR);
        GameRegistry.registerBlock(macerator, "berlit.machine_macerator");
        machineBlocks.put(MachineType.MACERATOR, macerator);

        compressor = new BlockProcessingMachine(MachineType.COMPRESSOR);
        GameRegistry.registerBlock(compressor, "berlit.machine_compressor");
        machineBlocks.put(MachineType.COMPRESSOR, compressor);

        metalExtruder = new BlockProcessingMachine(MachineType.METAL_EXTRUDER);
        GameRegistry.registerBlock(metalExtruder, "berlit.machine_metal_extruder");
        machineBlocks.put(MachineType.METAL_EXTRUDER, metalExtruder);

        metalRoller = new BlockProcessingMachine(MachineType.METAL_ROLLER);
        GameRegistry.registerBlock(metalRoller, "berlit.machine_metal_roller");
        machineBlocks.put(MachineType.METAL_ROLLER, metalRoller);

        electricFurnace = new BlockProcessingMachine(MachineType.ELECTRIC_FURNACE);
        GameRegistry.registerBlock(electricFurnace, "berlit.machine_electric_furnace");
        machineBlocks.put(MachineType.ELECTRIC_FURNACE, electricFurnace);
        GameRegistry.registerTileEntity(
            ru.beggar.berlit.tileentity.TileEntityProcessingMachine.class,
            "berlit:processing_machine");

        netherStarBlock = new ru.beggar.berlit.block.BlockNetherStar();
        GameRegistry.registerBlock(netherStarBlock, "berlit.nether_star_block");
        superChest = new BlockSuperChest();
        GameRegistry.registerBlock(superChest, "berlit.super_chest");
        GameRegistry.registerTileEntity(TileEntitySuperChest.class, "berlit:super_chest");

        boolean ae2 = cpw.mods.fml.common.Loader.isModLoaded("appliedenergistics2");
        boolean avaritia = cpw.mods.fml.common.Loader.isModLoaded("Avaritia");

        if (ae2) {
            berlitController = new ru.beggar.berlit.ae2.BlockBerlitController();
            GameRegistry.registerBlock(berlitController, "me_controller");
            GameRegistry
                .registerTileEntity(ru.beggar.berlit.ae2.TileEntityBerlitController.class, "berlit:me_controller");
            GameRegistry.registerTileEntity(
                ru.beggar.berlit.ae2.wireless.TileEntityWirelessConnector.class,
                "berlit:wireless_connector");
            GameRegistry
                .registerTileEntity(ru.beggar.berlit.ae2.wireless.TileEntityWirelessHub.class, "berlit:wireless_hub");
            GameRegistry.registerTileEntity(
                ru.beggar.berlit.ae2.level.TileEntityLevelMaintainer.class,
                "berlit:level_maintainer");

            patternEncoder = new ru.beggar.berlit.ae2.BlockPatternEncoder();
            GameRegistry.registerBlock(patternEncoder, "berlit.pattern_encoder");
            GameRegistry
                .registerTileEntity(ru.beggar.berlit.ae2.TileEntityPatternEncoder.class, "berlit:pattern_encoder");

            avaritiaAssembler = new ru.beggar.berlit.ae2.BlockAvaritiaAssembler();
            GameRegistry.registerBlock(
                avaritiaAssembler,
                ru.beggar.berlit.block.ItemBlockMachine.class,
                "berlit.avaritia_assembler");
            GameRegistry.registerTileEntity(
                ru.beggar.berlit.ae2.TileEntityAvaritiaAssembler.class,
                "berlit:avaritia_assembler");

            fastAssembler = new ru.beggar.berlit.ae2.BlockFastAssembler();
            GameRegistry.registerBlock(fastAssembler, "berlit.fast_assembler");
            GameRegistry
                .registerTileEntity(ru.beggar.berlit.ae2.TileEntityFastAssembler.class, "berlit:fast_assembler");

            digitalPattern = new ru.beggar.berlit.ae2.ItemDigitalPattern();
            GameRegistry.registerItem(digitalPattern, "digital_pattern");
            GameRegistry
                .registerTileEntity(ru.beggar.berlit.ae2.TileEntityDigitalMachine.class, "berlit:digital_machine");
            for (MachineType machineType : MachineType.values()) {
                ru.beggar.berlit.ae2.BlockDigitalMachine digital = new ru.beggar.berlit.ae2.BlockDigitalMachine(
                    machineType);
                GameRegistry.registerBlock(digital, "berlit." + machineType.getDigitalId());
                digitalMachineBlocks.put(machineType, digital);
            }

            digitalSpawner = new ru.beggar.berlit.block.BlockDigitalSpawner();
            GameRegistry.registerBlock(digitalSpawner, "berlit.digital_spawner");
            GameRegistry.registerTileEntity(
                ru.beggar.berlit.tileentity.TileEntityDigitalSpawner.class,
                "berlit:digital_spawner");

            GameRegistry
                .registerTileEntity(ru.beggar.berlit.ae2.TileEntityCraftingStorage.class, "berlit:crafting_storage");
            GameRegistry.registerTileEntity(
                ru.beggar.berlit.ae2.TileEntityCraftingCoProcessor.class,
                "berlit:crafting_co_processor");

            String[] storageIds = { "crafting_storage_256k", "crafting_storage_1m", "crafting_storage_4m",
                "crafting_storage_16m", "crafting_storage_32m", "crafting_storage_64m", "crafting_storage_128m",
                "crafting_storage_256m", "crafting_storage_512m" };
            int[] storageBytes = { 256 * 1024, 1024 * 1024, 4 * 1024 * 1024, 16 * 1024 * 1024, 32 * 1024 * 1024,
                64 * 1024 * 1024, 128 * 1024 * 1024, 256 * 1024 * 1024, 512 * 1024 * 1024 };
            craftingStorages = new ru.beggar.berlit.ae2.BlockCraftingStorageCustom[storageIds.length];
            for (int i = 0; i < storageIds.length; i++) {
                ru.beggar.berlit.ae2.BlockCraftingStorageCustom block = new ru.beggar.berlit.ae2.BlockCraftingStorageCustom(
                    storageIds[i],
                    storageBytes[i]);
                GameRegistry.registerBlock(block, net.minecraft.item.ItemBlock.class, "berlit." + storageIds[i]);
                craftingStorages[i] = block;
            }

            String[] processorIds = { "crafting_processor_9", "crafting_processor_81", "crafting_processor_729" };
            int[] processorOps = { 9, 81, 729 };
            craftingProcessors = new ru.beggar.berlit.ae2.BlockCraftingCoProcessor[processorIds.length];
            for (int i = 0; i < processorIds.length; i++) {
                ru.beggar.berlit.ae2.BlockCraftingCoProcessor block = new ru.beggar.berlit.ae2.BlockCraftingCoProcessor(
                    processorIds[i],
                    processorOps[i]);
                GameRegistry.registerBlock(block, net.minecraft.item.ItemBlock.class, "berlit." + processorIds[i]);
                craftingProcessors[i] = block;
            }

            String[] interfaceIds = { "big_interface_18", "big_interface_27", "big_interface_36" };
            Class<? extends appeng.tile.misc.TileInterface>[] interfaceTiles = new Class[] {
                ru.beggar.berlit.ae2.iface.TileBigInterface18.class,
                ru.beggar.berlit.ae2.iface.TileBigInterface27.class,
                ru.beggar.berlit.ae2.iface.TileBigInterface36.class };
            bigInterfaces = new ru.beggar.berlit.ae2.iface.BlockBigInterface[interfaceIds.length];
            for (int i = 0; i < interfaceIds.length; i++) {
                ru.beggar.berlit.ae2.iface.BlockBigInterface block = new ru.beggar.berlit.ae2.iface.BlockBigInterface(
                    interfaceIds[i],
                    interfaceIds[i],
                    interfaceTiles[i]);
                GameRegistry.registerBlock(block, "berlit." + interfaceIds[i]);
                GameRegistry.registerTileEntity(interfaceTiles[i], "berlit:" + interfaceIds[i]);
                bigInterfaces[i] = block;
            }
            bigInterfacePart = new ru.beggar.berlit.ae2.iface.ItemBigInterfacePart();
            GameRegistry.registerItem(bigInterfacePart, "berlit.big_interface_part");

            avaritiaPattern = new ru.beggar.berlit.ae2.ItemAvaritiaPattern();
            GameRegistry.registerItem(avaritiaPattern, "avaritia_pattern");

            singularityPattern = new ru.beggar.berlit.ae2.ItemSingularityPattern();
            GameRegistry.registerItem(singularityPattern, "singularity_pattern");

            infinityCell = new ru.beggar.berlit.ae2.ItemInfinityCell();
            GameRegistry.registerItem(infinityCell, "infinity_cell");

            if (cpw.mods.fml.common.Loader.isModLoaded("extracells")) {
                // Build the fluid cell reflectively: a direct reference to the class would pull in the
                // ExtraCells API while Berlit itself is verified, crashing every pack without ExtraCells.
                try {
                    Class<?> cellClass = Class.forName("ru.beggar.berlit.ae2.ItemInfinityFluidCell");
                    infinityFluidCell = (net.minecraft.item.Item) cellClass.newInstance();
                    GameRegistry.registerItem(infinityFluidCell, "infinity_fluid_cell");
                } catch (Throwable throwable) {
                    LOG.warn("ExtraCells is present but the infinity fluid cell could not be created", throwable);
                }
            }

            singularityEncoder = new ru.beggar.berlit.ae2.BlockSingularityEncoder();
            GameRegistry.registerBlock(singularityEncoder, "berlit.singularity_encoder");
            GameRegistry.registerTileEntity(
                ru.beggar.berlit.ae2.TileEntitySingularityEncoder.class,
                "berlit:singularity_encoder");
        }

        if (ae2 && avaritia) {
            neutronCompressor = new ru.beggar.berlit.machine.BlockNeutronCompressor();
            GameRegistry.registerBlock(
                neutronCompressor,
                ru.beggar.berlit.block.ItemBlockMachine.class,
                "berlit.neutron_compressor");
            GameRegistry.registerTileEntity(
                ru.beggar.berlit.machine.TileEntityNeutronCompressor.class,
                "berlit:neutron_compressor");

            digitalAvaritiaAssembler = new ru.beggar.berlit.ae2.BlockDigitalCraftingMachine(
                ru.beggar.berlit.ae2.BlockDigitalCraftingMachine.Kind.AVARITIA,
                "avaritia_assembler");
            GameRegistry.registerBlock(digitalAvaritiaAssembler, "berlit.digital_avaritia_assembler");
            GameRegistry.registerTileEntity(
                ru.beggar.berlit.ae2.TileEntityDigitalAvaritiaAssembler.class,
                "berlit:digital_avaritia_assembler");

            digitalNeutronCompressor = new ru.beggar.berlit.ae2.BlockDigitalCraftingMachine(
                ru.beggar.berlit.ae2.BlockDigitalCraftingMachine.Kind.COMPRESSOR,
                "neutron_compressor");
            GameRegistry.registerBlock(digitalNeutronCompressor, "berlit.digital_neutron_compressor");
            GameRegistry.registerTileEntity(
                ru.beggar.berlit.ae2.TileEntityDigitalNeutronCompressor.class,
                "berlit:digital_neutron_compressor");
        }

        cobbleGenerator = new ru.beggar.berlit.machine.BlockCobbleGenerator();
        GameRegistry
            .registerBlock(cobbleGenerator, ru.beggar.berlit.block.ItemBlockMachine.class, "berlit.cobble_generator");
        GameRegistry
            .registerTileEntity(ru.beggar.berlit.tileentity.TileEntityCobbleGenerator.class, "berlit:cobble_generator");
        // Hidden legacy IDs: old worlds keep their blocks, but only the single tier above is obtainable.
        cobbleGeneratorMk2 = new ru.beggar.berlit.machine.BlockCobbleGenerator(1);
        GameRegistry.registerBlock(cobbleGeneratorMk2, "berlit.cobble_generator_mk2");
        cobbleGeneratorMk3 = new ru.beggar.berlit.machine.BlockCobbleGenerator(2);
        GameRegistry.registerBlock(cobbleGeneratorMk3, "berlit.cobble_generator_mk3");

        molecularFarm = new ru.beggar.berlit.machine.BlockMolecularFarm();
        GameRegistry
            .registerBlock(molecularFarm, ru.beggar.berlit.block.ItemBlockMachine.class, "berlit.molecular_farm");
        GameRegistry
            .registerTileEntity(ru.beggar.berlit.tileentity.TileEntityMolecularFarm.class, "berlit:molecular_farm");
        stackUpgrade = new ItemStackUpgrade();
        GameRegistry.registerItem(stackUpgrade, "stack_upgrade");

        easterCoin = new ru.beggar.berlit.item.ItemEasterCoin();
        GameRegistry.registerItem(easterCoin, "easter_coin");

        garlic = new ru.beggar.berlit.item.ItemGarlic();
        GameRegistry.registerItem(garlic, "garlic");

        net.minecraft.item.ItemArmor.ArmorMaterial jacketMaterial = net.minecraftforge.common.util.EnumHelper
            .addArmorMaterial("BERLIT_JACKET", 33, new int[] { 0, 0, 20, 0 }, 10);
        greenJacket = new ru.beggar.berlit.item.ItemGreenJacket(jacketMaterial);
        GameRegistry.registerItem(greenJacket, "green_jacket");

        garlicCrop = new ru.beggar.berlit.block.BlockGarlicCrop();
        GameRegistry.registerBlock(garlicCrop, "berlit.garlic_crop");

        if (ae2) {
            // Registered last so the numeric item IDs of existing Berlit items do not shift.
            cables = new ru.beggar.berlit.ae2.cable.ItemBerlitCable();
            GameRegistry.registerItem(cables, "berlit.cable");

            wirelessConnectors = new ru.beggar.berlit.ae2.wireless.BlockWirelessConnector[3];
            for (int i = 0; i < wirelessConnectors.length; i++) {
                ru.beggar.berlit.ae2.wireless.BlockWirelessConnector connector = new ru.beggar.berlit.ae2.wireless.BlockWirelessConnector(
                    i);
                GameRegistry
                    .registerBlock(connector, "berlit." + ru.beggar.berlit.ae2.wireless.BlockWirelessConnector.IDS[i]);
                wirelessConnectors[i] = connector;
            }
            wirelessHub = new ru.beggar.berlit.ae2.wireless.BlockWirelessHub();
            GameRegistry.registerBlock(wirelessHub, "berlit.wireless_hub");
            wirelessLinker = new ru.beggar.berlit.ae2.wireless.ItemWirelessLinker();
            GameRegistry.registerItem(wirelessLinker, "wireless_linker");

            levelMaintainer = new ru.beggar.berlit.ae2.level.BlockLevelMaintainer();
            GameRegistry.registerBlock(levelMaintainer, "berlit.level_maintainer");
        }

        ModNetwork.init();

        proxy.preInit(event);
    }

    @Mod.EventHandler
    // load "Do your mod setup. Build whatever data structures you care about. Register recipes." (Remove if not needed)
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(instance, new GuiHandler());

        MolecularRecipes.init();
        ReplicatorRecipes.init();
        MachineRecipes.init();
        ru.beggar.berlit.farm.FarmRecipes.init();
        EntityRegistry.registerOptional();
        registerRecipes();
        registerCraftTweaker();

        ArmorAbilityHandler armorHandler = new ArmorAbilityHandler();
        MinecraftForge.EVENT_BUS.register(armorHandler);
        FMLCommonHandler.instance()
            .bus()
            .register(armorHandler);

        proxy.init(event);
    }

    private void registerCraftTweaker() {
        if (!Loader.isModLoaded("MineTweaker3")) return;

        for (String className : new String[] { "ru.beggar.berlit.compat.MolecularTransformerTweaker",
            "ru.beggar.berlit.compat.SpawnerTweaker", "ru.beggar.berlit.compat.MachinesTweaker",
            "ru.beggar.berlit.compat.ReplicatorTweaker", "ru.beggar.berlit.compat.MolecularFarmTweaker" }) {
            try {
                Class.forName(className)
                    .getMethod("register")
                    .invoke(null);
            } catch (Throwable t) {
                LOG.warn("CraftTweaker integration " + className + " is not available", t);
            }
        }

        if (Loader.isModLoaded("Avaritia")) {
            try {
                Class.forName("ru.beggar.berlit.compat.AvaritiaTweaker")
                    .getMethod("register")
                    .invoke(null);
            } catch (Throwable t) {
                LOG.warn("CraftTweaker Avaritia integration is not available", t);
            }
        }
    }

    private void registerRecipes() {

        for (MatterType type : MatterType.values()) {
            int index = type.ordinal();
            if (type.isFirst()) {
                GameRegistry.addRecipe(
                    new ItemStack(matterGenerators[index]),
                    "IRI",
                    "RMR",
                    "IRI",
                    'I',
                    Items.iron_ingot,
                    'R',
                    Items.redstone,
                    'M',
                    Items.diamond);
            } else {
                MatterType previous = type.getPrevious();
                GameRegistry.addRecipe(
                    new ItemStack(matterGenerators[index]),
                    "MMM",
                    "MGM",
                    "MMM",
                    'M',
                    matterItems[previous.ordinal()],
                    'G',
                    matterGenerators[previous.ordinal()]);
            }
        }
        GameRegistry.addRecipe(
            new ItemStack(molecularTransformer),
            "IRI",
            "RMR",
            "IRI",
            'I',
            Items.iron_ingot,
            'R',
            Items.redstone,
            'M',
            Blocks.redstone_block);

        GameRegistry.addRecipe(
            new ItemStack(replicator),
            "DED",
            "EME",
            "DED",
            'D',
            Items.diamond,
            'E',
            Items.emerald,
            'M',
            molecularTransformer);

        GameRegistry.addRecipe(
            new ItemStack(cobbleGenerator),
            "IRI",
            "RFR",
            "IRI",
            'I',
            Items.iron_ingot,
            'R',
            Items.redstone,
            'F',
            Blocks.furnace);

        GameRegistry.addRecipe(
            new ItemStack(molecularFarm),
            "IRI",
            "RFR",
            "IRI",
            'I',
            Items.iron_ingot,
            'R',
            Items.redstone,
            'F',
            Items.wheat_seeds);

        GameRegistry.addRecipe(
            new ItemStack(spawner),
            "IRI",
            "RER",
            "IRI",
            'I',
            Items.iron_ingot,
            'R',
            Items.redstone,
            'E',
            Items.emerald);

        GameRegistry.addRecipe(
            new ItemStack(spawnerT2),
            "DED",
            "ESE",
            "DED",
            'D',
            Items.diamond,
            'E',
            Items.emerald,
            'S',
            spawner);

        GameRegistry.addRecipe(
            new ItemStack(acceleratorT2),
            "DRD",
            "RGR",
            "DRD",
            'D',
            Items.diamond,
            'R',
            Items.redstone,
            'G',
            Items.gold_ingot);

        GameRegistry.addRecipe(
            new ItemStack(acceleratorT3),
            "DED",
            "ETE",
            "DED",
            'D',
            Items.diamond,
            'E',
            Items.emerald,
            'T',
            acceleratorT2);

        GameRegistry.addShapelessRecipe(new ItemStack(spawnerCore1), Items.diamond, Items.redstone, Items.gold_ingot);
        GameRegistry.addShapelessRecipe(new ItemStack(spawnerCore2), spawnerCore1, Items.emerald, Items.diamond);
        GameRegistry
            .addShapelessRecipe(new ItemStack(spawnerCore3), spawnerCore2, Blocks.diamond_block, Items.nether_star);

        GameRegistry.addRecipe(
            new ItemStack(macerator),
            "IFI",
            "IRI",
            "IFI",
            'I',
            Items.iron_ingot,
            'F',
            Items.flint,
            'R',
            Items.redstone);

        GameRegistry.addRecipe(
            new ItemStack(compressor),
            "IPI",
            "IRI",
            "IPI",
            'I',
            Items.iron_ingot,
            'P',
            Blocks.piston,
            'R',
            Items.redstone);

        GameRegistry.addRecipe(
            new ItemStack(metalExtruder),
            "IBI",
            "IRI",
            "IBI",
            'I',
            Items.iron_ingot,
            'B',
            Blocks.iron_block,
            'R',
            Items.redstone);

        GameRegistry.addRecipe(
            new ItemStack(metalRoller),
            "IPI",
            "IRI",
            "IPI",
            'I',
            Items.iron_ingot,
            'P',
            Blocks.piston,
            'R',
            Items.redstone);

        GameRegistry
            .addRecipe(new ItemStack(superChest), "III", "ICI", "III", 'I', Items.iron_ingot, 'C', Blocks.chest);

        GameRegistry.addRecipe(
            new ItemStack(electricFurnace),
            "IFI",
            "IRI",
            "IFI",
            'I',
            Items.iron_ingot,
            'F',
            Blocks.furnace,
            'R',
            Items.redstone);

        if (cpw.mods.fml.common.Loader.isModLoaded("appliedenergistics2")) {
            GameRegistry.addRecipe(
                new ItemStack(fastAssembler),
                "IQI",
                "QPQ",
                "IQI",
                'I',
                Items.iron_ingot,
                'Q',
                Items.quartz,
                'P',
                Blocks.piston);

            GameRegistry.addRecipe(
                new ItemStack(avaritiaAssembler),
                "IQI",
                "QPQ",
                "IQI",
                'I',
                Items.iron_ingot,
                'Q',
                Items.quartz,
                'P',
                Blocks.piston);

            GameRegistry.addRecipe(
                new ItemStack(patternEncoder),
                "IQI",
                "QCQ",
                "IQI",
                'I',
                Items.iron_ingot,
                'Q',
                Items.quartz,
                'C',
                Items.comparator);

            for (MachineType machineType : MachineType.values()) {
                net.minecraft.block.Block digital = digitalMachineBlocks.get(machineType);
                BlockProcessingMachine base = machineBlocks.get(machineType);
                if (digital == null || base == null) continue;

                GameRegistry.addRecipe(
                    new ItemStack(digital),
                    "DCD",
                    "CMC",
                    "DCD",
                    'D',
                    Items.diamond,
                    'C',
                    Items.comparator,
                    'M',
                    base);
            }

            GameRegistry.addRecipe(
                new ItemStack(digitalSpawner),
                "DCD",
                "CMC",
                "DCD",
                'D',
                Items.diamond,
                'C',
                Items.comparator,
                'M',
                spawnerT2);

            GameRegistry.addRecipe(
                new ItemStack(craftingStorages[0]),
                "QGQ",
                "GDG",
                "QGQ",
                'Q',
                Items.quartz,
                'G',
                Blocks.glowstone,
                'D',
                Items.diamond);
            for (int i = 1; i < craftingStorages.length; i++) {
                GameRegistry.addRecipe(
                    new ItemStack(craftingStorages[i]),
                    "DQD",
                    "QMQ",
                    "DQD",
                    'D',
                    Items.diamond,
                    'Q',
                    Items.quartz,
                    'M',
                    craftingStorages[i - 1]);
            }

            GameRegistry.addRecipe(
                new ItemStack(craftingProcessors[0]),
                "IRI",
                "RCR",
                "IRI",
                'I',
                Items.iron_ingot,
                'R',
                Items.redstone,
                'C',
                Items.comparator);
            GameRegistry.addRecipe(
                new ItemStack(craftingProcessors[1]),
                "DQD",
                "QMQ",
                "DQD",
                'D',
                Items.diamond,
                'Q',
                Items.quartz,
                'M',
                craftingProcessors[0]);
            GameRegistry.addRecipe(
                new ItemStack(craftingProcessors[2]),
                "DED",
                "EME",
                "DED",
                'D',
                Items.diamond,
                'E',
                Items.emerald,
                'M',
                craftingProcessors[1]);

            net.minecraft.item.ItemStack aeInterface = appeng.api.AEApi.instance()
                .definitions()
                .blocks()
                .iface()
                .maybeStack(1)
                .orNull();
            if (aeInterface != null) {
                GameRegistry.addRecipe(
                    new ItemStack(bigInterfaces[0]),
                    "DQD",
                    "QIQ",
                    "DQD",
                    'D',
                    Items.diamond,
                    'Q',
                    Items.quartz,
                    'I',
                    aeInterface);
                GameRegistry.addRecipe(
                    new ItemStack(bigInterfaces[1]),
                    "DED",
                    "EME",
                    "DED",
                    'D',
                    Items.diamond,
                    'E',
                    Items.emerald,
                    'M',
                    bigInterfaces[0]);
                GameRegistry.addRecipe(
                    new ItemStack(bigInterfaces[2]),
                    "DGD",
                    "GMG",
                    "DGD",
                    'D',
                    Items.diamond,
                    'G',
                    Blocks.glowstone,
                    'M',
                    bigInterfaces[1]);
                GameRegistry.addShapelessRecipe(new ItemStack(bigInterfacePart, 1, 0), new ItemStack(bigInterfaces[0]));
                GameRegistry.addShapelessRecipe(new ItemStack(bigInterfacePart, 1, 1), new ItemStack(bigInterfaces[1]));
                GameRegistry.addShapelessRecipe(new ItemStack(bigInterfacePart, 1, 2), new ItemStack(bigInterfaces[2]));
            }
        }

        if (cpw.mods.fml.common.Loader.isModLoaded("Avaritia")
            && cpw.mods.fml.common.Loader.isModLoaded("appliedenergistics2")) {
            GameRegistry.addRecipe(
                new ItemStack(neutronCompressor),
                "IQI",
                "QCQ",
                "IQI",
                'I',
                Items.iron_ingot,
                'Q',
                Items.quartz,
                'C',
                Blocks.piston);

            GameRegistry.addRecipe(
                new ItemStack(digitalAvaritiaAssembler),
                "DCD",
                "CMC",
                "DCD",
                'D',
                Items.diamond,
                'C',
                Items.comparator,
                'M',
                avaritiaAssembler);

            GameRegistry.addRecipe(
                new ItemStack(digitalNeutronCompressor),
                "DCD",
                "CMC",
                "DCD",
                'D',
                Items.diamond,
                'C',
                Items.comparator,
                'M',
                neutronCompressor);
        }

        GameRegistry.addShapelessRecipe(new ItemStack(easterCoin), Items.gold_ingot, Items.redstone);
        GameRegistry.addShapelessRecipe(
            new ItemStack(greenJacket),
            Items.leather,
            Items.leather,
            new ItemStack(Items.dye, 1, 2));
        GameRegistry.addRecipe(
            new ItemStack(infinityCell),
            "DND",
            "NIN",
            "DND",
            'D',
            Blocks.diamond_block,
            'N',
            Items.nether_star,
            'I',
            Items.iron_ingot);

        if (cpw.mods.fml.common.Loader.isModLoaded("extracells")) {
            GameRegistry.addRecipe(
                new ItemStack(infinityFluidCell),
                "GNG",
                "NIN",
                "GNG",
                'G',
                Blocks.glass,
                'N',
                Items.nether_star,
                'I',
                Items.iron_ingot);
        }
        GameRegistry.addRecipe(new ItemStack(netherStarBlock), "SSS", "SSS", "SSS", 'S', Items.nether_star);
        GameRegistry.addShapelessRecipe(new ItemStack(stackUpgrade), Items.paper, Blocks.chest, Items.redstone);

        GameRegistry
            .addShapelessRecipe(ItemEntityCard.create("iron_golem"), Items.paper, Items.iron_ingot, Items.emerald);

        GameRegistry.addRecipe(
            new ItemStack(infinityHelmet),
            "PDP",
            "PNP",
            "P P",
            'P',
            reinforcedPlate,
            'D',
            Blocks.diamond_block,
            'N',
            Items.nether_star);
        GameRegistry.addRecipe(
            new ItemStack(infinityChest),
            "P P",
            "PNP",
            "PDP",
            'P',
            reinforcedPlate,
            'D',
            Blocks.diamond_block,
            'N',
            Items.nether_star);
        GameRegistry.addRecipe(
            new ItemStack(infinityLegs),
            "PDP",
            "PNP",
            "P P",
            'P',
            reinforcedPlate,
            'D',
            Blocks.diamond_block,
            'N',
            Items.nether_star);
        GameRegistry.addRecipe(
            new ItemStack(infinityBoots),
            "P P",
            "PNP",
            "PDP",
            'P',
            reinforcedPlate,
            'D',
            Blocks.diamond_block,
            'N',
            Items.nether_star);

        if (berlitController != null) {
            GameRegistry.addRecipe(
                new ItemStack(berlitController),
                "PRP",
                "RDR",
                "PRP",
                'P',
                reinforcedPlate,
                'R',
                Items.redstone,
                'D',
                Blocks.diamond_block);
        }
    }

    @Mod.EventHandler
    public void serverStarted(cpw.mods.fml.common.event.FMLServerStartedEvent event) {
        if (System.getenv("BERLIT_SELFTEST") != null && cpw.mods.fml.common.Loader.isModLoaded("appliedenergistics2")
            && cpw.mods.fml.common.Loader.isModLoaded("Avaritia")) {
            ru.beggar.berlit.ae2.Selftest.run(
                net.minecraft.server.MinecraftServer.getServer()
                    .worldServerForDimension(0));
        }
    }

    @Mod.EventHandler
    // postInit "Handle interaction with other mods, complete your setup based on this." (Remove if not needed)
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
        if (cpw.mods.fml.common.Loader.isModLoaded("AdvancedSolarPanel")) {
            int aspRecipes = ru.beggar.berlit.compat.AdvancedSolarRecipes.importRecipes();
            if (aspRecipes > 0) {
                LOG.info("Imported {} Advanced Solar Panel molecular transformer recipes", aspRecipes);
            }
        }
    }

    @Mod.EventHandler
    // register server commands in this event handler (Remove if not needed)
    public void serverStarting(FMLServerStartingEvent event) {
        proxy.serverStarting(event);
    }
}
