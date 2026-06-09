#version 450
#define Z_NEAR 0.5
#define Z_FAR 500
#define SCALE 1.0
#define MOVEMENT_SCALAR 2e-1

layout (location = 0) in vec2 aPosition;
layout (location = 1) in vec2 aTexCoord;

layout (location = 0) out vec2 vTexCoord;

// TODO: Common data across all render passes, put into SSBO and share buffer?
uniform vec2 uScreenResolution;
uniform vec2 uCameraPosition;
uniform float uCameraAngle;
uniform float uCameraFov;
uniform int uCameraMaxDistance;

const vec3 up = vec3(0, 1, 0);

mat4 viewPerspective()
{
    float cameraAngle = radians(uCameraAngle);

    vec3 eye = vec3(uCameraPosition.x, 0.0, uCameraPosition.y) * MOVEMENT_SCALAR;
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
    -eye.x, -eye.y - 0.5, -eye.z, 1.0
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

    return perspective * view;
}

void main()
{
    // TODO: Doing this work both in floor.vert.glsl and billboard.geom.glsl, could reuse the same result across both
    // TODO: Plus even in each single pass, it is doing the same expensive calculations for every vertex
    // TODO: Ok for billboard because it is only once per billboard (1 point)
    mat4 vp = viewPerspective();
    
    // TODO: Configure texture GL_TEXTURE_WRAP_S and GL_TEXTURE_WRAP_T to GL_REPEAT
    vTexCoord = aTexCoord * uCameraMaxDistance;
    gl_Position = vp * vec4(aPosition.x * uCameraMaxDistance, 0.0, aPosition.y * uCameraMaxDistance, 1.0);
}