import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import platform.posix.fread
import platform.posix.pclose
import platform.posix.popen
import kotlin.system.exitProcess

@OptIn(ExperimentalForeignApi::class)
fun run(vararg cmd: String): String {
    // popen goes through a shell, so quote every argument
    val command = cmd.joinToString(" ") { "'" + it.replace("'", "'\\''") + "'" }
    val pipe = popen(command, "r") ?: error("Could not start: $command")

    val output = ArrayList<Byte>()
    val buffer = ByteArray(4096)
    buffer.usePinned { pinned ->
        while (true) {
            val n = fread(pinned.addressOf(0), 1.convert(), buffer.size.convert(), pipe).toInt()
            if (n <= 0) break
            for (i in 0 until n) output.add(buffer[i])
        }
    }

    val status = pclose(pipe)
    check(status == 0) { "$command failed (wait status $status)" }
    return output.toByteArray().decodeToString().trim()
}

val REGEX = Regex("\"(.+):(.+):(.+)\"")
val clipboard = run("wl-paste")

fun main() {
    println("clip: $clipboard")
    val matches = REGEX.findAll(clipboard).toList()

    println("Matches: $matches")

    if (matches.isEmpty()) {
        run("kdialog", "--title", "Catalogify", "--passivepopup", "Clipboard does not have a Gradle module :(")
        exitProcess(1)
    }

    val versionNames = mutableMapOf<String, String>()
    val libraries = mutableListOf<String>()

    for (match in matches) {
        val versionName = match.groupValues[1].substringAfterLast(".")
        versionNames[versionName] = match.groupValues[3]
        libraries.add("${match.groupValues[2]} = { \"module\" = \"${match.groupValues[1]}:${match.groupValues[2]}\", version.ref = \"${versionName}\" }")
    }

    val clipboardOutput = buildString {
        if (versionNames.isNotEmpty()) {
            appendLine("[versions]")
            for ((versionName, versionTarget) in versionNames) {
                appendLine(versionName + " = \"$versionTarget\"")
            }
        }
        appendLine()
        appendLine("[libraries]")
        for (library in libraries) {
            appendLine(library)
        }
    }

    run(
        "wl-copy",
        clipboardOutput
    )

    run("kdialog", "--title", "Catalogify", "--passivepopup", "Converted to Gradle libs.versions.toml!")
}