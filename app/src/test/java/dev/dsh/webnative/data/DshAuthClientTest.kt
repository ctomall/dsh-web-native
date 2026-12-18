package dev.dsh.webnative.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress
import java.net.ServerSocket
import kotlin.concurrent.thread

class DshAuthClientTest {
    @Test
    fun exchangesEntryUrlTokenForAuthCookie() = runBlocking {
        val server = ServerSocket(0, 4, InetAddress.getByName("127.0.0.1"))
        val acceptThread = thread(isDaemon = true, name = "fake-dsh-auth") {
            while (!server.isClosed) {
                try {
                    val socket = server.accept()
                    thread(isDaemon = true) {
                        socket.use { conn ->
                            val reader = conn.getInputStream().bufferedReader()
                            val requestLine = reader.readLine() ?: return@use
                            while (true) {
                                val line = reader.readLine() ?: break
                                if (line.isEmpty()) break
                            }
                            val target = requestLine.split(' ').getOrNull(1).orEmpty()
                            val query = target.substringAfter('?', "")
                            val response = if (query == "token=good") {
                                "HTTP/1.1 303 See Other\r\n" +
                                    "Set-Cookie: dsh-auth-test=secret; Path=/; HttpOnly\r\n" +
                                    "Location: ./\r\nConnection: close\r\nContent-Length: 0\r\n\r\n"
                            } else {
                                "HTTP/1.1 401 Unauthorized\r\nConnection: close\r\nContent-Length: 0\r\n\r\n"
                            }
                            conn.getOutputStream().use { it.write(response.toByteArray(Charsets.US_ASCII)); it.flush() }
                        }
                    }
                } catch (_: Exception) {
                    if (server.isClosed) break
                }
            }
        }
        try {
            val base = "http://127.0.0.1:${server.localPort}"
            val connection = DshAuthClient().exchangeEntryUrl("$base/?token=good")
            assertEquals(base, connection.baseUrl)
            assertEquals("dsh-auth-test=secret", connection.cookie)

            var failed = false
            try {
                DshAuthClient().exchangeEntryUrl("$base/?token=bad")
            } catch (e: Exception) {
                failed = true
                assertTrue(e.message.orEmpty().contains("HTTP 401"))
            }
            assertTrue("bad token should fail", failed)
        } finally {
            server.close()
            acceptThread.join(1000)
        }
    }
}
