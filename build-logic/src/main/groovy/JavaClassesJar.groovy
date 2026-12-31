import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Nested
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.jvm.toolchain.JavaLauncher

import java.nio.file.FileSystems
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Copies Java's own classes to a jar, for ProGuard to look at. It used to read
 * the jmods folder of the JDK, but many builds of Java 24 and later come
 * without one (JEP 493).
 */
@CacheableTask
abstract class JavaClassesJar extends DefaultTask {
    @Nested
    abstract Property<JavaLauncher> getJavaLauncher()

    @OutputFile
    abstract RegularFileProperty getOutput()

    @TaskAction
    void copy() {
        def javaHome = javaLauncher.get().metadata.installationPath.asFile.absolutePath
        def written = new HashSet<String>()
        FileSystems.newFileSystem(URI.create('jrt:/'), ['java.home': javaHome]).withCloseable { runtime ->
            new ZipOutputStream(output.get().asFile.newOutputStream()).withCloseable { zip ->
                zip.level = 1
                Files.list(runtime.getPath('/modules')).withCloseable { it.sorted().toList() }.each { module ->
                    def name = module.fileName.toString()
                    if (!name.startsWith('java.') && !(name in ['jdk.unsupported', 'jdk.management'])) {
                        return
                    }
                    Files.walk(module).withCloseable { it.sorted().toList() }.each { file ->
                        def path = module.relativize(file).toString()
                        if (path.endsWith('.class') && path != 'module-info.class' && written.add(path)) {
                            // Always the same date, so that the same Java gives the same jar
                            zip.putNextEntry(new ZipEntry(path).tap { time = 0 })
                            Files.copy(file, zip)
                            zip.closeEntry()
                        }
                    }
                }
            }
        }
    }
}
