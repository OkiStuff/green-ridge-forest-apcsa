package utils.raycasterOld2;

import dev.pikostudios.muzzle.bridge.Applet;
import utils.math.Vector2;
import org.newdawn.slick.Image;

public abstract class Billboard extends Prefab
{
	private static class DefaultBillboard extends Billboard
	{
		public DefaultBillboard(Vector2 position, Image image)
		{
			super(position, image);
		}

		@Override
		public void update(Applet applet) {}
	}
	
	private Image image;
	
	public Billboard(Vector2 position, Image image)
	{
		super(position);
		this.image = image;
	}
	
	public static Billboard create(Vector2 position, Image image)
	{
		return new DefaultBillboard(position, image);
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