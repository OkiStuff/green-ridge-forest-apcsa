package prefabs.actors.objects;

import assets.Images;
import dev.pikostudios.muzzle.bridge.Applet;
import engine.world.Actor;
import utils.math.Vector2;

public class Cabinet extends Actor
{
	public Cabinet(Vector2 position)
	{
		super(Images.Actors.cabinet, position, .7f, 1f);
	}

	@Override
	protected void update(Applet applet)
	{
		
	}
}