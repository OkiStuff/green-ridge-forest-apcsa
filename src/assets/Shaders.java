package assets;

import dev.pikostudios.muzzle.bridge.Shader;
import dev.pikostudios.muzzle.bridge.ShaderBuffer;
import dev.pikostudios.muzzle.bridge.ShaderPipeline;
import utils.muzzle.BufferedShaderPipeline;

public final class Shaders
{
	public static final int BILLBOARD_PIPELINE_MAX_POINTS = 8192;
	public static final int BILLBOARD_PIPELINE_VERTEX_STRIDE = ShaderBuffer.VEC3_SIZE + (ShaderBuffer.FLOAT_SIZE * 3);
	public static final int BILLBOARD_PIPELINE_VERTEX_LENGTH = 3 + 1 + 1 + 1;

	public static final int FLOOR_PIPELINE_VERTEX_STRIDE = ShaderBuffer.VEC2_SIZE * 2;
	public static final int FLOOR_PIPELINE_VERTEX_LENGTH = 2 + 2;

	public static final int SKYBOX_PIPELINE_VERTEX_STRIDE = ShaderBuffer.VEC3_SIZE;
	public static final int SKYBOX_PIPELINE_VERTEX_LENGTH = 3;
	
	public static Shader raycaster;
	public static Shader billboard;
	public static Shader ui;
	public static BufferedShaderPipeline billboardPipeline;
	public static ShaderPipeline floorPipeline;
	public static ShaderPipeline skyboxPipeline;
	
	public static void init()
	{
		raycaster = Shader.load("assets/shaders/common.vert.glsl", "assets/shaders/raycaster.frag.glsl", Shader.ShaderType.PASS);
		ui = Shader.load("assets/shaders/common.vert.glsl", "assets/shaders/ui.frag.glsl", Shader.ShaderType.PASS);
		
		float[] bbPipelineBuffer = new float[BILLBOARD_PIPELINE_VERTEX_STRIDE * BILLBOARD_PIPELINE_MAX_POINTS];
		System.out.println(BILLBOARD_PIPELINE_VERTEX_STRIDE * BILLBOARD_PIPELINE_MAX_POINTS * 4);
		
		ShaderPipeline bbPipeline = ShaderPipeline.factory()
				.vertex(
						ShaderPipeline.PRIMITIVE_TYPE_POINT,
						bbPipelineBuffer,
						"assets/shaders/billboard.vert.glsl",
						true,
						
						new ShaderPipeline.Attribute(0, 3, false, BILLBOARD_PIPELINE_VERTEX_STRIDE, 0), // vec3 aPosition
						new ShaderPipeline.Attribute(1, 1, false, BILLBOARD_PIPELINE_VERTEX_STRIDE, ShaderBuffer.VEC3_SIZE), // float aYOffset
						new ShaderPipeline.Attribute(2, 1, false, BILLBOARD_PIPELINE_VERTEX_STRIDE, ShaderBuffer.VEC3_SIZE + ShaderBuffer.FLOAT_SIZE), // float aScale
						new ShaderPipeline.Attribute(3, 1, false, BILLBOARD_PIPELINE_VERTEX_STRIDE, ShaderBuffer.VEC3_SIZE + ShaderBuffer.FLOAT_SIZE + ShaderBuffer.FLOAT_SIZE) // float aTextureID
				)
				.geometry("assets/shaders/billboard.geom.glsl", true)
				.fragment("assets/shaders/billboard.frag.glsl", true)
				.build();
		
		floorPipeline = ShaderPipeline.factory()
				.vertex(
						ShaderPipeline.PRIMITIVE_TYPE_TRIANGLE_STRIP,
						new float[]
						{
							// vec2 aPosition, vec2 aTexCoord
							-1.0f, -1.0f,	0.0f, 0.0f,
							 1.0f, -1.0f,	1.0f, 0.0f,
							-1.0f,  1.0f,	0.0f, 1.0f,
							 1.0f,  1.0f,	1.0f, 1.0f	
						},
						"assets/shaders/floor.vert.glsl",
						true,

						new ShaderPipeline.Attribute(0, 2, false, FLOOR_PIPELINE_VERTEX_STRIDE, 0), // vec2 aPosition
						new ShaderPipeline.Attribute(1, 2, false, FLOOR_PIPELINE_VERTEX_STRIDE, ShaderBuffer.VEC2_SIZE) // vec2 aTexCoord
				)
				.fragment("assets/shaders/floor.frag.glsl", true)
				.build();
		
		skyboxPipeline = ShaderPipeline.factory()
				.vertex(
						ShaderPipeline.PRIMITIVE_TYPE_TRIANGLE,
						new float[]
						{
							// vec3 aPosition
							-1.0f,  1.0f, -1.0f,
							-1.0f, -1.0f, -1.0f,
							 1.0f, -1.0f, -1.0f,
							 1.0f, -1.0f, -1.0f,
							 1.0f,  1.0f, -1.0f,
							-1.0f,  1.0f, -1.0f,

							-1.0f, -1.0f,  1.0f,
							-1.0f, -1.0f, -1.0f,
							-1.0f,  1.0f, -1.0f,
							-1.0f,  1.0f, -1.0f,
							-1.0f,  1.0f,  1.0f,
							-1.0f, -1.0f,  1.0f,

							 1.0f, -1.0f, -1.0f,
							 1.0f, -1.0f,  1.0f,
							 1.0f,  1.0f,  1.0f,
							 1.0f,  1.0f,  1.0f,
							 1.0f,  1.0f, -1.0f,
							 1.0f, -1.0f, -1.0f,

							-1.0f, -1.0f,  1.0f,
							-1.0f,  1.0f,  1.0f,
							 1.0f,  1.0f,  1.0f,
							 1.0f,  1.0f,  1.0f,
							 1.0f, -1.0f,  1.0f,
							-1.0f, -1.0f,  1.0f,

							-1.0f,  1.0f, -1.0f,
							 1.0f,  1.0f, -1.0f,
							 1.0f,  1.0f,  1.0f,
							 1.0f,  1.0f,  1.0f,
							-1.0f,  1.0f,  1.0f,
							-1.0f,  1.0f, -1.0f,

							-1.0f, -1.0f, -1.0f,
							-1.0f, -1.0f,  1.0f,
							 1.0f, -1.0f, -1.0f,
							 1.0f, -1.0f, -1.0f,
							-1.0f, -1.0f,  1.0f,
							 1.0f, -1.0f,  1.0f
						},
						"assets/shaders/skybox.vert.glsl",
						true,
						
						new ShaderPipeline.Attribute(0, 3, false, SKYBOX_PIPELINE_VERTEX_STRIDE, 0) // vec2 aPosition
				)
				.fragment("assets/shaders/skybox.frag.glsl", true)
				.build();

		billboardPipeline = new BufferedShaderPipeline(bbPipeline, bbPipelineBuffer, BILLBOARD_PIPELINE_VERTEX_LENGTH);
	}
	
	public static void unload()
	{
		raycaster.unload();
		billboardPipeline.getPipeline().unload();
		floorPipeline.unload();
		skyboxPipeline.unload();
	}
}
