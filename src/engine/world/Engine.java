package engine.world;

import assets.Images;
import assets.Shaders;
import dev.pikostudios.muzzle.bridge.*;
import org.lwjgl.Sys;
import utils.math.Vector2;

import java.util.List;

public class Engine
{
	private static final Tint SKY_TINT = new Tint(6, 8, 22, 255);
	private static final Tint FLOOR_TINT = new Tint(186, 198, 197, 255);
	
	private static final String CAMERA_POSITION_UNIFORM = "uCameraPosition";
	private static final String CAMERA_ANGLE_UNIFORM = "uCameraAngle";
	private static final String CAMERA_FOV_UNIFORM = "uCameraFov";
	private static final String CAMERA_MAX_DISTANCE_UNIFORM = "uCameraMaxDistance";
	private static final String SKY_COLOR_UNIFORM = "uSkyColor";
	private static final String FLOOR_COLOR_UNIFORM = "uFloorColor";

	private static final int FACE_BUFFER_INDEX = 3;
	
	private static final byte FACE_TEXTURES_TEXTURE_UNIT = 2;
	private static final byte ACTORS_TEXTURES_TEXTURE_UNIT = 4;
	private static final byte FLOOR_TILE_TEXTURE_UNIT = 5;
	private static final byte SKYBOX_TEXTURE_UNIT = 6;
	
	private static ShaderBuffer faceBuffer;
	private static Shader billboardShader;
	private static Shader floorShader;
	private static Shader skyboxShader;
	
	private static float fov;
	private static int maxDistance;
	private static Vector2 cameraPosition;
	
	private Engine()
	{
	}
	
	public static void init(float fov, int maxDistance)
	{
		if (faceBuffer != null)
		{
			throw new IllegalStateException("Raycaster can only be initialized once");
		}
		
		faceBuffer = ShaderBuffer.createEmpty(FACE_BUFFER_INDEX);
		
		Engine.fov = fov;
		Engine.maxDistance = maxDistance;
		
		cameraPosition = Vector2.zero();
		
		Shaders.raycaster.uploadUniform(CAMERA_POSITION_UNIFORM, 0, 0);
		Shaders.raycaster.uploadUniform(CAMERA_ANGLE_UNIFORM, 0f);
		Shaders.raycaster.uploadUniform(CAMERA_FOV_UNIFORM, fov);			
		Shaders.raycaster.uploadUniform(CAMERA_MAX_DISTANCE_UNIFORM, maxDistance);
		Shaders.raycaster.uploadUniform(SKY_COLOR_UNIFORM, SKY_TINT.getRed() / 255f, SKY_TINT.getGreen() / 255f, SKY_TINT.getBlue() / 255f, SKY_TINT.getAlpha() / 255f);
		Shaders.raycaster.uploadUniform(FLOOR_COLOR_UNIFORM, FLOOR_TINT.getRed() / 255f, FLOOR_TINT.getGreen() / 255f, FLOOR_TINT.getBlue() / 255f, FLOOR_TINT.getAlpha() / 255f);
		
		billboardShader = Shaders.billboardPipeline.getPipeline().getShader();
		billboardShader.uploadUniform(CAMERA_POSITION_UNIFORM, 0, 0);
		billboardShader.uploadUniform(CAMERA_FOV_UNIFORM, fov);
		billboardShader.uploadUniform(CAMERA_ANGLE_UNIFORM, 0f);
		billboardShader.uploadUniform("uScreenResolution", 1280, 720);
		
		floorShader = Shaders.floorPipeline.getShader();
		floorShader.uploadUniform(CAMERA_POSITION_UNIFORM, 0, 0);
		floorShader.uploadUniform(CAMERA_FOV_UNIFORM, fov);
		floorShader.uploadUniform(CAMERA_ANGLE_UNIFORM, 0f);
		floorShader.uploadUniform(CAMERA_MAX_DISTANCE_UNIFORM, maxDistance);
		floorShader.uploadUniform("uScreenResolution", 1280, 720);

		skyboxShader = Shaders.skyboxPipeline.getShader();
		skyboxShader.uploadUniform(CAMERA_POSITION_UNIFORM, 0, 0);
		skyboxShader.uploadUniform(CAMERA_FOV_UNIFORM, fov);
		skyboxShader.uploadUniform(CAMERA_ANGLE_UNIFORM, 0f);
		skyboxShader.uploadUniform(CAMERA_MAX_DISTANCE_UNIFORM, maxDistance);
		skyboxShader.uploadUniform("uScreenResolution", 1920, 1080);
	}
	
	public static void loadWorld(World world)
	{
		List<Face> faces = world.getFaces();
		faceBuffer.resize(faces.size() * Face.SIZE);
		
		ShaderBuffer.Builder dataBuilder = ShaderBuffer.builder();
		
		for (Face face : world.getFaces())
		{
			if (face.sprite() != null)
			{
				dataBuilder.vec4(-1, face.sprite().id, 0, 0);
			}
			
			else if (face.tint() != null)
			{
				dataBuilder.vec4(face.tint().getRed() / 255f, face.tint().getGreen() / 255f, face.tint().getBlue() / 255f, face.tint().getAlpha() / 255f);
			}
			
			else
			{
				// Collision Faces, not uploaded to GPU.
				continue;
			}
			
			dataBuilder
					.vec2((float)face.position().getX(), (float)face.position().getY())
					.floatValue(face.size())
					.intValue(face.orientation().ordinal());
		}
			
		faceBuffer.upload(dataBuilder, 0L);
		
		Shaders.billboardPipeline.clear();
		world.getActors().forEach(Actor::allocate);
	}
	
	public static Vector2.View getCameraPosition()
	{
		return cameraPosition.view();
	}
	
	public static void setCameraAngle(float angle)
	{
		Shaders.raycaster.uploadUniform(CAMERA_ANGLE_UNIFORM, angle);
		billboardShader.uploadUniform(CAMERA_ANGLE_UNIFORM, angle);
		floorShader.uploadUniform(CAMERA_ANGLE_UNIFORM, angle);
		skyboxShader.uploadUniform(CAMERA_ANGLE_UNIFORM, angle);
	}
	
	public static void setCameraPosition(float x, float y)
	{
		cameraPosition.set(x,y);
		
		Shaders.raycaster.uploadUniform(CAMERA_POSITION_UNIFORM, x, y);
		billboardShader.uploadUniform(CAMERA_POSITION_UNIFORM, x, y);
		floorShader.uploadUniform(CAMERA_POSITION_UNIFORM, x, y);
	}
						
	public static void setCameraPosition(Vector2 position)
	{
		setCameraPosition((float)position.getX(), (float)position.getY());
	}
	
	public static void renderEnvironment(Applet applet, Sprite floorTexture)
	{
		// TODO: skybox: https://www.keithlantz.net/2011/10/rendering-a-skybox-using-a-cube-map-with-opengl-and-glsl/
		floorTexture.bind(applet, FLOOR_TILE_TEXTURE_UNIT);
//		Images.Environment.skybox.bind(applet, SKYBOX_TEXTURE_UNIT);
//		Shaders.skyboxPipeline.draw(0, 36);
		Shaders.floorPipeline.draw(0, Shaders.FLOOR_PIPELINE_VERTEX_LENGTH);
	}
	
	public static void renderWorld(Applet applet)
	{
		Images.Batches.wallTextures.bind(applet, FACE_TEXTURES_TEXTURE_UNIT);
		Images.Batches.actorTextures.bind(applet, ACTORS_TEXTURES_TEXTURE_UNIT);

		Shaders.raycaster.use(applet);
		Shaders.billboardPipeline.draw();
	}
	
	public static void cleanup()
	{
		if (faceBuffer != null)
		{
			faceBuffer.unload();
		}
	}
}