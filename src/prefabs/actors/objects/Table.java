package prefabs.actors.objects;

import assets.Images;
import dev.pikostudios.muzzle.bridge.Applet;
import engine.world.Actor;
import utils.math.Vector2;

public class Table extends Actor
{
    public Table(Vector2 position)
    {
        super(Images.Actors.desk, position, 1f, 2f);
    }

    @Override
    protected void update(Applet applet)
    {

    }
}