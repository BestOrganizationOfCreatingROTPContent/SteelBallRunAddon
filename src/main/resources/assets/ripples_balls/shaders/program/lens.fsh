#version 150
uniform sampler2D DiffuseSampler;
uniform vec2 InSize;
uniform float Magnification;
uniform float Radius;
uniform float Curvature;
in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 aspect = vec2(InSize.x / InSize.y, 1.0);
    vec2 offset = (texCoord - vec2(0.5)) * aspect;
    float r = length(offset) / max(Radius, 0.001);
    float falloff = pow(max(1.0 - r * r, 0.0), Curvature);
    float zoom = 1.0 + (Magnification - 1.0) * falloff;
    vec2 uv = vec2(0.5) + offset / (aspect * zoom);
    vec2 halfPixel = 0.5 / InSize;
    fragColor = vec4(texture(DiffuseSampler, clamp(uv, halfPixel, 1.0 - halfPixel)).rgb, 1.0);
}
