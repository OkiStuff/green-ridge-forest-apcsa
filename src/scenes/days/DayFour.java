package scenes.days;

import assets.Fonts;
import assets.Images;
import assets.Musics;
import assets.Sounds;
import dev.pikostudios.muzzle.bridge.*;
import game.InputManager;
import game.dialogue.DialogueManager;
import prefabs.actors.objects.*;
import prefabs.objects.IndoorCabin;
import scenes.Game;
import utils.math.Vector2;
import utils.muzzle.SceneManager;

import java.util.Arrays;
import java.util.List;

public class DayFour extends Day
{
    private static class CabinetInventory
    {
        private static final Tint INVENTORY_TINT = new Tint(255, 255, 255, 64);
        private static Sprite[] items;

        private boolean isEmpty;

        public CabinetInventory()
        {
            items = new Sprite[]{Images.Items.mre};
        }

        public void render(Applet applet)
        {
            Text.draw(applet, "Cabinet", (applet.getWidth() / 2f) - 50, (applet.getHeight() / 2f) - 160, 24.f, Fonts.openSans, Tint.WHITE);
            Text.draw(applet, "Press Enter to take the MRE", (applet.getWidth() / 2f) - 150, (applet.getHeight() / 2f) + 100, 24.f, Fonts.openSans, Tint.WHITE);
            Rectangle.draw(applet, (applet.getWidth() / 2f) - 400, (applet.getHeight() / 2f) - 200, 800, 400, INVENTORY_TINT);

            if (isEmpty) return;

            int x = (int) (((float) applet.getWidth() / 2) - 400 + ((float) (applet.getWidth() * .175f)));
            int y = ((applet.getHeight() / 2) - 200) + 100;

            for (Sprite sprite : items)
            {
                sprite.draw(applet, x, y, Tint.WHITE);
            }
        }

        public void empty()
        {
            this.isEmpty = true;
        }
    }

    private Cabinet cabinet;
    private CabinetInventory inventory;
    private Bed bed;
    private InvisibleInteraction door;
    private Fireplace fireplace;
    private Log log;
    private LitFireplace litFireplace;
    private DialogueManager dialogueManager;

    private boolean nearCabinet;
    private boolean cabinetOpen;
    private boolean hasItems;
    private boolean nearDoor;
    private boolean nearLog;
    private boolean nearBed;
    private boolean hasFirewood;
    private boolean nearFireplace;
    private boolean nearLitFire;
    private boolean litFire;
    private boolean ateMRE;
    private boolean sleeping;
    private boolean startCooldown;
    private int sleepTimer;
    private int interactionCooldown;

    private boolean dayStartDialogueShown;
    private boolean hungryDialogueShown;
    private boolean fireplaceDialogueShown;
    private boolean knockingDialogueShown;

    @Override
    public void init(Applet applet, SceneManager manager)
    {
        this.world.instantiatePrefab(new IndoorCabin(), Vector2.zero());
        this.cabinet = new Cabinet(new Vector2(1.3f, -4.5f));
        this.bed = new Bed(new Vector2(-1.3f,-3.75f));
        this.door = new InvisibleInteraction(new Vector2(-2.15f,0f));
        this.fireplace = new Fireplace(new Vector2(11.25f,-3f));
        this.log = new Log(new Vector2(10.75f,3f));
        this.litFireplace = new LitFireplace(new Vector2(100f,100f));
        this.world.addActor(this.cabinet);
        this.world.addActor(this.bed);
        this.world.addActor(this.door);
        this.world.addActor(this.fireplace);
        this.world.addActor(this.log);
        this.world.addActor(this.litFireplace);
        this.inventory = new CabinetInventory();

        this.dialogueManager = new DialogueManager(applet);

        sleepTimer = 480;
        interactionCooldown = 120;

        dayStartDialogueShown = false;
        hungryDialogueShown = false;
        fireplaceDialogueShown = false;
        knockingDialogueShown = false;

        showDayStartDialogue(applet);
    }

    @Override
    public void update(Applet applet, SceneManager manager, Vector2.View playerPosition)
    {
        dialogueManager.update(applet);

        if (dialogueManager.isActive()) {
            return;
        }

        nearCabinet = !cabinetOpen && (this.cabinet.getPosition().distance(playerPosition) < 2d);
        nearDoor = this.door.getPosition().distance(playerPosition) < 1d;
        nearLog = this.log.getPosition().distance(playerPosition) < 2.5d;
        nearFireplace = this.fireplace.getPosition().distance(playerPosition) < 3.5d;
        nearLitFire = this.litFireplace.getPosition().distance(playerPosition) < 3.5d;
        nearBed = this.bed.getPosition().distance(playerPosition) < 2.5d;

        if (nearCabinet && Input.keyPressed(applet, Input.KEY_E) && !hasItems)
        {
            cabinetOpen = true;
            InputManager.lockInput(applet);
        }

        else if (cabinetOpen && Input.keyPressed(applet, Input.KEY_ENTER) && !hasItems)
        {
            cabinetOpen = false;
            hasItems = true;
            this.inventory.empty();
            InputManager.unlockInput(applet);

            showHungryDialogue(applet);
        }

        if(hasItems && nearLog && Input.keyPressed(applet,Input.KEY_E))
        {
            hasFirewood = true;
            this.log = new Log(new Vector2(100f,100f));
        }

        if(hasFirewood && nearFireplace && Input.keyPressed(applet,Input.KEY_E))
        {
            litFire = true;
            this.fireplace = new Fireplace(new Vector2(100f,100f));
            litFireplace = new LitFireplace(new Vector2(11.25f,-3f));
            startCooldown = true;
            Sounds.fireplace.loop(1.0f, 0.25f);
        }

        if(startCooldown)
        {
            interactionCooldown--;
        }

        if(litFire && nearLitFire && Input.keyPressed(applet,Input.KEY_E) && interactionCooldown <= 0)
        {
            ateMRE = true;
        }

        if(ateMRE && nearBed && Input.keyPressed(applet,Input.KEY_E))
        {
            sleeping = true;
        }

        if(sleeping)
        {
            sleepTimer--;
        }

        if(sleepTimer <= 0)
        {
            sleeping = false;

            if (!knockingDialogueShown) {
                showKnockingDialogue(applet);
            }
        }

        if(!sleeping && sleepTimer <= 0 && nearDoor && Input.keyPressed(applet, Input.KEY_E))
        {
            switchDay(6);
        }

        checkDialogueTriggers(applet);
    }
    @Override
    public void enter(SceneManager manager)
    {
        Musics.sampleMusic.loop(1.0f, 0.2f);
    }
    @Override
    public void leave(SceneManager manager)
    {
        Sounds.fireplace.stop();
        Musics.sampleMusic.stop();
    }
    private void checkDialogueTriggers(Applet applet)
    {
        if (hasItems && !hasFirewood && !fireplaceDialogueShown)
        {
            showFireplaceDialogue(applet);
        }
    }

    private void showDayStartDialogue(Applet applet)
    {
        if (!dayStartDialogueShown)
        {
            List<String> lines = Arrays.asList(
                    "Michael wakes up in the dark morning, to discover that outside is blocked out by a strong blizzard.",
                    "The immense snow has blocked the door. Michael knows he cannot exit the cabin."
            );
            dialogueManager.startDialogue(applet, "narration", lines);
            dayStartDialogueShown = true;
        }
    }

    private void showHungryDialogue(Applet applet)
    {
        if (!hungryDialogueShown)
        {
            List<String> lines = Arrays.asList(
                    "...",
                    "I'm hungry, but I shouldn't eat this without heating it up."
            );
            dialogueManager.startDialogue(applet, "michael", lines);
            hungryDialogueShown = true;
        }
    }

    private void showFireplaceDialogue(Applet applet)
    {
        if (!fireplaceDialogueShown)
        {
            List<String> lines = Arrays.asList(
                    "...",
                    "I should probably light the fireplace again... It's getting quite cold."

            );
            dialogueManager.startDialogue(applet, "michael", lines);
            fireplaceDialogueShown = true;
        }
    }

    private void showKnockingDialogue(Applet applet)
    {
        if (!knockingDialogueShown)
        {
            List<String> lines = Arrays.asList(
                    "Michael is awakened by several knocks on the door.",
                    "...!",
                    "The blizzard's stopped, but the snow hasn't melted.",
                    "Someone is lurking.",
                    "It looks like it's already time.",
                    "Alone in the cold, Michael felt a pulsating pain in his body.",
                    "Someone's watching.",
                    "What lies beyond the cabin is inconceivable.",
                    "For some reason, Michael felt all sense of presence vanish from his senses.",
                    "...All presence but one."
            );
            dialogueManager.startDialogue(applet, "narration", lines);
            knockingDialogueShown = true;
        }
    }

    @Override
    public void ui(Applet applet, SceneManager manager)
    {
        dialogueManager.render(applet, manager);

        if (dialogueManager.isActive())
        {
            return;
        }

        Images.Items.lighter.draw(applet, applet.getWidth() - Images.Items.lighter.getWidth(), applet.getHeight() - Images.Items.lighter.getHeight() - 8, Tint.WHITE);
        Images.Items.axe.draw(applet, applet.getWidth() - Images.Items.lighter.getWidth() - 16 - Images.Items.axe.getWidth(), applet.getHeight() - Images.Items.axe.getHeight() - 8, Tint.WHITE);

        if(!hasItems)
        {
            Text.draw(applet, "Grab a MRE from the cabinet", (applet.getWidth() / 2f) - 120f, 48, 24.f, Fonts.openSans, Tint.WHITE);

        }

        if (nearCabinet && !hasItems)
        {
            Text.draw(applet, "Press [E] to open cabinet", (applet.getWidth() / 2f) - 150f, (applet.getHeight() / 2f) + 200, 24.f, Fonts.openSans, Tint.WHITE);
        }

        if (cabinetOpen)
        {
            inventory.render(applet);
        }

        if (hasItems && !hasFirewood)
        {
            Text.draw(applet, "Grab the gathered firewood from the storage", (applet.getWidth() / 2f) - 120f, 48, 24.f, Fonts.openSans, Tint.WHITE);
        }

        if (hasItems && !ateMRE)
        {
            Images.Items.mre.draw(applet, applet.getWidth() - Images.Items.mre.getWidth() - 80 - Images.Items.mre.getWidth(), applet.getHeight() - Images.Items.mre.getHeight() - 8, Tint.WHITE);
        }

        if(hasItems && nearLog)
        {
            Text.draw(applet, "Press [E] to grab firewood", (applet.getWidth() / 2f) - 150f, (applet.getHeight() / 2f) + 200, 24.f, Fonts.openSans, Tint.WHITE);
        }

        if(hasFirewood  && !litFire)
        {
            Text.draw(applet, "Light the fireplace", (applet.getWidth() / 2f) - 120f, 48, 24.f, Fonts.openSans, Tint.WHITE);
            Images.Items.firewood.draw(applet, applet.getWidth() - Images.Items.mre.getWidth() - 250 - Images.Items.mre.getWidth(), applet.getHeight() - Images.Items.mre.getHeight() - 45, Tint.WHITE);
        }

        if(hasFirewood && nearFireplace)
        {
            Text.draw(applet, "Press [E] to light the fire", (applet.getWidth() / 2f) - 150f, (applet.getHeight() / 2f) + 200, 24.f, Fonts.openSans, Tint.WHITE);
        }

        if(litFire && nearLitFire && !ateMRE)
        {
            Text.draw(applet, "Cook your MRE", (applet.getWidth() / 2f) - 120f, 48, 24.f, Fonts.openSans, Tint.WHITE);
            Text.draw(applet, "Press [E] to cook your meal", (applet.getWidth() / 2f) - 150f, (applet.getHeight() / 2f) + 200, 24.f, Fonts.openSans, Tint.WHITE);
        }

        if(ateMRE && sleepTimer > 0)
        {
            Text.draw(applet, "Head to bed", (applet.getWidth() / 2f) - 120f, 48, 24.f, Fonts.openSans, Tint.WHITE);
            if(nearBed)
            {
                Text.draw(applet, "Press [E] to sleep", (applet.getWidth() / 2f) - 150f, (applet.getHeight() / 2f) + 200, 24.f, Fonts.openSans, Tint.WHITE);
            }
        }

        if(sleeping)
        {
            String text = "Next Morning";
            float textWidth = text.length() * 12f;
            Text.draw(applet, text, (applet.getWidth() - textWidth) / 2f, applet.getHeight() * .5f, 24f, Fonts.openSans, Tint.BLACK);
            Rectangle.draw(applet,0f,0f,applet.getWidth(),applet.getHeight(),Tint.BLACK);
        }

        if(!sleeping && sleepTimer <= 0)
        {
            Text.draw(applet, "Investigate the front door", (applet.getWidth() / 2f) - 120f, 48, 24.f, Fonts.openSans, Tint.WHITE);
            if(nearDoor)
            {
                Text.draw(applet, "Press [E] to open the door...", (applet.getWidth() / 2f) - 150f, (applet.getHeight() / 2f) + 200, 24.f, Fonts.openSans, Tint.WHITE);
            }
        }

//        if (nearDoor && hasItems)
//        {
//            Text.draw(applet, "Press [E] to exit the cabin", (applet.getWidth() / 2f) - 150f, (applet.getHeight() / 2f) + 200, 24.f, Fonts.openSans, Tint.WHITE);
//        }
    }
}