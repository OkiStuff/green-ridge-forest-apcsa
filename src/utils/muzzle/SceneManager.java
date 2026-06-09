package utils.muzzle;

import dev.pikostudios.muzzle.bridge.Applet;
import dev.pikostudios.muzzle.bridge.Input;

import java.util.Collection;
import java.util.HashMap;
import java.util.Objects;

public class SceneManager
{
	private final HashMap<Integer, Scene> scenes;
	private Scene currentScene;
	
	public SceneManager()
	{
		this.scenes = new HashMap<>();
	}
	
	public void addScene(Scene scene)
	{
		this.scenes.put(scene.getID(), scene);
		
		if (this.currentScene == null)
		{
			this.currentScene = scene;
			this.currentScene.enter(this);
		}
	}
	
	public Collection<Scene> getScenes()
	{
		return this.scenes.values();
	}
	
	public void update(Applet applet)
	{
		boolean left = false;
		boolean middle = false;
		
		if ((left = Input.mousePressed(applet, Input.MOUSE_BUTTON_LEFT)) || 
			(middle = Input.mousePressed(applet, Input.MOUSE_BUTTON_MIDDLE)) ||
			Input.mousePressed(applet, Input.MOUSE_BUTTON_RIGHT))
		{
			this.currentScene.mousePressed(applet, this, Input.getMouseX(applet), Input.getMouseY(applet), 
					left ? Input.MOUSE_BUTTON_LEFT :
					middle ? Input.MOUSE_BUTTON_MIDDLE :
					Input.MOUSE_BUTTON_RIGHT
			);
		}
		
		this.currentScene.update(applet, this);
	}
	
	public void render(Applet applet)
	{
		this.currentScene.render(applet, this);
	}
	
	public void switchScene(int id) throws NullPointerException
	{
		this.currentScene.leave(this);
		this.currentScene = Objects.requireNonNull(this.scenes.get(id));
		this.currentScene.enter(this);
	}
}