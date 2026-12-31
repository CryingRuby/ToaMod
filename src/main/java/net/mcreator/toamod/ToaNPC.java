package net.mcreator.toamod;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;

public abstract class ToaNPC extends PathfinderMob {
	public Player TalkTo;

	protected ToaNPC(EntityType<? extends ToaNPC> type, Level level) {
		super(type, level);
		xpReward = 0;
		setNoAi(false);
		setPersistenceRequired();
		TalkTo = null;
	}

	@Override
	public InteractionResult mobInteract(Player sourceentity, InteractionHand hand) {
		//ItemStack itemstack = sourceentity.getItemInHand(hand);
		InteractionResult result = InteractionResult.sidedSuccess(this.level().isClientSide());
		super.mobInteract(sourceentity, hand);
		TalkTo = sourceentity;
		/*
		double x = this.getX();
		double y = this.getY();
		double z = this.getZ();
		Entity entity = this;
		Level world = this.level();
		*/

		return result;
	}
}
