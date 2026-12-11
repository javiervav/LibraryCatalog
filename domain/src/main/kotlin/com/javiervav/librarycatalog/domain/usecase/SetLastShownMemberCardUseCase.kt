package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.repository.MemberCardRepository
import javax.inject.Inject

class SetLastShownMemberCardUseCase @Inject constructor(
    private val repository: MemberCardRepository,
) {
    suspend operator fun invoke(id: MemberCardId) = repository.setLastShownCard(id)
}
