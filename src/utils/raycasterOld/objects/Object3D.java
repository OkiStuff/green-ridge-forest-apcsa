package utils.raycasterOld.objects;

import utils.math.Vector3;
import utils.raycasterOld.Face;
import org.newdawn.slick.Input;

import java.util.Collections;
import java.util.List;


public sealed abstract class Object3D permits Billboard, DynamicObject3D, StaticObject3D, World
{
	// Positions are always centered, so (0,0,0) is the exact center of the object
	private final Vector3 position;
	private boolean removalMarker;
	protected Face[] mesh;

	protected Object3D(double x, double y, double z)
	{
		this.position = new Vector3(x, y, z);
		this.removalMarker = false;
		this.mesh = this.model();
	}
	
	public Face[] getMesh()
	{
		return this.mesh;
	}

	public void flattenMeshInto(List<Face> out)
	{
		Collections.addAll(out, this.mesh);
	}
	
	public Vector3 getPosition()
	{
		return this.position.clone();
	}

	public void validateMesh() throws IllegalStateException
	{
		if (this.mesh == null)
		{
			throw new IllegalStateException("Object mesh is null");
		}
	}
	
	protected void updateMesh()
	{
		this.mesh = this.model();
	}
	
	protected void markForRemoval()
	{
		this.removalMarker = true;
	}
	
	protected boolean getRemovalMarker()
	{
		return this.removalMarker;
	}

	protected abstract Face[] model();

	public abstract void update(Input input, float delta);
}