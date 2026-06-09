package prefabs.actors.items;

import assets.Images;
import dev.pikostudios.muzzle.bridge.Applet;
import engine.world.Actor;
import utils.math.Vector2;

public class Axe extends Actor
{
	public Axe(Vector2 position)
	{
		super(Images.Actors.axe, position);
	}

	@Override
	protected void update(Applet applet)
	{
		
	}
}