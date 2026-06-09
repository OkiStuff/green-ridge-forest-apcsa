package assets;

import org.newdawn.slick.SlickException;
import org.newdawn.slick.Sound;

public final class Sounds
{
	public static Sound migraine;
	public static Sound abyssAmbience;
	public static Sound birdAmbience;
	public static Sound fireplace;
	public static Sound claireFlavor;
	public static Sound forestStep;
	public static Sound gameFlavor;
	public static Sound jumpscare;
	public static Sound lauraFlavor;
	public static Sound lighterSF;
	public static Sound monsterFlavor;
	public static Sound monsterSighting;
	public static Sound narrationFlavor;
	public static Sound enterSound;
	public static Sound windAmbience;
	//ui
	public static Sound backUI;
	public static Sound enterUI;
	public static Sound selectUI;
	
	public static void init()
	{
		try
		{
			// Load Sounds here
			migraine = new Sound("assets/sounds/sfx/grf_migraine.wav");
			abyssAmbience = new Sound ("assets/sounds/sfx/grf_abyss_ambience.wav");
			birdAmbience = new Sound ("assets/sounds/sfx/grf_bird_ambience.wav");
			fireplace = new Sound ("assets/sounds/sfx/grf_cabin_fireplace.wav");
			claireFlavor = new Sound ("assets/sounds/sfx/grf_claire_flavor.wav");
			forestStep = new Sound ("assets/sounds/sfx/grf_foreststep_sound.wav");
			gameFlavor = new Sound ("assets/sounds/sfx/grf_game_flavor.wav");
			jumpscare = new Sound ("assets/sounds/sfx/grf_jumpscare_sound.wav");
			lauraFlavor = new Sound ("assets/sounds/sfx/grf_laura_flavor.wav");
			lighterSF = new Sound ("assets/sounds/sfx/grf_lighter_sf.wav");
			monsterFlavor = new Sound ("assets/sounds/sfx/grf_monster_flavor.wav");
			monsterSighting = new Sound ("assets/sounds/sfx/grf_monster_sighting.wav");
			narrationFlavor = new Sound ("assets/sounds/sfx/grf_narration_flavor.wav");
			enterSound = new Sound ("assets/sounds/sfx/grf_entersound.wav");
			windAmbience = new Sound ("assets/sounds/sfx/grf_windambience.wav");
			//ui
			backUI = new Sound ("assets/sounds/sfx/textbox/grf_back_ui_sf.wav");
			enterUI = new Sound ("assets/sounds/sfx/textbox/grf_enter_ui_sf.wav");
			selectUI = new Sound ("assets/sounds/sfx/textbox/grf_select_ui_sf.wav");
		}
		
		catch (SlickException e)
		{
			throw new RuntimeException(e);
		}
	}
}