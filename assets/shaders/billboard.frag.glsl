#version 450
#define TEXTURED
layout(location = 0) in vec2 gTexCoord;
//layout(location = 1) in float gFogVisibility;
layout(location = 1) in flat float gTextureID;

layout(location = 0) out vec4 fFragColor;

layout(binding = 4) uniform sampler2DArray uTextures;

//const vec4 fogColor = vec4(0.6, 0.6, 0.6, 1.0);

vec4 darken(vec4 color, float scale)
{
    return vec4(color.xyz * (1.0f - scale), 1.0);
}

void main()
{
//    if (gFogVisibility == 0.0)
//    {
//        discard;
//    }
    
#ifndef TEXTURED
    fFragColor = vec4(0.6, 0.3, 0.9, 1.0);
#else
    fFragColor = texture(uTextures, vec3(gTexCoord, gTextureID));
//    fFragColor = mix(fogColor, fFragColor, gFogVisibility);
    
    if (fFragColor.a == 0)
    {
        discard;
    }
#endif
}