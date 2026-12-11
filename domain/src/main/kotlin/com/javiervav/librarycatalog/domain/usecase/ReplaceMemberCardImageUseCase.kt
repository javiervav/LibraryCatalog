package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.MemberCardError
import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.repository.MemberCardRepository
import javax.inject.Inject

class ReplaceMemberCardImageUseCase @Inject constructor(
    private val repository: MemberCardRepository,
) {
    suspend operator fun invoke(id: MemberCardId, sourceUri: String): Outcome<Unit, MemberCardError> =
        repository.replaceImage(id, sourceUri)
}
