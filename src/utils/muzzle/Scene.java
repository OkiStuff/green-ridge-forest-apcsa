package utils.muzzle;

import dev.pikostudios.muzzle.bridge.Applet;

import java.util.HashMap;

public abstract class Scene
{
	private final int id;
	
	public Scene(int id)
	{
		this.id = id;
	}
	
	public int getID()
	{
		return this.id;
	}
	
	public abstract void init(Applet applet, SceneManager manager);
	
	public void enter(SceneManager manager)
	{
	}
	
	public abstract void update(Applet applet, SceneManager manager);
	public abstract void render(Applet applet, SceneManager manager);
	
	public void unload(Applet applet)
	{
	}
	
	public void leave(SceneManager manager)
	{
	}
	
	public void mousePressed(Applet applet, SceneManager manager, double x, double y, int button)
	{
	}
}