package net.claustra01.tfaura.metal;

import net.dries007.tfc.common.component.forge.ForgeRule;
import net.dries007.tfc.util.Metal;

import java.util.List;

/**
 * Intermediate Infused Iron forms forged on a Tier 3 anvil. Tool heads are assembled with a wooden rod, while
 * unfinished armor pieces are welded with an Infused Iron sheet to finish the armor.
 */
public enum InfusedIronPart {
    PICKAXE_HEAD("pickaxe_head", Metal.ItemType.PICKAXE_HEAD, 100),
    AXE_HEAD("axe_head", Metal.ItemType.AXE_HEAD, 100),
    SHOVEL_HEAD("shovel_head", Metal.ItemType.SHOVEL_HEAD, 100),
    HOE_HEAD("hoe_head", Metal.ItemType.HOE_HEAD, 100),
    SWORD_BLADE("sword_blade", Metal.ItemType.SWORD_BLADE, 200),
    UNFINISHED_HELMET("unfinished_helmet", Metal.ItemType.UNFINISHED_HELMET, 400),
    UNFINISHED_CHESTPLATE("unfinished_chestplate", Metal.ItemType.UNFINISHED_CHESTPLATE, 400),
    UNFINISHED_GREAVES("unfinished_greaves", Metal.ItemType.UNFINISHED_GREAVES, 400),
    UNFINISHED_BOOTS("unfinished_boots", Metal.ItemType.UNFINISHED_BOOTS, 200);

    private final String path;
    private final Metal.ItemType itemType;
    private final int fluidAmount;

    InfusedIronPart(String path, Metal.ItemType itemType, int fluidAmount) {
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

    public boolean isTool() {
        return switch (this) {
            case UNFINISHED_HELMET, UNFINISHED_CHESTPLATE, UNFINISHED_GREAVES, UNFINISHED_BOOTS -> false;
            default -> true;
        };
    }

    public float heatCapacity() {
        return TFAuraMetal.INFUSED_IRON.heatCapacity(fluidAmount);
    }

    public List<ForgeRule> forgeRules() {
        return switch (this) {
            case PICKAXE_HEAD -> List.of(ForgeRule.PUNCH_LAST, ForgeRule.DRAW_NOT_LAST, ForgeRule.BEND_NOT_LAST);
            case AXE_HEAD -> List.of(ForgeRule.PUNCH_LAST, ForgeRule.HIT_SECOND_LAST, ForgeRule.UPSET_THIRD_LAST);
            case SHOVEL_HEAD -> List.of(ForgeRule.PUNCH_LAST, ForgeRule.HIT_NOT_LAST);
            case HOE_HEAD -> List.of(ForgeRule.PUNCH_LAST, ForgeRule.HIT_NOT_LAST, ForgeRule.BEND_NOT_LAST);
            case SWORD_BLADE -> List.of(ForgeRule.HIT_LAST, ForgeRule.BEND_SECOND_LAST, ForgeRule.BEND_THIRD_LAST);
            case UNFINISHED_HELMET -> List.of(ForgeRule.HIT_LAST, ForgeRule.BEND_SECOND_LAST, ForgeRule.BEND_THIRD_LAST);
            case UNFINISHED_CHESTPLATE -> List.of(ForgeRule.HIT_LAST, ForgeRule.HIT_SECOND_LAST, ForgeRule.UPSET_THIRD_LAST);
            case UNFINISHED_GREAVES -> List.of(ForgeRule.HIT_ANY, ForgeRule.DRAW_ANY, ForgeRule.BEND_ANY);
            case UNFINISHED_BOOTS -> List.of(ForgeRule.BEND_LAST, ForgeRule.BEND_SECOND_LAST, ForgeRule.SHRINK_THIRD_LAST);
        };
    }
}
