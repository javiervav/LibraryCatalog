package com.javiervav.librarycatalog.domain.model

/** Where a comic comes from. */
enum class ComicOriginModel { EUROPEAN, AMERICAN, MANGA }

/** Audience of a comic. Which catalog values each one groups is known only by :data. */
enum class ComicAudienceModel { ADULT, TEEN, CHILDREN }

/** Both ends included. Null: open. At least one end is set, and from <= to. */
data class YearRangeModel(val from: Int?, val to: Int?)

/** What narrows the comics of a theme. Null: no limit. */
data class ComicFilterModel(
    val origin: ComicOriginModel? = null,
    val years: YearRangeModel? = null,
    val audience: ComicAudienceModel? = null,
)
