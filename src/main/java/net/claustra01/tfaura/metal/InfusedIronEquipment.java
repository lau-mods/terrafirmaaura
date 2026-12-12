package net.claustra01.tfaura.metal;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;

/**
 * Nature's Aura equipment finished from Infused Iron intermediates. Tool assembly copies the forged head's bonus;
 * armor is welded from the unfinished piece and the listed sheet form.
 */
public enum InfusedIronEquipment {
    PICKAXE("infused_iron_pickaxe", "infused_pickaxe", 100, InfusedIronPart.PICKAXE_HEAD, null, null),
    AXE("infused_iron_axe", "infused_axe", 100, InfusedIronPart.AXE_HEAD, null, null),
    SHOVEL("infused_iron_shovel", "infused_shovel", 100, InfusedIronPart.SHOVEL_HEAD, null, null),
    HOE("infused_iron_hoe", "infused_hoe", 100, InfusedIronPart.HOE_HEAD, null, null),
    SWORD("infused_iron_sword", "infused_sword", 200, InfusedIronPart.SWORD_BLADE, null, null),
    HELMET("infused_iron_helmet", "infused_helmet", 600, InfusedIronPart.UNFINISHED_HELMET, MetalForm.SHEET, ArmorItem.Type.HELMET),
    CHESTPLATE("infused_iron_chest", "infused_chest", 800, InfusedIronPart.UNFINISHED_CHESTPLATE, MetalForm.DOUBLE_SHEET, ArmorItem.Type.CHESTPLATE),
    GREAVES("infused_iron_pants", "infused_pants", 600, InfusedIronPart.UNFINISHED_GREAVES, MetalForm.SHEET, ArmorItem.Type.LEGGINGS),
    BOOTS("infused_iron_shoes", "infused_shoes", 400, InfusedIronPart.UNFINISHED_BOOTS, MetalForm.SHEET, ArmorItem.Type.BOOTS);

    private final String path;
    private final String recipePath;
    private final int fluidAmount;
    private final InfusedIronPart part;
    private final MetalForm weldingSheet;
    private final ArmorItem.Type armorType;

    InfusedIronEquipment(String path, String recipePath, int fluidAmount, InfusedIronPart part, MetalForm weldingSheet, ArmorItem.Type armorType) {
        this.path = path;
        this.recipePath = recipePath;
        this.fluidAmount = fluidAmount;
        this.part = part;
        this.weldingSheet = weldingSheet;
        this.armorType = armorType;
    }

    public ResourceLocation id() {
        return ResourceLocation.fromNamespaceAndPath("naturesaura", path);
    }

    public ResourceLocation recipeId() {
        return ResourceLocation.fromNamespaceAndPath("naturesaura", recipePath);
    }

    public String recipePath() {
        return recipePath;
    }

    public int fluidAmount() {
        return fluidAmount;
    }

    public InfusedIronPart part() {
        return part;
    }

    public MetalForm weldingSheet() {
        return weldingSheet;
    }

    public ArmorItem.Type armorType() {
        return armorType;
    }

    public boolean isArmor() {
        return weldingSheet != null;
    }

    public float heatCapacity() {
        return TFAuraMetal.INFUSED_IRON.heatCapacity(fluidAmount);
    }
}
