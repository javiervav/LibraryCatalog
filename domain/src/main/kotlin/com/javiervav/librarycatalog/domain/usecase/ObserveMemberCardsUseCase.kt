package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.model.MemberCardModel
import com.javiervav.librarycatalog.domain.repository.MemberCardRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveMemberCardsUseCase @Inject constructor(
    private val repository: MemberCardRepository,
) {
    operator fun invoke(): Flow<List<MemberCardModel>> = repository.observeCards()
}
