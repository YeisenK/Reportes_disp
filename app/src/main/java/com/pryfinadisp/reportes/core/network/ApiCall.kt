package com.pryfinadisp.reportes.core.network

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException
import java.io.IOException

private val errorJson = Json { ignoreUnknownKeys = true }

suspend fun <T> apiCall(block: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(block())
    } catch (ce: CancellationException) {
        throw ce
    } catch (he: HttpException) {
        ApiResult.Failure(he.toApiError())
    } catch (_: IOException) {
        ApiResult.Failure(ApiError.Network())
    } catch (_: SerializationException) {
        ApiResult.Failure(ApiError.Unknown("Respuesta inesperada del servidor"))
    } catch (t: Throwable) {
        ApiResult.Failure(ApiError.Unknown(t.message ?: "Algo salió mal"))
    }
}

private fun HttpException.toApiError(): ApiError {
    val code = code()
    val message = readDetail() ?: response()?.message() ?: "HTTP $code"
    return when (code) {
        401, 403 -> ApiError.Unauthorized(message)
        404 -> ApiError.NotFound(message)
        409 -> ApiError.Conflict(message)
        in 400..499 -> ApiError.Validation(message)
        else -> ApiError.Unknown(message)
    }
}

private fun HttpException.readDetail(): String? {
    val body = response()?.errorBody()?.string() ?: return null
    if (body.isBlank()) return null
    return runCatching {
        errorJson.parseToJsonElement(body).jsonObject["detail"]?.jsonPrimitive?.content
    }.getOrNull()
}
