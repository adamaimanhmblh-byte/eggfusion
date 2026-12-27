package com.example.eggfusion;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(EggFusion.MODID)
public final class EggFusion {
    public static final String MODID = "eggfusion";
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Block> ALTAR = BLOCKS.register("fusion_altar",
        () -> new FusionAltarBlock(BlockBehaviour.Properties.of()
            .setId(BLOCKS.key("fusion_altar"))
            .mapColor(MapColor.COLOR_PURPLE)
            .strength(2.0f)
            .lightLevel(state -> 10)));

    public static final RegistryObject<Item> ALTAR_ITEM = ITEMS.register("fusion_altar",
        () -> new BlockItem(ALTAR.get(), new Item.Properties().setId(ITEMS.key("fusion_altar"))));

    public EggFusion(FMLJavaModLoadingContext context) {
        var bus = context.getModBusGroup();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BuildCreativeModeTabContentsEvent.BUS.addListener(EggFusion::addToTab);
    }

    private static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS)
            event.accept(ALTAR_ITEM);
    }
}
