package prefabs.actors.objects;

import assets.Images;
import dev.pikostudios.muzzle.bridge.Applet;
import engine.world.Actor;
import utils.math.Vector2;

public class Bed extends Actor
{
    public Bed(Vector2 position)
    {
        super(Images.Actors.bed, position, 1f,2.2f);
    }

    @Override
    protected void update(Applet applet)
    {

    }
}