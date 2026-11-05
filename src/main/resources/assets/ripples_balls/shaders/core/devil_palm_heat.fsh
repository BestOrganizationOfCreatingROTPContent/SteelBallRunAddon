#version 150

uniform sampler2D Sampler0;
uniform vec2 ScreenSize;
uniform float Time;
uniform float Intensity;

in vec2 ndc;

out vec4 fragColor;

float hash21(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash21(i), hash21(i + vec2(1.0, 0.0)), f.x),
               mix(hash21(i + vec2(0.0, 1.0)), hash21(i + vec2(1.0, 1.0)), f.x), f.y);
}

void main() {
    vec2 uv = ndc * 0.5 + 0.5;
    float aspect = ScreenSize.x / ScreenSize.y;
    vec2 fromCenter = uv - 0.5;

    vec2 p = vec2(uv.x * aspect, uv.y);
    float n1 = noise(p * vec2(9.0, 5.0) + vec2(0.0, -Time * 1.3));
    float n2 = noise(p * vec2(17.0, 11.0) + vec2(3.7, -Time * 2.1));
    vec2 wave = vec2(n1 - 0.5, n2 - 0.5);
    wave.x += 0.1 * sin(uv.y * 60.0 + Time * 5.0 + n1 * 6.0);
    vec2 offset = wave * 0.007 * mix(0.5, 1.0, 1.0 - uv.y) * Intensity;

    vec2 ca = fromCenter * 0.006 * Intensity;
    vec3 col = vec3(
        texture(Sampler0, uv + offset + ca).r,
        texture(Sampler0, uv + offset).g,
        texture(Sampler0, uv + offset - ca).b);

    vec3 hot = col * vec3(1.15, 1.02, 0.85) + vec3(0.05, 0.02, 0.0);
    hot = mix(hot, vec3(dot(hot, vec3(0.299, 0.587, 0.114))), 0.15);
    col = mix(col, hot, Intensity);

    float pulse = 0.7 + 0.3 * sin(Time * 2.3) * sin(Time * 0.9 + 1.0);
    float edge = length(fromCenter * vec2(aspect, 1.0)) / length(vec2(0.5 * aspect, 0.5));
    float vignette = smoothstep(0.45, 1.0, edge);
    col = mix(col, vec3(0.75, 0.18, 0.05), vignette * 0.55 * pulse * Intensity);

    fragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
