package ui;

import assets.Sounds;
import dev.pikostudios.muzzle.bridge.Applet;
import dev.pikostudios.muzzle.bridge.Input;

public class MenuManager
{
    private MenuState currentState;
    private HelpScreen helpScreen;
    private CreditsScreen creditsScreen;

    public MenuManager(Applet applet)
    {
        this.currentState = MenuState.MAIN;
        this.helpScreen = new HelpScreen(applet);
        this.creditsScreen = new CreditsScreen(applet);
    }

    public MenuState getCurrentState()
    {
        return currentState;
    }

    public void setState(MenuState state)
    {
        this.currentState = state;
    }

    public boolean handleInput(Applet applet)
    {
        if (Input.mousePressed(applet, Input.MOUSE_BUTTON_LEFT))
        {
            int mouseX = (int) Input.getMouseX(applet);
            int mouseY = (int) Input.getMouseY(applet);

            if (currentState == MenuState.HELP)
            {
                if (helpScreen.isBackButtonClicked(mouseX, mouseY))
                {
                    currentState = MenuState.MAIN;
                    return true;
                }
            }
            else if (currentState == MenuState.CREDITS)
            {
                if (creditsScreen.isBackButtonClicked(mouseX, mouseY))
                {
                    currentState = MenuState.MAIN;
                    return true;
                }
            }
        }
        return false;
    }

    public void render(Applet applet, float animationTime)
    {
        switch (currentState)
        {
            case HELP:
                helpScreen.render(applet, animationTime);
                break;
            case CREDITS:
                creditsScreen.render(applet, animationTime);
                break;
        }
    }
}
