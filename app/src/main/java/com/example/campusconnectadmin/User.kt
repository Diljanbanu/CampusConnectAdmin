package com.example.campusconnectadmin

data class User(
    var uid: String? = "",
    var fullName: String? = null,
    var name: String? = "",
    var email: String? = "",
    var mobile: String? = null,
    var phone: String? = "",
    var branch: String? = null,
    var course: String? = "",
    var year: String? = "",
    var skills: String? = "",
    var profileImageUrl: String? = null,
    var profileImage: String? = ""
) {
    val displayName: String
        get() = when {
            !fullName.isNullOrEmpty() -> fullName!!
            !name.isNullOrEmpty() -> name!!
            else -> "N/A"
        }

    val displayBranch: String
        get() = when {
            !branch.isNullOrEmpty() -> branch!!
            !course.isNullOrEmpty() -> course!!
            else -> ""
        }

    val displayImageUrl: String?
        get() = when {
            !profileImageUrl.isNullOrEmpty() -> profileImageUrl
            !profileImage.isNullOrEmpty() -> profileImage
            else -> null
        }
}
