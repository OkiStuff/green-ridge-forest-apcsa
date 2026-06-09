package game;

import dev.pikostudios.muzzle.bridge.Tint;
import engine.world.Face;
import utils.math.Vector2;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.Raster;
import java.io.File;
import java.io.IOException;
import java.util.*;

public class ForestGenerator
{
	private static final float TREE_NOISE_THRESHOLD = 0.5f;
	
	private ForestGenerator()
	{
	}
	
	public static List<Vector2> generate(String noiseImageFilepath) throws IOException
	{
		BufferedImage noiseImage = ImageIO.read(new File(noiseImageFilepath));
		Raster noiseRaster = noiseImage.getData();
		int[] noiseData = noiseRaster.getPixels(0, 0, noiseImage.getWidth(), noiseImage.getHeight(), (int[])null);
		
		List<Vector2> trees = new ArrayList<>();
		
		for (int i = 0; i < noiseData.length; i += noiseRaster.getNumBands())
		{
			float noise = noiseData[i] / 255f;
			
			if (noise > TREE_NOISE_THRESHOLD)
			{
				int index = i / noiseRaster.getNumBands();
				//noinspection IntegerDivisionInFloatingPointContext
				Vector2 pos = new Vector2((index % noiseImage.getWidth()) - (noiseImage.getWidth() / 2), (index / noiseImage.getWidth()) - (noiseImage.getHeight() / 2));
				
				trees.add(pos);
			}
		}
		
		return trees.stream()
				.filter((v) -> v.distance(Vector2.zero()) > 16f)
				.toList();
	}

	public static List<Vector2> generateFromMap(String mapImageFilepath) throws IOException
	{
		BufferedImage mapImage = ImageIO.read(new File(mapImageFilepath));
		Raster mapRaster = mapImage.getData();
		int[] mapData = mapRaster.getPixels(0, 0, mapImage.getWidth(), mapImage.getHeight(), (int[])null);

		List<Vector2> trees = new ArrayList<>();

		for (int i = 0; i < mapData.length; i += mapRaster.getNumBands())
		{
			float pixel = mapData[i] / 255f;

			if (pixel < 0.2f)
			{
				int index = i / mapRaster.getNumBands();
				//noinspection IntegerDivisionInFloatingPointContext
				Vector2 pos = new Vector2((index % mapImage.getWidth()) - (mapImage.getWidth() / 2), (index / mapImage.getWidth()) - (mapImage.getHeight() / 2));

				trees.add(pos);
			}
		}

		return trees;
	}
	
	public static List<Face> generateCollisionFromMap(String collisionImageFilepath) throws IOException
	{
		BufferedImage collisionImage = ImageIO.read(new File(collisionImageFilepath));
		Raster collisionRaster = collisionImage.getData();
		int[] collisionData = collisionRaster.getPixels(0, 0, collisionImage.getWidth(), collisionImage.getHeight(), (int[])null);

		List<Vector2> corners = new ArrayList<>();

		for (int i = 0; i < collisionData.length; i += collisionRaster.getNumBands())
		{
			int red = collisionData[i];

			if (red == 251)
			{
				int index = i / collisionRaster.getNumBands();
				//noinspection IntegerDivisionInFloatingPointContext
				Vector2 pos = new Vector2((index % collisionImage.getWidth()) - (collisionImage.getWidth() / 2), (index / collisionImage.getWidth()) - (collisionImage.getHeight() / 2));
				corners.add(pos);
			}
		}

		Map<Vector2, Set<Vector2>> cornerPairings = new HashMap<>();
		
		for (Vector2 corner : corners)
		{
			int x = (int)corner.getX() + (collisionRaster.getWidth() / 2);
			int y = (int)corner.getY() + (collisionRaster.getHeight() / 2);
			
			// Check Neighbors
			if (y - 1 >= 0 && getPixelAtCoordinate(x, y - 1, collisionRaster) == 0)
			{
				for (int y2 = y - 1; y2 >= 0; y2--)
				{
					if (isPixelCorner(corner, x, y2, collisionRaster, cornerPairings))
					{
						break;
					}
				}
			}

			if (y + 1 < collisionRaster.getHeight() && getPixelAtCoordinate(x, y + 1, collisionRaster) == 0)
			{
				for (int y2 = y + 1; y2 < collisionRaster.getHeight(); y2++)
				{
					if (isPixelCorner(corner, x, y2, collisionRaster, cornerPairings))
					{
						break;
					}
				}
			}
			
			if (x - 1 >= 0 && getPixelAtCoordinate(x - 1, y, collisionRaster) == 0)
			{
				for (int x2 = x - 1; x2 >= 0; x2--)
				{
					if (isPixelCorner(corner, x2, y, collisionRaster, cornerPairings))
					{
						break;
					}
				}
			}
			
			if (x + 1 < collisionRaster.getWidth() && getPixelAtCoordinate(x + 1, y, collisionRaster) == 0)
			{
				for (int x2 = x + 1; x2 < collisionRaster.getWidth(); x2++)
				{
					if (isPixelCorner(corner, x2, y, collisionRaster, cornerPairings))
					{
						break;
					}
				}
			}
		}
		
		List<Face> faces = new ArrayList<>();

		for (Map.Entry<Vector2, Set<Vector2>> corner : cornerPairings.entrySet())
		{
			Vector2 pos = corner.getKey();
			
			for (Vector2 pair : corner.getValue())
			{
				Vector2 midpoint = new Vector2(pos.getX() + pair.getX(), pos.getY() + pair.getY());
				midpoint.scale(0.5);
				
				Face.Orientation orientation = pair.getX() != pos.getX() ? Face.Orientation.HORIZONTAL : Face.Orientation.VERTICAL;
				faces.add(new Face(midpoint, (float)pair.distance(pos), orientation, null, null));
			}
		}
		
		return faces;
	}

	private static boolean isPixelCorner(Vector2 corner, int x, int y2, Raster collisionRaster, Map<Vector2, Set<Vector2>> cornerPairings)
	{
		if (getPixelAtCoordinate(x, y2, collisionRaster) != 251)
		{
			return false;
		}
		
		Set<Vector2> pairings = cornerPairings.putIfAbsent(corner, new HashSet<>());

		if (pairings == null)
		{
			pairings = cornerPairings.get(corner);
		}

		//noinspection IntegerDivisionInFloatingPointContext
		pairings.add(new Vector2(x - (collisionRaster.getWidth() / 2), y2 - (collisionRaster.getHeight() / 2)));
		return true;
	}

	private static void addPairing(Vector2 corner, Map<Vector2, Set<Vector2>> cornerPairings, int x, int y2)
	{
		
	}

	// i wish java had macros (or at least allow me to aggressively inline por favor)
	private static int getPixelAtCoordinate(int x, int y, Raster raster)
	{
		return raster.getPixel(x, y, (int[])null)[0];
	}
}