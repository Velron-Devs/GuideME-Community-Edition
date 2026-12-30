import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Nested
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.jvm.toolchain.JavaLauncher
import org.gradle.work.DisableCachingByDefault

import java.util.concurrent.TimeUnit

/**
 * Starts a real Fabric server, as a player would install it, with the finished
 * jars in its mods folder, and stops it once it is ready. Fails if it does not
 * get that far. Fabric's launcher downloads Minecraft into the server's folder
 * the first time.
 */
@DisableCachingByDefault(because = 'It only checks')
abstract class ServerStartCheck extends DefaultTask {
    /** Fabric's server launcher. */
    @Classpath
    abstract ConfigurableFileCollection getLauncher()

    @InputFiles
    @PathSensitive(PathSensitivity.NAME_ONLY)
    abstract ConfigurableFileCollection getMods()

    @Input
    abstract Property<String> getMinecraftVersion()

    @Input
    abstract Property<String> getLoaderVersion()

    @Input
    abstract Property<Integer> getTimeoutMinutes()

    @Nested
    abstract Property<JavaLauncher> getJavaLauncher()

    @Internal
    abstract DirectoryProperty getServerDirectory()

    ServerStartCheck() {
        timeoutMinutes.convention(5)
    }

    @TaskAction
    void check() {
        def server = serverDirectory.get().asFile
        // What an earlier run left, except for the downloads
        ['world', 'logs', 'mods', 'config', 'crash-reports'].each { new File(server, it).deleteDir() }

        def modsDirectory = new File(server, 'mods')
        modsDirectory.mkdirs()
        mods.files.each { new File(modsDirectory, it.name).bytes = it.bytes }

        new File(server, 'eula.txt').text = 'eula=true\n'
        // Port 0: any that is free
        new File(server, 'server.properties').text =
                'online-mode=false\nserver-port=0\nlevel-type=minecraft\\:flat\n'
        def launcherSettings = new File(server, 'launcher')
        launcherSettings.mkdirs()
        new File(launcherSettings, 'install.properties').text =
                "fabric-loader-version=${loaderVersion.get()}\ngame-version=${minecraftVersion.get()}\n"

        def classpath = (launcher.files + launcherSettings)*.absolutePath.join(File.pathSeparator)
        def command = [javaLauncher.get().executablePath.asFile.absolutePath, '-Xmx1G']
        // Trust the certificates that Gradle was told to: an antivirus that
        // inspects HTTPS puts its own only among the ones of Windows.
        def trustStoreType = System.getProperty('javax.net.ssl.trustStoreType')
        if (trustStoreType) {
            command.add("-Djavax.net.ssl.trustStoreType=$trustStoreType".toString())
        }
        command.addAll(['-cp', classpath, 'net.fabricmc.installer.ServerLauncher', 'nogui'])
        def process = new ProcessBuilder(command)
                .directory(server)
                .redirectErrorStream(true)
                .start()

        def output = Collections.synchronizedList(new ArrayList<String>())
        def ready = false
        def reader = Thread.start {
            process.inputStream.eachLine { line ->
                output.add(line)
                if (!ready && line =~ /Done \([\d.,]+s\)!/) {
                    ready = true
                    process.outputStream.write('stop\n'.bytes)
                    process.outputStream.flush()
                }
            }
        }

        def finished
        try {
            finished = process.waitFor(timeoutMinutes.get(), TimeUnit.MINUTES)
        } finally {
            process.destroyForcibly()
        }
        reader.join(10_000)

        if (!finished || !ready || process.exitValue() != 0) {
            def reason = !finished ? "did not finish in ${timeoutMinutes.get()} minutes"
                    : !ready ? 'closed before it was ready' : "ended with code ${process.exitValue()}"
            throw new GradleException("The server ${reason}. The end of its output:\n"
                    + output.takeRight(80).join('\n'))
        }
        logger.lifecycle("A server with Fabric Loader ${loaderVersion.get()} and ${mods.files*.name.join(', ')} started and stopped.")
    }
}
