#version 150

uniform sampler2D DiffuseSampler;

in vec2 texCoord;
out vec4 fragColor;

void main() { // todo: implement new shader for mandom
    vec3 mandomColor = vec3(1.0, 0.39, 0.58); // #ff6496
    vec4 baseColor = texture(DiffuseSampler, texCoord);
    float tintStrength = 0.35;

    fragColor = vec4(mix(baseColor.rgb, mandomColor, tintStrength), baseColor.a);
}
