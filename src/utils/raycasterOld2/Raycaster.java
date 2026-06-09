				package utils.raycasterOld2;
				
				import dev.pikostudios.muzzle.bridge.Applet;
				import dev.pikostudios.muzzle.bridge.Drawing;
				import dev.pikostudios.muzzle.bridge.Sprite;
				import dev.pikostudios.muzzle.bridge.Tint;
				import utils.Dimensions;
				import utils.math.Vector2;
				import utils.muzzle.Line;
				import org.newdawn.slick.*;
				
				import java.util.ArrayList;
				import java.util.Arrays;
				import java.util.List;
				import java.util.concurrent.ExecutionException;
				import java.util.concurrent.ExecutorService;
				import java.util.concurrent.Executors;
				import java.util.concurrent.Future;
				
				/**
				* "3D" Game Engine using slab-method intersection raycasting
				*/
				@SuppressWarnings("DuplicatedCode")
				public class Raycaster
				{
					private record RayHit(Face face, double distance, double angle, int line, Vector2 intersection) implements Comparable<RayHit>
					{
						@Override
						public int compareTo(RayHit o)
						{
							return Double.compare(this.distance, o.distance);
						}
					}
					
					private static final int LOGICAL_PROCESSORS = Runtime.getRuntime().availableProcessors();
					private static final ExecutorService threadPool = Executors.newFixedThreadPool(LOGICAL_PROCESSORS);
					private static final ArrayList<Face> faceBuffer = new ArrayList<>(); // TODO: make instance level
					private static final double EFFECTIVELY_ZERO = 1e-6;
					
					private final ArrayList<Prefab> prefabs;
					private final ArrayList<Billboard> billboards;
					private final Dimensions viewport;
					private final Dimensions halfViewport;
					private final Vector2 position;
					
					private double angle;
					private float fov;
					private int maxDistance;
					
					/**
					 * @param viewport Output viewport dimensions.
					 * @param position Starting camera position.
					 * @param angle Starting camera angle.
					 * @param fov Camera Field of View.
					 * @param maxDistance Max rendering distance.   
					 * */
					public Raycaster(Dimensions viewport, Vector2 position, double angle, float fov, int maxDistance)
					{
						this.prefabs = new ArrayList<>();
						this.billboards = new ArrayList<>();
						this.viewport = viewport;
						this.halfViewport = viewport.scale(0.5f);
						this.position = position.clone();
						this.angle = angle;
						this.fov = fov;
						this.maxDistance = maxDistance;
					}
				
					/**
					 * @return Current camera position.
					 */
					public Vector2 getPosition()
					{
						return this.position;
					}
				
					/**
					 * @return Current camera angle.
					 */
					public double getAngle()
					{
						return this.angle;
					}
				
					/**
					 * @return Current camera field of view.
					 */
					public float getFov()
					{
						return this.fov;
					}
				
					/**
					 * @return Current max rendering distance.
					 */
					public int getMaxDistance()
					{
						return this.maxDistance;
					}
				
					/**
					 * @return Output viewport dimensions.
					 */
					public Dimensions getViewportDimensions()
					{
						return this.viewport;
					}
				
					/**
					 * @param angle New camera angle.
					 */
					public void setAngle(double angle)
					{
						this.angle = angle;
					}
				
					/**
					 * @param fov New camera field of view.
					 */
					public void setFov(float fov)
					{
						this.fov = fov;
					}
				
					/**
					 * @param maxDistance New camera max rendering distance.
					 */
					public void setMaxDistance(int maxDistance)
					{
						this.maxDistance = maxDistance;
					}
				
					/**
					 * @param prefab Add a prefab to the game world.
					 * @see Prefab   
					 */
					public void addPrefab(Prefab prefab)
					{
						if (prefab != null)
						{
							if (prefab instanceof Billboard b)
							{
								this.billboards.add(b);
								return;
							}
							
							this.prefabs.add(prefab);
							faceBuffer.addAll(Arrays.asList(prefab.getModel()));
						}
					}
				
					/**
					 * Updates the game world
					 * 
					 * @param input Slick2D Input Object
					 * @param delta Delta Time in seconds
					 */
					public void update(Input input, float delta)
					{
						this.update(this.prefabs, input, delta);
						this.update(this.billboards, input, delta);
					}
				
					private void update(List<? extends Prefab> array, Input input, float delta)
					{
						for (int i = 0; i < array.size(); i++)
						{
							Prefab prefab = array.get(i);
				//			prefab.update(input, delta);
				
							if (prefab.getRemovalMarker())
							{
								array.remove(prefab);
								i--;
							}
						}
					}
				
					/**
					 * Renders the game world.
					 * @param applet Slick2d Graphics Object
					 * @return Amount of ray hits that occurred
					 * @throws SlickException
					 */
					public int render(Applet applet) throws SlickException
					{
						ArrayList<RayHit> hits;
						
						try
						{
							hits = this.performParallelRaycasting();
						}
						
						catch (ExecutionException | InterruptedException e)
						{
							throw new RuntimeException(e);
						}
						
						Drawing.clearScreen(Tint.WHITE);
						
						for (RayHit hit : hits)
						{
							this.drawRayHit(applet, hit);
						}
						
						for (Billboard billboard : this.billboards)
						{
				//			this.drawBillboard(g, billboard);
						}
						
						return hits.size();
					}
				
					private void drawBillboard(Graphics g, Billboard billboard)
					{
						Vector2 cameraToBillboard = Vector2.subtract(billboard.getPosition(), this.position);
						Vector2 cameraDirection = Vector2.trigonometric(Math.toRadians(this.angle));
						
						Vector2 billboardCameraSpacePosition = new Vector2(
								(cameraDirection.getX() * cameraToBillboard.getX()) + (cameraDirection.getY() * cameraToBillboard.getY()),
								(cameraDirection.getY() * cameraToBillboard.getY()) + (cameraDirection.getY() * cameraToBillboard.getX())
						);
						
						if (billboardCameraSpacePosition.getX() > EFFECTIVELY_ZERO && cameraToBillboard.magnitude() < maxDistance)
						{
							
							double spriteWidth = billboard.getImage().getWidth() / cameraToBillboard.magnitude();
							double spriteHeight = billboard.getImage().getHeight() / cameraToBillboard.magnitude();
							int minX = (int)((0.5d - (billboardCameraSpacePosition.getY() + (spriteWidth / 2d)) / fov) * this.viewport.getWidth());
							int maxX = (int)((0.5d - (billboardCameraSpacePosition.getY() - (spriteWidth / 2d)) / fov) * this.viewport.getWidth());
							
							for (int i = minX; i < maxX; i++)
							{
//								this.drawTexturedColumn(g, i, (i - minX) % billboard.getImage().getWidth(), (float)spriteHeight, cameraToBillboard.magnitude(), billboard.getImage());
							}
						}
					}
					
					private void drawRayHit(Applet applet, RayHit hit)
					{
						if ((hit.face.tint() != null && hit.face.tint().getAlpha() == 0) || hit.distance > this.maxDistance)
						{
							return;
						}
						
						int wallHeight = (int)(this.halfViewport.getHeight() / hit.distance);
						
						if (hit.face.sprite() != null)
						{
							int textureX = ((int) Math.abs((hit.intersection.getX() + hit.intersection.getY()) * hit.face.sprite().getWidth()) + (hit.face.sprite().getWidth() / 2)) % hit.face.sprite().getWidth();
							this.drawTexturedColumn(applet, hit.line, textureX, wallHeight, hit.distance, hit.face.sprite());
							return;					
						}
						
						assert hit.face.tint() != null;
						
						Tint tint = hit.face.tint().darker((float)(hit.distance / this.maxDistance));
						Line.draw(applet, hit.line, this.halfViewport.getHeight() + wallHeight, this.halfViewport.getHeight() - wallHeight, tint);
					}
				
					private void drawTexturedColumn(Applet applet, int line, int textureX, float wallHeight, double distance, Sprite sprite)
					{
						float y = this.halfViewport.getHeight() - wallHeight;
						float pixelHeight = (wallHeight * 2) / sprite.getHeight();
						
						for (int i = 0; i < sprite.getHeight(); i++)
						{
//							Color color = sprite.getColor(textureX, i).darker((float)(distance / this.maxDistance));
							
//							if (color.a != 0.0f)
//							{
//								g.setColor(color);
//								g.drawLine(line, y, line, y - pixelHeight - 0.5f);
//							}
							
							y += pixelHeight;
						}
					}
					
					private ArrayList<RayHit> performParallelRaycasting() throws ExecutionException, InterruptedException
					{
						ArrayList<RayHit> rayHits = new ArrayList<>();
						Future<List<RayHit>>[] futures = new Future[LOGICAL_PROCESSORS];
						
						int chunkSize = (int)(this.viewport.getWidth() / LOGICAL_PROCESSORS);
						int remainder = (int)(this.viewport.getWidth() % LOGICAL_PROCESSORS);
						
						for (int i = 0; i < LOGICAL_PROCESSORS; i++)
						{
							int start = i * chunkSize;
							int end = (i + 1) * chunkSize +
									(i == LOGICAL_PROCESSORS - 1 ? remainder : 0);
							
							futures[i] = threadPool.submit(() -> this.raycast(faceBuffer, start, end));
						}
						
						for (Future<List<RayHit>> future : futures)
						{
							List<RayHit> hits = future.get();
							rayHits.addAll(hits);
						}
						
						return rayHits;
					}
					
					private List<RayHit> raycast(List<Face> faces, int start, int end)
					{
						ArrayList<RayHit> hits = new ArrayList<>();
						
						Vector2 origin = this.position;
						
						for (int i = start; i < end; i++)
						{
							double rayAngle = this.angle - (this.fov / 2) + ((double)i / this.viewport.getWidth() * this.fov);
							Vector2 rayDirection = Vector2.trigonometric(Math.toRadians(rayAngle));
							
							Face hit = null;
							Vector2 intersection = Vector2.zero();
							double distance = Double.POSITIVE_INFINITY;
							
							for (Face face : faces)
							{
								Vector2 parentWorldPosition = face.parent().getPosition();
								
								double halfW = face.orientation() == Face.Orientation.HORIZONTAL ? face.size() / 2 : 0;
								double halfH = face.orientation() == Face.Orientation.VERTICAL ? face.size() / 2 : 0;
								
								double worldX = face.position().getX() + parentWorldPosition.getX();
								double worldY = face.position().getY() + parentWorldPosition.getY();
								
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
									
									if (ady <= EFFECTIVELY_ZERO && origin.getY() >= bMin.getY() && origin.getY() <= bMax.getY() && tNearX >= 0 && tNearX < distance)
									{
										hit = face;
										intersection.set(origin.getX() + tNearX * rayDirection.getX(), origin.getY());
										distance = tNearX;
										
										continue;
									}
				
									double tY1 = (bMin.getY() - origin.getY()) / rayDirection.getY();
									double tY2 = (bMax.getY() - origin.getY()) / rayDirection.getY();
									double tNearY = Math.min(tY1, tY2);
									double tFarY = Math.max(tY1, tY2);
									
									double tNear = Math.max(tNearX, tNearY);
									double tFar = Math.min(tFarX, tFarY);
									
									double intersectionDistance = tNear > 0 ? tNear : tFar;
									
									if (tFar >= 0 && tNear <= tFar && intersectionDistance < distance)
									{
										hit = face;
										intersection.set(origin.getX() + tNear * rayDirection.getX(), origin.getY() + tNear * rayDirection.getY());
										distance = intersectionDistance;
										
										continue;
									}
								}
								
								else if (ady > EFFECTIVELY_ZERO)
								{
									double tY1 = (bMin.getY() - origin.getY()) / rayDirection.getY();
									double tY2 = (bMax.getY() - origin.getY()) / rayDirection.getY();
									double tNearY = Math.min(tY1, tY2);
									
									if (origin.getX() >= bMin.getX() && origin.getX() <= bMax.getX() && tNearY >= 0 && tNearY < distance)
									{
										hit = face;
										intersection.set(origin.getX(), origin.getY() + tNearY * rayDirection.getY());
										distance = tNearY;
									}
								}
							}
				
							if (hit != null)
							{
								hits.add(new RayHit(hit, distance, rayAngle, i, intersection));
							}
						}
				
						return hits;
					}
				}