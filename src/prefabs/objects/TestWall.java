package prefabs.objects;

import dev.pikostudios.muzzle.bridge.Tint;
import utils.math.Vector2;
import engine.world.Face;
import engine.world.Prefab;

public class TestWall extends Prefab
{
	public TestWall()
	{
		super();
	}

	@Override
	protected Face[] model()
	{
		return new Face[]{new Face(Vector2.zero(), 2f, Face.Orientation.HORIZONTAL, null, Tint.ORANGE)};
	}
}