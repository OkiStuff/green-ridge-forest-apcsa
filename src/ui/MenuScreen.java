package ui;

import dev.pikostudios.muzzle.bridge.Applet;

public abstract class MenuScreen
{
    protected PauseButton backButton;

    public MenuScreen(Applet applet)
    {
        this.backButton = new PauseButton("Back", 50, applet.getHeight() - 100);
    }

    public abstract void render(Applet applet, float animationTime);

    public boolean isBackButtonClicked(int mouseX, int mouseY)
    {
        return backButton.isMouseOver(mouseX, mouseY);
    }
}
