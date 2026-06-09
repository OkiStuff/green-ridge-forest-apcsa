package utils.raycasterOld.objects;

import utils.raycasterOld.Face;
import org.newdawn.slick.Image;
import org.newdawn.slick.Input;

public abstract class BillboardOld extends DynamicObject3D
{
	private static final class DefaultBillboard extends BillboardOld
	{
		private DefaultBillboard(Image image, double x, double y, double z)
		{
			super(image, x, y, z);
		}

		@Override
		public void update(Input input, float delta) {}
	}
	
	private Image image;
	
	protected BillboardOld(Image image, double x, double y, double z)
	{
		super(x, y, z);
		this.image = image;
		this.updateMesh();
	}
	
	public static void instantiate(World world, Image image, double x, double y, double z)
	{
		world.appendChild(new DefaultBillboard(image, x, y, z));
	}
	
	public Image getImage()
	{
		return this.image;
	}
	
	public void setImage(Image image)
	{
		this.image = image;
		this.updateMesh();
	}

	@Override
	protected Face[] model()
	{
		return new Face[]
		{
			new Face(this, this.image, 0, 0, 1, 0, 0d, null)
		};
	}
}
