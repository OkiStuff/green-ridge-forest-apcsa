#version 450
layout (location = 0) in vec2 vTexCoord;
layout (location = 0) out vec4 fFragColor;

uniform sampler2D uScreenTexture;
uniform sampler2D uDepthTexture;
uniform bool uActive; // TODO: this is such a bad way to do this, add a function in muzzle to flush out shader passes

void main()
{
    float depth = texture(uDepthTexture, vTexCoord).r;
    fFragColor = texture(uScreenTexture, vTexCoord);
    gl_FragDepth = (fFragColor.a != 0 && uActive) ? 0.0 : depth;
}