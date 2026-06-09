package prefabs.actors.objects;

import assets.Images;
import dev.pikostudios.muzzle.bridge.Applet;
import engine.world.Actor;
import utils.math.Vector2;

public class Log extends Actor
{
    private Vector2 logPos;
    public Log(Vector2 position)
    {
        super(Images.Actors.log, position, 1f, 2f);
    }

    @Override
    protected void update(Applet applet)
    {

    }
}