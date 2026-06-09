package assets;

import dev.pikostudios.muzzle.bridge.Applet;
import dev.pikostudios.muzzle.bridge.Font;
import org.newdawn.slick.TrueTypeFont;

public final class Fonts
{
	public static Font openSans;
	public static Font typeMachine;
	public static Font title;
	public static Font theScreaming;
	public static Font helpMe;
	public static Font colatera;
	public static Font anotherDanger;
	public static Font fragmentCore;
	public static Font monster;
	public static Font arial;

	public static void init(Applet applet)
	{
		openSans = Font.load(applet, "assets/fonts/OpenSans/OpenSans-Regular.ttf");
		typeMachine = Font.load(applet, "assets/fonts/Type Machine.ttf");
		title = Font.load(applet, "assets/fonts/quiethorrorstory.ttf");
		theScreaming = Font.load(applet, "assets/fonts/the_screaming.ttf");
		helpMe = Font.load(applet, "assets/fonts/HelpMe.ttf");
		colatera = Font.load(applet, "assets/fonts/ColateraSoft.ttf");
		anotherDanger = Font.load(applet, "assets/fonts/AnotherDanger.ttf");
		fragmentCore = Font.load(applet, "assets/fonts/Fragmentcore.ttf");
		monster = Font.load(applet, "assets/fonts/monster.ttf");
		arial = Font.load(applet, "assets/fonts/arial.ttf");
	}
	
	public static void unload()
	{
		openSans.unload();
		typeMachine.unload();
		title.unload();
		theScreaming.unload();
		helpMe.unload();
		colatera.unload();
		anotherDanger.unload();
		fragmentCore.unload();
		monster.unload();
	}
}