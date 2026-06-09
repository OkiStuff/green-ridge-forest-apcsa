package prefabs.actors.objects;

import assets.Images;
import dev.pikostudios.muzzle.bridge.Applet;
import engine.world.Actor;
import utils.math.Vector2;

public class InvisibleInteraction extends Actor
{
    public InvisibleInteraction(Vector2 position)
    {
        super(Images.Actors.invisible, position);
    }

    @Override
    protected void update(Applet applet)
    {

    }
}