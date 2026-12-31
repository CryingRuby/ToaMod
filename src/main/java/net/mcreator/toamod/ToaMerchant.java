package net.mcreator.toamod;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EntityType;

//Maybe just strip abstract and make this the Entity with different textures based on some variable or something
public abstract class ToaMerchant extends ToaNPC {
	protected final MerchantItem[] SoldItems;

	public ToaMerchant(EntityType<? extends ToaNPC> type, Level level, MerchantItem[] soldItems) {
		super(type, level);
		this.SoldItems = soldItems;
	}

	public record MerchantItem(ItemStack soldItems, int sellLimit) {
	}
}
