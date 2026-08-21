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
        displayName: String,
        judgeNumber: Int,
        expertise: String,
        isActive: Boolean,
        photoBase64: String?,
    ): AppResult<String> {
        if (displayName.isBlank())
            return AppResult.Error.Validation(
                field = ValidationField.UPDATE_JUDGE,
                message = "Nama tidak boleh kosong"
            )

        val email = "${username.trim().lowercase()}@gmail.com"

        return repository.updateJudge(
            uid = uid,
            username = username.trim().lowercase(),
            email = email,
            displayName = displayName.trim(),
            judgeNumber = judgeNumber,
            expertise = expertise.trim(),
            isActive = isActive,
            photoBase64 = photoBase64
        )
    }
}