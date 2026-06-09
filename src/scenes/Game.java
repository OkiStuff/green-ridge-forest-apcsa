package scenes;

import assets.Images;
import assets.Shaders;
import assets.Sounds;
import com.sun.source.tree.NewArrayTree;
import dev.pikostudios.muzzle.bridge.*;
import engine.world.Actor;
import engine.world.World;
import game.InputManager;
import game.Player;
import scenes.days.*;
import ui.MenuManager;
import ui.MenuState;
import ui.PauseButton;
import utils.muzzle.Scene;
import utils.muzzle.SceneManager;
import engine.world.Engine;

import java.util.Map;

public class Game extends Scene
{
	private static final Tint RENDER_BACKGROUND_TINT = new Tint(0, 0, 0, 0);
	private static final Day[] DAYS = {new CabinWorld(), new DayOne(), new DayTwo(), new DayThree(), new CabinWorldDayThree(), new DayFour(), new DayFive()};

	private Player player;
	private World currentWorld;

	private Day currentDay;

	private boolean paused;
	private boolean previousPause;
	private float pauseAniTime;
	private PauseButton[] pauseButtons;
	private Sprite pauseMenuBG;

	private MenuManager menuManager;

	public Game(int id)
	{
		super(id);
	}

	@Override
	public void init(Applet applet, SceneManager manager)
	{
		Engine.init(90f, 32);
		
		initializePauseButtons(applet);

		Day.registerDaySwitchCallback((day) ->
		{
			this.currentDay.leave(manager);
			this.currentDay = DAYS[day];
			this.currentWorld = this.currentDay.getWorld();
			this.player.setWorld(this.currentWorld);
			this.currentDay.enter(manager);
			
			Engine.loadWorld(this.currentWorld);
		});

		this.player = new Player();

		this.currentDay = DAYS[0];

		for (Day day : DAYS)
		{
			day.setPlayer(this.player);
			day.init(applet, manager);
		}

		this.currentWorld = this.currentDay.getWorld();
		this.player.setWorld(this.currentWorld);

		Engine.loadWorld(this.currentWorld);

		this.pauseMenuBG = Sprite.load("assets/images/ui/grf_pausemenu_bg.png");
		this.menuManager = new MenuManager(applet);
	}

	@Override
	public void enter(SceneManager manager)
	{
		this.currentDay.enter(manager);
	}

	private void initializePauseButtons(Applet applet)
	{
		float pauseX = (applet.getWidth() / 2f) - 900;
		float pauseY = (applet.getHeight() / 2f) - 550;
		String[] pauseItems = { "Resume", "Help", "Credits", "Exit" };
		pauseButtons = new PauseButton[pauseItems.length];
		float spacing = 200;
		float textX = pauseX + 15;
		float initialTextY = pauseY + 100;

		for (int i = 0; i < pauseItems.length; i++)
		{
			float textY = initialTextY + (i * spacing);
			pauseButtons[i] = new PauseButton(pauseItems[i], textX, textY);
		}
	}

	@Override
	public void update(Applet applet, SceneManager manager)
	{
		boolean pausePressed = Input.keyPressed(applet, Input.KEY_P);

		if (pausePressed && !previousPause)
		{
			if (menuManager.getCurrentState() == MenuState.MAIN)
			{
				paused = !paused;
				Input.setCursorState(applet, paused ? Input.CURSOR_STATE_NORMAL : Input.CURSOR_STATE_DISABLED);
			}
		}

		previousPause = pausePressed;
		pauseAniTime += (float) applet.getDeltaTime();

		if (paused)
		{
			menuManager.handleInput(applet);

			updatePauseMenu(applet, manager);
			return;
		}

		InputManager.cameraControls(applet);
		InputManager.movementControls(applet, this.player);
		
		this.currentDay.update(applet, manager, Engine.getCameraPosition());
		for (Actor actor : this.currentWorld.getActors())
		{
			actor.updateActor(applet);
		}
	}

	private void updatePauseMenu(Applet applet, SceneManager manager)
	{
		if (menuManager.getCurrentState() == MenuState.MAIN && Input.mousePressed(applet, Input.MOUSE_BUTTON_LEFT))
		{
			double mouseX = Input.getMouseX(applet);
			double mouseY = Input.getMouseY(applet);

			for (int i = 0; i < pauseButtons.length; i++)
			{
				if (pauseButtons[i].isMouseOver((int)mouseX, (int)mouseY))
				{
					switch (i)
					{
						case 0: // Resume
							paused = false;
							Input.setCursorState(applet, Input.CURSOR_STATE_DISABLED);
							break;
						case 1: // Help
							Sounds.enterUI.play(1.0f, 0.01f);
							menuManager.setState(MenuState.HELP);
							break;
						case 2: // Credits
							Sounds.enterUI.play(1.0f, 0.01f);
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
	}

	@Override
	public void render(Applet applet, SceneManager manager)
	{
		Drawing.clearScreen(RENDER_BACKGROUND_TINT);

		beginUI(applet);
		this.ui(applet, manager);
		this.currentDay.ui(applet, manager);
		endUI(applet);

		Engine.renderEnvironment(applet, this.currentDay instanceof DayFive ? Images.Tiles.abyss : Images.Tiles.snow);
		Engine.renderWorld(applet);
	}

	private void ui(Applet applet, SceneManager manager)
	{
		if (this.paused)
		{
			if (menuManager.getCurrentState() == MenuState.MAIN)
			{
				this.renderPauseMenu(applet);
			}
			else
			{
				menuManager.render(applet, pauseAniTime);
			}
		}
	}

	private void renderPauseMenu(Applet applet)
	{
		Tint menuBgTint = new Tint(84, 84, 84, 200);
		float pauseRectX = (applet.getWidth() / 2f) - 915;
		float pauseRectY = (applet.getHeight() / 2f) - 507;

		pauseMenuBG.draw(applet, pauseRectX, pauseRectY, menuBgTint);

		for (int i = 0; i < pauseButtons.length; i++)
		{
			pauseButtons[i].render(applet, i, pauseAniTime);
		}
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
}