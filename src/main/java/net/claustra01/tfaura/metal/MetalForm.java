package net.claustra01.tfaura.metal;

import net.dries007.tfc.util.Metal;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * The five TFC item forms registered for every TerraFirmaAura metal, along with their molten volume.
 */
public enum MetalForm {
    INGOT("ingot", Metal.ItemType.INGOT, 100),
    DOUBLE_INGOT("double_ingot", Metal.ItemType.DOUBLE_INGOT, 200),
    SHEET("sheet", Metal.ItemType.SHEET, 200),
    DOUBLE_SHEET("double_sheet", Metal.ItemType.DOUBLE_SHEET, 400),
    ROD("rod", Metal.ItemType.ROD, 50);

    private final String path;
    private final Metal.ItemType itemType;
    private final int fluidAmount;

    MetalForm(String path, Metal.ItemType itemType, int fluidAmount) {
        this.path = path;
        this.itemType = itemType;
        this.fluidAmount = fluidAmount;
    }

    public String path() {
        return path;
    }

    public Metal.ItemType itemType() {
        return itemType;
    }

    public int fluidAmount() {
        return fluidAmount;
    }

    public float heatMultiplier() {
        return fluidAmount / 100.0F;
    }

    public String itemTagPath() {
        return switch (this) {
            case INGOT -> "ingots";
            case DOUBLE_INGOT -> "double_ingots";
            case SHEET -> "sheets";
            case DOUBLE_SHEET -> "double_sheets";
            case ROD -> "rods";
        };
    }

    public TagKey<Item> itemTag(TFAuraMetal metal) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c",
            itemTagPath() + "/" + metal.getSerializedName()));
    }

    public TagKey<Item> parentItemTag() {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", itemTagPath()));
    }
}
