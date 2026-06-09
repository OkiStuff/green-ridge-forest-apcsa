package prefabs.actors.objects;

import assets.Images;
import dev.pikostudios.muzzle.bridge.Applet;
import engine.world.Actor;
import utils.math.Vector2;

public class LitFireplace extends Actor
{
    public LitFireplace(Vector2 position)
    {
        super(Images.Actors.litFireplace, position, 1f, 2.5f);
    }

    @Override
    protected void update(Applet applet)
    {

    }
}