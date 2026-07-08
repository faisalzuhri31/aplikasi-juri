package com.sarah.domain.usecase

import com.sarah.domain.enum.ValidationField
import com.sarah.domain.repository.UserRepository
import com.sarah.domain.result.AppResult
import javax.inject.Inject

class UpdateJudgeUseCase @Inject constructor(
    private val repository: UserRepository,
) {
    suspend operator fun invoke(
        uid: String,
        username: String,
        email: String,
        displayName: String,
        judgeNumber: Int,
        expertise: String,
        isActive: Boolean,
    ): AppResult<String> {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()
        if (displayName.isBlank())
            return AppResult.Error.Validation(
                field = ValidationField.UPDATE_JUDGE,
                message = "Nama tidak boleh kosong"
            )
        if (email.isBlank())
            return AppResult.Error.Validation(
                field = ValidationField.UPDATE_JUDGE,
                message = "Email tidak boleh kosong"
            )
        if (!email.matches(emailRegex))
            return AppResult.Error.Validation(
                field = ValidationField.UPDATE_JUDGE,
                message = "Format email tidak valid"
            )

        return repository.updateJudge(
            uid = uid,
            username = username.trim().lowercase(),
            email = email.trim().lowercase(),
            displayName = displayName.trim(),
            judgeNumber = judgeNumber,
            expertise = expertise.trim(),
            isActive = isActive
        )
    }
}