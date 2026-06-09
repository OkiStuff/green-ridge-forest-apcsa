package utils;
import utils.helpers.FileReader;

import java.io.File;
import java.io.FileNotFoundException;

import static org.lwjgl.opengl.GL20.*;

@Deprecated
// Use Muzzle for shaders
public class ShaderProgram
{
	private int programID;
	private int vertexID;
	private int fragmentID;

	public ShaderProgram(String vertexSource, String fragmentSource)
	{
		this.vertexID = createShader(vertexSource, GL_VERTEX_SHADER);
		this.fragmentID = createShader(fragmentSource, GL_FRAGMENT_SHADER);
	}

	public boolean link()
	{
		if (this.vertexID <= 0 || this.fragmentID <= 0)
		{
			return false;
		}

		boolean result = true;

		this.programID = glCreateProgram();
		assert this.programID > 0;

		glAttachShader(this.programID, this.vertexID);
		glAttachShader(this.programID, this.fragmentID);
		glLinkProgram(this.programID);

		glDetachShader(this.programID, this.vertexID);
		glDetachShader(this.programID, this.fragmentID);

		if (glGetProgrami(this.programID, GL_LINK_STATUS) != 1)
		{
			int logLength = glGetProgrami(this.programID, GL_INFO_LOG_LENGTH);
			String log = glGetProgramInfoLog(this.programID, logLength);

			System.out.println("Shader program linkage failed:\n\t" + log);

			glDeleteProgram(this.programID);
			this.programID = -1;
			result = false;
		}

		glDeleteShader(this.vertexID);
		glDeleteShader(this.fragmentID);
		return result;
	}

	public void bind()
	{
		glUseProgram(this.programID);
	}

	public void unbind()
	{
		glUseProgram(0);
	}

	public int getUniformLocation(String name)
	{
		return glGetUniformLocation(this.programID, name);
	}

	private static int createShader(String source, int type)
	{
		assert type == GL_VERTEX_SHADER || type == GL_FRAGMENT_SHADER;
		int shader = glCreateShader(type);

		glShaderSource(shader, source);
		glCompileShader(shader);

		if  (glGetShaderi(shader, GL_COMPILE_STATUS) != 1)
		{
			int logLength = glGetShaderi(shader, GL_INFO_LOG_LENGTH);
			String log = glGetShaderInfoLog(shader, logLength);

			System.out.println((type == GL_VERTEX_SHADER ? "Vertex" : "Fragment") + " Shader Compiliation Failed:\n\t" + log);
			shader = -1;
		}

		return shader;
	}

	public static ShaderProgram fromFile(String vertexFilepath, String fragmentFilepath) throws FileNotFoundException
	{
		File vertexFile = new File(vertexFilepath);
		File fragmentFile = new File(fragmentFilepath);

		return new ShaderProgram(FileReader.readFile(vertexFile), FileReader.readFile(fragmentFile));
	}
}