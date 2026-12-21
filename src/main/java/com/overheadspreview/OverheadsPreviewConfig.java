package com.overheadspreview;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(OverheadsPreviewConfig.GROUP)
public interface OverheadsPreviewConfig extends Config
{
	String GROUP = "overheadspreview";

	@ConfigItem(
		keyName = "opacity",
		name = "Preview opacity",
		description = "How transparent the preview icon is drawn (0 = invisible, 100 = solid).",
		position = 1
	)
	@Range(min = 1, max = 100)
	@Units(Units.PERCENT)
	default int opacity()
	{
		return 75;
	}

	@ConfigItem(
		keyName = "showWhenInactive",
		name = "Show when no prayer active",
		description = "Also show the preview (in its offset position) when no overhead protection prayer is active.",
		position = 2
	)
	default boolean showWhenInactive()
	{
		return false;
	}

	@ConfigItem(
		keyName = "gap",
		name = "Side gap",
		description = "Pixels of clearance between an already-active overhead icon and the preview beside it.",
		position = 3
	)
	@Range(min = 0, max = 64)
	@Units(Units.PIXELS)
	default int gap()
	{
		return 6;
	}

	@ConfigItem(
		keyName = "direction",
		name = "Adjacent direction",
		description = "Where the preview sits relative to an already-active overhead prayer icon.",
		position = 4
	)
	default PreviewDirection direction()
	{
		return PreviewDirection.RIGHT;
	}

	@ConfigItem(
		keyName = "scale",
		name = "Preview scale",
		description = "Size of the preview icon relative to the native overhead icon, consistent at any scaling value.",
		position = 5
	)
	@Range(min = 25, max = 300)
	@Units(Units.PERCENT)
	default int scale()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "interpolation",
		name = "Scaling Type",
		description = "How the preview is resampled when scaled below 100%.",
		position = 6
	)
	default ScaleInterpolation interpolation()
	{
		return ScaleInterpolation.BICUBIC;
	}
}
