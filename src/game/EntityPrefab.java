package game;

import dev.pikostudios.muzzle.bridge.Applet;
import utils.math.Vector2;
import engine.world.Prefab;

public abstract class EntityPrefab extends Prefab
{
	public abstract void update(Applet applet, Vector2 instancePosition, Player player);
}