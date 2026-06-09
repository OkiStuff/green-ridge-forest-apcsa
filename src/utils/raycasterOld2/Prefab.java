package utils.raycasterOld2;

import dev.pikostudios.muzzle.bridge.Applet;
import utils.math.Vector2;

/**
 * Prefab is an instantiable object that lives in the game world. It is defined with a "model" which is
 * composed of "faces". When instantiated, this prefab is given a position to translate the model.
 * Prefabs can also define specific update behaviour.
 * 
 * @see Face
 */
public abstract class Prefab
{
	private final Face[] model;
	
	private Vector2 position;
	private boolean removalMarker;
	
	public Prefab(Vector2 position)
	{
		this.position = position;
		this.model = this.model();
		this.removalMarker = false;
	}
	
	public Face[] getModel()
	{
		return this.model;
	}
	
	public Vector2 getPosition()
	{
		return this.position;
	}

	public boolean getRemovalMarker()
	{
		return removalMarker;
	}

	public void setPosition(Vector2 position)
	{
		this.position = position;
	}
	
	public void markForRemoval()
	{
		this.removalMarker = true;
	}
	
	protected abstract Face[] model();
	public abstract void update(Applet applet);
}