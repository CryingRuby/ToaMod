package net.mcreator.toamod;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;

import net.mcreator.toamod.init.ToamodModItems;
import net.mcreator.toamod.network.ToamodModVariables;
import java.util.List;

import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraft.network.chat.Component;
import org.stringtemplate.v4.debug.AddAttributeEvent;
public final class ArtefactHandler {
	private ArtefactHandler() {
	}

	public record ArtefactSlotData(String name, String description, List<Item> artefacts){
		public ArtefactSlotData(String name, String description, Item... artefacts){
			this(name, description, List.of(artefacts));
		}
	}

	public static final ArtefactSlotData[] ArtefactSlots = new ArtefactSlotData[]{
			new ArtefactSlotData("§9Goblin Omlettes", "§7Egg is egg, right?", ToamodModItems.GOBLIN_OMLETTE.get(), ToamodModItems.PESTO_GOBLIN_OMLETTE.get(), ToamodModItems.SPICY_GOBLIN_OMLETTE.get()),
			new ArtefactSlotData("§9Power Catalysts", "§7Enhances most stats.", ToamodModItems.POWER_CATALYST_1.get(), ToamodModItems.POWER_CATALYST_2.get(), ToamodModItems.POWER_CATALYST_3.get(), ToamodModItems.POWER_CATALYST_4.get(), ToamodModItems.POWER_CATALYST_5.get()),
		};

	public static final int ARTEFACT_COUNT = ArtefactSlots.length;

	public static void addToPlayerInv(Player player, ItemStack artefact) {
		if (player == null || player.level().isClientSide())
			return;

		System.out.println("Adding Artefact to Inventory...");

		ToamodModVariables.PlayerVariables plyVars = player.getCapability(ToamodModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new ToamodModVariables.PlayerVariables());

		if (plyVars.artefactsInv.isEmpty())
			plyVars.artefactsInv = new ItemStack(ToamodModItems.ARTEFACTS_ITEM.get());
		
		LazyOptional<IItemHandler> artefactInvItem = plyVars.artefactsInv.getCapability(ForgeCapabilities.ITEM_HANDLER, null);

		int slot;
		if(artefact.getItem() instanceof ToaArtefact artf){
			slot = artf.getArtefactSlot();
		}
		else return;

		artefactInvItem.ifPresent(cap -> {
			if (!cap.getStackInSlot(slot).isEmpty() && !(cap.getStackInSlot(slot).getItem() == Items.GRAY_DYE) && !(cap.getStackInSlot(slot).getItem() == Items.AIR)){
				player.displayClientMessage(Component.literal("§cYou already have an equiped artefact of that type. Please remove it first.§r"), false);
				return;	
			}
			player.displayClientMessage(Component.literal(artefact.getDisplayName().getString()+" §ahas been added.§r"), false);
			
			cap.insertItem(slot, artefact.copy(), false);
			artefact.shrink(artefact.getCount());


		});

		
		
	}
}
