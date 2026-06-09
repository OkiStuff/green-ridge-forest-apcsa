#version 450
layout (location = 0) in vec3 vTexCoord;
layout (location = 0) out vec4 fFragColor;

layout (binding = 6) uniform sampler2DArray uSkyboxTextures;
#ifdef DEBUG
vec4 debugCubeArray(vec3 direction)
{
    vec3 absDir = abs(direction);
    float maxAxis = max(absDir.x, max(absDir.y, absDir.z));

    int face;

    if(maxAxis == absDir.x) {
        if(direction.x > 0.0) {
            face = 0; // Your current +X (left.png)
        } else {
            face = 1; // Your current -X (right.png)
        }
    } else if(maxAxis == absDir.y) {
        if(direction.y > 0.0) {
            face = 2; // Your +Y (top.png)
        } else {
            face = 3; // Your -Y (bottom.png)
        }
    } else {
        if(direction.z > 0.0) {
            face = 4; // Your +Z (front.png)
        } else {
            face = 5; // Your -Z (back.png)
        }
    }

    // Return different colors for each face
    if(face == 0) return vec4(1,0,0,1); // Red - should show left.png
    if(face == 1) return vec4(0,1,0,1); // Green - should show right.png  
    if(face == 2) return vec4(0,0,1,1); // Blue - should show top.png
    if(face == 3) return vec4(1,1,0,1); // Yellow - should show bottom.png
    if(face == 4) return vec4(1,0,1,1); // Magenta - should show front.png
    if(face == 5) return vec4(0,1,1,1); // Cyan - should show back.png

    return vec4(1,1,1,1);
}
#endif

void main()
{
    vec3 direction = abs(vTexCoord);
    float maxAxis = max(direction.x, max(direction.y, direction.z));
    float face;
    vec2 uv;

    // X face
    if (maxAxis == direction.x)
    {
        face = vTexCoord.x > 0.0 ? 0.0 : 1.0;
        uv = vec2(vTexCoord.z, -vTexCoord.y) / maxAxis;
        uv.x *= face == 1.0 ? -1.0 : 1.0; // Flip for -x when face = 1
    }

    // Y face
    else if (maxAxis == direction.y)
    {
        face = vTexCoord.y > 0.0 ? 2.0 : 3.0;
        uv = vec2(vTexCoord.x, vTexCoord.z) / maxAxis;
        uv.y *= face == 3.0 ? -1.0 : 1.0; // Flip for -y when face = 2
//        uv.x *= face == 3.0 ? -1.0 : 1.0;
    }
    
    // Z face
    else
    {
        face = vTexCoord.z > 0.0 ? 4.0 : 5.0;
        uv = vec2(vTexCoord.x, -vTexCoord.y) / maxAxis;
        uv.x *= face == 4.0 ? -1.0 : 1.0; // Flip for -x when face = 4
    }
    
    uv = uv * 0.5 + 0.5; // Normalize to [-1,1] -> [0,1]
    
#ifdef DEBUG
    fFragColor = texture(uSkyboxTextures, vec3(uv, face)) * debugCubeArray(vTexCoord);
#else
    fFragColor = texture(uSkyboxTextures, vec3(uv, face));// * vec4(face / 5.0, 0.0, 0.0, 1.0);
#endif
}