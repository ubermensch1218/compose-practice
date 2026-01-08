package com.evcharger.kiosk.domain.model

data class User(
    val id: String,
    val type: UserType,
    val name: String?,
    val phoneNumber: String?,
    val membershipLevel: MembershipLevel?,
    val discountRate: Double
) {
    val displayName: String
        get() = name ?: phoneNumber ?: "비회원"

    val isMember: Boolean
        get() = type == UserType.MEMBER

    val isAdmin: Boolean
        get() = type == UserType.ADMIN
}

enum class UserType {
    MEMBER,
    GUEST,
    ADMIN
}

enum class MembershipLevel(val discountPercent: Int) {
    BASIC(5),
    PREMIUM(10),
    VIP(15)
}
