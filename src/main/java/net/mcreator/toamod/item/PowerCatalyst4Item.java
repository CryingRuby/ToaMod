
package net.mcreator.toamod.item;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;

import net.mcreator.toamod.ToaReforgeable;
import net.mcreator.toamod.ToaRarity;
import net.mcreator.toamod.ToaProperties;
import net.mcreator.toamod.ToaArtefact;
import net.mcreator.toamod.RuneSlot;
import net.mcreator.toamod.ArtefactHandler;

public class PowerCatalyst4Item extends ToaReforgeable implements ToaArtefact {
	public PowerCatalyst4Item() {
		super(
			new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.COMMON),
			ToaReforgeable.FLAG_RUNES
		);

		this.runeSlots = new RuneSlot[]{new RuneSlot(), new RuneSlot()};
		this.toaProperties = new ToaProperties("Artefact", ToaRarity.LEGENDARY).str(45);
	}

	@Override
	public int getArtefactSlot(){
		return 1;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
		InteractionResultHolder<ItemStack> ar = super.use(world, entity, hand);
		
		ArtefactHandler.addToPlayerInv(entity, ar.getObject());
		
		return ar;
	}

}
