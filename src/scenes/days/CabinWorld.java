package scenes.days;

import assets.Fonts;
import assets.Images;
import assets.Musics;
import dev.pikostudios.muzzle.bridge.*;
import game.InputManager;
import game.dialogue.DialogueLoader;
import game.dialogue.DialogueManager;
import prefabs.actors.objects.*;
import prefabs.objects.IndoorCabin;
import utils.helpers.InputHelper;
import utils.math.Vector2;
import utils.muzzle.SceneManager;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class CabinWorld extends Day
{
    private static class CabinetInventory
    {
        private static final Tint INVENTORY_TINT = new Tint(255, 255, 255, 64);
        private final Sprite[] items;
        private boolean isEmpty;

        public CabinetInventory()
        {
            items = new Sprite[]{Images.Items.axe, Images.Items.lighter};
        }

        public void render(Applet applet)
        {
            Text.draw(applet, "Cabinet", (applet.getWidth() / 2f) - 50, (applet.getHeight() / 2f) - 160, 24.f, Fonts.openSans, Tint.WHITE);
            Text.draw(applet, "Press Enter to Take All Items", (applet.getWidth() / 2f) - 150, (applet.getHeight() / 2f) + 100, 24.f, Fonts.openSans, Tint.WHITE);
            Rectangle.draw(applet, (applet.getWidth() / 2f) - 400, (applet.getHeight() / 2f) - 200, 800, 400, INVENTORY_TINT);

            if (isEmpty) return;

            int x = ((applet.getWidth() / 2) - 400) + 288;
            int y = ((applet.getHeight() / 2) - 200) + 100;

            for (Sprite sprite : items)
            {
                sprite.draw(applet, x, y, Tint.WHITE);
                x += 128;
            }
        }

        public void empty()
        {
            this.isEmpty = true;
        }
    }

    // Dialogue state enum for cleaner state management
    private enum DialogueState {
        INTRO,
        SUPPLIES,
        ENVIRONMENT,
        WEATHER,
        FIREWOOD,
        DRAWER,
        SUPPLIED,
        FINISHED
    }

    private Cabinet cabinet;
    private CabinetInventory inventory;
    private Bed bed;
    private InvisibleInteraction door;
    private Fireplace fireplace;
    private boolean nearCabinet;
    private boolean cabinetOpen;
    private boolean hasItems;
    private boolean nearDoor;
    private boolean dialogueMoving;

    // Simplified dialogue state management
    private DialogueState currentDialogueState;
    private boolean waitingForDialogueEnd;
    private int dialogueDelayTimer;
    private static final int DIALOGUE_DELAY = 60; // Delay between dialogues (1 second at 60fps)

    @Override
    public void init(Applet applet, SceneManager manager)
    {
        this.world.instantiatePrefab(new IndoorCabin(), Vector2.zero());
        this.cabinet = new Cabinet(new Vector2(1.3f, -4.5f));
        this.bed = new Bed(new Vector2(-1.3f,-3.75f));
        this.door = new InvisibleInteraction(new Vector2(-2.15f,0f));
        this.fireplace = new Fireplace(new Vector2(11.25f,-3f));
        this.world.addActor(this.cabinet);
        this.world.addActor(this.bed);
        this.world.addActor(this.door);
        this.world.addActor(this.fireplace);
        this.inventory = new CabinetInventory();
        this.dialogueManager = new DialogueManager(applet);
        this.dialogueMoving = false;

        // Initialize dialogue state
        this.currentDialogueState = DialogueState.INTRO;
        this.waitingForDialogueEnd = false;
        this.dialogueDelayTimer = 0;
    }

    @Override
    public void update(Applet applet, SceneManager manager, Vector2.View playerPosition)
    {
        if (dialogueManager != null)
        {
            dialogueManager.update(applet);
        }

        // Handle dialogue progression
        handleDialogueProgression(applet);

        nearCabinet = !cabinetOpen && (this.cabinet.getPosition().distance(playerPosition) < 2d);
        nearDoor = this.door.getPosition().distance(playerPosition) < 1d;

        if (nearCabinet && Input.keyPressed(applet, Input.KEY_E) && !dialogueMoving)
        {
            cabinetOpen = true;
            InputManager.lockInput(applet);
        }
        else if (cabinetOpen && Input.keyPressed(applet, Input.KEY_ENTER))
        {
            cabinetOpen = false;
            hasItems = true;
            this.inventory.empty();
            InputManager.unlockInput(applet);
            currentDialogueState = DialogueState.SUPPLIED;
            dialogueMoving = true;
            startNextDialogue(applet);
        }

        if (nearDoor && hasItems)
        {
            if(Input.keyPressed(applet, Input.KEY_E))
            {
                switchDay(1);
            }
        }
    }
    @Override
    public void enter(SceneManager manager)
    {
        Musics.forestMusic.loop(1.0f, 0.2f);
    }
    @Override
    public void leave(SceneManager manager)
    {
        Musics.forestMusic.stop();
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
        if (currentDialogueState == DialogueState.INTRO && !waitingForDialogueEnd && dialogueDelayTimer == 0)
        {
            startNextDialogue(applet);
        }
    }

    private void startNextDialogue(Applet applet)
    {
        switch (currentDialogueState)
        {
            case INTRO:
                dialogueManager.startDialogue(applet, "narration",
                        Arrays.asList("A 40 year old man wakes up inside of a cabin deep in the woods to a blizzard at midnight."));
                currentDialogueState = DialogueState.SUPPLIES;
                waitingForDialogueEnd = true;
                InputManager.lockInput(applet);
                break;

            case SUPPLIES:
                dialogueManager.startDialogue(applet, "narration",
                        Arrays.asList("There is nothing but a fireplace and a drawer with a flashlight, some batteries, MRE's, a lighter, and an axe."));
                currentDialogueState = DialogueState.ENVIRONMENT;
                waitingForDialogueEnd = true;
                break;

            case ENVIRONMENT:
                dialogueManager.startDialogue(applet, "narration",
                        Arrays.asList("The outside environment is extremely dark with very little space to walk, as the trees grow tightly together."));
                currentDialogueState = DialogueState.WEATHER;
                waitingForDialogueEnd = true;
                break;

            case WEATHER:
                dialogueManager.startDialogue(applet, "narration",
                        Arrays.asList("It is snowing lightly outside with light wind."));
                currentDialogueState = DialogueState.FIREWOOD;
                waitingForDialogueEnd = true;
                break;

            case FIREWOOD:
                dialogueManager.startDialogue(applet, "michael",
                        Arrays.asList("I need to gather firewood to keep warm in this cabin."));
                currentDialogueState = DialogueState.DRAWER;
                waitingForDialogueEnd = true;
                break;

            case DRAWER:
                dialogueManager.startDialogue(applet, "michael",
                        Arrays.asList("Those supplies in the drawer should come in handy."));
                currentDialogueState = DialogueState.FINISHED;
                waitingForDialogueEnd = true;
                InputManager.unlockInput(applet);
                break;

            case SUPPLIED:
                dialogueManager.startDialogue(applet, "narration",
                        Arrays.asList("The man takes his supplies from the drawer, and gets ready to head outside to grab some firewood."));
                currentDialogueState = DialogueState.FINISHED;
                waitingForDialogueEnd = true;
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

        if (nearCabinet && !dialogueMoving)
        {
            Text.draw(applet, "Press [E] to open cabinet", (applet.getWidth() / 2f) - 150f, (applet.getHeight() / 2f) + 200, 24.f, Fonts.openSans, Tint.WHITE);
        }

        if (cabinetOpen)
        {
            inventory.render(applet);
        }

        if (hasItems)
        {
            Text.draw(applet, "Head into the Forest", (applet.getWidth() / 2f) - 120f, 48, 24.f, Fonts.openSans, Tint.WHITE);
            Images.Items.lighter.draw(applet, applet.getWidth() - Images.Items.lighter.getWidth(), applet.getHeight() - Images.Items.lighter.getHeight() - 8, Tint.WHITE);
            Images.Items.axe.draw(applet, applet.getWidth() - Images.Items.lighter.getWidth() - 16 - Images.Items.axe.getWidth(), applet.getHeight() - Images.Items.axe.getHeight() - 8, Tint.WHITE);
        }

        if (nearDoor && hasItems)
        {
            Text.draw(applet, "Press [E] to exit the cabin", (applet.getWidth() / 2f) - 150f, (applet.getHeight() / 2f) + 200, 24.f, Fonts.openSans, Tint.WHITE);
        }
    }
}