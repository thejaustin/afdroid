package dev.afdroid.data.remote

import dev.afdroid.data.remote.dto.IndexV1Dto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.head
import io.ktor.client.statement.bodyAsChannel
import io.ktor.utils.io.jvm.javaio.copyTo
import java.io.OutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FDroidApiClient @Inject constructor(
    private val client: HttpClient
) {
    /** Fetch and parse index-v1.json from a repo base URL. */
    suspend fun fetchIndex(repoBaseUrl: String): IndexV1Dto {
        val url = repoBaseUrl.trimEnd('/') + "/index-v1.json"
        return client.get(url).body()
    }

    /** Stream-download an APK to the given output stream, reporting progress. */
    suspend fun downloadApk(
        repoBaseUrl: String,
        apkName: String,
        out: OutputStream,
        onProgress: (bytesReceived: Long, totalBytes: Long) -> Unit = { _, _ -> }
    ) {
        val url = repoBaseUrl.trimEnd('/') + "/$apkName"

        // Get content-length first
        val totalBytes = runCatching {
            client.head(url).headers["Content-Length"]?.toLong() ?: -1L
        }.getOrDefault(-1L)

        var received = 0L
        client.get(url).bodyAsChannel().copyTo(out) { chunk ->
            received += chunk
            onProgress(received, totalBytes)
        }
    }
}
