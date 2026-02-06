import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.text.PDFTextStripper
import java.nio.file.Files
import java.nio.file.Paths
import kotlin.system.measureTimeMillis
import kotlinx.coroutines.*
import java.util.concurrent.Executors

fun main() = runBlocking {
    val startDir = Paths.get("/pdfs")
    // 並列数を100に設定
    val parallelCount = 100
    println("--- 🔥 限界突破モード: $parallelCount スレッドで特攻開始 ---")

    val targetFiles = Files.walk(startDir, 10)
        .filter { !Files.isDirectory(it) && it.fileName.toString() == "許可証.pdf" }
        .toList()

    println("処理対象: ${targetFiles.size} 件")

    // 固定100スレッドのプール
    val dispatcher = Executors.newFixedThreadPool(parallelCount).asCoroutineDispatcher()

    val totalTime = measureTimeMillis {
        val jobs = targetFiles.map { path ->
            async(dispatcher) {
                try {
                    // あえてメモリを食いそうな処理を強調
                    PDDocument.load(path.toFile()).use { doc ->
                        PDFTextStripper().getText(doc)
                    }
                } catch (e: Throwable) {
                    println("💥 撃沈: ${e.javaClass.simpleName}")
                    throw e // エラーを伝播させてクラッシュを誘発
                }
            }
        }
        jobs.awaitAll()
    }

    println("\n" + "=".repeat(40))
    println("奇跡的に完走: $totalTime ms")
    println("=".repeat(40))
}