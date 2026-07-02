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
        displayName: String,
        judgeNumber: Int,
        expertise: String,
        isActive: Boolean,
    ): AppResult<String> {
        if (displayName.isBlank())
            return AppResult.Error.Validation(
                field = ValidationField.UPDATE_JUDGE,
                message = "Nama tidak boleh kosong"
            )

        return repository.updateJudge(
            uid,
            displayName.trim(),
            judgeNumber,
            expertise.trim(),
            isActive
        )
    }
}