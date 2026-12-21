package com.overheadspreview;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.Prayer;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

class OverheadsPreviewOverlay extends Overlay
{
	// Screen-space lift of the preview above the head. The native overhead icon's lift
	// foreshortens with camera pitch, so we interpolate between measured endpoints:
	// GROUND_LIFT px at PITCH_GROUND (camera level) ... OVERHEAD_LIFT px at PITCH_OVERHEAD
	// (camera top-down). Pitch values are from client.getCameraPitch().
	private static final int GROUND_LIFT = 25;
	private static final int OVERHEAD_LIFT = 19;
	private static final int PITCH_GROUND = 1024;
	private static final int PITCH_OVERHEAD = 3064;

	private final Client client;
	private final OverheadsPreviewConfig config;
	private final OverheadsPreviewPlugin plugin;

	@Inject
	private OverheadsPreviewOverlay(Client client, OverheadsPreviewConfig config, OverheadsPreviewPlugin plugin)
	{
		this.client = client;
		this.config = config;
		this.plugin = plugin;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		Prayer prayer = plugin.getHoveredPrayer();
		if (prayer == null)
		{
			return null;
		}

		Player me = client.getLocalPlayer();
		if (me == null)
		{
			return null;
		}

		// Only draw preview with no active overhead on user opt-in
		boolean overheadActive = me.getOverheadIcon() != null;
		if (!overheadActive && !config.showWhenInactive())
		{
			return null;
		}

		BufferedImage sprite = plugin.getSprite(prayer);
		if (sprite == null)
		{
			return null; // sprite not loaded yet
		}

		// Anchor at the model top (a parallax-stable world point, like the native
		// overhead's base), then raise it above the head in screen space.
		Point anchor = me.getCanvasImageLocation(sprite, me.getLogicalHeight());
		if (anchor == null)
		{
			return null;
		}

		// The native icon is drawn at the sprite's native size; our preview is drawn at
		// the configured scale. Keep the scaled preview centred on the same point the
		// unscaled one would occupy, rather than letting it grow from a fixed corner.
		int nativeW = sprite.getWidth();
		int nativeH = sprite.getHeight();
		float scale = clampedScale();
		int scaledW = Math.round(nativeW * scale);
		int scaledH = Math.round(nativeH * scale);

		int x = anchor.getX() - (scaledW - nativeW) / 2;
		int y = anchor.getY() - headLift() - (scaledH - nativeH) / 2;

		// Offset clear of the overhead icon in the configured direction. Both icons are
		// circles inscribed in their (possibly differently sized) square sprites, so step
		// the centres apart by the touching distance -- the sum of each circle's radius,
		// plus gap -- along the *unit* direction vector. This makes gap=0 touch on
		// diagonals exactly as it does on cardinals, rather than leaving the transparent
		// corners as extra margin, and keeps working once the preview is scaled.
		PreviewDirection dir = config.direction();
		double len = Math.sqrt(dir.dx * dir.dx + dir.dy * dir.dy);
		double step = (nativeW + scaledW) / 2.0 + config.gap();
		x += (int) Math.round(dir.dx / len * step);
		y += (int) Math.round(dir.dy / len * step);

		Composite original = graphics.getComposite();
		graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, clampedOpacity()));
		if (scaledW == nativeW && scaledH == nativeH)
		{
			// At 100% scale, draw at native resolution with no resampling. Java2D's
			// width/height overload still runs images through its scaling path even when
			// the destination size matches the source 1:1, which can softens edges
			// slightly depending on the active interpolation hint.
			graphics.drawImage(sprite, x, y, null);
		}
		else
		{
			Object originalInterpolation = graphics.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
			graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, config.interpolation().hintValue);
			graphics.drawImage(sprite, x, y, scaledW, scaledH, null);
			graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
				originalInterpolation == null ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR : originalInterpolation);
		}
		graphics.setComposite(original);

		return null;
	}

	/** Pixels to raise the preview above the head, foreshortened by camera pitch. */
	private int headLift()
	{
		int pitch = client.getCameraPitch();
		float t = (pitch - PITCH_GROUND) / (float) (PITCH_OVERHEAD - PITCH_GROUND);
		t = Math.max(0f, Math.min(1f, t));
		return Math.round(GROUND_LIFT + t * (OVERHEAD_LIFT - GROUND_LIFT));
	}

	private float clampedOpacity()
	{
		return Math.max(0, Math.min(100, config.opacity())) / 100f;
	}

	private float clampedScale()
	{
		return Math.max(1, config.scale()) / 100f;
	}
}
