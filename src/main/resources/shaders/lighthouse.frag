#version 330 core

in vec2 vTexCoord;

out vec4 fragColor;

uniform bool isActive;

uniform sampler2D textures[2];

void main() {
    vec4 texColor;

    if (!isActive) {
       texColor  = texture(textures[0], vTexCoord);
    } else {
        texColor  = texture(textures[1], vTexCoord);
    }

    if (texColor.a < 0.01) {
        discard;
    }

    fragColor = texColor;
}