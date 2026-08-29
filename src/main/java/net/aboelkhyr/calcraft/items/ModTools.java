package net.aboelkhyr.calcraft.items;

import net.aboelkhyr.calcraft.tags.ModTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ToolMaterial;

public class ModTools {
    public static final ToolMaterial MATH = new ToolMaterial(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            5000,
            6.0F,
            8.0F,
            15,
            ModTags.Items.MATH_REPAIR);
}
