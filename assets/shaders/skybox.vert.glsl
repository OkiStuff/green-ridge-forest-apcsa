#version 450
#define Z_NEAR 0.5
#define Z_FAR 500

layout (location = 0) in vec3 aPosition;
layout (location = 0) out vec3 vTexCoord;

uniform vec2 uScreenResolution;
uniform vec2 uCameraPosition;
uniform float uCameraAngle;
uniform float uCameraFov;
uniform int uCameraMaxDistance;

const vec3 up = vec3(0, 1, 0);

mat4 viewPerspective()
{
    float cameraAngle = radians(uCameraAngle);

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
    mat4 vp = viewPerspective();
    
    vTexCoord = aPosition;
    gl_Position = vp * vec4(aPosition, 1.0);
}