package engine.world;

import assets.Images;
import dev.pikostudios.muzzle.bridge.ShaderBuffer;
import dev.pikostudios.muzzle.bridge.Sprite;
import dev.pikostudios.muzzle.bridge.Tint;
import utils.math.Vector2;

public record Face(Vector2 position, float size, Face.Orientation orientation, Images.BatchedTexture sprite, Tint tint)
{
	private static final double EFFECTIVELY_ZERO = 1e-6;
	public static final long SIZE = ShaderBuffer.VEC2_SIZE + ShaderBuffer.FLOAT_SIZE + ShaderBuffer.INT_SIZE + ShaderBuffer.VEC4_SIZE;
	
	public enum Orientation
	{
		VERTICAL,
		HORIZONTAL
	}
	
	// Returns distance to face if ray hits
	@SuppressWarnings("DuplicatedCode")
	public double rayIntersection(Vector2 origin, Vector2 direction)
	{
		double halfW = this.orientation == Face.Orientation.HORIZONTAL ? this.size / 2 : 0;
		double halfH = this.orientation == Face.Orientation.VERTICAL ? this.size / 2 : 0;

		double adx = Math.abs(direction.getX());
		double ady = Math.abs(direction.getY());

		Vector2 bMin = new Vector2(this.position.getX() - halfW, this.position.getY() - halfH);
		Vector2 bMax = new Vector2(this.position.getX() + halfW, this.position.getY() + halfH);

		if (adx > EFFECTIVELY_ZERO)
		{
			double tX1 = (bMin.getX() - origin.getX()) / direction.getX();
			double tX2 = (bMax.getX() - origin.getX()) / direction.getX();
			double tNearX = Math.min(tX1, tX2);
			double tFarX = Math.max(tX1, tX2);

			if (ady <= EFFECTIVELY_ZERO && origin.getY() >= bMin.getY() && origin.getY() <= bMax.getY() && tNearX >= 0)
			{
				return tNearX;
			}

			double tY1 = (bMin.getY() - origin.getY()) / direction.getY();
			double tY2 = (bMax.getY() - origin.getY()) / direction.getY();
			double tNearY = Math.min(tY1, tY2);
			double tFarY = Math.max(tY1, tY2);

			double tNear = Math.max(tNearX, tNearY);
			double tFar = Math.min(tFarX, tFarY);

			if (tFar >= 0 && tNear <= tFar)
			{
				return tNear > 0 ? tNear : tFar;
			}
		}

		else if (ady > EFFECTIVELY_ZERO)
		{
			double tY1 = (bMin.getY() - origin.getY()) / direction.getY();
			double tY2 = (bMax.getY() - origin.getY()) / direction.getY();
			double tNearY = Math.min(tY1, tY2);

			if (origin.getX() >= bMin.getX() && origin.getX() <= bMax.getX() && tNearY >= 0)
			{
				return tNearY;
			}
		}
		
		return Double.NaN;
	}
}
