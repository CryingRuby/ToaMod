
package net.mcreator.toamod.world.inventory;

import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.MenuProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;

import net.mcreator.toamod.init.ToamodModMenus;
import net.mcreator.toamod.init.ToamodModItems;
import net.mcreator.toamod.ToaReforgeable;
import net.mcreator.toamod.ToaItemType;
import net.mcreator.toamod.ToaEnchantmentHandler;
import net.mcreator.toamod.ToaEnchantment;
import net.mcreator.toamod.ToaAbstractContainerRemovable;
import net.mcreator.toamod.ReforgeType;
import net.mcreator.toamod.CustomNbtHandler;

import java.util.function.Supplier;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

public class ForgerGuiMenu extends ToaAbstractContainerRemovable implements Supplier<Map<Integer, Slot>> {
	public final static HashMap<String, Object> guistate = new HashMap<>();
	public final Level world;
	public final Player entity;
	public int x, y, z;
	private ContainerLevelAccess access = ContainerLevelAccess.NULL;
	private IItemHandler internal;
	private final Map<Integer, Slot> customSlots = new HashMap<>();
	private boolean bound = false;
	private Supplier<Boolean> boundItemMatcher = null;
	private Entity boundEntity = null;
	private BlockEntity boundBlockEntity = null;
	private ArrayList<VItemType> visualItems = new ArrayList<>();
	private ItemStack modifyItem = ItemStack.EMPTY;

	private enum VItemType{
		REFORGES,
		ENCHANTMENTS,
		SUPERIOR_ENCHANTMENTS,
		RUNES,
		MODIFIERS,
		STARS,
		PRESTIGE,
		AUGMENTATIONS;
	}
		

	public ForgerGuiMenu(int id, Inventory inv, FriendlyByteBuf extraData) {
		super(ToamodModMenus.FORGER_GUI.get(), id, 13, 0);
		this.entity = inv.player;
		this.world = inv.player.level();
		this.internal = new ItemStackHandler(slotCount);
		BlockPos pos = null;
		if (extraData != null) {
			pos = extraData.readBlockPos();
			this.x = pos.getX();
			this.y = pos.getY();
			this.z = pos.getZ();
			access = ContainerLevelAccess.create(world, pos);
		}

		if (pos != null) {
			if (extraData.readableBytes() == 1) { // bound to item
				byte hand = extraData.readByte();
				ItemStack itemstack = hand == 0 ? this.entity.getMainHandItem() : this.entity.getOffhandItem();
				this.boundItemMatcher = () -> itemstack == (hand == 0 ? this.entity.getMainHandItem() : this.entity.getOffhandItem());
				itemstack.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(capability -> {
					this.internal = capability;
					this.bound = true;
				});
			} else if (extraData.readableBytes() > 1) { // bound to entity
				extraData.readByte(); // drop padding
				boundEntity = world.getEntity(extraData.readVarInt());
				if (boundEntity != null)
					boundEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(capability -> {
						this.internal = capability;
						this.bound = true;
					});
			} else { // might be bound to block
				boundBlockEntity = this.world.getBlockEntity(pos);
				if (boundBlockEntity != null)
					boundBlockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(capability -> {
						this.internal = capability;
						this.bound = true;
					});
			}
		}

		this.customSlots.put(0, this.addSlot(new SlotItemHandler(internal, 0, 35, 39) {
			private final int slot = 0;

			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.getItem() instanceof ToaReforgeable;
			}

			
			@Override
			public void setChanged() {
				super.setChanged();
				handleModifyItem(false);
			}

			@Override
			public void onTake(Player entity, ItemStack stack) {
				super.onTake(entity, stack);
				handleModifyItem(true);
			}

		}));
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 4; j++) {
				final int slotId = i * 4 + j + 1;
				this.customSlots.put(slotId, this.addSlot(new SlotItemHandler(internal, slotId, 80 + 18 * j, 21 + 18 * i) {
					private final int slot = slotId;

					@Override
					public boolean mayPlace(ItemStack stack) {
						return false;
					}
				}));
			}
		}
		for (int si = 0; si < 3; ++si)
			for (int sj = 0; sj < 9; ++sj)
				this.addSlot(new Slot(inv, sj + (si + 1) * 9, 8 + sj * 18, 84 + si * 18));
		for (int si = 0; si < 9; ++si)
			this.addSlot(new Slot(inv, si, 8 + si * 18, 142));
			
		//Clear vItem slots before refreshing to delete possible wrong items when disconnecting / force quiting in any sub-gui
	
	}

	public ForgerGuiMenu(int id, Inventory inv, FriendlyByteBuf extraData, ItemStack boundItem) {
		this(id, inv, extraData);

		((Slot) customSlots.get(0)).set(boundItem);

		this.modifyItem = boundItem;
		refreshVisualItems();

	}

	@Override
	public boolean stillValid(Player player) {
		if (this.bound) {
			if (this.boundItemMatcher != null)
				return this.boundItemMatcher.get();
			else if (this.boundBlockEntity != null)
				return AbstractContainerMenu.stillValid(this.access, player, this.boundBlockEntity.getBlockState().getBlock());
			else if (this.boundEntity != null)
				return this.boundEntity.isAlive();
		}
		return true;
	}

	@Override
	protected boolean moveItemStackTo(ItemStack p_38904_, int p_38905_, int p_38906_, boolean p_38907_) {
		boolean flag = false;
		int i = p_38905_;
		if (p_38907_) {
			i = p_38906_ - 1;
		}
		if (p_38904_.isStackable()) {
			while (!p_38904_.isEmpty()) {
				if (p_38907_) {
					if (i < p_38905_) {
						break;
					}
				} else if (i >= p_38906_) {
					break;
				}
				Slot slot = this.slots.get(i);
				ItemStack itemstack = slot.getItem();
				if (slot.mayPlace(itemstack) && !itemstack.isEmpty() && ItemStack.isSameItemSameTags(p_38904_, itemstack)) {
					int j = itemstack.getCount() + p_38904_.getCount();
					int maxSize = Math.min(slot.getMaxStackSize(), p_38904_.getMaxStackSize());
					if (j <= maxSize) {
						p_38904_.setCount(0);
						itemstack.setCount(j);
						slot.set(itemstack);
						flag = true;
					} else if (itemstack.getCount() < maxSize) {
						p_38904_.shrink(maxSize - itemstack.getCount());
						itemstack.setCount(maxSize);
						slot.set(itemstack);
						flag = true;
					}
				}
				if (p_38907_) {
					--i;
				} else {
					++i;
				}
			}
		}
		if (!p_38904_.isEmpty()) {
			if (p_38907_) {
				i = p_38906_ - 1;
			} else {
				i = p_38905_;
			}
			while (true) {
				if (p_38907_) {
					if (i < p_38905_) {
						break;
					}
				} else if (i >= p_38906_) {
					break;
				}
				Slot slot1 = this.slots.get(i);
				ItemStack itemstack1 = slot1.getItem();
				if (itemstack1.isEmpty() && slot1.mayPlace(p_38904_)) {
					if (p_38904_.getCount() > slot1.getMaxStackSize()) {
						slot1.setByPlayer(p_38904_.split(slot1.getMaxStackSize()));
					} else {
						slot1.setByPlayer(p_38904_.split(p_38904_.getCount()));
					}
					slot1.setChanged();
					flag = true;
					break;
				}
				if (p_38907_) {
					--i;
				} else {
					++i;
				}
			}
		}
		return flag;
	}

	private void handleModifyItem(boolean set){
		if (this.world.isClientSide())
			return;
		System.out.println("handleModifyItem called");
		if (set){
			
		}
		else{
			
		}
		
		for (int i = 1; i < customSlots.size(); i++) {
			((Slot) customSlots.get(i)).set(ItemStack.EMPTY);
		}
		this.modifyItem = internal.getStackInSlot(0).copy();
		System.out.println("modify item: "+this.modifyItem.getHoverName().getString());
			
		if (this.modifyItem != null && !this.modifyItem.isEmpty())
			refreshVisualItems();
	
		entity.containerMenu.broadcastChanges();
	}

	@Override
	protected void handleClick(int slotid, boolean leftClick) {
		if (this.world.isClientSide() || slotid <= 0 || slotid >= this.visualItems.size()) {
			return;
		}
		//from here serverside so now func as button
		
		System.out.println("After refresh VItems");
		System.out.println("Open sub-GUI with bound-item: " + this.modifyItem.getItem());

		final ItemStack transferItem = this.modifyItem;
		setExitedByESC(false);
		entity.containerMenu.broadcastChanges();
		BlockPos _bpos = BlockPos.containing(x, y, z);
		
		MenuProvider menu = null;

		switch (visualItems.get(slotid-1)){
			case REFORGES:
				menu = createMenuToOpen("ForgerReforge", _bpos, ForgerReforgeMenu.class, transferItem);
				break;
			case ENCHANTMENTS:
				menu = createMenuToOpen("ForgerEnchants", _bpos, ForgerEnchantsMenu.class, transferItem);
				break;
			case RUNES:
				//menu = createMenuToOpen("ForgerRunes", _bpos, ForgerRunesMenu.class, this.modifyItem);
				break;
			default: break;
		}

		if (menu != null){
			for (int i = 1; i < customSlots.size(); i++){
				((Slot) customSlots.get(i)).set(ItemStack.EMPTY);			
			}
			entity.closeContainer();
			NetworkHooks.openScreen((ServerPlayer) entity, menu, _bpos);
		}
		//else refreshVisualItems();
		
	}

	/**
	 * Refreshes the visual items of this gui at given slot made to link to other gui where the player can precisely modify the selected items' upgrades
	 * 
	 * 
	 */
	private void refreshVisualItems() {
		if (world.isClientSide())
			return;

		ItemStack inputItem = ((Slot) customSlots.get(0)).getItem();
		CompoundTag upgrades = inputItem.getOrCreateTag().getCompound("Upgrades");
		if (inputItem.getItem() == Items.AIR || upgrades == null)
			return;
		int setSlot = 1;
		ItemStack setItem = null;
		ListTag lore = new ListTag();

		//Reforge
		if (boundItemHasFlag(ToaReforgeable.FLAG_REFORGE)) {
			setItem = new ItemStack(ToamodModItems.REFORGE_GEMSTONE.get());
			lore = new ListTag();
			setItem.setHoverName(Component.literal("§r§9Reforge§r"));
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape("")));
			ReforgeType reforge = ReforgeType.getByName(inputItem.getOrCreateTag().getCompound("Upgrades").getString("reforge"));
			String reforgeString = (reforge == null) ? "§8None§r" : reforge.getProperties().rarity.Prefix + reforge.getName().substring(0, 1).toUpperCase() + reforge.getName().substring(1);
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§7Current: " + reforgeString)));
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape("")));
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§eClick to modify§r")));
			setItem.getOrCreateTag().getCompound("display").put("Lore", lore);
			setItem.getOrCreateTag().putBoolean("delete", true);
			((Slot) customSlots.get(setSlot)).set(setItem);
			setSlot++;
			visualItems.add(VItemType.REFORGES);
		}
		
		//Enchantments
		if (boundItemHasFlag(ToaReforgeable.FLAG_ENCHANTABLE)) {
			setItem = new ItemStack(ToamodModItems.ENCHANTMENT_BOOK.get());
			lore = new ListTag();

			setItem.setHoverName(Component.literal("§r§9Enchantments§r"));

			lore.add(StringTag.valueOf(StringTag.quoteAndEscape("")));
			ArrayList<String> enchs = CustomNbtHandler.enchantsToLoreString(inputItem.getOrCreateTag().getList("Enchantments", 10));

			if (enchs == null || enchs.isEmpty()) {
				lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§7Current: §8None§r")));
			} else {
				lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§7Current:§r")));
				for (int i = 0; i < enchs.size(); i++) {
					lore.add(StringTag.valueOf(StringTag.quoteAndEscape(enchs.get(i))));
				}
			}

			lore.add(StringTag.valueOf(StringTag.quoteAndEscape("")));
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§eClick to modify§r")));

			setItem.getOrCreateTag().getCompound("display").put("Lore", lore);
			setItem.getOrCreateTag().putBoolean("delete", true);

			((Slot) customSlots.get(setSlot)).set(setItem);
			setSlot++;
			visualItems.add(VItemType.ENCHANTMENTS);
		}

		//Superior Enchantments
		if (boundItemHasFlag(ToaReforgeable.FLAG_SUP_ENCHANTABLE)) {
			ToaEnchantment[] supEnchs = ToaEnchantmentHandler.getSuperiorEnchants(ToaItemType.getByName(inputItem.getOrCreateTag().getString("type")));
			if (supEnchs != null && supEnchs.length > 0) {
				setItem = new ItemStack(ToamodModItems.SUPER_ENCHANTMENT_BOOK.get());
				lore = new ListTag();

				lore.add(StringTag.valueOf(StringTag.quoteAndEscape("")));
				lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§cCOOMING SOON§r")));

				setItem.setHoverName(Component.literal("§dSuperior Enchantments"));

				setItem.getOrCreateTag().getCompound("display").put("Lore", lore);
				setItem.getOrCreateTag().putBoolean("delete", true);
				((Slot) customSlots.get(setSlot)).set(setItem);
				setSlot++;
				visualItems.add(VItemType.SUPERIOR_ENCHANTMENTS);
			}
		}
		
		//inputItem has Rune-Slots

		//old in if, idk: 	upgrades.contains("Runes") && !upgrades.getList("Runes", Tag.TAG_COMPOUND).isEmpty()
		if (boundItemHasFlag(ToaReforgeable.FLAG_RUNES)) {
			setItem = new ItemStack(ToamodModItems.RUNE.get());
			lore = new ListTag();

			setItem.setHoverName(Component.literal("§r§9Runes§r"));
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape("")));

			String runeString = inputItem.getOrCreateTag().getCompound("display").getList("Lore", 8).get(0).toString().substring(2).replace("\"'", "");

			lore.add(StringTag.valueOf(StringTag.quoteAndEscape(runeString)));
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape("")));
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§eClick to modify§r")));

			setItem.getOrCreateTag().getCompound("display").put("Lore", lore);
			setItem.getOrCreateTag().putBoolean("delete", true);
			((Slot) customSlots.get(setSlot)).set(setItem);
			setSlot++;
			visualItems.add(VItemType.RUNES);
		}
		//setItem = new ItemStack(ToamodModItems.MODIFIERS_ICON.get());
		//setItem = new ItemStack(ToamodModItems.STAR.get());
		//setItem = new ItemStack(ToamodModItems.PRESTIGE_ITEM.get());
		//setItem = new ItemStack(ToamodModItems.AUGMENTATIONS_ICON.get());
		entity.containerMenu.broadcastChanges();
	}

	private boolean boundItemHasFlag(int reforgeFlag) {
		return (this.modifyItem.getItem() instanceof ToaReforgeable item && (item.reforgeFlag & reforgeFlag) != 0);
	}

	
	@Override
	public void removed(Player playerIn) {
		if (world.isClientSide())
			return;
		super.removed(playerIn);
		if (playerIn instanceof ServerPlayer serverPlayer && serverPlayer.hasDisconnected()) {
			playerIn.drop(internal.extractItem(nonVItemSlot, internal.getStackInSlot(nonVItemSlot).getCount(), false), false);
		}
		if (isExitedByESC()) {
			playerIn.getInventory().placeItemBackInInventory(internal.extractItem(nonVItemSlot, internal.getStackInSlot(nonVItemSlot).getCount(), false));
			((Slot) customSlots.get(nonVItemSlot)).set(ItemStack.EMPTY);
		}
		for (int i = 1; i < slotCount; i++) {
			((Slot) customSlots.get(i)).set(ItemStack.EMPTY);
		}
	}

	public Map<Integer, Slot> get() {
		return customSlots;
	}
}
