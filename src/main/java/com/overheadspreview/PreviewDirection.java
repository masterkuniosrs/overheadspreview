package com.overheadspreview;

/**
 * Where the preview icon sits relative to an already-active overhead prayer icon.
 * Ordered top-left, then clockwise. {@code dx}/{@code dy} are screen-space unit
 * steps (y grows downward); diagonals apply both.
 */
public enum PreviewDirection
{
	TOP_LEFT("Top-left", -1, -1),
	TOP("Top", 0, -1),
	TOP_RIGHT("Top-right", 1, -1),
	RIGHT("Right", 1, 0),
	BOTTOM_RIGHT("Bottom-right", 1, 1),
	BOTTOM("Bottom", 0, 1),
	BOTTOM_LEFT("Bottom-left", -1, 1),
	LEFT("Left", -1, 0);

	private final String displayName;
	final int dx;
	final int dy;

	PreviewDirection(String displayName, int dx, int dy)
	{
		this.displayName = displayName;
		this.dx = dx;
		this.dy = dy;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
