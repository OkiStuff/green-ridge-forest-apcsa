package assets;

import org.newdawn.slick.Music;
import org.newdawn.slick.SlickException;

public final class Musics
{
	public static Music darkmusic;
	public static Music forestMusic;
	public static Music lurking;
	public static Music sampleMusic;
	public static Music titleScreenMusic;
	public static Music whiteAbyssMusic;
	
	public static void init()
	{
		try
		{
			//load music here
			darkmusic = new Music("assets/sounds/music/grf_darkmusic.wav");
			forestMusic = new Music("assets/sounds/music/grf_forest_music.wav");
			lurking = new Music("assets/sounds/music/grf_lurking.wav");
			sampleMusic = new Music("assets/sounds/music/grf_samplemusic1.wav");
			titleScreenMusic = new Music("assets/sounds/music/grf_title_screen_music.wav");
			whiteAbyssMusic = new Music("assets/sounds/music/grf_whiteabyss_music.wav");
		}
		
		catch (SlickException e)
		{
			throw new RuntimeException(e);
		}
	}
}
