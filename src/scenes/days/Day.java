package scenes.days;

import dev.pikostudios.muzzle.bridge.Applet;
import game.ForestGenerator;
import game.Player;
import game.dialogue.DialogueLoader;
import game.dialogue.DialogueManager;
import utils.math.Vector2;
import utils.muzzle.SceneManager;
import engine.world.World;
import game.GameWorld;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

public abstract class Day
{
	private static Consumer<Integer> daySwitchCallback;

	public static final List<Vector2> forestPositions;

	protected DialogueManager dialogueManager;

	//use the dialogue loader and current day tracking
	protected int currentDay = 1;
	protected List<DialogueLoader.DialogueSequence> dayDialogues;
	protected List<DialogueLoader.DialogueChoice> dayChoices;
	protected List<DialogueLoader.DialogueSequence> section;
	protected int sectionIndex = 0;
	protected int currentSequence;
	protected int currentChoiceIndex;

	protected boolean[] choiceResults;
	protected boolean choiceMade;
	protected boolean waitingForChoiceProcessing;
	protected int choiceSelected = -1;

	//track consequence sequences
	protected List<DialogueLoader.DialogueSequence> currentConsequenceSequence;
	protected int consequenceSequenceIndex;
	protected boolean playingConsequence = false;

	static
	{
		try
		{
			forestPositions = ForestGenerator.generate("assets/images/noise/grf_forest_noise_64x64.png");
		}
		
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	protected final World world;
	protected Player player;
	
	public Day()
	{
		this.world = new GameWorld();
	}
	
	public static void registerDaySwitchCallback(Consumer<Integer> callback)
	{
		if (daySwitchCallback == null)
		{
			daySwitchCallback = callback;
			return;
		}
		
		throw new IllegalStateException("Day switch callback already registered");
	}
	
	public World getWorld()
	{
		return this.world;
	}
	
	public void setPlayer(Player player)
	{
		this.player = player;
	}
	
	@SuppressWarnings("SameParameterValue")
	protected void switchDay(int day)
	{
		daySwitchCallback.accept(day);
	}
	
	public abstract void init(Applet applet, SceneManager manager);
	public abstract void update(Applet applet, SceneManager manager, Vector2.View playerPosition);
	public abstract void ui(Applet applet, SceneManager manager);
	
	public void enter(SceneManager manager)
	{
	}
	
	public void leave(SceneManager manager)
	{
	}

	protected boolean hasSection()
	{
		return this.section == null;
	}
	
	protected void showCurrentChoice(Applet applet) {
		DialogueLoader.DialogueChoice choice = dayChoices.get(currentChoiceIndex);
		if (choice != null && choice.promptLines != null && !choice.promptLines.isEmpty())
		{
			// Display our prompt
			dialogueManager.startDialogue(applet, choice.speaker, choice.promptLines);

			// Set choice options
			if (choice.options != null && !choice.options.isEmpty())
			{
				choiceResults = dialogueManager.showChoices(choice.options);
				choiceMade = false;
			}
		}
	}

	public void handleSectionProgression(List<DialogueLoader.DialogueSequence> sectionList, int currentIndex)
	{
		currentSequence = Math.max(currentIndex, sectionList.size());
	}

	// Handle choice consequences
	protected void handleChoiceConsequence(Applet applet)
	{
		if (currentChoiceIndex < dayChoices.size() && choiceSelected >= 0)
		{
			DialogueLoader.DialogueChoice choice = dayChoices.get(currentChoiceIndex);

			if (choice != null && choiceSelected < choice.consequences.size())
			{
				//what's the consequence for said choice?
				DialogueLoader.DialogueConsequence consequence = choice.consequences.get(choiceSelected);

				if (consequence != null)
				{
					//check if there's a longer consequence sequence to play
					String sequenceKey = consequence.sequenceKey;
					currentConsequenceSequence = DialogueLoader.getConsequenceSequence(sequenceKey);

					if (currentConsequenceSequence != null && !currentConsequenceSequence.isEmpty())
					{
						//we have a sequence to play
						playingConsequence = true;
						consequenceSequenceIndex = 0;
					}
					else
					{
						//show immediate consequence line
						List<String> lines = consequence.lines;
						if (lines != null && !lines.isEmpty())
						{
							dialogueManager.startDialogue(applet, consequence.speaker, lines);
						}

						//move to next choice after allat
						currentChoiceIndex++;
					}
				}
			}
		}

		//reset the choice state
		choiceMade = false;
		choiceSelected = -1;
		choiceResults = null;
	}

	protected void loadCurrentDayDialogue()
	{
		dayDialogues = DialogueLoader.getDialogueForDay(currentDay);
		dayChoices = DialogueLoader.getChoicesForDay(currentDay);
		currentSequence = 0;
		currentChoiceIndex = 0;
		playingConsequence = false;
		currentConsequenceSequence = null;
		consequenceSequenceIndex = 0;
	}

	protected boolean handleChoiceProcessing(Applet applet)
	{
		if (waitingForChoiceProcessing)
		{
			waitingForChoiceProcessing = false;
			handleChoiceConsequence(applet);
			return true; // Early exit
		}
		return false;
	}

	protected boolean handleChoiceSelection()
	{
		if (choiceResults != null && !choiceMade)
		{
			for (int i = 0; i < choiceResults.length; i++)
			{
				if (choiceResults[i])
				{
					System.out.println("Choice " + (i + 1) + " was selected!");
					choiceMade = true;
					choiceSelected = i;
					waitingForChoiceProcessing = true;
					return true; // Early exit
				}
			}
		}
		return false;
	}

	protected boolean handleConsequencePlayback(Applet applet)
	{
		if (playingConsequence && !dialogueManager.isActive())
		{
			if (hasMoreConsequenceSequences())
			{
				playNextConsequenceSequence(applet);
			}
			else
			{
				finishConsequencePlayback();
			}
			return true; // Early exit
		}
		return false;
	}

	protected boolean hasMoreConsequenceSequences()
	{
		return consequenceSequenceIndex < currentConsequenceSequence.size();
	}

	protected void playNextConsequenceSequence(Applet applet)
	{
		DialogueLoader.DialogueSequence sequence = currentConsequenceSequence.get(consequenceSequenceIndex);
		dialogueManager.startDialogue(applet, sequence.speaker, sequence.lines);
		consequenceSequenceIndex++;
	}

	protected void finishConsequencePlayback() {
		playingConsequence = false;
		currentChoiceIndex++;

		// If we've processed all choices for this day, continue with regular dialogue
		if (currentChoiceIndex >= dayChoices.size())
		{
			handleSectionProgression(section, currentSequence);
		}
	}

	protected void handleNormalDialogueFlow(Applet applet) {
		if (!dialogueManager.isActive() && !playingConsequence)
		{
			if (shouldProcessSectionDialogue())
			{
				processSectionDialogue(applet, section, currentSequence);
			}
			else if (shouldShowChoices())
			{
				showCurrentChoice(applet);
			}
			else if (isAllContentFinished())
			{
				// All done, show ending instructions
			}
		}
	}

	protected boolean shouldProcessSectionDialogue()
	{
		return section != null && currentSequence < section.size();
	}

	protected boolean shouldShowChoices()
	{
		return dayChoices != null && currentChoiceIndex < dayChoices.size() && !choiceMade;
	}

	protected boolean isAllContentFinished()
	{
		int choicesSize = dayChoices != null ? dayChoices.size() : 0;
		int sectionSize = section != null ? section.size() : 0;
		return currentChoiceIndex >= choicesSize && currentSequence >= sectionSize;
	}

	public void changeSection(int start)
	{
		if (dayDialogues == null || dayDialogues.isEmpty()) {
			System.err.println("Warning: Cannot change section - dayDialogues is null or empty");
			section = null;
			return;
		}

		if (start < 0 || start >= dayDialogues.size()) {
			System.err.println("Warning: Invalid section start index: " + start + " (size: " + dayDialogues.size() + ")");
			section = null;
			return;
		}

		if (start + 1 > dayDialogues.size()) {
			section = dayDialogues.subList(start, dayDialogues.size());
		} else {
			section = dayDialogues.subList(start, start + 1);
		}
	}

	public void changeSection(int start, int startEnd)
	{
		if (dayDialogues == null || dayDialogues.isEmpty()) {
			System.err.println("Warning: Cannot change section - dayDialogues is null or empty");
			section = null;
			return;
		}

		if (start < 0 || start >= dayDialogues.size() || startEnd < start || startEnd > dayDialogues.size()) {
			System.err.println("Warning: Invalid section range: [" + start + ", " + startEnd + ") (size: " + dayDialogues.size() + ")");
			section = null;
			return;
		}

		section = dayDialogues.subList(start, startEnd);
	}

	public boolean processSectionDialogue(Applet applet, List<DialogueLoader.DialogueSequence> sectionList, int currentIndex)
	{
		if (sectionList == null || currentIndex < 0 || currentIndex >= sectionList.size()) {
			return false;
		}

		DialogueLoader.DialogueSequence sequence = sectionList.get(currentIndex);
		if (sequence != null && dialogueManager != null) {
			dialogueManager.startDialogue(applet, sequence.speaker, sequence.lines);
			currentSequence++;
			return true;
		}
		return false;
	}
}