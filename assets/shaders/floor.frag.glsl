#version 450
layout(location = 0) in vec2 vTexCoord;
layout(location = 0) out vec4 fFragColor;

layout (binding = 5) uniform sampler2D uFloorTexture;

void main()
{
//    fFragColor = vec4(0.75, 1.0, 0.25, 1.0);
    fFragColor = texture(uFloorTexture, vTexCoord) * vec4(0.5);
}