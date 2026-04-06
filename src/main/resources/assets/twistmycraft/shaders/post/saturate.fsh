#version 150

uniform sampler2D InSampler;

in vec2 texCoord;

layout(std140) uniform SaturateConfig {
    float Saturation;
};

out vec4 fragColor;

const vec3 Gray = vec3(0.3, 0.59, 0.11);

void main() {
    vec4 inTexel = texture(InSampler, texCoord);

    float luma = dot(inTexel.rgb, Gray);
    vec3 chroma = inTexel.rgb - luma;
    vec3 outColor = (chroma * Saturation) + luma;

    fragColor = vec4(outColor, 1.0);
}

