import { ExpScene } from "@generated/scene.ts";
import { ExpShaderLighting } from "@generated/scene/exp-shader-lighting.ts";

/**
 * How the shader of a material processes geometry, and how that translates into
 * properties of how we render it.
 */
export type ShaderProps = {
  /**
   * "lightmap" means the lighting is already pre-baked into the vertex colors.
   * This has the same effect as "none", since both will not apply additional
   * diffuse lighting.
   */
  lighting: "lightmap" | "diffuse" | "none";
  /**
   * Fragments with an alpha below this are discarded. 0 disables the test.
   */
  alphaTest: number;
  vertexColor: boolean;
  textured: boolean;
};

function convertLighting(lighting: ExpShaderLighting): ShaderProps["lighting"] {
  switch (lighting) {
    case ExpShaderLighting.LIGHTMAP:
      return "lightmap";
    case ExpShaderLighting.DIFFUSE:
      return "diffuse";
    case ExpShaderLighting.NONE:
      return "none";
  }
}

/**
 * Reads the shaders that the exporter described in the scene (see
 * SceneShaderInfo.java), by the name that materials reference them with.
 */
export default function loadShaderInfos(
  expScene: ExpScene,
): Map<string, ShaderProps> {
  const result = new Map<string, ShaderProps>();
  for (let i = 0; i < expScene.shadersLength(); i++) {
    const expShader = expScene.shaders(i);
    const name = expShader?.name();
    if (expShader && name) {
      result.set(name, {
        lighting: convertLighting(expShader.lighting()),
        alphaTest: expShader.alphaTest(),
        vertexColor: expShader.vertexColor(),
        textured: expShader.textured(),
      });
    }
  }
  return result;
}
