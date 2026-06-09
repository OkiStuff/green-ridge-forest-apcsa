package utils.raycasterOld;

import utils.Dimensions;
import utils.math.Vector2;
import utils.math.Vector3;
import utils.raycasterOld.objects.Billboard;
import utils.raycasterOld.objects.DynamicObject3D;
import utils.raycasterOld.objects.Object3D;
import utils.raycasterOld.objects.World;
import org.newdawn.slick.Color;
import org.newdawn.slick.Graphics;
import org.newdawn.slick.Image;
import org.newdawn.slick.SlickException;
import utils.helpers.collections.Pair;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Raycaster
{
	private record RayHit(Face face, double distance, double angle, int line, double intersectionX, double intersectionY) implements Comparable<RayHit>
	{
		@Override
		public int compareTo(RayHit o)
		{
			return Double.compare(this.distance, o.distance);
		}
	}
	
	private static final int LOGICAL_PROCESSORS = Runtime.getRuntime().availableProcessors();
	private static final int Y_SCALAR = 100;
	private static final double EFFECTIVELY_ZERO = 1e-6;

	private static final ExecutorService threadPool = Executors.newFixedThreadPool(LOGICAL_PROCESSORS);
	private static final ArrayList<Face> facesBuffer = new ArrayList<>();
	
	private final World world;
	private final Dimensions viewport;
	private final Dimensions halfViewport;
	
	private Vector3 position;
	private double angle;
	private float fov;
	private int maxDistance;
	
	public Raycaster(World world, Dimensions viewport, Vector3 position, int maxDistance, float fov, float angle)
	{
		this.world = world;
		this.fov = fov;
		this.viewport = viewport;
		this.halfViewport = new Dimensions(viewport.getWidth() / 2, viewport.getHeight() / 2);
		this.maxDistance = maxDistance;
		this.position = position.clone();
		this.angle = angle;
	}

	public int render(Graphics g) throws IllegalStateException, SlickException
	{
		final ArrayList<RayHit> staticRayHits;
		final ArrayList<RayHit> dynamicRayHits;

		for (Object3D object : this.world.getChildren())
		{
			if (object instanceof Billboard)
			{
				continue;
			}
			
			object.validateMesh();
			object.flattenMeshInto(facesBuffer);
		}

		try
		{
			Pair<ArrayList<RayHit>, ArrayList<RayHit>> rayHits = this.performParallelRaycasting(Collections.unmodifiableList(facesBuffer));
			staticRayHits = rayHits.getFirst();
			dynamicRayHits = rayHits.getSecond();
		}

		catch (ExecutionException | InterruptedException e)
		{
			throw new RuntimeException(e);
		}

		g.setBackground(Color.gray);
		
		for (RayHit hit : staticRayHits)
		{
			drawRayHit(g, hit);
		}
		
		for (RayHit hit : dynamicRayHits)
		{
			drawBillboard(g, hit.face());
			break;
		}
		
		facesBuffer.clear();
		return staticRayHits.size() + dynamicRayHits.size();
	}	

	public Vector3 getPosition()
	{
		return this.position;
	}

	public double getAngle()
	{
		return this.angle;
	}

	public int getMaxDistance()
	{
		return this.maxDistance;		
	}
	
	public float getFov()
	{
		return this.fov;
	}

	public void setPosition(double x, double y, double z)
	{
		this.position.set(x, y, z);
	}
	
	public void setAngle(double angle)
	{
		this.angle = angle;
	}

	public void setMaxDistance(int max)
	{
		this.maxDistance = max;
	}
	
	public void setFov(float fov)
	{
		this.fov = fov;
	}
	
	private Vector2 applyRotation(double x, double y, double angle)
	{
		// Matrix Multiplication on Vector:
		// v = vx[m00, m10] + vy[m01, m11]
		// v = [m00vx + m01vy, m10vx + m11vy]
		
		// Rotation Matrix:
		// [ cos(a) -sin(a) ]
		// [ sin(a)  cos(a) ]
		
		double radians = Math.toRadians(angle);
		
		double cos = Math.cos(radians);
		double sin = Math.sin(radians);
		return new Vector2((cos * x) + (-sin * y), (sin * x) + (cos * y));
	}
	
	private Pair<List<RayHit>, List<RayHit>> raycast(List<Face> faces, int start, int end)
	{
		ArrayList<RayHit> staticHits = new ArrayList<>();
		ArrayList<RayHit> dynamicHits = new ArrayList<>();
		
		Vector3 origin = this.position;
		Vector2 rayDirection = Vector2.zero();
		
		for (int i = start; i < end; i++)
		{
			double rayAngle = this.angle - (this.fov / 2) + ((double)i / this.viewport.getWidth() * this.fov);
			rayDirection.set(Math.cos(Math.toRadians(rayAngle)), Math.sin(Math.toRadians(rayAngle)));

			Face hit = null;
			double distance = Double.POSITIVE_INFINITY;
			double intersectionX = 0;
			double intersectionY = 0;

			for (Face face : faces)
			{
				Vector3 parentWorldPosition = face.parent().getPosition();

				double halfW = face.length() / 2; // Not a mistake
				double halfH = face.width() / 2; // Not a mistake
				double worldX = face.x() + parentWorldPosition.getX();
				double worldY = face.y() + parentWorldPosition.getZ(); // Z is depth, which is what we want here. Y is only used for rendering
				
				double adx = Math.abs(rayDirection.getX());
				double ady = Math.abs(rayDirection.getY());

				Vector2 bMin = new Vector2(worldX - halfW, worldY - halfH);
				Vector2 bMax = new Vector2(worldX + halfW, worldY + halfH);
				
				if (adx > EFFECTIVELY_ZERO)
				{
					double tX1 = (bMin.getX() - origin.getX()) / rayDirection.getX();
					double tX2 = (bMax.getX() - origin.getX()) / rayDirection.getX();
					double tNearX = Math.min(tX1, tX2);
					double tFarX = Math.max(tX1, tX2);
					
					if (ady <= EFFECTIVELY_ZERO && origin.getZ() >= bMin.getY() && origin.getZ() <= bMax.getY() && tNearX >= 0 && tNearX < distance)
					{
						// Ray is vertical and intersects the bounding box
						double _intersectionX = origin.getX() + tNearX * rayDirection.getX();
						double _intersectionY = origin.getZ();
						
						if (face.parent() instanceof DynamicObject3D)
						{
							dynamicHits.add(new RayHit(face, tNearX, rayAngle, i, _intersectionX, _intersectionY));
							continue;
						}
						
						distance = tNearX;
						intersectionX = _intersectionX;
						intersectionY = _intersectionY;
						hit = face;
						
						continue;
					}

					double tY1 = (bMin.getY() - origin.getZ()) / rayDirection.getY();
					double tY2 = (bMax.getY() - origin.getZ()) / rayDirection.getY();
					double tNearY = Math.min(tY1, tY2);
					double tFarY = Math.max(tY1, tY2);
					
					double tNear = Math.max(tNearX, tNearY);
					double tFar = Math.min(tFarX, tFarY);
					
					double intersectionDistance = tNear > 0 ? tNear : tFar;
					
					if (tFar >= 0 && tNear <= tFar && intersectionDistance < distance)
					{
						double _intersectionX = origin.getX() + tNear * rayDirection.getX();
						double _intersectionY = (origin.getZ() + tNear * rayDirection.getY());
						
						if (face.parent() instanceof DynamicObject3D)
						{
							dynamicHits.add(new RayHit(face, intersectionDistance, rayAngle, i, _intersectionX, _intersectionY));
							continue;
						}
						
						distance = intersectionDistance;
						intersectionX = _intersectionX;
						intersectionY = _intersectionY;
						hit = face;
					}
				}
				
				else if (ady > EFFECTIVELY_ZERO)
				{
					// Ray is horizontal
					double tY1 = (bMin.getY() - origin.getZ()) / rayDirection.getY();
					double tY2 = (bMax.getY() - origin.getZ()) / rayDirection.getY();
					double tNearY = Math.min(tY1, tY2);
					
					if (origin.getX() >= bMin.getX() && origin.getX() <= bMax.getX() && tNearY >= 0 && tNearY < distance)
					{
						double _intersectionX = origin.getX();
						double _intersectionY = (origin.getZ() + tNearY * rayDirection.getY());

						if (face.parent() instanceof DynamicObject3D)
						{
							dynamicHits.add(new RayHit(face, tNearY, rayAngle, i, _intersectionX, _intersectionY));
							continue;
						}
						
						distance = tNearY;
						intersectionX = _intersectionX;
						intersectionY = _intersectionY;
						hit = face;
					}
				}
 			}

			if (hit != null)
			{
				staticHits.add(new RayHit(hit, distance, rayAngle, i, intersectionX, intersectionY));
			}
		}

		Collections.sort(dynamicHits);
		return new Pair<>(staticHits, dynamicHits);
	}

	private Pair<ArrayList<RayHit>, ArrayList<RayHit>> performParallelRaycasting(List<Face> faces) throws ExecutionException, InterruptedException
	{
		Future<Pair<List<RayHit>, List<RayHit>>>[] futures = new Future[LOGICAL_PROCESSORS];
		ArrayList<RayHit> staticHits = new ArrayList<>();
		ArrayList<RayHit> dynamicHits = new ArrayList<>();
		
		int chunkSize = (int)(this.viewport.getWidth() / LOGICAL_PROCESSORS);
		int remainder = (int)(this.viewport.getWidth() % LOGICAL_PROCESSORS);
		
		for (int i = 0; i < LOGICAL_PROCESSORS; i++)
		{
			int start = i * chunkSize;
			int end = (i + 1) * chunkSize;
			
			if (i == LOGICAL_PROCESSORS - 1)
			{
				end += remainder;
			}
			
			final int fEnd = end;
			futures[i] = threadPool.submit(() -> this.raycast(faces, start, fEnd));
		}

		for (Future<Pair<List<RayHit>, List<RayHit>>> future : futures)
		{
			Pair<List<RayHit>, List<RayHit>> hits = future.get();
			staticHits.addAll(hits.getFirst());
			dynamicHits.addAll(hits.getSecond());
		}
		
		return new Pair<>(staticHits, dynamicHits);
	}
	

	private void drawBillboard(Graphics g, Face billboard)
	{
		Vector2 direction = Vector2.trigonometric(this.angle);
		Vector2 cameraPlane = new Vector2(
				-direction.getY() * Math.tan(this.fov * Math.PI / 360.0),
				direction.getX() * Math.tan(this.fov * Math.PI / 360.0)
		);
		
		// Translate sprite coordinates into camera space
		double spriteX = billboard.x() - this.position.getX();
		double spriteY = billboard.y() - this.position.getY();
		
		double inverseDeterminate = 1.0 / ((cameraPlane.getX() * direction.getY()) - (direction.getX() * cameraPlane.getY()));
		
		double transformX = inverseDeterminate * ((direction.getY() * spriteX) - (direction.getX() * spriteY));
		double transformY = inverseDeterminate * ((-cameraPlane.getY() * spriteX) + (cameraPlane.getX() * spriteY));
		
		if (transformY <= EFFECTIVELY_ZERO)
		{
			// Behind camera
			return;
		}
		
		int screenX = (int)((this.viewport.getWidth() / 2) * (1 + transformX / transformY));
		
		int spriteSize = Math.abs((int)(this.viewport.getHeight() / transformY));
		
		int startX = screenX - (spriteSize / 2);
		int startY = (int)((this.viewport.getHeight() / 2)) - (spriteSize / 2);
		
		if (startX + spriteSize < 0 || startX >= this.viewport.getWidth() || startY + spriteSize < 0 || startY >= this.viewport.getHeight())
		{
			// Sprite not on screen
			return;
		}
		
		
	}

	private void drawRayHit(Graphics g, RayHit hit)
	{
		if ((hit.face.color() != null && hit.face.color().a == 0) || hit.distance > this.maxDistance)
		{
			return;
		}

		int wallHeight = (int)(this.halfViewport.getHeight() / hit.distance);

		if (hit.face.image() != null)
		{
			int textureX = ((int)Math.abs((hit.intersectionX + hit.intersectionY) * hit.face.image().getWidth()) + (hit.face.image().getWidth() / 2)) % hit.face.image().getWidth();
			this.drawTexturedColumn(g, hit.line, textureX, wallHeight, hit.distance, hit.face.image());
			return;
		}

		assert hit.face.color() != null;

		Color tint = hit.face.color().darker((float)(hit.distance / this.maxDistance));
		g.setColor(tint);
		g.drawLine(hit.line, this.halfViewport.getHeight() + wallHeight + (float)this.position.getY(), hit.line, this.halfViewport.getHeight() - wallHeight + (float)this.position.getY());
	}
	
	private void drawTexturedColumn(Graphics g, int line, int textureX, int wallHeight, double distance, Image image)
	{
		float y = this.halfViewport.getHeight() - wallHeight + (float)this.position.getY();
		float pixelHeight = (float)(wallHeight * 2) / image.getHeight();
		
		for (int i = 0; i < image.getHeight(); i++)
		{
			Color color = image.getColor(textureX, i).darker((float)(distance / this.maxDistance));
			
			if (color.a != 0.0f)
			{
				g.setColor(color);
				g.drawLine(line, y, line, y - pixelHeight - 0.5f);
			}
			
			y += pixelHeight;
		}
	}
}