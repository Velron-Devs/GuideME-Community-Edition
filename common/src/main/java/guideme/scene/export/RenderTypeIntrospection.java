package guideme.scene.export;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class RenderTypeIntrospection {
    private static final Logger LOG = LoggerFactory.getLogger(RenderTypeIntrospection.class);

    /**
     * Vanilla fragment shaders (by path prefix) that discard fragments with alpha < 0.1 without using the ALPHA_CUTOUT
     * define.
     */
    private static final List<String> HARDCODED_ALPHA_TEST_SHADERS = List.of(
            "core/rendertype_text",
            "core/particle",
            "core/glint",
            "core/rendertype_crumbling");

    private RenderTypeIntrospection() {
    }

    public static List<Sampler> getSamplers(RenderType type) {

        var binding = type.state.textures.get("Sampler0");
        if (binding != null) {
            var textureId = binding.location();
            var texture = Minecraft.getInstance().getTextureManager().getTexture(textureId).getTexture();
            var sampler = binding.sampler().get();
            // The web viewer uses this for magnification, so base it on the mag filter. The block atlas samplers
            // use LINEAR only for minification (mipmapping) and NEAREST for magnification.
            var blur = sampler != null && sampler.getMagFilter() != FilterMode.NEAREST;
            var useMipmaps = texture.getMipLevels() > 1;

            return List.of(new Sampler(textureId, blur, useMipmaps));
        }

        return List.of();
    }

    /**
     * Derives how the shaders of a pipeline process geometry from the pipeline definition. This mirrors the logic found
     * in the vanilla core shaders.
     */
    public static ShaderInfo getShaderInfo(RenderPipeline pipeline) {
        var defines = pipeline.getShaderDefines();
        var samplers = pipeline.getSamplers();

        // Entity and item shaders apply directional lighting based on the Lighting uniform
        var usesDirectionalLight = pipeline.getUniforms().stream().anyMatch(u -> u.name().equals("Lighting"))
                && !defines.flags().contains("NO_CARDINAL_LIGHTING");
        Lighting lighting;
        if (usesDirectionalLight) {
            lighting = Lighting.DIFFUSE;
        } else if (samplers.contains("Sampler2")) {
            lighting = Lighting.LIGHTMAP;
        } else {
            lighting = Lighting.NONE;
        }

        return new ShaderInfo(
                lighting,
                getAlphaTest(pipeline),
                pipeline.getVertexFormat().contains(VertexFormatElement.COLOR),
                samplers.contains("Sampler0"));
    }

    private static float getAlphaTest(RenderPipeline pipeline) {
        var alphaCutout = pipeline.getShaderDefines().values().get("ALPHA_CUTOUT");
        if (alphaCutout != null) {
            try {
                return Float.parseFloat(alphaCutout);
            } catch (NumberFormatException e) {
                LOG.warn("Failed to parse ALPHA_CUTOUT value {} of pipeline {}", alphaCutout, pipeline.getLocation());
            }
        }

        // Some vanilla fragment shaders discard with a hardcoded threshold
        var fragmentShader = pipeline.getFragmentShader();
        if (fragmentShader.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)
                && HARDCODED_ALPHA_TEST_SHADERS.stream().anyMatch(fragmentShader.getPath()::startsWith)) {
            return 0.1f;
        }

        return 0;
    }

    public record Sampler(Identifier texture, boolean blur, boolean mipmap) {
    }

    public enum Lighting {
        /**
         * Lighting is pre-baked into the vertex colors by sampling the lightmap.
         */
        LIGHTMAP,
        /**
         * Directional diffuse lighting is applied based on the vertex normals.
         */
        DIFFUSE,
        NONE
    }

    /**
     * @param alphaTest Fragments with an alpha below this value are discarded. 0 means no alpha test.
     */
    public record ShaderInfo(Lighting lighting, float alphaTest, boolean vertexColor, boolean textured) {
    }
}
