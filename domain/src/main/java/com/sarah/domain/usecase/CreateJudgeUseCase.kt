package com.sarah.domain.usecase

import com.sarah.domain.enum.ValidationField
import com.sarah.domain.model.User
import com.sarah.domain.repository.UserRepository
import com.sarah.domain.result.AppResult
import javax.inject.Inject

class CreateJudgeUseCase @Inject constructor(
    private val repository: UserRepository,
) {
    suspend operator fun invoke(
        username: String,
        password: String,
        displayName: String,
        judgeNumber: Int,
        expertise: String,
        photoBase64: String?,
    ): AppResult<User> {
        if (username.isBlank())
            return AppResult.Error.Validation(
                field = ValidationField.CREATE_JUDGE,
                message = "Username tidak boleh kosong"
            )
        if (username.length < 3)
            return AppResult.Error.Validation(
                field = ValidationField.CREATE_JUDGE,
                message = "Username minimal 3 karakter"
            )
        if (password.length < 6)
            return AppResult.Error.Validation(
                field = ValidationField.CREATE_JUDGE,
                message = "Password minimal 6 karakter"
            )
        if (displayName.isBlank())
            return AppResult.Error.Validation(
                field = ValidationField.CREATE_JUDGE,
                message = "Nama tidak boleh kosong"
            )
        if (judgeNumber !in 1..5)
            return AppResult.Error.Validation(
                field = ValidationField.CREATE_JUDGE,
                message = "Nomor juri harus antara 1-5"
            )
        if (photoBase64 == null)
            return AppResult.Error.Validation(
                field = ValidationField.CREATE_JUDGE,
                message = "Foto profil harus diupload"
            )

        val email = "${username.trim().lowercase()}@gmail.com"

        return repository.createJudge(
            username = username.trim().lowercase(),
            email = email,
            password = password,
            displayName = displayName.trim(),
            judgeNumber = judgeNumber,
            expertise = expertise.trim(),
            photoBase64 = photoBase64
        )
    }
}