package io.legado.app.data.repository

import io.legado.app.domain.model.SourceFailureKind
import io.legado.app.exception.ContentEmptyException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.delay
import org.junit.Assert.assertEquals
import org.junit.Test

class SourceFailureClassifierTest {
    @Test fun `wrapped network failures retain their cause`() {
        assertEquals(SourceFailureKind.Timeout, classifySourceFailure(IOException(SocketTimeoutException())).kind)
        assertEquals(SourceFailureKind.Network, classifySourceFailure(IOException(UnknownHostException())).kind)
    }

    @Test fun `login and verification require explicit evidence`() {
        assertEquals(SourceFailureKind.LoginRequired, classifySourceFailure(Exception("请先登录后阅读")).kind)
        assertEquals(SourceFailureKind.Verification, classifySourceFailure(Exception("请完成验证码验证")).kind)
        assertEquals(SourceFailureKind.Unknown, classifySourceFailure(Exception("loginCheckJs failed")).kind)
        assertEquals(SourceFailureKind.AccessDenied, classifySourceFailure(Exception("HTTP 403 Forbidden")).kind)
        assertEquals(SourceFailureKind.RateLimited, classifySourceFailure(Exception("HTTP 429 Too Many Requests")).kind)
        assertEquals(SourceFailureKind.LoginRequired, classifySourceFailure(Exception("HTTP/1.1 401 Unauthorized")).kind)
    }

    @Test fun `check timeout and existing empty-content groups have actionable reasons`() {
        val timeout = runCatching { runBlocking { withTimeout(1) { delay(1000) } } }.exceptionOrNull()!!
        assertEquals(SourceFailureKind.Timeout, classifySourceFailure(timeout).kind)
        assertEquals(SourceFailureKind.EmptyContent, classifySourceFailure(Exception("搜索正文失效")).kind)
    }

    @Test fun `empty content is distinguished from a transport error`() {
        assertEquals(SourceFailureKind.EmptyContent, classifySourceFailure(ContentEmptyException("内容为空")).kind)
        assertEquals(SourceFailureKind.Unknown, classifySourceFailure(Exception("chapter 401 was empty")).kind)
    }

    @Test(expected = CancellationException::class)
    fun `cancellation is never reported as a source failure`() {
        classifySourceFailure(IOException(CancellationException("cancelled")))
    }
}
