package com.sarah.domain.result

import com.sarah.domain.enum.ValidationField

sealed class AppResult<out T> {
    data class Success<out T>(val data: T) : AppResult<T>()
    sealed class Error : AppResult<Nothing>() {
        data class Validation(
            val field: ValidationField,
            val message: String
        ) : Error()
        data class Remote(val message: String) : Error()
    }
}