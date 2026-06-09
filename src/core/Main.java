package core;

import assets.*;
import dev.pikostudios.muzzle.bridge.Applet;
import org.newdawn.slick.SlickException;
import org.newdawn.slick.Sound;
import scenes.Game;
import scenes.TitleScreen;
import utils.muzzle.Application;
import engine.world.Engine;
import game.InputManager;
import utils.helpers.Debugger;

import java.awt.*;

public class Main extends Application
{
	private static final boolean ATTACH_RENDERDOC_ON_DEBUG = true;
	private static final boolean FORCE_WINDOWED = false;
	
	static
	{
		if (Debugger.isDebuggerAttached() && ATTACH_RENDERDOC_ON_DEBUG)
		{
			try
			{
				System.loadLibrary("renderdoc");
				System.out.println("Renderdoc successfully hooked");
			}

			catch (UnsatisfiedLinkError _)
			{
				System.out.println("Could not find renderdoc library.");
			}
		}
	}
	
	@SuppressWarnings("FieldCanBeLocal")
	private static final boolean RELEASE_BUILD = false;
	
	public static final int GAME_ID = 0;
	public static final int MENU_ID = 1;
	public static final int EXAMPLESCENE_ID = 2;
	
	public Main(String title, int width, int height, int flags)
	{
		super(title, width, height, flags);
	}
	
	public static void init(Applet applet)
	{
		Shaders.init();
		Images.init();
		Fonts.init(applet);
		InputManager.init(applet);
		Sounds.init();
		Musics.init();
	}
	
	public static void cleanup()
	{
		Shaders.unload();
		Images.unload();
		Fonts.unload();
		Engine.cleanup();
	}
	
	@Override
	protected void initScenes()
	{
		this.manager.addScene(new TitleScreen(MENU_ID));
		this.manager.addScene(new Game(GAME_ID));
	}

	public static void main(String[] args)
	{
		boolean isWindows = System.getProperty("os.name").startsWith("Windows");
		
		if (isWindows)
		{
			// Muzzle depends on a pthread and seh implementation and windows doesn't supply them :))) #posix
			System.loadLibrary("libwinpthread-1");
			System.loadLibrary("libgcc_s_seh-1");
		}
		
//		if (RELEASE_BUILD)
//		{
//			ShaderProcessor processor = new ShaderProcessor();
//			processor.start();
//		}

		Application application = initApplication();
		init(application.getApplet());
		application.start();
		cleanup();
	}

	private static Application initApplication()
	{
		DisplayMode primaryMonitorDisplayInfo = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDisplayMode();

		int width = primaryMonitorDisplayInfo.getWidth() / 2;
		int height = primaryMonitorDisplayInfo.getHeight() / 2;
		
		int flags = Applet.APPLET_FLAG_TRACK_DELTA_TIME | Applet.APPLET_FLAG_ENABLE_SHADER_PASS_DEPTH_TEXTURE | Applet.APPLET_FLAG_VSYNC;

		if (RELEASE_BUILD || !FORCE_WINDOWED)
		{
			width = 0;
			height = 0;
			flags |= Applet.APPLET_FLAG_FULLSCREEN;
		}

		return new Main("Green Ridge Forest", width, height, flags);
	}
}