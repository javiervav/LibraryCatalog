package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.MemberCardError
import com.javiervav.librarycatalog.domain.model.PreparedImageModel
import com.javiervav.librarycatalog.domain.repository.MemberCardRepository
import javax.inject.Inject

class PrepareMemberCardImageUseCase @Inject constructor(
    private val repository: MemberCardRepository,
) {
    suspend operator fun invoke(sourceUri: String): Outcome<PreparedImageModel, MemberCardError> =
        repository.prepareImage(sourceUri)
}
