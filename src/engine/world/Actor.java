package engine.world;

import assets.Images;
import assets.Shaders;
import dev.pikostudios.muzzle.bridge.Applet;
import utils.math.Vector2;

public abstract class Actor
{
	private final Vector2 previousPosition;
	private final Images.BatchedTexture textureID;
	private final float yOffset;
	private final float scale;
	private int bufferIndex;
	
	protected Vector2 position;
	
	public Actor(Images.BatchedTexture textureID, Vector2 position)
	{
		this.previousPosition = position.clone();
		this.position = position.clone();
		this.bufferIndex = -1;
		this.textureID = textureID;
		this.yOffset = 0.5f;
		this.scale = 1.0f;
	}

	public Actor(Images.BatchedTexture textureID, Vector2 position, float yOffset, float scale)
	{
		this.previousPosition = position.clone();
		this.position = position.clone();
		this.bufferIndex = -1;
		this.textureID = textureID;
		this.yOffset = yOffset;
		this.scale = scale;
	}
	
	public final void updateActor(Applet applet)
	{
		this.update(applet);
		
		if (!this.previousPosition.equals(this.position))
		{
			this.previousPosition.set(this.position.getX(), this.position.getY());
			this.updatePositionInBuffer();
		}
	}
	
	public Vector2 getPosition()
	{
		return this.position;
	}
	
	private void updatePositionInBuffer()
	{
		Shaders.billboardPipeline.set(this.bufferIndex, 0, (float)this.position.getX());
		Shaders.billboardPipeline.set(this.bufferIndex, 2, (float)this.position.getY());
	}
	
	public void allocate()
	{
		this.bufferIndex = Shaders.billboardPipeline.allocate();
		
		this.updatePositionInBuffer();
		Shaders.billboardPipeline.set(this.bufferIndex, 1, -0.25f);
		Shaders.billboardPipeline.set(this.bufferIndex, 3, this.yOffset);
		Shaders.billboardPipeline.set(this.bufferIndex, 4, this.scale);
		Shaders.billboardPipeline.set(this.bufferIndex, 5, this.textureID.id);
	}
	
	protected void updateTexture(Images.BatchedTexture texture)
	{
		Shaders.billboardPipeline.set(this.bufferIndex, 5, texture.id);
	}
	
	protected abstract void update(Applet applet);
}