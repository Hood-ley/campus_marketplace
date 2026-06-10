package com.grace.campusmarketplace.model

data class UserProfile(
    val uid: String = "",
    val fullname: String = "",
    val email: String = "",
    val role: String = ""
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "uid" to uid,
            "fullname" to fullname,
            "email" to email,
            "role" to role
        )
    }
}
