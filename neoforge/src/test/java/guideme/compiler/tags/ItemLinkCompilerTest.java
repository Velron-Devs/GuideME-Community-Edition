package guideme.compiler.tags;

import static org.assertj.core.api.Assertions.assertThat;

import net.minecraft.server.MinecraftServer;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(EphemeralTestServerProvider.class)
class ItemLinkCompilerTest {

    public ItemLinkCompilerTest(MinecraftServer server) {
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "<ItemLink id='minecraft:stick' />                              | Stick",
            "<ItemLink id='minecraft:stick' optional={false} />             | No page found for item minecraft:stick",
            "<ItemLink id='guideme:guide' />                                | No page found for item guideme:guide",
            "<ItemLink id='guideme:guide' optional />                       | Guide",
            "<ItemLink id='not_installed:item' />                           | Missing item: not_installed:item",
            "<ItemLink id='not_installed:item' fallback='Some other item' /> | Some other item",
            "<ItemLink id='minecraft:stick' fallback='Some other item' />   | Stick",
    }, quoteCharacter = '`')
    void testText(String markdown, String expected) {
        var page = TestPages.compile("See " + markdown + "\n", new ItemLinkCompiler());

        assertThat(page.document().getTextContent()).contains(expected);
    }
}
