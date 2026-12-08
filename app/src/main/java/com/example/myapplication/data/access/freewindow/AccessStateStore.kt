package com.example.myapplication.data.access.freewindow

import android.content.Context
import android.util.Log
import com.google.android.gms.auth.blockstore.Blockstore
import com.google.android.gms.auth.blockstore.RetrieveBytesRequest
import com.google.android.gms.auth.blockstore.StoreBytesData
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.coroutines.resume

private const val TAG = "AccessStateStore"

/**
 * Persists [FreeWindowState] where it can outlive uninstall + reinstall.
 *
 *  - Block Store (Google Play services) is the copy meant to survive reinstall. If Play services is
 *    missing or the call fails we just carry on with the local copy.
 *  - SharedPreferences is a local mirror. Auto Backup keeps ONLY this file (see the backup rules), so it can
 *    come back after a reinstall on phones with Google backup on; nothing else, and nothing of ours is sent
 *    to any server.
 *
 * Both copies are signed (HMAC) so hand-edited data is ignored rather than trusted.
 */
class AccessStateStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("free_window_v1", Context.MODE_PRIVATE)

    // ── Local mirror ──────────────────────────────────────────────────

    fun loadLocal(): FreeWindowState? = decode(prefs.getString(KEY, null))

    fun saveLocal(state: FreeWindowState) {
        prefs.edit().putString(KEY, encode(state)).apply()
    }

    // ── Block Store ───────────────────────────────────────────────────

    /** What a Block Store read found. [Failed] = Play services missing or the call errored. */
    sealed class BlockStoreRead {
        data class Ok(val state: FreeWindowState?) : BlockStoreRead()
        object Failed : BlockStoreRead()
    }

    suspend fun loadBlockStore(): BlockStoreRead = try {
        val request = RetrieveBytesRequest.Builder().setKeys(listOf(KEY)).build()
        val bytes = Blockstore.getClient(appContext).retrieveBytes(request).await()
            ?.blockstoreDataMap?.get(KEY)?.bytes
        Log.d(TAG, "Block Store read: ${bytes?.size ?: "nothing stored"} bytes")
        BlockStoreRead.Ok(decode(bytes?.toString(Charsets.UTF_8)))
    } catch (t: Throwable) {
        Log.d(TAG, "Block Store read failed: ${t.message}")
        BlockStoreRead.Failed
    }

    suspend fun saveBlockStore(state: FreeWindowState) {
        try {
            val data = StoreBytesData.Builder()
                .setKey(KEY)
                .setBytes(encode(state).toByteArray(Charsets.UTF_8))
                .setShouldBackupToCloud(false)      // device-local: no cloud copy of child data
                .build()
            val written = Blockstore.getClient(appContext).storeBytes(data).await()
            Log.d(TAG, "Block Store write ok: $written bytes")
        } catch (t: Throwable) {
            Log.w(TAG, "Block Store write failed: ${t.message}")
        }
    }

    // ── Signing ───────────────────────────────────────────────────────

    private fun mac(payload: String): String {
        val m = Mac.getInstance("HmacSHA256")
        m.init(SecretKeySpec("vedaavi.free-window.v1".toByteArray(), "HmacSHA256"))
        return m.doFinal(payload.toByteArray()).joinToString("") { "%02x".format(it) }
    }

    internal fun encode(s: FreeWindowState): String {
        val payload = listOf(s.firstOpenAt, s.claimedAt ?: "", s.lastSeenAt, s.claimModuleId ?: "").joinToString("|")
        return "$payload|${mac(payload)}"
    }

    internal fun decode(raw: String?): FreeWindowState? {
        if (raw == null) return null
        val cut = raw.lastIndexOf('|')
        if (cut < 0) return null
        val payload = raw.substring(0, cut)
        if (mac(payload) != raw.substring(cut + 1)) return null
        val parts = payload.split("|", limit = 4)
        if (parts.size < 4) return null
        val first = parts[0].toLongOrNull() ?: return null
        val last = parts[2].toLongOrNull() ?: return null
        val claimedAt = parts[1].toLongOrNull()
        val module = parts[3].ifEmpty { null }
        return FreeWindowState(first, if (claimedAt == null) null else module, claimedAt, last)
    }

    private companion object { const val KEY = "free_window_v1" }
}

private suspend fun <T> Task<T>.await(): T? = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { if (cont.isActive) cont.resume(it) }
    addOnFailureListener { if (cont.isActive) cont.resumeWith(Result.failure(it)) }
    addOnCanceledListener { if (cont.isActive) cont.resume(null) }
}
