#version 450
#define Z_NEAR 0.5
#define Z_FAR 500

layout(points) in;
layout(triangle_strip, max_vertices = 4) out;

layout(location = 0) in flat float vTextureID[];
layout(location = 1) in flat float vYOffset[];
layout(location = 2) in flat float vScale[];

layout(location = 0) out vec2 gTexCoord;
//layout(location = 1) out float gFogVisibility;
layout(location = 1) out flat float gTextureID;

uniform vec2 uScreenResolution;
uniform vec2 uCameraPosition;
uniform float uCameraAngle;
uniform float uCameraFov;

// TODO: Add frustum culling

const vec3 up = vec3(0, 1, 0);

const float fogDensity = 0.007;
const float fogGradient = 1.5;

float fogVisibility(vec4 relative)
{
    return clamp( exp(-pow((length(relative.xyz)*fogDensity), fogGradient)), 0.0, 1.0 );
}

void main()
{
    float cameraAngle = radians(uCameraAngle);
    
    vec3 pos = gl_in[0].gl_Position.xyz;
    vec3 eye = vec3(uCameraPosition.x, 0.0, uCameraPosition.y);
    vec3 forward = normalize(/*eye + */vec3(cos(cameraAngle), 0.0, sin(cameraAngle)));
    vec3 right = normalize(cross(forward, up));
    
    mat4 rotation = mat4(
        right.x, 0.0, -forward.x, 0.0,
        right.y, 1.0, -forward.y, 0.0,
        right.z, 0.0, -forward.z, 0.0,
        0.0, 0.0, 0.0, 1.0
    );
    
    mat4 translation = mat4(
        1.0, 0.0, 0.0, 0.0,
        0.0, 1.0, 0.0, 0.0,
        0.0, 0.0, 1.0, 0.0,
        -eye.x, -eye.y - vYOffset[0], -eye.z, 1.0
    );
    
    mat4 view = rotation * translation;

    float aspect = uScreenResolution.x / uScreenResolution.y;
    float fov = radians(uCameraFov);
    float fov_y = 2 * atan(tan(fov/2)/aspect);
    float f = 1.0 / tan(fov_y / 2);

    mat4 perspective = mat4(
        f/aspect, 0.0, 0.0, 0.0,
        0.0, f, 0.0, 0.0,
        0.0,  0.0, -(Z_FAR+Z_NEAR)/(Z_FAR-Z_NEAR), -1.0,
        0.0,  0.0, -(2*Z_FAR*Z_NEAR)/(Z_FAR-Z_NEAR), 0.0
    );
    
//    mat4 viewPerspective = perspective * view;
    
    gTextureID = vTextureID[0];
    
    vec4 relativeToCamera;
    
    // Bottom Left
    gTexCoord = vec2(0.0, 1.0);
    relativeToCamera = view * vec4(pos, 1.0);
//    gFogVisibility = fogVisibility(relativeToCamera);
    gl_Position = perspective * relativeToCamera;
    EmitVertex();
    
    // Top Left
    gTexCoord = vec2(0.0, 0.0);
    relativeToCamera = view * vec4(pos + vec3(0.0, vScale[0], 0.0), 1.0);
//    gFogVisibility = fogVisibility(relativeToCamera);
    gl_Position = perspective * relativeToCamera;
    EmitVertex();
    
    // Bottom Right
    gTexCoord = vec2(1.0, 1.0);
    relativeToCamera = view * vec4(pos + (right * vScale[0]), 1.0);
//    gFogVisibility = fogVisibility(relativeToCamera);
    gl_Position = perspective * relativeToCamera;
    EmitVertex();
    
    // Top Right
    gTexCoord = vec2(1.0, 0.0);
    relativeToCamera = view * vec4(pos + (right * vScale[0]) + vec3(0.0, vScale[0], 0.0), 1.0);
//    gFogVisibility = fogVisibility(relativeToCamera);
    gl_Position = perspective * relativeToCamera;
    EmitVertex();
    
    EndPrimitive();
}