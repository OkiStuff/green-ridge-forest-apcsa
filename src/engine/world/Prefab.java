package engine.world;

import utils.math.Vector2;

public abstract class Prefab
{
	private final Face[] model;
	
	public Prefab()
	{
		this.model = this.model();
	}
	
	protected Face[] instantiate(Vector2 position)
	{
		Face[] out = new Face[this.model.length];
		
		for (int i = 0; i < this.model.length; i++)
		{
			Face face = this.model[i];
			
			out[i] = new Face(
					Vector2.add(position, face.position()),
					face.size(), 
					face.orientation(),
					face.sprite(),
					face.tint()
			);
		}
		
		return out;
	}
	
	public Face[] getModel()
	{
		return this.model;
	}
	
	protected abstract Face[] model();
}
