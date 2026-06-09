package engine.physics;

import engine.world.Face;
import engine.world.World;
import utils.math.Constants;
import utils.math.Vector2;

public class Collision
{
	private static final int MAX_BOUNCES = 5;
	private static final boolean DISABLE_COLLISION = false;

	public static Vector2 collideAndSlide(Vector2 position, Vector2 velocity, World world)
	{
		return collideAndSlide(position, velocity, world, 0);
	}
	
	private static Vector2 collideAndSlide(Vector2 position, Vector2 velocity, World world, int depth)
	{
		/*
		Algorithm Explanation:
		
		This algorithm is inspired by the very popular regular collide and slide algorithm (https://www.peroxide.dk/papers/collision/collision.pdf).
		Collide and Slide is simple, you perform an intersection test from the origin to a collider, if intersected you slice off the amount of the velocity until it is no longer colliding. The amount sliced off is then rotated as to "slide"
		against the collider and added back on. The recursive aspect comes in as this "leftover" velocity vector may cause collisions too which have to be tested. In the end the algorithm will return a displacement vector
		
		The way this algorithm detects collision is simple:
		1. Check if face (wall) is vertical or horizontal
			1a. if vertical goto 2a
			1b. if horizontal goto 2b
		
		2a. Test if position is left or right of the wall and store this information, goto 3a
		2b. Test if position is above or below the wall and store this information, goto 3b
		3a. Apply velocity to position and retest if position is left or right of the wall.
			3aa. if position is not in the same half as before velocity application, collision
			3ab. else no collision with face
			
		3b. Apply velocity to position and retest if position is above or below the wall.
			3ba. if position is not in the same half as before velocity application, collision
			3bb. else no collision
		 */

		if (DISABLE_COLLISION)
		{
			return velocity;
		}
		
		if (depth >= MAX_BOUNCES)
		{
			return Vector2.zero();
		}
		
		double distance = Double.POSITIVE_INFINITY;
		Face.Orientation orientation = null;
		
		for (Face face : world.getFaces())
		{
			if (facePointCollisionTest(position, velocity, face.position(), face.orientation()))
			{
				double rayDist = face.rayIntersection(position, velocity.normalize());
				if (rayDist < distance)
				{
					distance = rayDist;
					orientation = face.orientation();
				}
			}
		}
		
		// No collisions
		if (distance == Double.POSITIVE_INFINITY)
		{
			return velocity;
		}
		
		if (distance <= 1)
		{
			return Vector2.zero();
		}
		
		Vector2 velocityToSurface = velocity.normalize();
		velocityToSurface.scale(distance);
		
		double remaining = velocity.magnitude() - velocityToSurface.magnitude();
		
		double velocityAngle = Math.atan2(velocity.getY(), velocity.getX());
		double angleDelta = (orientation == Face.Orientation.HORIZONTAL ? (Math.PI * 2) : Math.PI) - velocityAngle;
		
		Vector2 remainingVelocity = Vector2.rotate(velocity.normalize(), angleDelta);
		remainingVelocity.scale(remaining);
		
		return Vector2.add(velocityToSurface, collideAndSlide(velocityToSurface, remainingVelocity, world, depth + 1));
	}
	
	private static boolean facePointCollisionTest(Vector2 position, Vector2 velocity, Vector2 facePosition, Face.Orientation orientation)
	{
		return switch (orientation)
		{
			case HORIZONTAL -> Vector2.add(position, velocity).getY() > facePosition.getY() != position.getY() > facePosition.getY();
			case VERTICAL -> Vector2.add(position, velocity).getX() > facePosition.getX() != position.getX() > facePosition.getX();
		};
	}
}