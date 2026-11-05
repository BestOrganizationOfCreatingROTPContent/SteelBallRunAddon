#version 150

uniform mat4 InvViewProj;
uniform vec3 SunDir;
uniform float Time;
uniform float Intensity;

in vec2 ndc;

out vec4 fragColor;

#define PI 3.14159265
#define TAU 6.28318531

#define RINGS 16.0
#define RING_POW 0.6

float hash11(float p) {
    p = fract(p * 0.1031);
    p *= p + 33.33;
    p *= p + p;
    return fract(p);
}

float hash21(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

float hash31(vec3 p3) {
    p3 = fract(p3 * 0.1031);
    p3 += dot(p3, p3.zyx + 31.32);
    return fract((p3.x + p3.y) * p3.z);
}

float noise(vec3 p) {
    vec3 i = floor(p);
    vec3 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(hash31(i),                   hash31(i + vec3(1.0, 0.0, 0.0)), f.x),
                   mix(hash31(i + vec3(0.0, 1.0, 0.0)), hash31(i + vec3(1.0, 1.0, 0.0)), f.x), f.y),
               mix(mix(hash31(i + vec3(0.0, 0.0, 1.0)), hash31(i + vec3(1.0, 0.0, 1.0)), f.x),
                   mix(hash31(i + vec3(0.0, 1.0, 1.0)), hash31(i + vec3(1.0, 1.0, 1.0)), f.x), f.y), f.z);
}

float fbm(vec3 p) {
    float v = 0.0;
    float a = 0.5;
    for (int i = 0; i < 4; i++) {
        v += a * noise(p);
        p = p * 2.03 + vec3(1.7, 9.2, 3.1);
        a *= 0.5;
    }
    return v;
}

vec3 skyGradient(float theta) {
    vec3 col = vec3(1.0, 0.92, 0.76);
    col = mix(col, vec3(1.0, 0.76, 0.42), smoothstep(0.06, 0.32, theta));
    col = mix(col, vec3(0.98, 0.54, 0.24), smoothstep(0.25, 0.70, theta));
    col = mix(col, vec3(0.90, 0.34, 0.18), smoothstep(0.60, 1.30, theta));
    col = mix(col, vec3(0.66, 0.19, 0.16), smoothstep(1.30, 2.20, theta));
    col = mix(col, vec3(0.42, 0.13, 0.17), smoothstep(2.10, 3.00, theta));
    return col;
}

float dashedRings(float rc, float ringScale, float theta, float phi, float seed, float widthIn, float widthOut, out float dashRand) {
    float ring = floor(rc);
    float rf = fract(rc);
    float dRc = fwidth(rc);
    float ringTheta = pow(max(ring + 0.5, 0.0) / ringScale, 1.0 / RING_POW);

    float hr = hash11(ring * 1.37 + seed);
    float hr2 = hash11(ring * 4.11 + seed * 2.71);
    float dashCount = floor(mix(4.0, 8.0, hr) + ringTheta * mix(12.0, 22.0, hr2));
    float turnSpeed = mix(0.012, 0.04, hr2) / (0.25 + ringTheta);
    float dc = (phi / TAU + Time * turnSpeed + hr) * dashCount;
    float seg = mod(floor(dc), dashCount);
    float sf = fract(dc);

    float hs = hash21(vec2(ring + seed, seg));
    float hs2 = hash21(vec2(seg + 13.7, ring * 2.3 + seed));
    dashRand = hs2;
    if (hs < 0.22) return 0.0;

    float duty = mix(0.45, 0.92, hs2);
    float taper = pow(max(sin(clamp(sf / duty, 0.0, 1.0) * PI), 0.0), 0.2);

    float outer = smoothstep(0.35, 1.5, theta);
    float halfWidth = mix(widthIn, widthOut, outer) * mix(0.6, 1.3, hs2) * taper;
    float dist = abs(rf - 0.5 - (hs - 0.5) * 0.25);
    float stroke = clamp((halfWidth - dist) / dRc, 0.0, 1.0);

    float hair = noise(vec3(rc * 40.0, seg * 3.1 + ring, seed));
    stroke *= mix(1.0, 0.35 + 0.9 * hair, outer);

    return stroke * (1.0 - smoothstep(0.25, 0.5, dRc));
}

void main() {
    vec4 nearP = InvViewProj * vec4(ndc, -1.0, 1.0);
    vec4 farP = InvViewProj * vec4(ndc, 1.0, 1.0);
    vec3 dir = normalize(farP.xyz / farP.w - nearP.xyz / nearP.w);

    vec3 sun = normalize(SunDir);
    vec3 tangent = vec3(0.0, 0.0, 1.0);
    vec3 bitangent = cross(sun, tangent);
    float theta = acos(clamp(dot(dir, sun), -1.0, 1.0));
    float phi = atan(dot(dir, bitangent), dot(dir, tangent));

    float horizon = exp(-max(dir.y, 0.0) * 7.0);
    float clouds = fbm(dir * 2.6 + vec3(0.0, 0.0, Time * 0.015));

    vec3 col = skyGradient(theta);
    col *= mix(vec3(1.0), vec3(1.05, 0.78, 0.70), smoothstep(0.45, 0.75, clouds) * smoothstep(0.35, 1.0, theta));

    float ringFade = smoothstep(0.02, 0.12, theta) * (1.0 - smoothstep(2.3, 3.0, theta)) * (1.0 - horizon * 0.75);
    float wobble = (fbm(dir * 4.0 + 7.3) - 0.5) * 0.3;
    float rc = pow(theta, RING_POW) * RINGS + wobble;

    float rand2;
    float fine = dashedRings(rc * 2.0 + 0.5, RINGS * 2.0, theta, phi, 5.17, 0.07, 0.07, rand2);
    vec3 fineCol = mix(vec3(1.0, 0.62, 0.32), vec3(0.93, 0.40, 0.17), smoothstep(0.1, 0.6, theta));
    col = mix(col, fineCol, fine * ringFade * 0.75 * (1.0 - smoothstep(0.6, 1.3, theta)));

    float rand1;
    float strokes = dashedRings(rc, RINGS, theta, phi, 0.13, 0.07, 0.11, rand1);
    vec3 mainCol = mix(vec3(0.98, 0.50, 0.20), vec3(0.92, 0.32, 0.13), smoothstep(0.1, 0.5, theta));
    mainCol = mix(mainCol, vec3(0.80, 0.13, 0.09), smoothstep(0.5, 1.3, theta));
    mainCol *= mix(0.9, 1.1, rand1);
    col = mix(col, mainCol, strokes * ringFade);

    col = mix(col, vec3(1.0, 0.86, 0.64), horizon * 0.6);

    col += vec3(1.0, 0.85, 0.6) * exp(-theta * 9.0) * 0.5;
    col += vec3(1.0, 0.6, 0.3) * exp(-theta * 2.5) * 0.12;

    vec3 cellPos = dir * 140.0;
    vec3 cell = floor(cellPos);
    float hc = hash31(cell);
    vec3 jitter = vec3(hash31(cell + 1.3), hash31(cell + 7.1), hash31(cell + 3.7)) - 0.5;
    float spark = step(0.96, hc) * (1.0 - smoothstep(0.0, 0.18, length(fract(cellPos) - 0.5 - jitter * 0.6)));
    spark *= 0.5 + 0.5 * sin(Time * 4.0 + hc * 60.0);
    col += vec3(1.0, 0.8, 0.45) * spark * (1.0 - smoothstep(0.2, 1.4, theta)) * 0.6;

    fragColor = vec4(clamp(col, 0.0, 1.0), Intensity);
}
