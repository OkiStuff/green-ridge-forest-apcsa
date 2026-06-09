package game;

import engine.physics.Collision;
import engine.world.Engine;
import engine.world.World;
import utils.math.Constants;
import utils.math.Vector2;

public class Player
{
	private static final float NORMAL_MOVEMENT_SPEED = 5f;
	private static final float SPRINT_MOVEMENT_SPEED = 7f;
	
	private World world;
	private final Vector2 position;
	private static float movementSpeed;
	
	public Player()
	{
		this.position = Vector2.zero();
		movementSpeed = NORMAL_MOVEMENT_SPEED;
	}
	
	public void setWorld(World world)
	{
		this.world = world;
	}
	
	public Vector2 getPosition()
	{
		return this.position;
	}
	
	public void updatePosition()
	{
		Vector2.View pos = Engine.getCameraPosition();
		this.position.set(pos.getX(), pos.getY());
	}
	
	public Vector2 moveForward(double cameraAngle, double deltaTime)
	{
		Vector2 velocity = Vector2.trigonometric(Math.toRadians(cameraAngle), movementSpeed * deltaTime);
		this.position.add(Collision.collideAndSlide(this.position, velocity, world));
		
		return this.position;
	}

	public Vector2 moveBackwards(double cameraAngle, double deltaTime)
	{
		Vector2 velocity = Vector2.trigonometric(Math.toRadians(cameraAngle), -movementSpeed * deltaTime);
		this.position.add(Collision.collideAndSlide(this.position, velocity, world));
		
		return this.position;
	}

	public Vector2 moveLeft(double cameraAngle, double deltaTime)
	{
		Vector2 velocity = Vector2.trigonometric(Math.toRadians(cameraAngle), movementSpeed * deltaTime);
		velocity.rotate(Constants.THREE_PI_OVER_2);
		
		this.position.add(Collision.collideAndSlide(this.position, velocity, world));
		return this.position;
	}

	public Vector2 moveRight(double cameraAngle, double deltaTime)
	{
		Vector2 velocity = Vector2.trigonometric(Math.toRadians(cameraAngle), movementSpeed * deltaTime);
		velocity.rotate(Constants.PI_OVER_2);

		this.position.add(Collision.collideAndSlide(this.position, velocity, world));
		return this.position;
	}
	
	public static void sprint()
	{
		movementSpeed = SPRINT_MOVEMENT_SPEED;
	}
	
	public static void walk()
	{
		movementSpeed = NORMAL_MOVEMENT_SPEED;
	}
}