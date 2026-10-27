#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;
uniform sampler2D Sampler3;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
uniform float GameTime;
uniform vec2 ScreenSize;

in float vertexDistance;
in vec4 vertexColor;
in vec4 lightMapColor;
in vec4 overlayColor;
in vec2 texCoord0;
in float unseen;
in vec3 viewNormal;

out vec4 fragColor;

const float FADE_START = 0.4;

void main() {
    vec4 color = texture(Sampler0, texCoord0);
    if (color.a < 0.1) {
        discard;
    }

    color *= vertexColor * ColorModulator;
    color.rgb = mix(overlayColor.rgb, color.rgb, overlayColor.a);
    color *= lightMapColor;
    color = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);

    float blend = smoothstep(0.0, FADE_START, unseen);
    if (blend > 0.0) {
        float strength = 1.0 - clamp((unseen - FADE_START) / (1.0 - FADE_START), 0.0, 1.0);
        float rim = 1.0 - abs(viewNormal.z);
        float detail = dot(color.rgb, vec3(0.299, 0.587, 0.114)) - 0.5;
        float t = GameTime * 24000.0;
        vec2 shimmer = vec2(sin(gl_FragCoord.y * 0.09 + t * 0.35), cos(gl_FragCoord.x * 0.09 + t * 0.3));
        float distScale = clamp(6.0 / max(vertexDistance, 0.001), 0.15, 1.0);
        vec2 offsetPx = (viewNormal.xy * (4.0 + 14.0 * rim) + detail * 10.0 + shimmer * (1.5 + 3.0 * rim)) * distScale * strength;
        vec3 background = texture(Sampler3, (gl_FragCoord.xy + offsetPx) / ScreenSize).rgb;
        background += vec3(0.06, 0.07, 0.08) * rim * rim * strength;
        color.rgb = mix(color.rgb, background, blend);
        color.a = mix(color.a, 1.0, blend);
    }

    fragColor = color;
}
