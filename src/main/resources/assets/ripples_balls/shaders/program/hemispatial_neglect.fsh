#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 InSize;
uniform float Time;
uniform float Amount;
uniform float FogR;
uniform float FogG;
uniform float FogB;

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

float hash(float n) {
    return fract(sin(n * 127.1 + 311.7) * 43758.5453);
}

float noise(float x) {
    float i = floor(x);
    float f = fract(x);
    f = f * f * (3.0 - 2.0 * f);
    return mix(hash(i), hash(i + 1.0), f);
}

void main() {
    vec3 base = texture(DiffuseSampler, texCoord).rgb;
    float strip = floor(texCoord.x * InSize.x / 3.0);
    float stripRandom = hash(strip);
    float edge = Amount * 0.5
            - 0.07 * stripRandom
            - 0.04 * noise(texCoord.y * 5.0 + Time * 0.8 + stripRandom * 20.0);
    float dissolve = (edge - texCoord.x) / 0.14;
    if (dissolve <= 0.0) {
        fragColor = vec4(base, 1.0);
        return;
    }
    dissolve = clamp(dissolve, 0.0, 1.0);

    float drift = (stripRandom - 0.5) * 0.3 * dissolve + 0.03 * sin(Time * (1.0 + stripRandom * 2.0) + stripRandom * 6.2832) * dissolve;
    float smear = 0.12 * dissolve;
    vec3 streak = vec3(0.0);
    for (int i = 0; i < 6; i++) {
        float y = texCoord.y + drift + smear * (float(i) / 5.0 - 0.5);
        streak += texture(DiffuseSampler, vec2(texCoord.x, clamp(y, oneTexel.y, 1.0 - oneTexel.y))).rgb;
    }
    streak /= 6.0;

    float gone = smoothstep(stripRandom * 0.7, stripRandom * 0.7 + 0.3, dissolve);
    fragColor = vec4(mix(mix(base, streak, smoothstep(0.0, 0.3, dissolve)), vec3(FogR, FogG, FogB), gone), 1.0);
}
