#version 450
layout (location = 0) in vec3 aPosition;
layout (location = 1) in float aYOffset;
layout (location = 2) in float aScale; 
layout (location = 3) in float aTextureID;

layout (location = 0) out flat float vTextureID;
layout (location = 1) out flat float vYOffset;
layout (location = 2) out flat float vScale;

void main()
{
    vTextureID = aTextureID;
    vYOffset = aYOffset;
    vScale = aScale;
    gl_Position = vec4(aPosition, 1.0);
}