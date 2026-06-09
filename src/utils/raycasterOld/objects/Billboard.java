package utils.raycasterOld.objects;

import utils.math.Vector2;
import utils.raycasterOld.Face;
import org.newdawn.slick.Image;
import org.newdawn.slick.Input;

public non-sealed abstract class Billboard extends Object3D
{
	private static final class DefaultBillboard extends Billboard
	{
		private DefaultBillboard(Image image, Vector2 position)
		{
			super(image, position);
		}

		@Override
		public void update(Input input, float delta) {}
	}
	
	private Image image;
	
	public Billboard(Image image, Vector2 position)
	{
		super(position.getX(), 0, position.getY());
		this.image = image;
	}
	
	public static void instantiate(World world, Image image, double x, double z)
	{
		instantiate(world, image, new Vector2(x, z));
	}
	
	public static void instantiate(World world, Image image, Vector2 position)
	{
		world.appendChild(new DefaultBillboard(image, position));
	}
	
	public Image getImage()
	{
		return this.image;
	}
	
	public void setImage(Image image)
	{
		this.image = image;
	}

	@Override
	protected final Face[] model()
	{
		return null;
	}
}