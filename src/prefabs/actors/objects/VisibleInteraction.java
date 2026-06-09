package prefabs.actors.objects;

import assets.Images;
import dev.pikostudios.muzzle.bridge.Applet;
import engine.world.Actor;
import utils.math.Vector2;

public class VisibleInteraction extends Actor
{
    public VisibleInteraction(Vector2 position)
    {
        super(Images.Actors.visible, position);
    }

    @Override
    protected void update(Applet applet)
    {

    }
}