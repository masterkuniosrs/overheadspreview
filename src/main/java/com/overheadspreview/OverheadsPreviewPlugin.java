package com.overheadspreview;

import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;
import javax.annotation.Nullable;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.HeadIcon;
import net.runelite.api.MenuEntry;
import net.runelite.api.Prayer;
import net.runelite.api.SpriteID;
import net.runelite.api.events.ClientTick;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.Text;

@Slf4j
@PluginDescriptor(
	name = "Overheads Preview",
	description = "Shows the overhead protection prayer you're hovering as a preview icon near your player.",
	tags = {"prayer", "protection", "overhead", "pvp", "preview"}
)
public class OverheadsPreviewPlugin extends Plugin
{
	// The menu option text shown for a prayer in the prayer tab.
	private static final String ACTIVATE = "Activate";
	private static final String DEACTIVATE = "Deactivate";

	// Default (left-click) target text -> Prayer, for the three overhead protections.
	private static final Map<String, Prayer> PROTECTION_BY_NAME = Map.of(
		"Protect from Melee", Prayer.PROTECT_FROM_MELEE,
		"Protect from Missiles", Prayer.PROTECT_FROM_MISSILES,
		"Protect from Magic", Prayer.PROTECT_FROM_MAGIC
	);

	// The authentic overhead prayer icons (symbol + round backdrop, as drawn above
	// heads in-game) live in one sprite archive, one file per HeadIcon ordinal.
	private static final int OVERHEAD_ARCHIVE = SpriteID.OVERHEAD_PROTECT_FROM_MELEE;
	private static final Map<Prayer, Integer> OVERHEAD_FILE = Map.of(
		Prayer.PROTECT_FROM_MELEE, HeadIcon.MELEE.ordinal(),     // 0
		Prayer.PROTECT_FROM_MISSILES, HeadIcon.RANGED.ordinal(), // 1
		Prayer.PROTECT_FROM_MAGIC, HeadIcon.MAGIC.ordinal()      // 2
	);

	@Inject
	private Client client;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private SpriteManager spriteManager;

	@Inject
	private OverheadsPreviewOverlay overlay;

	// Loaded once; populated on the client thread by SpriteManager's async callback.
	private final Map<Prayer, BufferedImage> sprites = new EnumMap<>(Prayer.class);

	// The single prayer currently being previewed, or null for "nothing to show".
	@Nullable
	private Prayer hoveredPrayer;

	@Override
	protected void startUp()
	{
		OVERHEAD_FILE.forEach((prayer, file) ->
			spriteManager.getSpriteAsync(OVERHEAD_ARCHIVE, file, img -> sprites.put(prayer, img)));
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		hoveredPrayer = null;
		sprites.clear();
	}

	@Subscribe
	public void onClientTick(ClientTick tick)
	{
		// Active hover - overwrite each tick (replace / clear)
		hoveredPrayer = resolveHoveredPrayer();
	}

	/**
	 * Reads the default (left-click) menu entry (the same data that renders the
	 * upper-left action text) and returns the overhead protection prayer under the
	 * cursor, or null if we're not hovering one (or it's already active).
	 */
	@Nullable
	private Prayer resolveHoveredPrayer()
	{
		MenuEntry[] entries = client.getMenuEntries();
		if (entries.length == 0)
		{
			return null;
		}

		// Last entry == default/left-click == what the top-left text shows.
		MenuEntry top = entries[entries.length - 1];
		String option = top.getOption();
		if (!ACTIVATE.equals(option) && !DEACTIVATE.equals(option))
		{
			return null;
		}

		Prayer prayer = PROTECTION_BY_NAME.get(Text.removeTags(top.getTarget()));

		// Suppress redundant preview: nothing to preview if it's already on.
		if (prayer == null || client.isPrayerActive(prayer))
		{
			return null;
		}

		return prayer;
	}

	@Nullable
	Prayer getHoveredPrayer()
	{
		return hoveredPrayer;
	}

	@Nullable
	BufferedImage getSprite(Prayer prayer)
	{
		return sprites.get(prayer);
	}

	@Provides
	OverheadsPreviewConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(OverheadsPreviewConfig.class);
	}
}
