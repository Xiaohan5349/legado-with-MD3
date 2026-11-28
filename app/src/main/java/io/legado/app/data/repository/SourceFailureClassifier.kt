package io.legado.app.data.repository

import io.legado.app.domain.model.SourceFailure
import io.legado.app.domain.model.SourceFailureKind
import io.legado.app.exception.ContentEmptyException
import io.legado.app.exception.TocEmptyException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException

/** Conservative classification: a 403 alone does not prove that logging in will help. */
fun classifySourceFailure(error: Throwable): SourceFailure {
    val causes = generateSequence(error) { it.cause }.take(12).toList()
    causes.filterIsInstance<CancellationException>().firstOrNull {
        it !is TimeoutCancellationException
    }?.let { throw it }
    val messages = causes.mapNotNull { it.message }.joinToString("\n")
    val text = messages.lowercase()
    fun http(code: Int) = Regex("(?:http(?:/\\d(?:\\.\\d)?)?\\s*[:=]?\\s*|(?:status|code|状态码)\\s*[:=]?\\s*)$code\\b")
        .containsMatchIn(text)
    val kind = when {
        listOf("验证码", "人机验证", "安全验证", "captcha", "cloudflare challenge").any { it in text } -> SourceFailureKind.Verification
        http(401) || listOf("请先登录", "请登录", "需要登录", "未登录", "登录失效", "登录已失效", "登录已过期", "login required", "please log in", "please login", "not logged in", "authentication required").any { it in text } -> SourceFailureKind.LoginRequired
        http(429) || listOf("too many requests", "访问过于频繁", "请求过于频繁", "请求太频繁").any { it in text } -> SourceFailureKind.RateLimited
        http(403) -> SourceFailureKind.AccessDenied
        http(404) -> SourceFailureKind.NotFound
        causes.any { it is SocketTimeoutException || it is TimeoutCancellationException } || "校验超时" in text -> SourceFailureKind.Timeout
        causes.any { it is UnknownHostException || it is ConnectException } || "域名失效" in text -> SourceFailureKind.Network
        causes.any { it is SSLException } -> SourceFailureKind.Certificate
        causes.any { it is ContentEmptyException || it is TocEmptyException } || "正文失效" in text || "目录失效" in text -> SourceFailureKind.EmptyContent
        causes.any { it is com.script.ScriptException || it is org.mozilla.javascript.RhinoException } || "js失效" in text -> SourceFailureKind.Rule
        else -> SourceFailureKind.Unknown
    }
    return SourceFailure(kind, messages.ifBlank { error.javaClass.simpleName }.take(4_000))
}
