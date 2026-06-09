package ui;

import assets.Fonts;
import dev.pikostudios.muzzle.bridge.*;

public class CreditsScreen extends MenuScreen
{
    private String[] creditsText;

    public CreditsScreen(Applet applet)
    {
        super(applet);
        this.creditsText = new String[] {
                "CREDITS",
                "",
                "Greenridge Forest, by:",
                "N.A.V.I. (Ivan spelled backwards, New Age Visionaries of Ivan), formerly S.S. Ivan (Societa Sportiva Ivan)",
                "",
                "Engine:",
                "Muzzle by Piko Studios, 3D Raycaster Engine written entirely by Frankie A (the G.O.A.T., he carried us)",
                "",
                "Music & Sound:",
                "Slick2D Sound & Music, Andrew Z (Sound Files & Code)",
                "",
                "Art (Drawing of all images):",
                "Andrew Z and Ivan Z",
                "",
                "Dialogue System and UI:",
                "Andrew Z (Framework, UI), Frankie A (Muzzle Conversion), Ivan Z (JSON Reworks, Muzzle Conversion)",
                "",
                "Mapping:",
                "Frankie A (World, Skybox), Ivan Z (World, Puzzles)",
                "",
                "Plot, Script, Lore, Design:",
                "Andrew Z (Plot, Script, Lore, Design), Frankie A and Ivan Z (Design)",
                "",
                "Special Thanks:",
                "Kevin J, Mr. M - assistance with [redacted] and other things so we could get started on the game faster",
        };
    }

    @Override
    public void render(Applet applet, float animationTime)
    {
        Tint darkOverlay = new Tint(0, 0, 0, 180);
        Rectangle.draw(applet, 0, 0, applet.getWidth(), applet.getHeight(), darkOverlay);

        float startY = (applet.getHeight() / 2f) - (creditsText.length * 15);
        for (int i = 0; i < creditsText.length; i++)
        {
            float textWidth = creditsText[i].length() * 12;
            float centerX = (applet.getWidth() / 2f) - (textWidth / 2f);
            Text.draw(applet, creditsText[i], centerX, startY + (i * 30), 24.f, Fonts.openSans, Tint.WHITE);
        }

        backButton.render(applet, 0, animationTime);
    }
}
