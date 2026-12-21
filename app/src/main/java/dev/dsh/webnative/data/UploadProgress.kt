package dev.dsh.webnative.data

/**
 * Throttle upload progress callbacks: report the first chunk, at most about
 * one per MiB, and always the last chunk when the total is known.
 */
internal fun shouldReportUploadProgress(
    sent: Long,
    lastReported: Long,
    total: Long,
    chunk: Int,
): Boolean = sent - lastReported >= 1_048_576L ||
    (total >= 0 && sent == total) ||
    sent == chunk.toLong()
