package com.overheadspreview;

import java.awt.RenderingHints;

/**
 * How the preview sprite is resampled when drawn at a non-native scale (other than 100%).
 * Each method trades sharpness for smoothness differently.
 */
public enum ScaleInterpolation
{
	NEAREST_NEIGHBOR("Nearest neighbour", RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR),
	BILINEAR("Bilinear", RenderingHints.VALUE_INTERPOLATION_BILINEAR),
	BICUBIC("Bicubic", RenderingHints.VALUE_INTERPOLATION_BICUBIC);

	private final String displayName;
	final Object hintValue;

	ScaleInterpolation(String displayName, Object hintValue)
	{
		this.displayName = displayName;
		this.hintValue = hintValue;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
