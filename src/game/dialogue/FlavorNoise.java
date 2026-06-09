package game.dialogue;
import org.newdawn.slick.SlickException;
import org.newdawn.slick.Sound;

public class FlavorNoise
{
    public static Sound game;
    public static Sound narration;
    public static Sound monster;
    public static Sound laura;
    public static Sound claire;
    public static Sound tom;

    public static void loadSound()
    {
        try
        {
            game = new Sound("assets/sounds/sfx/grf_game_flavor.wav");
            narration = new Sound("assets/sounds/sfx/grf_narration_flavor.wav");
            monster = new Sound("assets/sounds/sfx/grf_monster_flavor.wav");
            laura = new Sound("assets/sounds/sfx/grf_laura_flavor.wav");
            claire = new Sound("assets/sounds/sfx/grf_claire_flavor.wav");
            tom = new Sound("assets/sounds/sfx/grf_tom_flavor.wav");
        }
        catch(SlickException e)
        {
            e.printStackTrace();
        }

    }
}
