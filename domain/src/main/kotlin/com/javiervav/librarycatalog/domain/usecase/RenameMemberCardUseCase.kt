package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.MemberCardError
import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.model.MemberCardRules
import com.javiervav.librarycatalog.domain.repository.MemberCardRepository
import javax.inject.Inject

/** Normalizes [name] with MemberCardRules; InvalidName without calling the repository. */
class RenameMemberCardUseCase @Inject constructor(
    private val repository: MemberCardRepository,
) {
    suspend operator fun invoke(id: MemberCardId, name: String): Outcome<Unit, MemberCardError> {
        val normalized = MemberCardRules.normalizeName(name)
            ?: return Outcome.Failure(MemberCardError.InvalidName)
        return repository.renameCard(id, normalized)
    }
}
