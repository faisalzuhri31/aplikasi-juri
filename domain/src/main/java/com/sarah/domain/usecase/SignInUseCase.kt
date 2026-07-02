package com.sarah.domain.usecase

import com.sarah.domain.enum.ValidationField
import com.sarah.domain.model.User
import com.sarah.domain.repository.AuthRepository
import com.sarah.domain.result.AppResult
import javax.inject.Inject

class SignInUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(username: String, password: String): AppResult<User> {
        if (username.isBlank())
            return AppResult.Error.Validation(
                field = ValidationField.USERNAME,
                message = "Username tidak boleh kosong"
            )
        if (username.length < 3)
            return AppResult.Error.Validation(
                field = ValidationField.USERNAME,
                message = "Username minimal 3 karakter")
        if (password.length < 6)
            return AppResult.Error.Validation(
                field = ValidationField.PASSWORD,
                message = "Password minimal 6 karakter")

        return repository.signIn(username.trim().lowercase(), password)
    }
}