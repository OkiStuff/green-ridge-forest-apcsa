package utils.raycasterOld2;

import dev.pikostudios.muzzle.bridge.Sprite;
import dev.pikostudios.muzzle.bridge.Tint;
import utils.math.Vector2;

/**
 * A face represents a thin rectangle in the game world.
 * @param parent Parent prefab
 * @param position Relative position
 * @param size The "width" of the rectangle.
 * @param orientation Orientation of the rectangle
 * @param sprite Image to be rendered on top of the rectangle
 * @param tint Color to be rendered on top of the rectangle
 *              
 * @see Face.Orientation
 * @see Prefab
 * @see Raycaster
 */
public record Face(Prefab parent, Vector2 position, double size, Face.Orientation orientation, Sprite sprite, Tint tint)
{
	public enum Orientation
	{
		VERTICAL,
		HORIZONTAL
	}
}
