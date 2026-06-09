package utils.muzzle;

import dev.pikostudios.muzzle.bridge.ShaderPipeline;

public class BufferedShaderPipeline
{
	private final ShaderPipeline pipeline;
	private final int capacity;
	private final int vertexLength;
	
	private float[] buffer;
	private int index;
	private boolean modified;
	
	public BufferedShaderPipeline(ShaderPipeline pipeline, float[] buffer, int vertexLength)
	{
		this.pipeline = pipeline;
		this.buffer = buffer;
		this.capacity = this.buffer.length / vertexLength;
		this.vertexLength = vertexLength;
		this.modified = false;
	}
	
	public void clear()
	{
		this.index = 0;
	}
	
	public void draw()
	{
		float[] verts = this.modified ? this.buffer : null; // If the buffer is modified copy the new data to the GPU
		this.pipeline.draw(verts, 0, this.index);
	}
	
	// Allocates one vertex in buffer and returns vertex index
	public int allocate()
	{
		if (this.index >= this.capacity)
		{
			throw new IllegalStateException("Buffered shader pipeline at capacity. Call BufferedShaderPipeline::clear");
		}
		
		int idx = this.index * this.vertexLength;
		
		for (int i = idx; i < idx + this.vertexLength; i++)
		{
			this.buffer[i] = 0f;
		}
		
		return this.index++;
	}
	
	public void set(int vertexIndex, int elementIndex, float value)
	{
		this.modified = true;
		this.buffer[(vertexIndex * this.vertexLength) + elementIndex] = value;
	}
	
	public ShaderPipeline getPipeline()
	{
		return this.pipeline;
	}
}