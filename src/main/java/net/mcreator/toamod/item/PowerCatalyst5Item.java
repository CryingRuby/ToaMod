
package net.mcreator.toamod.item;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.network.chat.Component;

import net.mcreator.toamod.ToaReforgeable;
import net.mcreator.toamod.ToaRarity;
import net.mcreator.toamod.ToaProperties;
import net.mcreator.toamod.ToaArtefact;
import net.mcreator.toamod.RuneSlot;
import net.mcreator.toamod.ArtefactHandler;

import java.util.List;

public class PowerCatalyst5Item extends ToaReforgeable implements ToaArtefact {
	public PowerCatalyst5Item() {
		super(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.COMMON), ToaReforgeable.FLAG_RUNES);
		this.runeSlots = new RuneSlot[]{new RuneSlot(), new RuneSlot(), new RuneSlot()};
		this.toaProperties = new ToaProperties("Artefact", ToaRarity.MYTHIC).str(65);
	}

	@Override
	public int getArtefactSlot() {
		return 1;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
		InteractionResultHolder<ItemStack> ar = super.use(world, entity, hand);
		System.out.println(ar.getObject().getItem());
		ArtefactHandler.addToPlayerInv(entity, ar.getObject());

		return ar;
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Level level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		list.add(Component.literal("\u00A7r"));
		list.add(Component.literal("\u00A77Type: \u00A79Artefact\u00A7r"));
		list.add(Component.literal("\u00A77Rarity: \u00A7cMYTHIC\u00A7r"));
	}
}
