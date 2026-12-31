package guideme.compiler.tags;

import static org.assertj.core.api.Assertions.assertThat;

import guideme.MinecraftExtension;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftExtension.class)
class ItemLinkCompilerTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "<ItemLink id='minecraft:stick' />                              | Stick",
            "<ItemLink id='minecraft:stick' optional={false} />             | No page found for item minecraft:stick",
            "<ItemLink id='guideme:guide' />                                | No page found for item guideme:guide",
            "<ItemLink id='not_installed:item' />                           | Missing item: not_installed:item",
            "<ItemLink id='not_installed:item' fallback='Some other item' /> | Some other item",
            "<ItemLink id='minecraft:stick' fallback='Some other item' />   | Stick",
    }, quoteCharacter = '`')
    void testText(String markdown, String expected) {
        var page = TestPages.compile("See " + markdown + "\n", new ItemLinkCompiler());

        assertThat(page.document().getTextContent()).contains(expected);
    }

    @Test
    void testOptionalPage() {
        var page = TestPages.compile("See <ItemLink id='guideme:guide' optional />\n", new ItemLinkCompiler());

        // Mods are not translated in the unit tests of every loader
        var item = BuiltInRegistries.ITEM.get(ResourceLocation.parse("guideme:guide"));
        assertThat(page.document().getTextContent()).contains(item.getDescription().getString());
    }
}
