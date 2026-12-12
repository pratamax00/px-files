package com.pratamax.pxfiles.core.ops

import androidx.compose.runtime.Immutable
import com.pratamax.pxfiles.core.fs.MultiTierFileSystem
import com.pratamax.pxfiles.core.fs.PathSafety
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ConflictPolicy {
    OVERWRITE,
    SKIP,
    KEEP_BOTH
}

enum class ClipboardMode {
    COPY,
    MOVE
}

@Immutable
data class FileClipboard(
    val mode: ClipboardMode,
    val sourcePaths: List<String>
)

@Immutable
data class OperationProgress(
    val isRunning: Boolean = false,
    val label: String = "",
    val currentFile: String = "",
    val completed: Int = 0,
    val total: Int = 0,
    val errorMessage: String? = null
) {
    val fraction: Float
        get() = if (total > 0) (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
}

object FileOpsStateHolder {
    private val _progress = MutableStateFlow(OperationProgress())
    val progress: StateFlow<OperationProgress> = _progress.asStateFlow()

    fun update(state: OperationProgress) {
        _progress.value = state
    }

    fun reset() {
        _progress.value = OperationProgress()
    }
}

class FileOpsEngine(private val fs: MultiTierFileSystem) {

    suspend fun executeTransfer(
        clipboard: FileClipboard,
        destDirPath: String,
        policy: ConflictPolicy,
        existingNamesInDest: Set<String>
    ): Result<Int> {
        val total = clipboard.sourcePaths.size
        var completed = 0
        val usedNames = existingNamesInDest.toMutableSet()

        FileOpsStateHolder.update(
            OperationProgress(
                isRunning = true,
                label = if (clipboard.mode == ClipboardMode.COPY) "Menyalin" else "Memindahkan",
                completed = 0,
                total = total
            )
        )

        val result = runCatching {
            for (srcPath in clipboard.sourcePaths) {
                val baseName = srcPath.trimEnd('/').substringAfterLast('/')
                var targetName = baseName
                if (targetName in usedNames) {
                    when (policy) {
                        ConflictPolicy.SKIP -> {
                            completed++
                            FileOpsStateHolder.update(
                                OperationProgress(true, label = "Melewati", currentFile = baseName, completed = completed, total = total)
                            )
                            continue
                        }
                        ConflictPolicy.KEEP_BOTH -> {
                            targetName = PathSafety.resolveKeepBothName(baseName, usedNames)
                        }
                        ConflictPolicy.OVERWRITE -> Unit
                    }
                }

                FileOpsStateHolder.update(
                    OperationProgress(
                        isRunning = true,
                        label = if (clipboard.mode == ClipboardMode.COPY) "Menyalin" else "Memindahkan",
                        currentFile = targetName,
                        completed = completed,
                        total = total
                    )
                )

                val opRes = if (clipboard.mode == ClipboardMode.COPY) {
                    fs.copy(srcPath, destDirPath, targetName)
                } else {
                    fs.move(srcPath, destDirPath, targetName)
                }
                opRes.getOrThrow()
                usedNames.add(targetName)
                completed++
            }
            completed
        }

        FileOpsStateHolder.reset()
        return result
    }
}
