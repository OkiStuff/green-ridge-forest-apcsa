package utils.particles;

import org.newdawn.slick.Graphics;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

@Deprecated
public class ParticleSystem
{
	private final ArrayList<Particle> particles;
	
	public ParticleSystem()
	{
		this.particles = new ArrayList<>();
	}
	
	public void update(float delta)
	{
		for (int i = 0; i < this.particles.size(); i++)
		{
			Particle particle = this.particles.get(i);
			particle.update(delta);
			
			if (!particle.isAlive())
			{
				if (particle instanceof RecyclableParticle r)
				{
					r.recycle();
					continue;
				}

				this.particles.remove(particle);
				i--;
			}
		}
	}
	
	public void render(Graphics g)
	{
		for (Particle particle : this.particles)
		{
			particle.render(g);
		}
	}
	
	public int getAmount()
	{
		return this.particles.size();
	}
	
	public void add(Particle particle)
	{
		this.particles.add(particle);
	}
	
	public void emit(Particle[] particles)
	{
		if (particles != null)
		{
			this.particles.addAll(Arrays.asList(particles));
		}
	}
	
	public List<Particle> getParticles()
	{
		return Collections.unmodifiableList(this.particles);
	}
	
	public void forEach(Consumer<Particle> particleConsumer)
	{
		this.particles.forEach(particleConsumer);
	}
	
	public void clear()
	{
		this.particles.clear();
	}
}