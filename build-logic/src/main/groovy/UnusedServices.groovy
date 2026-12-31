import java.nio.file.FileSystems
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.FileTime

/**
 * ProGuard takes out classes of the libraries, but leaves their names in
 * META-INF/services, where NeoForge and Java's ServiceLoader look for them.
 */
class UnusedServices {
    static void removeFrom(File jar) {
        FileSystems.newFileSystem(jar.toPath(), (ClassLoader) null).withCloseable { zip ->
            def services = zip.getPath('META-INF/services')
            if (!Files.isDirectory(services)) {
                return
            }
            Files.list(services).withCloseable { it.sorted().toList() }.each { Path file ->
                def names = Files.readAllLines(file).collect { it.replaceFirst('#.*', '').trim() }.findAll()
                def kept = names.findAll { Files.exists(zip.getPath(it.replace('.', '/') + '.class')) }
                if (kept == names) {
                    return
                }
                // The same date as before, so that the same code gives the same jar
                FileTime date = Files.getLastModifiedTime(file)
                if (kept) {
                    Files.writeString(file, kept.join('\n') + '\n')
                    Files.setLastModifiedTime(file, date)
                } else {
                    Files.delete(file)
                }
            }
        }
    }
}
