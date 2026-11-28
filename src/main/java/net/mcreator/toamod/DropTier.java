package net.mcreator.toamod;

public enum DropTier {
	TIER_1(1, "§e", 1000),
	TIER_2(2, "§c", 2500),
	TIER_3(3, "§4", 5000);

	DropTier(int tier, String color, int rngXpGain) {
		Tier = tier;
		TierColor = color;
		RngXpGain = rngXpGain;
	}

	public final int Tier;
	public final String TierColor;
	public final int RngXpGain;

	public static final int MAX_TIER = 3;
}
