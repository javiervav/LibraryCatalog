package com.javiervav.librarycatalog.domain.model

/** Age of a children's book. Which catalog value each one is, only :data knows. */
enum class ChildrenAgeModel { UP_TO_5, FROM_6_TO_8, FROM_9_TO_13 }

/** What narrows a children's list. Null: no limit. */
data class ChildrenFilterModel(
    val age: ChildrenAgeModel? = null,
    val years: YearRangeModel? = null,
)
