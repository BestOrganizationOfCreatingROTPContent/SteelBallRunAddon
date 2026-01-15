#version 150

//uniform sampler2D DiffuseSampler;
//uniform float Time;
//uniform vec2 OutSize;

in vec2 texCoord;
out vec4 fragColor;

void main() { // todo: implement new shader for mandom
    vec2 uv = texCoord;
    vec3 mandomColor = vec3(1.0, 0.39, 0.58); // #ff6496

    fragColor = vec4(mandomColor, 1.0);
}