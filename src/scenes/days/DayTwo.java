package scenes.days;

import assets.Fonts;
import assets.Images;
import assets.Musics;
import dev.pikostudios.muzzle.bridge.*;
import dev.pikostudios.muzzle.bridge.Rectangle;
import game.InputManager;
import game.dialogue.DialogueManager;
import prefabs.actors.objects.Table;
import utils.math.Vector2;
import utils.muzzle.SceneManager;

import java.util.Arrays;

public class DayTwo extends Day
{
    private static class TableInventory
    {
        private static final Tint INVENTORY_TINT = new Tint(255, 255, 255, 190);
        private static Sprite[] items;

        private boolean isEmpty;

        public TableInventory()
        {
            items = new Sprite[]{Images.Items.howToDisBook, Images.Items.monitor,Images.Items.documents, Images.Items.chair, Images.Items.workID};
        }

        public void render(Applet applet)
        {
            Text.draw(applet, "---____'s desk", (applet.getWidth() / 2f) - 50, (applet.getHeight() / 2f) - 200, 24f, Fonts.openSans, Tint.WHITE);
            Text.draw(applet, "Press the number to interact with the item", (applet.getWidth() / 2f) - 150, (applet.getHeight() / 2f) + 130, 24f, Fonts.openSans, Tint.WHITE);
            Rectangle.draw(applet, (applet.getWidth() / 2f) - 600, (applet.getHeight() / 2f) - 250, 1200, 500, INVENTORY_TINT);

            if (isEmpty) return;

            int x = ((applet.getWidth() / 2) - 600);
            int y = ((applet.getHeight() / 2) - 250) + 100;

            for (int i = 0; i < items.length; i++)
            {
                items[i].drawScaled(applet, x, y, 3f, Tint.WHITE);
                Text.draw(applet,1+i+".",x,y,15f,Fonts.openSans,Tint.WHITE);
                x += 250;
            }
        }

        public void empty()
        {
            this.isEmpty = true;
        }
    }

    private Table table;

    private TableInventory inventory;
    private DialogueManager dialogueManager;
    private boolean nearTable;
    private boolean tableOpen;
    private boolean showBookDialogue;
    private boolean showMonitorDialogue;
    private boolean showDocumentsDialogue;
    private boolean showChairDialogue;
    private boolean showIDDialogue;
    private boolean lockChoice;
    private boolean timerStart;
    private boolean end;
    private int aTimer;
    private int timer;
    private int endTimer;
    private boolean waitingForDialogueEnd;
    private int dialogueDelayTimer;
    private static final int DIALOGUE_DELAY = 60;
    private DialogueState currentDialogueState;


    @Override
    public void init(Applet applet, SceneManager manager)
    {

        //this.world.instantiatePrefab(new TestWall(), Vector2.zero());
        this.table = new Table(new Vector2(-20f, 0f));
        this.world.addActor(this.table);
        this.inventory = new TableInventory();
        this.dialogueManager = new DialogueManager(applet);
        this.currentDialogueState = DialogueState.START;
        this.waitingForDialogueEnd = false;
        this.dialogueDelayTimer = 0;

        this.aTimer = 500;
        this.endTimer = 300;
        this.timer = 300;
        this.end = false;
        this.showBookDialogue = false;
        this.showMonitorDialogue = false;
        this.showDocumentsDialogue = false;
        this.showChairDialogue = false;
        this.showIDDialogue = false;
        this.lockChoice = false;

    }

    // Dialogue state enum for cleaner state management
    private enum DialogueState {
        START,
        DROWSY,
        FADE,
        HURTS,
        PRETEND,
        COWARD,
        NOT,
        FRIEND,
        DOTS,
        BED,
        CAMP,
        POPS,
        TWIGS,
        FLOWER,
        ILLUSION,
        MIND,
        MDOTS,
        RIGHT,
        FINISHED
    }

    @Override
    public void update(Applet applet, SceneManager manager, Vector2.View playerPosition)
    {
        nearTable = !tableOpen && (this.table.getPosition().distance(playerPosition) < 2d);

        dialogueManager.update(applet);

        handleDialogueProgression(applet);

        if (nearTable && Input.keyPressed(applet, Input.KEY_E))
        {
            tableOpen = true;
            InputManager.lockInput(applet);
        }

        else if (tableOpen && Input.keyPressed(applet, Input.KEY_ONE) && !lockChoice && !dialogueManager.isActive())
        {
            showBookDialogue = true;
            lockChoice = true;

            dialogueManager.startDialogue(applet, "michael", Arrays.asList("I was crazy for keeping this at work, although they couldn't care less if I left or not."));
        }

        else if (tableOpen && Input.keyPressed(applet, Input.KEY_TWO) && !lockChoice && !dialogueManager.isActive())
        {
            showMonitorDialogue = true;
            lockChoice = true;

            dialogueManager.startDialogue(applet, "michael", Arrays.asList("A pile of junk."));
        }

        else if (tableOpen && Input.keyPressed(applet, Input.KEY_THREE) && !lockChoice && !dialogueManager.isActive())
        {
            showDocumentsDialogue = true;
            lockChoice = true;

            dialogueManager.startDialogue(applet, "game", Arrays.asList("How many times do I have to tell you it's not detailed enough!? You think this is a joke?? Yababayiptydooyiptydahblahblahblahblahyapyapyap..."));
        }

        else if (tableOpen && Input.keyPressed(applet, Input.KEY_FOUR) && !lockChoice && !dialogueManager.isActive())
        {
            showChairDialogue = true;
            lockChoice = true;

            dialogueManager.startDialogue(applet, "michael", Arrays.asList("This chair was my escape. I miss napping on you man."));
        }

        else if (tableOpen && Input.keyPressed(applet, Input.KEY_FIVE) && !lockChoice && !dialogueManager.isActive())
        {
            showIDDialogue = true;
            lockChoice = true;

            dialogueManager.startDialogue(applet, "michael", Arrays.asList("Right, this is me. Michael. (11/2/2002)"));
            timerStart = true;
        }

        if(Input.keyPressed(applet, Input.KEY_ENTER) && tableOpen && !lockChoice && !dialogueManager.isActive())
        {
            tableOpen = false;
            InputManager.lockInput(applet);
        }

        if(timerStart)
        {
            aTimer--;
        }

        if(end)
        {
            endTimer--;
        }

        if (!dialogueManager.isActive())
        {
            if (showBookDialogue || showMonitorDialogue || showDocumentsDialogue || showChairDialogue || showIDDialogue)
            {
                showBookDialogue = false;
                showMonitorDialogue = false;
                showDocumentsDialogue = false;
                showChairDialogue = false;
                showIDDialogue = false;
                lockChoice = false;
            }
        }

        if(aTimer <= 0)
        {
            currentDialogueState = DialogueState.DROWSY;
            startNextDialogue(applet);
            timerStart = false;
            aTimer = 1;
            if(tableOpen)
            {
                tableOpen = false;
                InputManager.unlockInput(applet);
            }
        }

        if (endTimer <= 0)
        {
            Rectangle.draw(applet, 0, 0, applet.getWidth(), applet.getHeight(), Tint.BLACK);
            if(timer > 0)
            {
                Text.draw(applet, "Day 3", (applet.getWidth() / 2f) - 10, (applet.getHeight()) / 2f - 24.f, 24.f, Fonts.openSans, Tint.WHITE);
                timer--;
            }
            if(timer <= 0)
            {
                InputManager.unlockInput(applet);
                switchDay(3);
            }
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
        if (currentDialogueState == DialogueState.DROWSY && !waitingForDialogueEnd && dialogueDelayTimer == 0)
        {
            startNextDialogue(applet);
        }
    }

    private void startNextDialogue(Applet applet)
    {
        switch (currentDialogueState)
        {
            case DROWSY:
                dialogueManager.startDialogue(applet, "narration",
                        Arrays.asList("Michael starts to feel drowsy, with his vision gradually losing quality and his brain feeling like it's going to explode."));
                currentDialogueState = DialogueState.FADE;
                waitingForDialogueEnd = true;
                break;

            case FADE:
                dialogueManager.startDialogue(applet, "narration",
                        Arrays.asList("His mind fades to black. Michael's thoughts rush through:"));
                currentDialogueState = DialogueState.HURTS;
                waitingForDialogueEnd = true;
                break;

            case HURTS:
                dialogueManager.startDialogue(applet, "michael",
                        Arrays.asList("It hurts. I don't know what place I can consider reality anymore."));
                currentDialogueState = DialogueState.PRETEND;
                waitingForDialogueEnd = true;
                break;

            case PRETEND:
                dialogueManager.startDialogue(applet, "michael",
                        Arrays.asList("Everywhere, I know you're with me. I just pretend you aren't."));
                currentDialogueState = DialogueState.COWARD;
                waitingForDialogueEnd = true;
                break;

            case COWARD:
                dialogueManager.startDialogue(applet, "michael",
                        Arrays.asList("Even now I am a coward. I wonder if Laura thinks I'm scarier than you."));
                currentDialogueState = DialogueState.NOT;
                waitingForDialogueEnd = true;
                break;

            case NOT:
                dialogueManager.startDialogue(applet, "michael",
                        Arrays.asList("But I'm not. Because I know you."));
                currentDialogueState = DialogueState.FRIEND;
                waitingForDialogueEnd = true;
                break;

            case FRIEND:
                dialogueManager.startDialogue(applet, "michael",
                        Arrays.asList("Hey, friend."));
                currentDialogueState = DialogueState.DOTS;
                waitingForDialogueEnd = true;
                break;

            case DOTS:
                dialogueManager.startDialogue(applet, "monster",
                        Arrays.asList("..."));
                currentDialogueState = DialogueState.BED;
                waitingForDialogueEnd = true;
                break;

            case BED:
                dialogueManager.startDialogue(applet, "laura",
                        Arrays.asList("Honey, we should just go to bed. All sorts of sounds and... things are lurking around in the woods."));
                currentDialogueState = DialogueState.CAMP;
                waitingForDialogueEnd = true;
                break;

            case CAMP:
                dialogueManager.startDialogue(applet, "laura",
                        Arrays.asList("That's the fun part about camping! Isn't it thrilling, Claire?"));
                currentDialogueState = DialogueState.POPS;
                waitingForDialogueEnd = true;
                break;

            case POPS:
                dialogueManager.startDialogue(applet, "claire",
                        Arrays.asList("Yeah!! Look pops, I made a gift for you!"));
                currentDialogueState = DialogueState.TWIGS;
                waitingForDialogueEnd = true;
                break;

            case TWIGS:
                dialogueManager.startDialogue(applet, "michael",
                        Arrays.asList("That's a wonderful bunch of twigs! It must've taken you a long time to find them."));
                currentDialogueState = DialogueState.FLOWER;
                waitingForDialogueEnd = true;
                break;

            case FLOWER:
                dialogueManager.startDialogue(applet, "claire",
                        Arrays.asList("They're wooden flowers, actually."));
                currentDialogueState = DialogueState.ILLUSION;
                waitingForDialogueEnd = true;
                break;

            case ILLUSION:
                dialogueManager.startDialogue(applet, "laura",
                        Arrays.asList("Don't be silly, sweetie. But, anything that seems like an illusion could be real."));
                currentDialogueState = DialogueState.MIND;
                waitingForDialogueEnd = true;
                break;

            case MIND:
                dialogueManager.startDialogue(applet, "laura",
                        Arrays.asList("You just gotta put your mind to it!!"));
                currentDialogueState = DialogueState.MDOTS;
                waitingForDialogueEnd = true;
                break;

            case MDOTS:
                dialogueManager.startDialogue(applet, "michael",
                        Arrays.asList("..."));
                currentDialogueState = DialogueState.RIGHT;
                waitingForDialogueEnd = true;
                break;

            case RIGHT:
                dialogueManager.startDialogue(applet, "michael",
                        Arrays.asList("Right."));
                currentDialogueState = DialogueState.FINISHED;
                waitingForDialogueEnd = true;
                end = true;
                break;

            case FINISHED:
                // All dialogues finished
                break;
        }
    }
    @Override
    public void enter(SceneManager manager)
    {
        Musics.whiteAbyssMusic.loop(1.0f, 0.25f);
    }
    @Override
    public void leave(SceneManager manager)
    {
        Musics.whiteAbyssMusic.stop();
    }
    @Override
    public void ui(Applet applet, SceneManager manager)
    {
        if (nearTable)
        {
            Text.draw(applet, "Press [E] to view table", (applet.getWidth() / 2f) - 150f, (applet.getHeight() / 2f) + 200, 24.f, Fonts.openSans, Tint.WHITE);
        }

        if (tableOpen)
        {
            inventory.render(applet);
        }

        dialogueManager.render(applet, manager);
    }
}