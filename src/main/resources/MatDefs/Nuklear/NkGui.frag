#import "Common/ShaderLib/GLSLCompat.glsllib"

uniform sampler2D m_ColorMap;
uniform bool m_GammaCorrection;

varying vec2 texCoord;
varying vec4 vertexColor;

vec3 srgbToLinear(vec3 c) {
    vec3 low = c / 12.92;
    vec3 high = pow(
        (c + 0.055) / 1.055,
        vec3(2.4)
    );

    return mix(
        low,
        high,
        step(vec3(0.04045), c)
    );
}

void main() {
    vec4 tex = texture2D(m_ColorMap, texCoord);
    vec4 color = vertexColor * tex;

    if (m_GammaCorrection) {
        color.rgb = srgbToLinear(color.rgb);
    }
    gl_FragColor = color;
}