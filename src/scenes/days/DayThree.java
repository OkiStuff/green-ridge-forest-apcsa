package scenes.days;

import assets.Fonts;
import assets.Musics;
import assets.Shaders;
import assets.Sounds;
import dev.pikostudios.muzzle.bridge.*;
import engine.world.Engine;
import engine.world.Face;
import engine.world.Prefab;
import game.ForestGenerator;
import game.InputManager;
import game.Player;
import game.dialogue.DialogueManager;
import prefabs.actors.characters.Monster;
import prefabs.actors.objects.DeadTree;
import prefabs.actors.objects.Table;
import prefabs.objects.Cabin;
import scenes.Game;
import utils.math.Vector2;
import utils.muzzle.SceneManager;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class DayThree extends Day
{
	private static final float MINIMUM_FRAME_TIME = 1 / 15f;
	
	private List<Vector2> mazeTreePositions;
	private List<Face> mazeTreeCollisionFaces;
	private DialogueManager dialogueManager;
	private Monster monster;
	private boolean dead;
	
	private boolean nearDoor;
	private Vector2 doorPosition;
	private boolean playJumpscare;

	private boolean showBeginningDialogue;
	private boolean beginningShown;
	
	@Override
	public void init(Applet applet, SceneManager manager)
	{
		try
		{
			this.mazeTreePositions = ForestGenerator.generateFromMap("assets/images/noise/grf_maze_256x192.png");
			this.mazeTreeCollisionFaces = ForestGenerator.generateCollisionFromMap("assets/images/noise/grf_maze_collision.png");
		}
		
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
		
		for (Vector2 pos : this.mazeTreePositions)
		{
			this.world.addActor(new DeadTree(pos));
		}
		
		for (Face face : this.mazeTreeCollisionFaces)
		{
			this.world.addFace(face);
		}

		this.monster = new Monster(new Vector2(73f, 75f), this.world);
		this.world.addActor(this.monster);
		
		doorPosition = new Vector2(7, -92);
		this.dialogueManager = new DialogueManager(applet);
		this.world.instantiatePrefab(new Cabin(), doorPosition);
		this.monster = new Monster(new Vector2(71, 50), this.world);
		this.world.addActor(this.monster);

		showBeginningDialogue = false;
		beginningShown = false;
		startBeginningDialogue(applet);
	}

	@Override
	public void enter(SceneManager manager)
	{
		Player.sprint();
		Engine.setCameraPosition(71, 57);
		this.player.updatePosition();
		Musics.lurking.loop();
		playJumpscare = true;
		Musics.lurking.loop(1.0f, 0.3f);
	}
	@Override
	public void leave(SceneManager manager)
	{
		Player.walk();
		Musics.lurking.stop();
	}

	@Override
	public void update(Applet applet, SceneManager manager, Vector2.View playerPosition)
	{

		dialogueManager.update(applet);

		nearDoor = doorPosition.distance(playerPosition) < 3d;
		
		if (nearDoor && Input.keyPressed(applet, Input.KEY_E))
		{
			switchDay(4);
		}
		
		if (playerPosition.getX() != 71 || playerPosition.getY() != 57)
		{
			this.monster.beginAttack();
		}
		
		if (monster.getPosition().distance(playerPosition) < 1d)
		{
			dead = true;
			this.monster.reset(new Vector2(71, 50));
			
			if (playJumpscare)
			{
				Sounds.jumpscare.play();
				playJumpscare = false;
			}
		}
		
		if (dead)
		{
			InputManager.lockInput(applet);
			
			if (Input.keyPressed(applet, Input.KEY_ENTER))
			{
				this.enter(manager);
				dead = false;
				InputManager.unlockInput(applet);
			}
		}
		
		if (applet.getDeltaTime() >= MINIMUM_FRAME_TIME && Input.keyPressed(applet, Input.KEY_M))
		{
			switchDay(4);
		}
	}
	private void startBeginningDialogue(Applet applet)
	{
		if(!showBeginningDialogue)
		{
			List<String> lines = Arrays.asList(
					"...What happened? Where am I?",
					"...",
					"...! NO!"
			);
			dialogueManager.startDialogue(applet, "narration", lines);
			showBeginningDialogue = true;
		}
	}
	@Override
	public void ui(Applet applet, SceneManager manager)
	{
		if (applet.getDeltaTime() >= MINIMUM_FRAME_TIME)
		{
			Text.draw(applet, "Press [M] to skip maze (due to performance)", (applet.getWidth() / 2f) - 150f, (applet.getHeight() / 2f) + 200, 24.f, Fonts.openSans, Tint.WHITE);
		}
		if (dead)
		{
			Rectangle.draw(applet, 0, 0, applet.getWidth(), applet.getHeight(), Tint.BLACK);
			Text.draw(applet, "DEAD", (applet.getWidth() / 2f) - 72f, (applet.getHeight() / 2f) - 24f, 128f, Fonts.title, Tint.RED);
			Text.draw(applet, "Press Enter", (applet.getWidth() / 2f) - 96f, (applet.getHeight() / 2f) + 24f, 24f, Fonts.typeMachine, Tint.WHITE);
		}

		if (nearDoor)
		{
			Text.draw(applet, "Press [E] to enter the cabin", (applet.getWidth() / 2f) - 150f, (applet.getHeight() / 2f) + 200, 24.f, Fonts.openSans, Tint.WHITE);
		}
		dialogueManager.render(applet, manager);
	}
}
