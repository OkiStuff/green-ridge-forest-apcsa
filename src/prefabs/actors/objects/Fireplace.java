package prefabs.actors.objects;

import assets.Images;
import dev.pikostudios.muzzle.bridge.Applet;
import engine.world.Actor;
import utils.math.Vector2;

public class Fireplace extends Actor
{
    public Fireplace(Vector2 position)
    {
        super(Images.Actors.fireplace, position, 1f, 2.5f);
    }

    @Override
    protected void update(Applet applet)
    {

    }
    
    public void lit()
    {
        updateTexture(Images.Actors.litFireplace);
    }
}