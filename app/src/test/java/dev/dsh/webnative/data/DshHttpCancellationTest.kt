package dev.dsh.webnative.data

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger

class DshHttpCancellationTest {
    @Test
    fun watcherDisconnectsPromptlyWhenTheCallingJobIsCancelled(): Unit = runBlocking {
        val job = Job()
        val disconnected = CompletableDeferred<Unit>()
        val watcher = watchHttpCancellation(job) { disconnected.complete(Unit) }
        delay(60)
        assertEquals(false, disconnected.isCompleted)
        job.cancel()
        withTimeout(1_000) { disconnected.await() }
        watcher?.join()
    }

    @Test
    fun watcherDoesNotDisconnectAfterNormalCompletion(): Unit = runBlocking {
        val job = Job()
        val calls = AtomicInteger()
        val watcher = watchHttpCancellation(job) { calls.incrementAndGet() }
        job.complete()
        watcher?.join()
        delay(60)
        assertEquals(0, calls.get())
    }
}
