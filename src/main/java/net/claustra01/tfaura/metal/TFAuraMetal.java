package net.claustra01.tfaura.metal;

import net.dries007.tfc.common.LevelTier;
import net.dries007.tfc.util.Metal;
import net.dries007.tfc.util.registry.RegistryMetal;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;

/**
 * TerraFirmaAura metals registered as TFC metal item forms. Only item forms are used, so the block, tool and armor
 * registries are intentionally unsupported.
 */
public enum TFAuraMetal implements RegistryMetal {
    INFUSED_IRON("infused_iron", Rarity.UNCOMMON, 3, 1535.0F, 0x3BAC42, 921.00006F, 1228.0F, 2.857143F, 0.008571429F),
    TAINTED_GOLD("tainted_gold", Rarity.UNCOMMON, 1, 1060.0F, 0xAC672A, 636.0F, 848.0F, 1.6666666F, 0.005F),
    SKY("sky", Rarity.RARE, 5, 1540.0F, 0x8FD7F8, 924.00006F, 1232.0F, 2.857143F, 0.008571429F),
    DEPTH("depth", Rarity.EPIC, 6, 1600.0F, 0x5E4C67, 960.00006F, 1280.0F, 2.857143F, 0.008571429F);

    public static final TFAuraMetal[] VALUES = values();

    private final String serializedName;
    private final Rarity rarity;
    private final int anvilTier;
    private final float meltingTemperature;
    private final int color;
    private final float forgingTemperature;
    private final float weldingTemperature;
    private final float baseHeatCapacity;
    private final float specificHeatCapacity;

    TFAuraMetal(String serializedName, Rarity rarity, int anvilTier, float meltingTemperature, int color,
                float forgingTemperature, float weldingTemperature, float baseHeatCapacity, float specificHeatCapacity) {
        this.serializedName = serializedName;
        this.rarity = rarity;
        this.anvilTier = anvilTier;
        this.meltingTemperature = meltingTemperature;
        this.color = color;
        this.forgingTemperature = forgingTemperature;
        this.weldingTemperature = weldingTemperature;
        this.baseHeatCapacity = baseHeatCapacity;
        this.specificHeatCapacity = specificHeatCapacity;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }

    public int anvilTier() {
        return anvilTier;
    }

    public float meltingTemperature() {
        return meltingTemperature;
    }

    public int color() {
        return color;
    }

    public float forgingTemperature() {
        return forgingTemperature;
    }

    public float weldingTemperature() {
        return weldingTemperature;
    }

    public float heatCapacity(MetalForm form) {
        return heatCapacity(form.fluidAmount());
    }

    public float heatCapacity(int fluidAmount) {
        return baseHeatCapacity * (fluidAmount / 100.0F);
    }

    public float specificHeatCapacity() {
        return specificHeatCapacity;
    }

    public int weldingTier() {
        return Math.max(0, anvilTier - 1);
    }

    @Override
    public LevelTier toolTier() {
        throw unsupported("toolTier");
    }

    @Override
    public Holder<ArmorMaterial> armorMaterial() {
        throw unsupported("armorMaterial");
    }

    @Override
    public int armorDurability(ArmorItem.Type type) {
        throw unsupported("armorDurability");
    }

    @Override
    public Block getBlock(Metal.BlockType type) {
        throw unsupported("getBlock(" + type + ")");
    }

    @Override
    public MapColor mapColor() {
        return MapColor.METAL;
    }

    @Override
    public Rarity rarity() {
        return rarity;
    }

    @Override
    public float weatheringResistance() {
        return -1.0F;
    }

    private UnsupportedOperationException unsupported(String method) {
        return new UnsupportedOperationException(method + " is not used by TerraFirmaAura metal item forms: " + serializedName);
    }
}
