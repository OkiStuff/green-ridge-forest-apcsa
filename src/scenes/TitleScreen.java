package scenes;

import assets.Fonts;
import assets.Musics;
import assets.Shaders;
import assets.Sounds;
import core.Main;
import dev.pikostudios.muzzle.bridge.*;
import ui.PauseButton;
import ui.MenuManager;
import ui.MenuState;
import utils.muzzle.Scene;
import utils.muzzle.SceneManager;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;

public class TitleScreen extends Scene
{
	public TitleScreen(int id)
	{
		super(id);
	}
	private Sprite titleScreen1;
	private Sprite titleScreen2;
	private Sprite titleScreen3;
	private Sprite titleScreen4;
	private Sprite titleScreen5;

	private Sprite[] backgrounds;
	private int currentBackground;
	private int nextBackground;
	private float fadeTimer;
	private final float FADE_DURATION = 2.0f;
	private final float DISPLAY_DURATION = 8.0f;
	private float transparency;

	private float flashAlpha;
	private float flashTimer;


	private PauseButton[] menuButtons;
	private float menuAnimationTime;
	private MenuManager menuManager;
	private boolean inSubMenu;
	private boolean mouseWasPressed = false; // prevent sound effect duplication

	@Override
	public void init(Applet applet, SceneManager manager)
	{
		titleScreen1 = Sprite.load("assets/images/titlescreen/grf_titlescreen1.png");
		titleScreen2 = Sprite.load("assets/images/titlescreen/grf_titlescreen2.png");
		titleScreen3 = Sprite.load("assets/images/titlescreen/grf_titlescreen3.png");
		titleScreen4 = Sprite.load("assets/images/titlescreen/grf_titlescreen4.png");
		titleScreen5 = Sprite.load("assets/images/titlescreen/grf_titlescreen5.png");

		backgrounds = new Sprite[] { titleScreen1, titleScreen2, titleScreen3, titleScreen4, titleScreen5 };
		currentBackground = 0;
		nextBackground = 1;
		fadeTimer = 0;
		transparency = 0;

		flashAlpha = 255;
		flashTimer = 0;
		menuAnimationTime = 0;
		inSubMenu = false;

		menuManager = new MenuManager(applet);
		menuManager.setState(MenuState.MAIN);

		initializeMenuButtons(applet);
		Input.setCursorState(applet, Input.CURSOR_STATE_NORMAL);

	}

	private void initializeMenuButtons(Applet applet)
	{
		float menuX = applet.getWidth() / 6f;
		float menuY = (applet.getHeight() / 2f) - 200;
		String[] menuItems = { "Start Game", "Help", "Credits", "Exit" };
		menuButtons = new PauseButton[menuItems.length];
		float spacing = 120;

		for (int i = 0; i < menuItems.length; i++)
		{
			float buttonY = menuY + (i * spacing);
			menuButtons[i] = new PauseButton(menuItems[i], menuX - 150, buttonY); // Offset X to center text
		}
	}

	@Override
	public void enter(SceneManager manager)
	{
		Musics.titleScreenMusic.loop(1.0f, 0.25f);
	}
	@Override
	public void leave(SceneManager manager)
	{
		Musics.titleScreenMusic.stop();
	}

	@Override
	public void update(Applet applet, SceneManager manager)
	{

		if (Input.keyPressed(applet, Input.KEY_ESCAPE))
		{
			if (inSubMenu)
			{
				inSubMenu = false;
				menuManager.setState(MenuState.MAIN);
			}
		}

		if (Input.keyPressed(applet, Input.KEY_ENTER) && !inSubMenu)
		{
			Input.setCursorState(applet, Input.CURSOR_STATE_DISABLED);
			manager.switchScene(Main.GAME_ID);
		}

		menuManager.handleInput(applet);

		updateMenuInteractions(applet, manager);

		fadeTimer += (float) applet.getDeltaTime();
		flashTimer += (float) applet.getDeltaTime();
		menuAnimationTime += (float) applet.getDeltaTime();
		flashAlpha = (float) Math.clamp(Math.sin(flashTimer) * 255, 50, 255);

		if (flashAlpha == 50)
		{
			flashTimer += 0.2f;
		}

		if(fadeTimer < DISPLAY_DURATION)
		{
			transparency = 0;
		}
		else if (fadeTimer < DISPLAY_DURATION + FADE_DURATION)
		{
			transparency = (fadeTimer - DISPLAY_DURATION) / FADE_DURATION;
		}
		else
		{
			currentBackground = nextBackground;
			nextBackground = (nextBackground + 1) % backgrounds.length;
			fadeTimer = 0;
			transparency = 0;
		}
	}

	private void updateMenuInteractions(Applet applet, SceneManager manager)
	{
		boolean mousePressed = Input.mousePressed(applet, Input.MOUSE_BUTTON_LEFT);

		if (menuManager.getCurrentState() == MenuState.MAIN && mousePressed && !mouseWasPressed)
		{
			double mouseX = Input.getMouseX(applet);
			double mouseY = Input.getMouseY(applet);

			for (int i = 0; i < menuButtons.length; i++)
			{
				if (menuButtons[i].isMouseOver((int)mouseX, (int)mouseY))
				{
					switch (i)
					{
						case 0: // Start Game
							Sounds.backUI.play(1.0f, 0.08f);
							Input.setCursorState(applet, Input.CURSOR_STATE_DISABLED);
							manager.switchScene(Main.GAME_ID);
							break;
						case 1: // Help
							Sounds.enterUI.play(1.0f, 0.01f);
							inSubMenu = true;
							menuManager.setState(MenuState.HELP);
							break;
						case 2: // Credits
							Sounds.enterUI.play(1.0f, 0.01f);
							inSubMenu = true;
							menuManager.setState(MenuState.CREDITS);
							break;
						case 3: // Exit
							Sounds.backUI.play(1.0f, 0.08f);
							applet.terminate();
							break;
					}
				}
			}
		}
		mouseWasPressed = mousePressed;
	}

	@Override
	public void render(Applet applet, SceneManager manager)
	{
		Tint alphaFlash = new Tint(255, 255, 255, (int) flashAlpha);
		Tint nightBlue = new Tint(0, 48, 100,255);
		Tint fadeTint = new Tint(0, 48, 100, (int)(255 * transparency));

		Drawing.clearScreen(nightBlue);
		backgrounds[currentBackground].drawResized(applet, 0, 0, applet.getWidth(), applet.getHeight(), nightBlue);

		if(fadeTimer >= DISPLAY_DURATION)
		{
			backgrounds[nextBackground].drawResized(applet, 0, 0, applet.getWidth(), applet.getHeight(), fadeTint);
		}

		beginUI(applet);

		if (menuManager.getCurrentState() == MenuState.MAIN)
		{
			renderMainTitleScreen(applet, alphaFlash);
		}
		else
		{
			menuManager.render(applet, menuAnimationTime);
		}

		endUI(applet);
	}

	private void renderMainTitleScreen(Applet applet, Tint alphaFlash)
	{
		for (int i = 0; i < menuButtons.length; i++)
		{
			menuButtons[i].render(applet, i, menuAnimationTime);
		}

		Text.draw(applet, "Green Ridge Forest", (applet.getWidth() / 2f) - 240f, (applet.getHeight() / 2f) - 200f, 96.f, Fonts.title, Tint.RED);
		Text.draw(applet, "by New Age Visionaries of Ivan (formerly S.S. Ivan)", (applet.getWidth() - 700), (applet.getHeight() - 50), 24.f, Fonts.typeMachine, Tint.WHITE);
		Text.draw(applet, "Made with Muzzle - Copyright (c) 2021-2022 Piko Studios", 25, (applet.getHeight() - 25), 12.f, Fonts.typeMachine, Tint.WHITE);
		Text.draw(applet, "Press Enter to begin.", (applet.getWidth() / 2) - 150, (applet.getHeight() / 2) + 200, 24.f, Fonts.typeMachine, alphaFlash);
	}

	private static void beginUI(Applet applet)
	{
		Shaders.ui.uploadUniform("uActive", 1);
		Shaders.ui.use(applet);
	}

	private static void endUI(Applet applet)
	{
		Drawing.endDrawing(applet);
		Shaders.ui.uploadUniform("uActive", 0);
	}

	@Override
	public void unload(Applet applet)
	{

		Sprite.unload(this.titleScreen1);
		Sprite.unload(this.titleScreen2);
		Sprite.unload(this.titleScreen3);
		Sprite.unload(this.titleScreen4);
		Sprite.unload(this.titleScreen5);
	}
}