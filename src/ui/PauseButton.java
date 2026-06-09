package ui;

import assets.Fonts;
import assets.Sounds;
import dev.pikostudios.muzzle.bridge.*;

public class PauseButton
{
	String label;
	float baseX, baseY;
	float w = 300;
	float h = 80;
	private boolean wasHovered = false;

	public PauseButton(String label, float x, float y)
	{
		this.label = label;
		this.baseX = x;
		this.baseY = y;
	}

	public boolean isMouseOver(int mX, int mY)
	{
		float adjustedY = baseY - 63; //we want to keep the original formula for mouseOver, but at the same time, muzzle's rendering for text comes from the bottom left rather than top left, so we have this variable
		return mX >= baseX && mX < baseX + w && mY >= adjustedY && mY < adjustedY + h;
	}

	public void render(Applet applet, int index, float animationTime)
	{
		float offsetX = (float) (Math.cos(animationTime * 2 + index) * 3);
		float offsetY = (float) (Math.sin(animationTime * 2 + index) * 3);

		float drawX = baseX + offsetX;
		float drawY = baseY + offsetY;

		boolean isHovered = isMouseOver((int) Input.getMouseX(applet), (int) Input.getMouseY(applet));

		if (isHovered && !wasHovered)
		{
			Sounds.selectUI.play(1.0f, 0.05f);
		}
		wasHovered = isHovered;

		if (isHovered)
		{
			//Rectangle.draw(applet, drawX - 10, drawY - 50, w + 20, h + 10, new Tint(255, 255, 255, 50));

			offsetX += (float) Math.sin(animationTime * 8) * 2;
			offsetY += (float) Math.cos(animationTime * 8) * 2;
			drawX = baseX + offsetX;
			drawY = baseY + offsetY;
		}

		Tint textColor = isHovered ? new Tint(255, 255, 0, 255) : Tint.WHITE;
		Text.draw(applet, label, drawX, drawY, 63, Fonts.title, textColor);
	}
}