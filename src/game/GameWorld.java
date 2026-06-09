package game;

import dev.pikostudios.muzzle.bridge.Applet;
import utils.math.Vector2;
import engine.world.Prefab;
import engine.world.World;
import utils.helpers.collections.Pair;

import java.util.ArrayList;

public class GameWorld extends World
{
	private final ArrayList<Pair<EntityPrefab, Vector2>> entityPrefabs;
	
	public GameWorld()
	{
		super();
		this.entityPrefabs = new ArrayList<>();
	}

	@Override
	public void instantiatePrefab(Prefab prefab, Vector2 position)
	{
		super.instantiatePrefab(prefab, position);
		
		if (prefab instanceof EntityPrefab e)
		{
			this.entityPrefabs.add(new Pair<>(e, position));
		}
	}
	
	public void update(Applet applet, Player player)
	{
		for (Pair<EntityPrefab, Vector2> e : this.entityPrefabs)
		{
			e.getFirst().update(applet, e.getSecond(), player);
		}
	}
}