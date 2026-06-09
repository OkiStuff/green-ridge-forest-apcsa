package utils.muzzle;

import dev.pikostudios.muzzle.bridge.Applet;
import dev.pikostudios.muzzle.bridge.Drawing;
import dev.pikostudios.muzzle.bridge.Muzzle;

public abstract class Application
{
	protected SceneManager manager;
	protected Applet applet;
	
	public Application(String title, int width, int height, int flags)
	{
		Muzzle.initialize();
		this.manager = new SceneManager();

		this.applet = Applet.initialize(title, width, height, flags);
	}
	
	public void start()
	{
		this.initScenes();
		this.manager.getScenes().forEach((s) -> s.init(this.applet, this.manager));
		this.applet.start(this::dispatch);
		this.manager.getScenes().forEach((s) -> s.unload(this.applet));
		this.applet.terminate();
	}
	
	public Applet getApplet()
	{
		return this.applet;
	}
	
	protected void dispatch(Applet applet)
	{
		while (applet.keepRunning())
		{
			this.manager.update(applet);
			
			Drawing.beginDrawing(applet);
				this.manager.render(applet);
			Drawing.endDrawing(applet);
		}
	}
	
	protected abstract void initScenes();
}