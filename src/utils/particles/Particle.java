package utils.particles;

import utils.math.DVector2;
import org.newdawn.slick.Graphics;

// TODO: Make more abstract

@Deprecated
public abstract class Particle
{
	protected DVector2<Float> position;
	
	public Particle(float x, float y)
	{
		this.position = new DVector2<>(x, y);
	}
	
	public Particle(DVector2<Float> position)
	{
		this.position = position.clone();
	}
	
	public Particle(Particle particle)
	{
		this.position = particle.position;
	}
	
	public abstract void update(float delta);
	public abstract void render(Graphics g);
	public abstract boolean isAlive();
}