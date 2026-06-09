package assets;

import dev.pikostudios.muzzle.bridge.Sprite;
import dev.pikostudios.muzzle.bridge.SpriteBatch;
import org.newdawn.slick.Image;
import utils.helpers.FileReader;

import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public final class Images
{
	public final static class BatchedTexture
	{
		public final float id;
		
		private BatchedTexture(SpriteBatch batch, String textureID)
		{
			id = (float)Batches.lookupTextureID(batch, textureID);
		}
		
		public static BatchedTexture from(SpriteBatch batch, String textureID)
		{
			return new BatchedTexture(batch, textureID);
		}
	}
	
	public final static class Batches
	{
		public static SpriteBatch wallTextures;
		public static SpriteBatch actorTextures;

		private static Map<SpriteBatch, Map<String, Integer>> batchToLookup;
		
		private static Map<String, Integer> wallTextureIDLookup;
		private static Map<String, Integer> actorTextureIDLookup;
		
		private static Map<String, Integer> initIDLookups(Map<String, Integer> lookup, String[] paths)
		{
			for (int i = 0; i < paths.length; i++)
			{
				String path = Paths.get(paths[i]).getFileName().toString().replace(".png", "");
				lookup.put(path, i);
			}
			
			return lookup;
		}
		
		public static void init()
		{
			String[] wallTexturePaths = FileReader.getAllFilepathsWithExtension("assets/images/textures", ".png");
			String[] actorTexturesPaths = FileReader.getAllFilepathsWithExtension("assets/images/actors", ".png");
			
			wallTextures = SpriteBatch.load(wallTexturePaths);
			actorTextures = SpriteBatch.load(actorTexturesPaths);

			wallTextureIDLookup = initIDLookups(new HashMap<>(), wallTexturePaths);
			actorTextureIDLookup = initIDLookups(new HashMap<>(), actorTexturesPaths);
			
			batchToLookup = Map.of(
					wallTextures, wallTextureIDLookup,
					actorTextures, actorTextureIDLookup
			);
		}
		
		public static int lookupTextureID(SpriteBatch batch, String texture)
		{
			Map<String, Integer> lookup = batchToLookup.get(batch);
			return lookup.get(texture);
		}
		
		public static void unload()
		{
			wallTextures.unload();
			actorTextures.unload();
		}
	}
	
	public final static class Actors
	{
		public static BatchedTexture claire;
		public static BatchedTexture laura;
		public static BatchedTexture monster;
		public static BatchedTexture tom;
		public static BatchedTexture axe;
		public static BatchedTexture cabinet;
		public static BatchedTexture deadTree;
		public static BatchedTexture desk;
		public static BatchedTexture bed;
		public static BatchedTexture invisible;
		public static BatchedTexture visible;
		public static BatchedTexture corruptedTree;
		public static BatchedTexture corruptedRock;
		public static BatchedTexture log;
		public static BatchedTexture rock;
		public static BatchedTexture fireplace;
		public static BatchedTexture corruptedTreeRock;
		public static BatchedTexture litFireplace;

		public static void init()
		{
			claire = BatchedTexture.from(Batches.actorTextures, "grf_claire_full");
			laura = BatchedTexture.from(Batches.actorTextures, "grf_laura_full");
			monster = BatchedTexture.from(Batches.actorTextures, "grf_monster_full");
			tom = BatchedTexture.from(Batches.actorTextures, "grf_tom_full");
			axe = BatchedTexture.from(Batches.actorTextures, "grf_axe_full");
			cabinet = BatchedTexture.from(Batches.actorTextures, "grf_drawer_full");
			deadTree = BatchedTexture.from(Batches.actorTextures, "grf_tree_full");
			bed = BatchedTexture.from(Batches.actorTextures, "grf_bed_full");
			invisible = BatchedTexture.from(Batches.actorTextures, "grf_invisible");
			visible = BatchedTexture.from(Batches.actorTextures, "grf_benchmark");
			desk = BatchedTexture.from(Batches.actorTextures, "grf_desk");
			corruptedTree = BatchedTexture.from(Batches.actorTextures, "grf_corrupted_tree");
			corruptedRock = BatchedTexture.from(Batches.actorTextures, "grf_corrupted_rock");
			log = BatchedTexture.from(Batches.actorTextures, "grf_firewood");
			rock = BatchedTexture.from(Batches.actorTextures, "grf_rock");
			fireplace = BatchedTexture.from(Batches.actorTextures,"grf_fireplace");
			corruptedTreeRock = BatchedTexture.from(Batches.actorTextures, "grf_corrupted_combined_forest");
			litFireplace = BatchedTexture.from(Batches.actorTextures,"grf_fireplace_lit");

		}
	}
	
	public final static class Items
	{
		public static Sprite axe;
		public static Sprite lighter;
		public static Sprite battery;
		public static Sprite howToDisBook;
		public static Sprite monitor;
		public static Sprite workID;
		public static Sprite documents;
		public static Sprite chair;
		public static Sprite mre;
		public static Sprite firewood;
		
		public static void init()
		{
			axe = Sprite.load("assets/images/items/grf_axe.png");
			lighter = Sprite.load("assets/images/items/grf_lighter_large.png");
			battery = Sprite.load("assets/images/items/grf_battery_large.png");
			howToDisBook = Sprite.load("assets/images/items/grf_howtodisappear.png");
			monitor = Sprite.load("assets/images/items/grf_monitorframe.png");
			workID = Sprite.load("assets/images/items/grf_work_id.png");
			documents = Sprite.load("assets/images/items/grf_documents.png");
			chair = Sprite.load("assets/images/items/grf_chair.png");
			mre = Sprite.load("assets/images/items/grf_mre.png");
			firewood = Sprite.load("assets/images/actors/grf_firewood.png");
		}
		
		public static void unload()
		{
			Sprite.unload(axe);
			Sprite.unload(lighter);
			Sprite.unload(battery);
			Sprite.unload(howToDisBook);
			Sprite.unload(monitor);
			Sprite.unload(workID);
			Sprite.unload(documents);
			Sprite.unload(chair);
			Sprite.unload(mre);
		}
	}
	
	public final static class Tiles
	{
		public static Sprite testFloorTile;
		public static Sprite snow;
		public static Sprite abyss;
		
		public static void init()
		{
			testFloorTile = Sprite.load("assets/images/textures/grf_test_floor_tile.png");
			snow = Sprite.load("assets/images/textures/grf_snow.png");
			abyss = Sprite.load("assets/images/things/grf_abyss_tile.png");
		}
		
		public static void unload()
		{
			Sprite.unload(testFloorTile);
			Sprite.unload(snow);
			Sprite.unload(abyss);
		}
	}
	
	public final static class Environment
	{
		// We don't just want to use FileReader.getAll... because we need it in this specific order
		private static final String[] SKYBOX_IMAGES = 
		{
			"assets/images/environment/skybox/front.png",   // -X
			"assets/images/environment/skybox/back.png",    // +X
			"assets/images/environment/skybox/top.png",     // +Y
			"assets/images/environment/skybox/bottom.png",  // -Y
			"assets/images/environment/skybox/right.png",   // +Z
			"assets/images/environment/skybox/left.png",   // -Z
		};
		
		public static SpriteBatch skybox;
		
		public static void init()
		{
			skybox = SpriteBatch.load(SKYBOX_IMAGES);
		}
		
		public static void unload()
		{
			skybox.unload();
		}
	}

	public final static class Textures
	{
		public static BatchedTexture wood;
		public static BatchedTexture door;

		public static void init()
		{
			// TODO: Seperate textures by resolution
			wood = BatchedTexture.from(Batches.wallTextures, "grf_wood");
			door = BatchedTexture.from(Batches.wallTextures, "grf_door");
		}
	}

	public final static class Textbox
	{
		public static Sprite monsterTB;
		public static Sprite defaultTB;

		public static void init()
		{
			monsterTB = Sprite.load("assets/images/textboxes/grf_monsterTB.png");
			defaultTB = Sprite.load("assets/images/textboxes/grf_defaultTB.png");
		}

		public static void unload()
		{
			Sprite.unload(monsterTB);
			Sprite.unload(defaultTB);
		}
	}

	public final static class Face
	{
		public static Sprite tomFace;
		public static Sprite monsterFace;
		public static Sprite lauraFace;
		public static Sprite claireFace;

		public static void init()
		{
			tomFace = Sprite.load("assets/images/faces/grf_tom_face.png");
			monsterFace = Sprite.load("assets/images/faces/grf_monster_face.png");
			lauraFace = Sprite.load("assets/images/faces/grf_laura_face.png");
			claireFace = Sprite.load("assets/images/faces/grf_claire_face.png");
		}

		public static void unload()
		{
			Sprite.unload(tomFace);
			Sprite.unload(monsterFace);
			Sprite.unload(lauraFace);
			Sprite.unload(claireFace);
		}
	}


	public static void init()
	{
		Batches.init();
		Actors.init();
		Items.init();
		Tiles.init();
		Environment.init();
		Textures.init();
		Textbox.init();
		Face.init();
	}
	
	public static void unload()
	{
		Batches.unload();
		Items.unload();
		Tiles.unload();
		Environment.unload();
		Textbox.unload();
		Face.unload();
	}
}