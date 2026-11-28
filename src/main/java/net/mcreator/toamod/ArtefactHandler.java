package net.mcreator.toamod;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;

import net.mcreator.toamod.init.ToamodModItems;

import java.util.Map;
import java.util.HashMap;

public final class ArtefactHandler {
	private ArtefactHandler() {
	}

	private static Map<Integer, Item[]> Artefacts = new HashMap<>();
	static {
		Artefacts.put(0, new Item[]{ToamodModItems.GOBLIN_OMLETTE.get(), ToamodModItems.PESTO_GOBLIN_OMLETTE.get() /*ToamodModItems.SPICY_GOBLIN_OMLETTE.get()*/});
	}

	public static void addToPlayerInv(Player player, ItemStack artefact) {
		if (player == null || !(artefact.getItem() instanceof ToaArtefact))
			return;
		//TODO
	}
}
