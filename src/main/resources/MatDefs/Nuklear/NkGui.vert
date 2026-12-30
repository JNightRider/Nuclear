#import "Common/ShaderLib/GLSLCompat.glsllib"

uniform mat4 g_WorldViewProjectionMatrix;

attribute vec2 inPosition;
attribute vec2 inTexCoord;
attribute vec4 inColor;

varying vec2 texCoord;
varying vec4 vertexColor;

void main() {
    texCoord = vec2(
        inTexCoord.x,
        1.0 - inTexCoord.y
    );

    vertexColor = inColor;

    gl_Position = g_WorldViewProjectionMatrix
                * vec4(inPosition.xy, 0.0, 1.0);
}
