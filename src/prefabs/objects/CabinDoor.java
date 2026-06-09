package prefabs.objects;

import dev.pikostudios.muzzle.bridge.Applet;
import dev.pikostudios.muzzle.bridge.Tint;
import utils.math.Vector2;
import engine.world.Face;
import game.EntityPrefab;
import game.Player;
import scenes.Game;

public class CabinDoor extends EntityPrefab
{
	@Override
	public void update(Applet applet, Vector2 instancePosition, Player player)
	{
		Vector2 door = Vector2.add(instancePosition, new Vector2(-2.5, (-5f / 3) + (5f / 3)));
//		Game.showMessage = player.getPosition().distance(door) < 3d;
	}

	@Override
	protected Face[] model()
	{
		return new Face[]
		{
				new Face(new Vector2(-2.5, (-5f / 3) + (5f / 3)), 5f / 3, Face.Orientation.VERTICAL, null, Tint.ORANGE),
		};
	}
}