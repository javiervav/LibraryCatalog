package com.javiervav.librarycatalog.data.model

/**
 * Visible name of the target library, as the OPAC shows it (ADR-001).
 * The OPAC lists only names, not codes (koha-opac.md). Shared by the results parser and the copy rules.
 */
internal const val TARGET_LIBRARY_NAME = "Miguel González Garcés"

private const val IN_STOCK = "InStock"
private const val AVAILABLE_STATUS_CLASS = "available"

/** Shelving locations of the children's rooms, as the OPAC shows them (ADR-080). */
internal val CHILDREN_ROOMS = setOf("Infantil e Xuvenil", "Depósito infantil")

/**
 * Shared rule "the copy belongs to the target library" (ADR-030). The home library is the name
 * the OPAC shows, which may carry a town prefix, so it is compared by containment.
 */
internal fun ItemDto.isFromTargetLibrary(): Boolean = homeLibrary.contains(TARGET_LIBRARY_NAME)

/**
 * Shared rule "the copy is available" (ADR-030): both machine-readable signals agree, the
 * schema.org token is `InStock` and the status class is `available`.
 */
internal fun ItemDto.isAvailable(): Boolean =
    availability == IN_STOCK && statusClass == AVAILABLE_STATUS_CLASS

/**
 * Shared rule "the copy is in a children's room" (ADR-080): it belongs to the target library and
 * its room is exactly one of [CHILDREN_ROOMS].
 */
internal fun ItemDto.isInChildrenRoom(): Boolean =
    isFromTargetLibrary() && shelvingLocation in CHILDREN_ROOMS
