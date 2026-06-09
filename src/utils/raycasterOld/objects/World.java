package utils.raycasterOld.objects;

import utils.raycasterOld.Face;
import org.newdawn.slick.Input;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public non-sealed class World extends Object3D
{
	private final ArrayList<Object3D> children;
	
	public World()
	{
		super(0, 0, 0);
		this.children = new ArrayList<>();
	}

	public List<Object3D> getChildren()
	{
		return Collections.unmodifiableList(this.children);
	}
	
	public void appendChild(Object3D object)
	{
		if (object != null)
		{
			this.children.add(object);
		}
	}

	@Override
	protected Face[] model()
	{
		return null;
	}

	@Override
	public void update(Input input, float delta)
	{
		for (int i = 0; i < this.children.size(); i++)
		{
			Object3D child = this.children.get(i);
			child.update(input, delta);
			
			if (child.getRemovalMarker())
			{
				this.children.remove(child);
				i--;
			}
		}
	}
}