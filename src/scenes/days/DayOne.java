package scenes.days;

import assets.Fonts;
import assets.Images;
import assets.Musics;
import assets.Sounds;
import dev.pikostudios.muzzle.bridge.*;
import game.dialogue.DialogueManager;
import prefabs.actors.objects.DeadTree;
import game.InputManager;
import prefabs.actors.objects.Cabinet;
//import prefabs.actors.objects.Tree;
import utils.helpers.Random;
import utils.math.Vector2;
import utils.muzzle.SceneManager;
import prefabs.objects.Cabin;

import java.util.Arrays;
import java.util.List;

public class DayOne extends Day
{
	private boolean hasItems;
	private boolean end;
	private int timer;

	private float birdTimer;
	private float nextBirdInterval;
	private int endTimer;

	// Simplified dialogue state management
	private DialogueState currentDialogueState;
	private boolean waitingForDialogueEnd;
	private int dialogueDelayTimer;
	private static final int DIALOGUE_DELAY = 60; // Delay between dialogues (1 second at 60fps)

	@Override
	public void init(Applet applet, SceneManager manager)
	{
		this.world.instantiatePrefab(new Cabin(), Vector2.zero());

		for (Vector2 pos : Day.forestPositions)
		{
			this.world.addActor(new DeadTree(pos));
		}

		hasItems = true;
		timer = 300;
		this.birdTimer = 0f;
		this.nextBirdInterval = getRandomInterval();
		endTimer = 360;

		this.dialogueManager = new DialogueManager(applet);
		this.currentDialogueState = DialogueState.SCARED;
		this.waitingForDialogueEnd = false;
		this.dialogueDelayTimer = 0;
	}

	// Dialogue state enum for cleaner state management
	private enum DialogueState {
		SCARED,
		FRIGHTENED,
		PASSOUT,
		DREAM,
		FINISHED
	}

	@Override
	public void update(Applet applet, SceneManager manager, Vector2.View playerPosition)
	{
		if (dialogueManager != null)
		{
			dialogueManager.update(applet);
		}

		if (hasItems && (playerPosition.getX() * playerPosition.getX() + playerPosition.getY() * playerPosition.getY()) >= (22 * 22))
		{
			currentDialogueState = DialogueState.FRIGHTENED;
			startNextDialogue(applet);
			InputManager.lockInput(applet);
			hasItems = false;
		}

		// Handle dialogue progression
		handleDialogueProgression(applet);
	}

	private void handleDialogueProgression(Applet applet)
	{
		// Check if dialogue manager is currently showing dialogue
		boolean dialogueActive = dialogueManager.isActive();

		// If we're waiting for dialogue to end and it just ended, start delay timer
		if (waitingForDialogueEnd && !dialogueActive)
		{
			waitingForDialogueEnd = false;
			dialogueDelayTimer = DIALOGUE_DELAY;
		}

		// Handle delay timer
		if (dialogueDelayTimer > 0)
		{
			dialogueDelayTimer--;
			if (dialogueDelayTimer == 0)
			{
				// Start next dialogue
				startNextDialogue(applet);
			}
		}

		// Start initial dialogue
		if (currentDialogueState == DialogueState.SCARED && !waitingForDialogueEnd && dialogueDelayTimer == 0)
		{
			startNextDialogue(applet);
		}

		if(end)
		{
			endTimer--;
		}
	}

	private void startNextDialogue(Applet applet)
	{
		switch (currentDialogueState)
		{
			case SCARED:
				InputManager.lockInput(applet);
				dialogueManager.startDialogue(applet, "narration",
						Arrays.asList("what kind of footprints are these?"));
				currentDialogueState = DialogueState.FINISHED;
				waitingForDialogueEnd = true;
				InputManager.unlockInput(applet);
				break;

			case FRIGHTENED:
				dialogueManager.startDialogue(applet, "narration",
						Arrays.asList("Frightened, the man begins to walk slower and slower until..."));
				currentDialogueState = DialogueState.PASSOUT;
				waitingForDialogueEnd = true;
				break;

			case PASSOUT:
				dialogueManager.startDialogue(applet, "narration",
						Arrays.asList("he finally passes out at the location of the firewood."));
				currentDialogueState = DialogueState.DREAM;
				waitingForDialogueEnd = true;
				break;

			case DREAM:
				dialogueManager.startDialogue(applet, "narration",
						Arrays.asList("He then transitions into a dream..."));
				currentDialogueState = DialogueState.FINISHED;
				waitingForDialogueEnd = true;
				end = true;
				break;

			case FINISHED:
				// All dialogues finished
				break;
		}

		updateBirdAmbience(applet);
	}

	private void updateBirdAmbience(Applet applet)
	{
		birdTimer += (float) applet.getDeltaTime();

		if(birdTimer >= nextBirdInterval)
		{
			Sounds.birdAmbience.play(1.0f, 0.05f);
			birdTimer = 0f;
			nextBirdInterval = getRandomInterval();
		}
	}

	private float getRandomInterval()
	{
		return Random.random(20f, 30f);
	}

	@Override
	public void ui(Applet applet, SceneManager manager)
	{
		dialogueManager.render(applet, manager);

		if (hasItems)
		{
			Text.draw(applet, "Head into the forest", (applet.getWidth() / 2f) - 120f, 48, 24.f, Fonts.openSans, Tint.WHITE);
			Images.Items.lighter.draw(applet, applet.getWidth() - Images.Items.lighter.getWidth(), applet.getHeight() - Images.Items.lighter.getHeight() - 8, Tint.WHITE);
			Images.Items.axe.draw(applet, applet.getWidth() - Images.Items.lighter.getWidth() - 16 - Images.Items.axe.getWidth(), applet.getHeight() - Images.Items.axe.getHeight() - 8, Tint.WHITE);
		}
		
		if (endTimer <= 0)
		{
			Rectangle.draw(applet, 0, 0, applet.getWidth(), applet.getHeight(), Tint.BLACK);
			if(timer > 0)
			{
				Text.draw(applet, "Day 2", (applet.getWidth() / 2f) - 10, (applet.getHeight()) / 2f - 24.f, 24.f, Fonts.openSans, Tint.WHITE);
				timer--;
			}
			if(timer <= 0)
			{
				InputManager.unlockInput(applet);
				switchDay(2);
			}
		}
	}

	@Override
	public void enter(SceneManager manager)
	{
		Musics.forestMusic.loop(1.0f, 0.25f);
		Sounds.windAmbience.loop(1.0f, 0.1f);
	}
	@Override
	public void leave(SceneManager manager)
	{
		Musics.forestMusic.stop();
		Sounds.windAmbience.stop();
	}

	public void unload(Applet applet)
	{

	}
}