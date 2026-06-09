package prefabs.objects;

import assets.Images;
import dev.pikostudios.muzzle.bridge.Tint;
import utils.math.Vector2;
import engine.world.Face;
import engine.world.Prefab;

public class Cabin extends Prefab
{

	@Override
	protected Face[] model()
	{
		return new Face[]
		{
				new Face(new Vector2(5, 2.5), 5, Face.Orientation.HORIZONTAL, Images.Textures.wood, null),
				new Face(new Vector2(2.5, -5f / 3), 5f / 3, Face.Orientation.VERTICAL, Images.Textures.wood, null),
				new Face(new Vector2(2.5, 5f / 3), 5f / 3, Face.Orientation.VERTICAL, Images.Textures.wood, null),
				new Face(new Vector2(2.5, 0), 3, Face.Orientation.VERTICAL, Images.Textures.door, null),
				new Face(new Vector2(7.5, 0), 5, Face.Orientation.VERTICAL, Images.Textures.wood, null),
				new Face(new Vector2(5, -2.5), 5, Face.Orientation.HORIZONTAL, Images.Textures.wood, null)
		};
	}
}