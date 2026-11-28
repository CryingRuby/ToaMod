package net.mcreator.toamod.procedures;

import net.minecraft.world.item.ItemStack;

import net.mcreator.toamod.ReforgeType;

public class ReforgeGemstonePropertyValueProviderProcedure {
	public static double execute(ItemStack itemstack) {
		ReforgeType reforge = ReforgeType.getByName(itemstack.getOrCreateTag().getString("reforge"));
		//System.out.println("reforge:"+reforge+", return:" +((reforge == null)? 0 : reforge.getID()));
		return (reforge == null) ? 0 : reforge.getID();
	}
}
