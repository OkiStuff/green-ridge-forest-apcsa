package scenes;

import assets.Fonts;
import dev.pikostudios.muzzle.bridge.*;
import utils.muzzle.Scene;
import utils.muzzle.SceneManager;

public class ExampleScene extends Scene
{
	Sprite axeSprite;
	
	public ExampleScene(int id)
	{
		super(id);
	}

	@Override
	public void init(Applet applet, SceneManager manager)
	{
		axeSprite = Sprite.load("assets/images/items/grf_axe.png");
	}

	@Override
	public void update(Applet applet, SceneManager manager)
	{
		
	}

	@Override
	public void render(Applet applet, SceneManager manager)
	{
		Drawing.clearScreen(Tint.BLACK);
	}

	@Override
	public void unload(Applet applet)
	{
		Sprite.unload(axeSprite);
	}
}