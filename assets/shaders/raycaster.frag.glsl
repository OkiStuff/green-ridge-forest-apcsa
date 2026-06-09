#version 450
#define EFFECTIVELY_ZERO 1e-5
#define TEXTURE_MARKER -1.0

#define Z_NEAR 0.5
#define Z_FAR 500

layout (location = 0) in vec2 vTexCoord;
layout (location = 0) out vec4 fFragColor;

struct Face
{
    vec4 color; // If color.x == TEXTURE_MARKER, then color.y will represent the texture ID and z,w will be unused.
    vec2 position;
    float size;
    int orientation;
};

layout (std430, binding = 3) readonly buffer FaceBuffer
{
    Face faces[];
} bFaceData;

uniform sampler2D uScreenTexture;
uniform sampler2D uDepthTexture;
uniform vec2 uScreenResolution;

layout (binding = 2) uniform sampler2DArray uTextures;

uniform vec2 uCameraPosition;
uniform float uCameraAngle;
uniform float uCameraFov;
uniform int uCameraMaxDistance;
uniform vec4 uSkyColor;
uniform vec4 uFloorColor;

float linearizeDepth(float depth)
{
    float z = depth * 2.0 - 1.0;
    return (2.0 * Z_NEAR * Z_FAR) / (Z_FAR + Z_NEAR - z * (Z_FAR - Z_NEAR));
}

vec4 darken(vec4 color, float scale)
{
    return vec4(color.xyz * (1.0f - scale), 1.0);
}

void main()
{
    vec4 screen = texture(uScreenTexture, vTexCoord);
    float pixelDepth = texture(uDepthTexture, vTexCoord).r;
    bool depthTest = false;
    
    if (screen.a != 0.0)
    {
        if (pixelDepth == 0.0)
        {
            fFragColor = screen;
            return;
        }
        
        depthTest = true;
        pixelDepth = linearizeDepth(pixelDepth);
    }

    vec2 pixel = gl_FragCoord.xy - vec2(0.5);

    float rayAngle = uCameraAngle - (uCameraFov / 2) + (pixel.x / uScreenResolution.x * uCameraFov);
    vec2 rayDirection = vec2(cos(radians(rayAngle)), sin(radians(rayAngle)));

    int hitFace = -1;
    vec2 intersection = vec2(0);
    float dist = 1.0 / 0.0;

    for (int i = 0; i < bFaceData.faces.length(); i++)
    {
        // Copying it because its only 32-bytes so it can fit in a register and be lot faster than GPU global memory
        Face face = bFaceData.faces[i];
    
        vec2 position = face.position;

        float halfW = face.orientation == 1 ? face.size / 2 : 0; // horizontal
        float halfH = face.orientation == 0 ? face.size / 2 : 0; // vertical

        vec2 bMin = vec2(position.x - halfW, position.y - halfH);
        vec2 bMax = vec2(position.x + halfW, position.y + halfH);

        vec2 absDir = vec2(abs(rayDirection.x), abs(rayDirection.y));

        if (absDir.x > EFFECTIVELY_ZERO)
        {
            float tX1 = (bMin.x - uCameraPosition.x) / rayDirection.x;
            float tX2 = (bMax.x - uCameraPosition.x) / rayDirection.x;
            float tNearX = min(tX1, tX2);
            float tFarX = max(tX1, tX2);

            if (absDir.y <= EFFECTIVELY_ZERO && uCameraPosition.y >= bMin.y && uCameraPosition.y <= bMax.y && tNearX >= 0 && tNearX < dist)
            {
                hitFace = i;
                intersection = vec2(uCameraPosition.x + tNearX * rayDirection.x, uCameraPosition.y);
                dist = tNearX;

                continue;
            }

            float tY1 = (bMin.y - uCameraPosition.y) / rayDirection.y;
            float tY2 = (bMax.y - uCameraPosition.y) / rayDirection.y;
            float tNearY = min(tY1, tY2);
            float tFarY = max(tY1, tY2);

            float tNear = max(tNearX, tNearY);
            float tFar = min(tFarX, tFarY);

            float intDist = tNear > 0 ? tNear : tFar;

            if (tFar >= 0 && tNear <= tFar && intDist < dist)
            {
                hitFace = i;
                intersection = vec2(uCameraPosition.x + tNear * rayDirection.x, uCameraPosition.y + tNear * rayDirection.y);
                dist = intDist;

                continue;
            }
        }

        else if (absDir.y > EFFECTIVELY_ZERO)
        {
            float tY1 = (bMin.y - uCameraPosition.y) / rayDirection.y;
            float tY2 = (bMax.y - uCameraPosition.y) / rayDirection.y;
            float tNearY = min(tY1, tY2);

            if (uCameraPosition.x >= bMin.x && uCameraPosition.x <= bMax.x && tNearY >= 0 && tNearY < dist)
            {
                hitFace = i;
                intersection = vec2(uCameraPosition.x, uCameraPosition.y + tNearY * rayDirection.y);
                dist = tNearY;
            }
        }
    }
    
    dist *= cos(radians(rayAngle) - radians(uCameraAngle));
    
    float height = uScreenResolution.y / dist;
    
    if ((depthTest && dist > pixelDepth) ||
        (hitFace == -1 || dist > uCameraMaxDistance || pixel.y < (uScreenResolution.y / 2) - height || pixel.y > (uScreenResolution.y / 2) + height))
    {
        fFragColor = screen;
        return;
    }
    
    float depth = dist / uCameraMaxDistance;
    gl_FragDepth = depth;

    Face face = bFaceData.faces[hitFace];
    
    if (face.color.x == TEXTURE_MARKER)
    {
        // Calculate UV coordinates
        float faceBase;
        float intersectionBase;
        
        switch (face.orientation)
        {
            case 0:
                faceBase = face.position.y;
                intersectionBase = intersection.y;
                break;
            
            case 1:
            default:
                faceBase = face.position.x;
                intersectionBase = intersection.x;
                break;
        }

        float start = faceBase - (face.size / 2);
        float end = faceBase + (face.size / 2);
        float u = (intersectionBase - start) / (end - start);
        
        float h = height * 2;
        float bottom = (uScreenResolution.y / 2) - height;
        float v = (pixel.y - bottom) / h;
        
        vec2 texCoord = vec2(u, 1.0 - v);
        
        texCoord = clamp(texCoord, 0.0, 1.0);
        fFragColor = darken(texture(uTextures, vec3(texCoord, face.color.y)), depth);
    }
    
    else
    {
        fFragColor = darken(face.color, depth);
    }
}