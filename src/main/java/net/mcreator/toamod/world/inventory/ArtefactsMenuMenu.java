
package net.mcreator.toamod.world.inventory;

import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;

import net.mcreator.toamod.network.ToamodModVariables;
import net.mcreator.toamod.init.ToamodModMenus;
import net.mcreator.toamod.init.ToamodModItems;
import net.mcreator.toamod.ToaArtefact;
import net.mcreator.toamod.ToaAbstractContainerRemovable;
import net.mcreator.toamod.ArtefactHandler;

import java.util.function.Supplier;
import java.util.Map;
import java.util.HashMap;

public class ArtefactsMenuMenu extends ToaAbstractContainerRemovable implements Supplier<Map<Integer, Slot>> {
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

	public ArtefactsMenuMenu(int id, Inventory inv, FriendlyByteBuf extraData) {
		super(ToamodModMenus.ARTEFACTS_MENU.get(), id, 28);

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

		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				final int slotid = i * 9 + j;
				this.customSlots.put(slotid, this.addSlot(new SlotItemHandler(internal, slotid, 8 + 18 * j, 8 + 18 * i) {
					private final int slot = slotid;

					@Override
					public boolean mayPlace(ItemStack stack) {
						return false;
					}

					@Override
					public void onTake(Player entity, ItemStack stack) {
						super.onTake(entity, stack);
						slotChanged(slot);
					}
				}));
			}
		}
		this.customSlots.put(27, this.addSlot(new SlotItemHandler(internal, 27, 80, 62) {
			private final int slot = 27;

			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}

			@Override
			public void onTake(Player entity, ItemStack stack) {
				super.onTake(entity, stack);
				slotChanged(slot);
			}
		}));
		for (int si = 0; si < 3; ++si)
			for (int sj = 0; sj < 9; ++sj)
				this.addSlot(new Slot(inv, sj + (si + 1) * 9, 8 + sj * 18, 98 + si * 18));
		for (int si = 0; si < 9; ++si)
			this.addSlot(new Slot(inv, si, 8 + si * 18, 156));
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

	private void slotChanged(int slot) {
		if (world.isClientSide())
			return;
		System.out.println("slotChanged - serverside, slot=" + slot);
		clearIllegalVItems(entity);

		if (slot == slotCount - 1) {
			BlockPos _bpos = BlockPos.containing(x, y, z);
			NetworkHooks.openScreen((ServerPlayer) entity, createMenuToOpen("PlayerProfileMenu", _bpos, PlayerProfileMenu.class), _bpos);
			return;
		}

		ToamodModVariables.PlayerVariables plyVars = entity.getCapability(ToamodModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new ToamodModVariables.PlayerVariables());
		LazyOptional<IItemHandler> artefactInvItem = plyVars.artefactsInv.getCapability(ForgeCapabilities.ITEM_HANDLER, null);

		artefactInvItem.ifPresent(inv -> {
			ItemStack removeItem = inv.getStackInSlot(slot);
			if (!(removeItem.getItem() instanceof ToaArtefact))
				return;

			entity.addItem(removeItem.copy());

			if (inv instanceof IItemHandlerModifiable itemHandlerModifiable) {
				itemHandlerModifiable.setStackInSlot(slot, ItemStack.EMPTY);
			}

			System.out.println("removed artefact code block (removeItem=" + removeItem.getItem() + ", item in artfInv=" + inv.getStackInSlot(slot).getItem() + ")");
		});

		refreshVisualItems(slot);
	}

	private void refreshVisualItems() {
		refreshVisualItems(-1);
	}

	/**
	 *@param slot which is refreshed (set -1 to refresh all) 
	 */
	private void refreshVisualItems(int slot) {
		System.out.println("called refreshVisualItems with slot: " + slot);
		ToamodModVariables.PlayerVariables plyVars = entity.getCapability(ToamodModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new ToamodModVariables.PlayerVariables());

		if (plyVars.artefactsInv.isEmpty())
			plyVars.artefactsInv = new ItemStack(ToamodModItems.ARTEFACTS_ITEM.get());

		LazyOptional<IItemHandler> artefactInvItem = plyVars.artefactsInv.getCapability(ForgeCapabilities.ITEM_HANDLER, null);

		artefactInvItem.ifPresent(inv -> {
		
			int start = slot; //inclusive
			int end = slot + 1; //exclusive

			if (slot < 0) {
				start = 0;
				end = slotCount - 1;
			}
			for (int i = start; i < end; i++) {
				ItemStack item = inv.getStackInSlot(i).copy();
				if (item.isEmpty())
					item = createEmptyArtefactVItem(i);
				else {
					ListTag lore = new ListTag();
					lore.add(StringTag.valueOf(StringTag.quoteAndEscape("")));
					lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§eClick to remove:")));
					item.getOrCreateTag().put("display", new CompoundTag());
					item.getOrCreateTag().getCompound("display").put("Lore", lore);
					item.getOrCreateTag().putBoolean("delete", true);
				}
				((Slot) customSlots.get(i)).set(item);
			}
			((Slot) customSlots.get(slotCount - 1)).set(getBackVItem());
		});
		entity.containerMenu.broadcastChanges();
	}

	private ItemStack createEmptyArtefactVItem(int slot) {
		if (slot < 0)
			return null;

		if (slot >= ArtefactHandler.ARTEFACT_COUNT) {
			ItemStack result = new ItemStack(Items.GRAY_STAINED_GLASS_PANE);
			result.setHoverName(Component.literal(""));
			result.getOrCreateTag().putBoolean("delete", true);

			return result;
		}
		ArtefactHandler.ArtefactSlotData data = ArtefactHandler.ArtefactSlots[slot];
		ItemStack result = new ItemStack(Items.GRAY_DYE);
		result.setHoverName(Component.literal("§7" + data.name()));
		ListTag lore = new ListTag();
		lore.add(StringTag.valueOf(StringTag.quoteAndEscape("")));
		lore.add(StringTag.valueOf(StringTag.quoteAndEscape(data.description())));
		lore.add(StringTag.valueOf(StringTag.quoteAndEscape("")));
		lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§7Artefacts:")));

		for (Item item : data.artefacts()) {
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§8 - " + (new ItemStack(item)).getHoverName().getString())));
		}

		result.getOrCreateTag().getCompound("display").put("Lore", lore);
		result.getOrCreateTag().putBoolean("delete", true);
		return result;
	}

	@Override
	public void removed(Player playerIn) {
		if (world.isClientSide())
			return;
		super.removed(playerIn);
		for (int i = 0; i < slotCount; i++) {
			((Slot) customSlots.get(i)).set(ItemStack.EMPTY);
		}
	}

	public Map<Integer, Slot> get() {
		return customSlots;
	}
}
