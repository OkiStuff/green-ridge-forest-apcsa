package engine.world;

import utils.math.AABB;
import utils.math.Vector2;

import java.util.*;

public class World
{
	private final ArrayList<Face> faces;
	private final ArrayList<Actor> actors;
	
	public World()
	{
		this.faces = new ArrayList<>();
		this.actors = new ArrayList<>();
	}
	
	public void instantiatePrefab(Prefab prefab, Vector2 position)
	{
		List<Face> instanceFaces = Arrays.asList(prefab.instantiate(position));
		this.faces.addAll(instanceFaces);
	}
	
	public void addFace(Face face)
	{
		this.faces.add(Objects.requireNonNull(face));
	}
	
	public void addActor(Actor actor)
	{
		this.actors.add(Objects.requireNonNull(actor));
	}
	
	public List<Face> getFaces()
	{
		return Collections.unmodifiableList(this.faces);
	}
	
	public List<Actor> getActors()
	{
		return this.actors;
	}
}