package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.repository.MemberCardRepository
import javax.inject.Inject

class GetLastShownMemberCardUseCase @Inject constructor(
    private val repository: MemberCardRepository,
) {
    suspend operator fun invoke(): MemberCardId? = repository.getLastShownCardId()
}
