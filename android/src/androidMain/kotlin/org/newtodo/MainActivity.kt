package org.newtodo

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.lifecycleScope
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.newtodo.data.NewTodoDatabase
import org.newtodo.data.buildDatabase
import org.newtodo.ui.NewTodoApp

class MainActivity : ComponentActivity() {
    private lateinit var db: NewTodoDatabase
    private var vm: NewTodoViewModel? = null

    // SAF 待回调：expect 函数被调用时记下回调，启动器返回结果后再触发
    private var pendingImage: ((String?) -> Unit)? = null
    private var pendingCsv: ((String?) -> Unit)? = null
    private var pendingCsvExport: Boolean = false
    // 导出：用户选定的目标目录（tree uri），本地导出完成后回拷过去
    private var pendingExportTree: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 系统栏保持全透明：让清单主题色/背景图一直铺到状态栏与导航栏后面。
        // 默认的 auto() 会在浅色模式下给状态栏叠一层半透明白，背景图透不出来。
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        AppContext.application = applicationContext
        db = buildDatabase(
            dbPath = getDatabasePath("newtodo.db").absolutePath,
            platformContext = applicationContext,
        )
        val settingsFile = File(filesDir, "settings.json")
        setContent {
            val viewModel = remember {
                NewTodoViewModel(
                    db,
                    settingsFile.absolutePath,
                    device = "android",
                ).also { vm = it }
            }
            LaunchedEffect(Unit) { viewModel.load() }

            // ---- SAF 启动器 ----
            // 选图：GetContent 返回 content uri，复制进应用私有目录（SAF 授权是临时的，必须落地）。
            // 复制放 IO 线程：大图在主线程复制会卡顿甚至 ANR
            val getImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
                val cb = pendingImage
                pendingImage = null
                if (uri == null) {
                    cb?.invoke(null)
                } else {
                    lifecycleScope.launch(Dispatchers.IO) {
                        val path = copyImageToAppDir(uri)
                        withContext(Dispatchers.Main) { cb?.invoke(path) }
                    }
                }
            }
            // 选目录：导入=把目录内 CSV 拷到本地再交给导入器；导出=先写本地，结束后再回拷。
            // 目录枚举/复制同样放 IO 线程，避免主线程磁盘 IO
            val openTree = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
                if (uri == null) {
                    pendingExportTree = null
                    pendingCsv?.invoke(null)
                    pendingCsv = null
                    return@rememberLauncherForActivityResult
                }
                runCatching {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                    )
                }
                val cb = pendingCsv
                pendingCsv = null
                if (pendingCsvExport) {
                    pendingExportTree = uri
                    lifecycleScope.launch(Dispatchers.IO) {
                        val work = File(cacheDir, "newtodo_export").apply { deleteChildren(); mkdirs() }
                        withContext(Dispatchers.Main) { cb?.invoke(work.absolutePath) }
                    }
                } else {
                    lifecycleScope.launch(Dispatchers.IO) {
                        val work = File(cacheDir, "newtodo_import").apply { deleteChildren(); mkdirs() }
                        val copied = copyCsvFromTree(uri, work)
                        withContext(Dispatchers.Main) { cb?.invoke(if (copied > 0) work.absolutePath else null) }
                    }
                }
            }

            // 把启动器接到 expect 实现
            AndroidPickers.pickImage = { cb ->
                pendingImage = cb
                getImage.launch("image/*")
            }
            AndroidPickers.pickCsvDir = { isExport, cb ->
                pendingCsv = cb
                pendingCsvExport = isExport
                openTree.launch(null)
            }
            // 导出写盘真正结束后（VM 回调），把临时目录的 CSV 回拷到用户选的 SAF 目录。
            // 不能靠监听 ioMessage 判断结束：VM 会先写「导出中...」，那时文件还没写完。
            AndroidPickers.finishCsvWork = { isExport ->
                val tree = if (isExport) pendingExportTree else null
                pendingExportTree = null
                if (tree != null) {
                    lifecycleScope.launch(Dispatchers.IO) {
                        val n = copyCsvToTree(tree, File(cacheDir, "newtodo_export"))
                        withContext(Dispatchers.Main) {
                            viewModel.ioMessage.value =
                                if (n > 0) "已导出 $n 个文件到所选目录" else "导出失败：无法写入所选目录"
                        }
                    }
                }
            }

            // 只处理键盘避让；状态栏/导航栏由 UI 层按页面背景自行避让，
            // 这样清单背景图才能铺到状态栏与导航栏后面
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .semantics { testTagsAsResourceId = true },
            ) {
                NewTodoApp(viewModel)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        vm?.close()
        runCatching { db.close() }
    }

    // ---- SAF 辅助 ----

    /** 把 content uri 指向的图片复制到 filesDir/custom-backgrounds，返回本地路径 */
    private fun copyImageToAppDir(uri: Uri): String? = runCatching {
        val dir = File(filesDir, "custom-backgrounds").apply { mkdirs() }
        val mime = contentResolver.getType(uri) ?: "image/*"
        val ext = when {
            mime.contains("png") -> "png"
            mime.contains("webp") -> "webp"
            mime.contains("gif") -> "gif"
            else -> "jpg"
        }
        val out = File(dir, "bg_${System.currentTimeMillis()}.$ext")
        contentResolver.openInputStream(uri)!!.use { input ->
            out.outputStream().use { input.copyTo(it) }
        }
        out.absolutePath
    }.getOrNull()

    /** 枚举 tree uri 目录下所有 .csv，复制到本地目录；返回复制数量 */
    private fun copyCsvFromTree(tree: Uri, dest: File): Int {
        val resolver = contentResolver
        val rootId = try { DocumentsContract.getTreeDocumentId(tree) } catch (_: Exception) { return 0 }
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, rootId)
        var count = 0
        resolver.query(
            children,
            arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME),
            null, null, null,
        )?.use { c ->
            while (c.moveToNext()) {
                val name = c.getString(1) ?: continue
                if (!name.endsWith(".csv", ignoreCase = true)) continue
                val childUri = DocumentsContract.buildDocumentUriUsingTree(tree, c.getString(0))
                runCatching {
                    resolver.openInputStream(childUri)!!.use { input ->
                        File(dest, name).outputStream().use { input.copyTo(it) }
                    }
                    count++
                }
            }
        }
        return count
    }

    /** 把本地目录下所有 .csv 写入 tree uri 目录；返回写入数量 */
    private fun copyCsvToTree(tree: Uri, src: File): Int {
        val resolver = contentResolver
        // createDocument 的父节点必须是 tree 下的 root document URI，
        // 直接传 tree URI 会被 externalstorage provider 拒绝（实测报 Invalid URI）
        val rootId = try { DocumentsContract.getTreeDocumentId(tree) } catch (_: Exception) { return 0 }
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, rootId)
        // 先索引目标目录里的同名文档：同名时直接截断覆盖。
        // createDocument 遇同名不覆盖而是自动改名「xxx (1).csv」，
        // 重复导出后再导入会把副本当成新清单，数据成倍复制
        val existing = HashMap<String, Uri>()
        runCatching {
            val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, rootId)
            resolver.query(
                children,
                arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null, null, null,
            )?.use { c ->
                while (c.moveToNext()) {
                    val name = c.getString(1) ?: continue
                    existing[name] = DocumentsContract.buildDocumentUriUsingTree(tree, c.getString(0))
                }
            }
        }
        var count = 0
        src.listFiles { f -> f.isFile && f.name.endsWith(".csv", ignoreCase = true) }?.forEach { file ->
            runCatching {
                val doc = existing[file.name]
                    ?: DocumentsContract.createDocument(resolver, parent, "text/csv", file.name)
                    ?: return@runCatching
                // "wt" = 写入并截断，覆盖旧内容
                resolver.openOutputStream(doc, "wt")!!.use { out -> file.inputStream().use { it.copyTo(out) } }
                count++
            }
        }
        return count
    }

    private fun File.deleteChildren() {
        listFiles()?.forEach { it.delete() }
    }
}
