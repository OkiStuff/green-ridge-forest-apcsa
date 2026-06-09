package prefabs.actors.characters;

import assets.Images;
import dev.pikostudios.muzzle.bridge.Applet;
import engine.physics.Collision;
import engine.world.Actor;
import engine.world.Engine;
import engine.world.World;
import utils.math.Vector2;

public class Monster extends Actor
{
	private static final float MOVEMENT_SPEED = 2f;
	private final World world;
	private boolean attack;
	
	public Monster(Vector2 position, World world)
	{
		super(Images.Actors.monster, position, 0.5f, 2f);
		this.world = world;
	}

	@Override
	protected void update(Applet applet)
	{
		if (this.attack)
		{
			Vector2 vectorToPlayer = Vector2.subtract(Engine.getCameraPosition(), this.position);
			vectorToPlayer.scale(MOVEMENT_SPEED * applet.getDeltaTime());
			this.position.add(Collision.collideAndSlide(this.position, vectorToPlayer, this.world));
		}
	}
	
	public void beginAttack()
	{
		this.attack = true;
	}
	
	public void reset(Vector2 position)
	{
		this.position = position;
		this.attack = false;
	}
}
