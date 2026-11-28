package net.mcreator.toamod;

import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;

import net.mcreator.toamod.procedures.ChkPlayerLvlLevelUpProcedure;
import net.mcreator.toamod.network.ToamodModVariables;

import java.util.List;
import java.util.ArrayList;

public final class ToaMilestoneHandler {
	public enum MilestoneType {
		PATH_OF_THE_REAPER("Path Of The Reaper", "§7Kill monster to progress in the Path Of The Reaper!§r", "\u00A7bThe Bartender\u00A7r", new int[]{20, 40, 60, 80, 100, 140, 180, 220, 280, 360, 440, 520, 600, 700, 800, 1000, 1200, 1400, 1600, 2000}), 
		DWARFS_WAY("Dwarfs Way", "§7Mine Ores to progress in the Dwarfs Way!§r", "\u00A7bKaijin\u00A7r", new int[]{10, 20, 30, 40, 50, 70, 90, 110, 140, 180, 220, 260, 300, 350, 400, 500, 600, 700, 800, 1000});

		MilestoneType(String _Name, String description, String _RewardNPCName, int... _StatsToLvlUp) {
			StatsToLvlUp = _StatsToLvlUp;
			Name = _Name;
			Description = description;
			RewardNPCName = _RewardNPCName;
		}

		public final int StatsToLvlUp[];
		public final String Name;
		public final String Description;
		public final String RewardNPCName; //probably later as ToaNpc instead of String
	}

	public static final int MaxMileLevel = 20;
	public static final int[] CorRewOnLvlUp = {500, 1000, 3000, 4000, 5000, 7500, 10_000, 15_000, 20_000, 25_000, 30_000, 40_000, 50_000, 65_000, 80_000, 100_000, 125_000, 150_000, 175_000, 200_000};
	public static final int OreValueIncrease = 5;

	public static void addStatToMile(Player player, int statAmount, MilestoneType mileType) {
		ToamodModVariables.PlayerVariables capability = (player.getCapability(ToamodModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new ToamodModVariables.PlayerVariables()));
		player.getCapability(ToamodModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
			switch (mileType) {
				case PATH_OF_THE_REAPER :
					cap.totalMobsKilled += statAmount;
					break;
				case DWARFS_WAY :
					cap.totalOresMined += statAmount;
					break;
				default :
			}
			capability.syncPlayerVariables(player);
		});
		levelUpIfPossible(player, mileType);
	}

	private static void levelUpIfPossible(Player player, MilestoneType mileType) {
		ToamodModVariables.PlayerVariables capability = player.getCapability(ToamodModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new ToamodModVariables.PlayerVariables());
		final int mileLvl;
		int mileStat = -1;
		switch (mileType) {
			case PATH_OF_THE_REAPER :
				mileLvl = (int) capability.combatMilestoneLvl;
				mileStat = (int) capability.totalMobsKilled;
				break;
			case DWARFS_WAY :
				mileLvl = (int) capability.miningMilestoneLvl;
				mileStat = (int) capability.totalOresMined;
				break;
			default :
				return;
		}
		if (mileLvl >= MaxMileLevel)
			return;
		//change player vars when lvl up
		if (mileStat >= mileType.StatsToLvlUp[mileLvl]) {
			player.getCapability(ToamodModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
				switch (mileType) {
					case PATH_OF_THE_REAPER :
						cap.combatMilestoneLvl++;
						break;
					case DWARFS_WAY :
						cap.miningMilestoneLvl++;
						break;
					default :
				}
				printMilestoneLvlUp(player, mileLvl + 1, mileType);
				//add player xp depending on skill-lvl
				capability.xp += 10 * Math.ceil((double) mileLvl / 10.0);
				ChkPlayerLvlLevelUpProcedure.execute(player);
				capability.syncPlayerVariables(player);
			});
		}
	}

	public static void printMilestoneLvlUp(Player player, int newLvl, MilestoneType mileType) {
		if (newLvl < 1)
			return;
		ToaFormats.printSeperationLine(player);
		ToaFormats.printEmptyLine(player);
		player.displayClientMessage(Component.literal("§3" + mileType.Name + " Milestone:"), false);
		player.displayClientMessage(Component.literal("§6" + (newLvl - 1) + " §3-> §6§l" + newLvl), false);
		ToaFormats.printEmptyLine(player);
		ToamodModVariables.PlayerVariables capability = player.getCapability(ToamodModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new ToamodModVariables.PlayerVariables());
		int claimedRewards = (int) switch (mileType) {
			case PATH_OF_THE_REAPER -> capability.comMilestoneRewardsClaimed;
			case DWARFS_WAY -> capability.minMilestoneRewardsClaimed;
		};
		player.displayClientMessage(Component.literal("§7You have §f§l" + (newLvl - claimedRewards) + "§r§7 unclaimed rewards, speak to " + mileType.RewardNPCName + " §7to collect.§r"), false);
		ToaFormats.printEmptyLine(player);
		ToaFormats.printSeperationLine(player);
	}

	public static List<String> getMilestoneRewardStrings(int lvl, MilestoneType milestoneType) {
		if (lvl <= 0)
			return null;
		return switch (milestoneType) {
			case PATH_OF_THE_REAPER -> getReaperMilestoneRewardString(lvl);
			case DWARFS_WAY -> getDwarfMilestoneRewardString(lvl);
			default -> null;
		};
	}

	private static List<String> getReaperMilestoneRewardString(int lvl) {
		ArrayList<String> rewards = new ArrayList<>();
		switch (lvl) {
			case 20 :
				rewards.add("§8- §bLast Stand §8(passive) §7 unlocked");
		}
		rewards.add("§8- §7+§6" + CorRewOnLvlUp[lvl - 1] + " Cor");
		if (lvl % 2 == 0) {
			rewards.add("§8- §7+§e2 §7Strength");
			rewards.add("§8- §7+§e2 §7Dexterity");
		} ;
		rewards.add("§8- §7+§e1 §7Crit Damage");
		
		return rewards;
	}

	private static List<String> getDwarfMilestoneRewardString(int lvl) {
		ArrayList<String> rewards = new ArrayList<>();
		if (lvl == 10) {
			rewards.add("§8- §bDwarfs Hymne §frecipe §7unlocked");
		}
		if (lvl == 20) {
			rewards.add("§8- §cAncient Dwarven Pickaxe §fupgrade §7unlocked");
		}
		if (lvl % 5 == 0) {
			rewards.add("§8- §7Increase selling value of all §fores §7by §b+" + OreValueIncrease + "%");
		}
		rewards.add("§8- §7+§6" + CorRewOnLvlUp[lvl - 1] + " Cor");
		if (lvl % 2 == 0) {
			rewards.add("§8- §7+§e2 §7Armor");
			rewards.add("§8- §7+§e2 §7Magic Resistance");
		}

		return rewards;
	}
}
