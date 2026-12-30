package com.javiervav.librarycatalog.data.network

import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import okhttp3.Call
import okhttp3.Callback
import okhttp3.EventListener
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okio.Timeout
import kotlin.reflect.KClass

class CallAwaitTest {

    private val request = Request.Builder().url("https://example.org/").build()

    private fun response() = Response.Builder()
        .request(request)
        .protocol(Protocol.HTTP_1_1)
        .code(200)
        .message("OK")
        .build()

    @Test
    fun `await returns the response`() = runTest {
        val expected = response()
        val call = FakeCall(request) { callback, call -> callback.onResponse(call, expected) }

        assertSame(expected, call.await())
    }

    @Test
    fun `await throws the IOException of a failed call`() = runTest {
        val call = FakeCall(request) { callback, call ->
            callback.onFailure(call, IOException("no network"))
        }

        // Coroutines may recover the stack trace by copying the exception: compare the message.
        val thrown = assertFailsWith<IOException> { call.await() }

        assertEquals("no network", thrown.message)
    }

    @Test
    fun `cancelling the coroutine cancels the call`() = runTest {
        val call = FakeCall(request) { _, _ -> /* never completes */ }

        val job = async(start = CoroutineStart.UNDISPATCHED) { call.await() }
        assertEquals(false, call.isCanceled())
        job.cancel()

        assertTrue(call.isCanceled())
        assertTrue(job.isCancelled)
    }

    @Test
    fun `a response that arrives after the cancellation is closed`() = runTest {
        var callback: Callback? = null
        val call = FakeCall(request) { enqueued, _ -> callback = enqueued }
        val body = CloseTrackingBody()
        val job = async(start = CoroutineStart.UNDISPATCHED) { call.await() }
        job.cancel()

        checkNotNull(callback).onResponse(call, response().newBuilder().body(body).build())

        assertTrue(body.closed)
    }
}

/** [Call] whose [enqueue] hands the callback to [onEnqueue], which decides the outcome. */
private class FakeCall(
    private val request: Request,
    private val onEnqueue: (Callback, Call) -> Unit,
) : Call {

    private var canceled = false

    override fun request(): Request = request

    override fun execute(): Response = throw UnsupportedOperationException()

    override fun enqueue(responseCallback: Callback) = onEnqueue(responseCallback, this)

    override fun cancel() {
        canceled = true
    }

    override fun isExecuted(): Boolean = true

    override fun isCanceled(): Boolean = canceled

    override fun timeout(): Timeout = Timeout.NONE

    override fun clone(): Call = FakeCall(request, onEnqueue)

    override fun addEventListener(eventListener: EventListener) = throw UnsupportedOperationException()

    override fun <T> tag(type: Class<out T>): T? = throw UnsupportedOperationException()

    override fun <T : Any> tag(type: KClass<T>): T? = throw UnsupportedOperationException()

    override fun <T : Any> tag(type: KClass<T>, computeIfAbsent: () -> T): T = throw UnsupportedOperationException()

    override fun <T : Any> tag(type: Class<T>, computeIfAbsent: () -> T): T = throw UnsupportedOperationException()
}
