package prefabs.actors.objects;

import assets.Images;
import dev.pikostudios.muzzle.bridge.Applet;
import engine.world.Actor;
import utils.math.Vector2;

public class DeadTree extends Actor
{
	public DeadTree(Vector2 position)
	{
		super(Images.Actors.deadTree, position, 1.5f, 6.0f);
	}

	@Override
	protected void update(Applet applet)
	{
		
	}
}