import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.nio.charset.Charset
import java.nio.file.Files
import java.nio.file.Paths
import kotlin.system.exitProcess


object Kox {
    @Throws(IOException::class)
    @JvmStatic
    fun main(args: Array<String>) {
        if (args.size > 1) {
            println("Usage: jkox [script]")
            exitProcess(64)
        } else if (args.size == 1) {
            runFile(args[0])
        } else {
            runPrompt()
        }
    }

    @Throws(IOException::class)
    private fun runFile(path: String) {
        val bytes = Files.readAllBytes(Paths.get(path))
        run(String(bytes, Charset.defaultCharset()))
        if (hadError) exitProcess(65)
    }


    private fun run(source: String) {
        val scanner = Scanner(source)
        val tokens: MutableList<Token> = scanner.scanTokens()

        // For now, just print the tokens.
        for (token in tokens) {
            println(token)
        }
    }

    var hadError = false

    fun report(
        line: Int, where: String?,
        message: String?
    ) {
        System.err.println("[line " + line + "] Error" + where + ": " + message)
        hadError = true
        }

    fun error(line: Int, message: String?) {
        report(line, "", message)
    }

    @Throws(IOException::class)
    private fun runPrompt() {
        val input: InputStreamReader = InputStreamReader(System.`in`)
        val reader = BufferedReader(input)

        while (true) {
            print("> ")
            val line = reader.readLine()
            if (line == null) break
            run(line)
            hadError = false
        }
    }
}
