package scenes.days;

import assets.Fonts;
import assets.Musics;
import dev.pikostudios.muzzle.bridge.Applet;
import dev.pikostudios.muzzle.bridge.Input;
import dev.pikostudios.muzzle.bridge.Text;
import dev.pikostudios.muzzle.bridge.Tint;
import game.dialogue.DialogueManager;
import utils.helpers.InputHelper;
import utils.math.Vector2;
import utils.muzzle.SceneManager;

import java.util.Arrays;

public class DayFive extends Day
{
	private boolean terminate;
	private boolean terminateTimerStart;
	private int terminateTimer;

	// Simplified dialogue state management
	private DialogueState currentDialogueState;
	private boolean waitingForDialogueEnd;
	private int dialogueDelayTimer;
	private static final int DIALOGUE_DELAY = 60; // Delay between dialogues (1 second at 60fps)

	@Override
	public void init(Applet applet, SceneManager manager)
	{
		terminate = false;
		terminateTimerStart = false;
		terminateTimer = 500;

		this.dialogueManager = new DialogueManager(applet);
		this.currentDialogueState = DialogueState.AXE;
		this.waitingForDialogueEnd = false;
		this.dialogueDelayTimer = 0;
	}

	@Override
	public void enter(SceneManager manager)
	{
		Musics.darkmusic.loop(1.0f, 0.3f);
	}
	@Override
	public void leave(SceneManager manager)
	{
		Musics.darkmusic.stop();
	}

	// Dialogue state enum for cleaner state management
	private enum DialogueState {
		AXE,
		STRANGE,
		BLACK,
		NOTHING,
		SHOW,
		DOTSONE,
		DOTSTWO,
		DOTSTHREE,
		BLANKONE,
		BLANKTWO,
		WANT,
		TIME,
		SOB,
		FORGIVE,
		SURVIVE,
		PROTECT,
		DOTSFOUR,
		UP,
		ANGRY,
		LOVE,
		CLOSE,
		HUG,
		LAURA,
		DOTSFIVE,
		DIE,
		FINISHED
	}

	@Override
	public void update(Applet applet, SceneManager manager, Vector2.View playerPosition)
	{
		if (dialogueManager != null)
		{
			dialogueManager.update(applet);
		}
		handleDialogueProgression(applet);

		if(terminateTimerStart)
		{
			terminateTimer--;
		}

		if(terminateTimer <= 0)
		{
			terminate = true;
		}

		if(terminate && InputHelper.isKeyPressed(applet, Input.KEY_E))
		{
			applet.terminate();
		}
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
		if (currentDialogueState == DialogueState.AXE && !waitingForDialogueEnd && dialogueDelayTimer == 0)
		{
			startNextDialogue(applet);
		}
	}

	private void startNextDialogue(Applet applet)
	{
		switch (currentDialogueState)
		{
			case AXE:
				dialogueManager.startDialogue(applet, "narration",
						Arrays.asList("wielding the axe, Michael keeps walking forward into the abyss."));
				currentDialogueState = DialogueState.STRANGE;
				waitingForDialogueEnd = true;
				break;

			case STRANGE:
				dialogueManager.startDialogue(applet, "narration",
						Arrays.asList("Strangely, he is still able to see his own arms and the axe, but besides himself, nothing else can be seen."));
				currentDialogueState = DialogueState.BLACK;
				waitingForDialogueEnd = true;
				break;

			case BLACK:
				dialogueManager.startDialogue(applet, "narration",
						Arrays.asList("Everything is pitch black"));
				currentDialogueState = DialogueState.NOTHING;
				waitingForDialogueEnd = true;
				break;

			case NOTHING:
				dialogueManager.startDialogue(applet, "narration",
						Arrays.asList("Hearing nothing but his wavering breath and the creepy crunching of the leaves, Michael's brain is rushed with adrenaline."));
				currentDialogueState = DialogueState.SHOW;
				waitingForDialogueEnd = true;
				break;

			case SHOW:
				dialogueManager.startDialogue(applet, "michael",
						Arrays.asList("Show yourself already!!"));
				currentDialogueState = DialogueState.DOTSONE;
				waitingForDialogueEnd = true;
				break;

			case DOTSONE:
				dialogueManager.startDialogue(applet, "michael",
						Arrays.asList("..."));
				currentDialogueState = DialogueState.DOTSTWO;
				waitingForDialogueEnd = true;
				break;

			case DOTSTWO:
				dialogueManager.startDialogue(applet, "michael",
						Arrays.asList("..."));
				currentDialogueState = DialogueState.DOTSTHREE;
				waitingForDialogueEnd = true;
				break;

			case DOTSTHREE:
				dialogueManager.startDialogue(applet, "michael",
						Arrays.asList("..."));
				currentDialogueState = DialogueState.BLANKONE;
				waitingForDialogueEnd = true;
				break;

			case BLANKONE:
				dialogueManager.startDialogue(applet, "michael",
						Arrays.asList(""));
				currentDialogueState = DialogueState.BLANKTWO;
				waitingForDialogueEnd = true;
				break;

			case BLANKTWO:
				dialogueManager.startDialogue(applet, "michael",
						Arrays.asList(""));
				currentDialogueState = DialogueState.WANT;
				waitingForDialogueEnd = true;
				break;

			case WANT:
				dialogueManager.startDialogue(applet, "michael",
						Arrays.asList("what do you want from me?"));
				currentDialogueState = DialogueState.TIME;
				waitingForDialogueEnd = true;
				break;

			case TIME:
				dialogueManager.startDialogue(applet, "michael",
						Arrays.asList("I just wanted to spend some time with my family..."));
				currentDialogueState = DialogueState.SOB;
				waitingForDialogueEnd = true;
				break;

			case SOB:
				dialogueManager.startDialogue(applet, "narration",
						Arrays.asList("Michael begins to sob."));
				currentDialogueState = DialogueState.FORGIVE;
				waitingForDialogueEnd = true;
				break;

			case FORGIVE:
				dialogueManager.startDialogue(applet, "michael",
						Arrays.asList("Laura... Claire... Please forgive me..."));
				currentDialogueState = DialogueState.SURVIVE;
				waitingForDialogueEnd = true;
				break;

			case SURVIVE:
				dialogueManager.startDialogue(applet, "michael",
						Arrays.asList("I don't know why I did that... I wanted to survive so badly..."));
				currentDialogueState = DialogueState.PROTECT;
				waitingForDialogueEnd = true;
				break;

			case PROTECT:
				dialogueManager.startDialogue(applet, "michael",
						Arrays.asList("I should have protected you."));
				currentDialogueState = DialogueState.DOTSFOUR;
				waitingForDialogueEnd = true;
				break;

			case DOTSFOUR:
				dialogueManager.startDialogue(applet, "michael",
						Arrays.asList("..."));
				currentDialogueState = DialogueState.UP;
				waitingForDialogueEnd = true;
				break;

			case UP:
				dialogueManager.startDialogue(applet, "narration",
						Arrays.asList("Strange sounds start playing just in front of Michael. He looks up, to see his Laura reaching out her hand."));
				currentDialogueState = DialogueState.ANGRY;
				waitingForDialogueEnd = true;
				break;

			case ANGRY:
				dialogueManager.startDialogue(applet, "monster",
						Arrays.asList("we're not angry, MICHAEL."));
				currentDialogueState = DialogueState.LOVE;
				waitingForDialogueEnd = true;
				break;

			case LOVE:
				dialogueManager.startDialogue(applet, "monster",
						Arrays.asList("I STILL LOVE YOU JUST AS MUCH AS I EVER HAVE..."));
				currentDialogueState = DialogueState.CLOSE;
				waitingForDialogueEnd = true;
				break;

			case CLOSE:
				dialogueManager.startDialogue(applet, "monster",
						Arrays.asList("COME CLOSER, DAD!"));
				currentDialogueState = DialogueState.HUG;
				waitingForDialogueEnd = true;
				break;

			case HUG:
				dialogueManager.startDialogue(applet, "monster",
						Arrays.asList("I want to hug you!"));
				currentDialogueState = DialogueState.LAURA;
				waitingForDialogueEnd = true;
				break;

			case LAURA:
				dialogueManager.startDialogue(applet, "michael",
						Arrays.asList("Laura..."));
				currentDialogueState = DialogueState.DOTSFIVE;
				waitingForDialogueEnd = true;
				break;

			case DOTSFIVE:
				dialogueManager.startDialogue(applet, "michael",
						Arrays.asList("..."));
				currentDialogueState = DialogueState.DIE;
				waitingForDialogueEnd = true;
				break;

			case DIE:
				dialogueManager.startDialogue(applet, "michael",
						Arrays.asList("Die, you freak..."));
				currentDialogueState = DialogueState.FINISHED;
				waitingForDialogueEnd = true;
				terminateTimerStart = true;
				break;

			case FINISHED:
				// All dialogues finished
				break;
		}
	}

	@Override
	public void ui(Applet applet, SceneManager manager)
	{
		dialogueManager.render(applet, manager);

		if (terminate)
		{
			Text.draw(applet, "Put an end to your misery... [...E...]", (applet.getWidth() / 2f) - 150f, (applet.getHeight() / 2f) + 200, 24.f, Fonts.openSans, Tint.WHITE);
		}
	}
}
