package com.wonderfood.kitablastversion.features.community

import com.google.firebase.Timestamp

enum class CommunityType {
    PUBLIC,
    PRIVATE
}

data class Community(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val type: CommunityType = CommunityType.PUBLIC,
    val adminId: String = "",
    val memberIds: List<String> = emptyList(),
    val allowedEmailDomain: String? = null, // Only for PRIVATE communities (e.g., "univ-oran.dz")
    val createdAt: Timestamp = Timestamp.now()
)
