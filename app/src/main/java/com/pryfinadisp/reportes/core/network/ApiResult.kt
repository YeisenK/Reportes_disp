package com.pryfinadisp.reportes.core.network

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Failure(val error: ApiError) : ApiResult<Nothing>
}

sealed class ApiError(open val message: String) {
    data class Network(override val message: String = "Sin conexión con el servidor") : ApiError(message)
    data class Unauthorized(override val message: String = "Sesión expirada") : ApiError(message)
    data class Conflict(override val message: String) : ApiError(message)
    data class Validation(override val message: String) : ApiError(message)
    data class NotFound(override val message: String = "No se encontró el recurso") : ApiError(message)
    data class Unknown(override val message: String = "Algo salió mal") : ApiError(message)
}
