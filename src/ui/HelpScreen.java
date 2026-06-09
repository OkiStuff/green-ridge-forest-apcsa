package ui;

import assets.Fonts;
import dev.pikostudios.muzzle.bridge.*;

public class HelpScreen extends MenuScreen
{
    private String[] helpText;

    public HelpScreen(Applet applet)
    {
        super(applet);
        this.helpText = new String[] {
                "HELP - GAME INSTRUCTIONS",
                "",
                "WASD - Move around",
                "Mouse - Look around",
                "P - Pause game",
                "E - Interact",
                "Enter / Space - Advance",
                "",
                "'Michael' is a lone old man who suffers from being haunted by a mysterious being. Intent on fighting back, he confronts the forest...",
                "",
                "Put an end to your misery...Make sure to outwit the creature to the best of your ability."
        };
    }

    @Override
    public void render(Applet applet, float animationTime)
    {
        Tint darkOverlay = new Tint(0, 0, 0, 180);
        Rectangle.draw(applet, 0, 0, applet.getWidth(), applet.getHeight(), darkOverlay);

        float startY = (applet.getHeight() / 2f) - (helpText.length * 15);
        for (int i = 0; i < helpText.length; i++)
        {
            float textWidth = helpText[i].length() * 12;
            float centerX = (applet.getWidth() / 2f) - (textWidth / 2f);
            Text.draw(applet, helpText[i], centerX, startY + (i * 30), 24.f, Fonts.openSans, Tint.WHITE);
        }

        backButton.render(applet, 0, animationTime);
    }
}
