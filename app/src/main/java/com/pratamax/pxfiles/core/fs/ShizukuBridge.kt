package com.pratamax.pxfiles.core.fs

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

data class ShellResult(
    val exitCode: Int,
    val stdout: String,
    val stderr: String
)

object ShizukuBridge {

    fun isBinderAlive(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun hasPermission(): Boolean = runCatching {
        if (!isBinderAlive()) return false
        if (Shizuku.isPreV11()) return false
        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    fun isReady(): Boolean = isBinderAlive() && hasPermission()

    fun requestPermission(requestCode: Int) {
        runCatching {
            if (isBinderAlive() && !hasPermission()) {
                Shizuku.requestPermission(requestCode)
            }
        }
    }

    fun exec(command: String): ShellResult {
        if (!isReady()) {
            return ShellResult(-1, "", "Shizuku belum aktif atau belum diizinkan.")
        }
        return runCatching {
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            method.isAccessible = true
            val process = method.invoke(
                null,
                arrayOf("sh", "-c", command),
                null,
                null
            ) as Process
            readProcess(process)
        }.getOrElse { err ->
            ShellResult(-1, "", err.message ?: "Gagal menjalankan perintah Shizuku.")
        }
    }

    internal fun readProcess(process: Process): ShellResult {
        val stdout = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
        val stderr = BufferedReader(InputStreamReader(process.errorStream)).use { it.readText() }
        val exitCode = process.waitFor()
        return ShellResult(exitCode, stdout, stderr)
    }
}

object RootBridge {
    @Volatile
    private var cachedRootCheck: Boolean? = null

    fun isRootAvailable(forceRefresh: Boolean = false): Boolean {
        if (!forceRefresh && cachedRootCheck != null) return cachedRootCheck == true
        val available = runCatching {
            val proc = ProcessBuilder("su", "-c", "id").start()
            val out = ShizukuBridge.readProcess(proc)
            out.exitCode == 0 && out.stdout.contains("uid=0")
        }.getOrDefault(false)
        cachedRootCheck = available
        return available
    }

    fun exec(command: String): ShellResult {
        return runCatching {
            val proc = ProcessBuilder("su", "-c", command).start()
            ShizukuBridge.readProcess(proc)
        }.getOrElse { err ->
            ShellResult(-1, "", err.message ?: "Gagal menjalankan perintah root.")
        }
    }
}
