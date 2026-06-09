package scenes.days;

import assets.Fonts;
import assets.Images;
import assets.Musics;
import dev.pikostudios.muzzle.bridge.*;
import engine.world.Engine;
import prefabs.actors.objects.Bed;
import prefabs.actors.objects.Cabinet;
import prefabs.actors.objects.Fireplace;
import prefabs.actors.objects.VisibleInteraction;
import prefabs.objects.IndoorCabin;
import utils.math.Vector2;
import utils.muzzle.SceneManager;

public class CabinWorldDayThree extends Day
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

    private Cabinet cabinet;
    private Bed bed;
    private VisibleInteraction door;
    private Fireplace fireplace;
    private boolean nearBed;
    private boolean nearFireplace;
    private boolean fireplaceLit;
    
    private int sleepTimer;
    private boolean sleeping;

    @Override
    public void init(Applet applet, SceneManager manager)
    {
        this.world.instantiatePrefab(new IndoorCabin(), Vector2.zero());
        this.cabinet = new Cabinet(new Vector2(1.3f, -4.5f));
        this.bed = new Bed(new Vector2(-1.3f,-3.75f));
        this.door = new VisibleInteraction(new Vector2(-2.15f,0f));
        this.fireplace = new Fireplace(new Vector2(11.25f,-3f));
        this.world.addActor(this.cabinet);
        this.world.addActor(this.bed);
        this.world.addActor(this.door);
        this.world.addActor(this.fireplace);

        sleepTimer = 480;
    }

    @Override
    public void enter(SceneManager manager)
    {
        Engine.setCameraPosition(0, 0);
        this.player.updatePosition();
        Musics.sampleMusic.loop(1.0f, 0.2f);
    }
    public void leave(SceneManager manager)
    {
        Musics.sampleMusic.stop();
    }

    @Override
    public void update(Applet applet, SceneManager manager, Vector2.View playerPosition)
    {
        nearBed = this.bed.getPosition().distance(playerPosition) < 3d;
        nearFireplace = this.fireplace.getPosition().distance(playerPosition) < 3d;
        
        if (nearFireplace && Input.keyPressed(applet, Input.KEY_E))
        {
            fireplaceLit = true;
            fireplace.lit();
        }
        
        if (nearBed && fireplaceLit && Input.keyPressed(applet, Input.KEY_E))
        {
            sleeping = true;
        }
        
        if (sleeping)
        {
            sleepTimer--;
        }
        
        if (sleepTimer <= 0)
        {
            switchDay(5);
        }
    }

    @Override
    public void ui(Applet applet, SceneManager manager)
    {
        if (sleeping)
        {
            Rectangle.draw(applet, 0, 0, applet.getWidth(), applet.getHeight(), Tint.BLACK);
            return;
        }
        
        if (nearFireplace)
        {
            Text.draw(applet, "Press [E] to light fireplace", (applet.getWidth() / 2f) - 150f, (applet.getHeight() / 2f) + 200, 24.f, Fonts.openSans, Tint.WHITE);
        }
        
        if (fireplaceLit)
        {
            Text.draw(applet, "Go to sleep.", (applet.getWidth() / 2f) - 120f, 48, 24.f, Fonts.openSans, Tint.WHITE);
        }
        
        else
        {
            Text.draw(applet, "There's still wood in the fireplace. Light the fireplace", (applet.getWidth() / 2f) - 240f, 48, 24.f, Fonts.openSans, Tint.WHITE);
        }
        
        if (nearBed)
        {
            Text.draw(applet, "Press [E] to go to sleep", (applet.getWidth() / 2f) - 150f, (applet.getHeight() / 2f) + 200, 24.f, Fonts.openSans, Tint.WHITE);
        }
    }
}