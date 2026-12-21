package com.overheadspreview;

import java.util.Arrays;
import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class OverheadsPreviewPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(OverheadsPreviewPlugin.class);

		// Run in developer mode so the Jagex account auth panel is available in the
		// sidebar to allow login with a Jagex account from the dev client.
		String[] withDevMode = Arrays.copyOf(args, args.length + 1);
		withDevMode[args.length] = "--developer-mode";
		RuneLite.main(withDevMode);
	}
}
