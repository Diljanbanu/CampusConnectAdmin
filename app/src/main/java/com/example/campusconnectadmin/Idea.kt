package com.example.campusconnectadmin

data class Idea(
    var id: String? = null,
    var ideaId: String? = "",
    var title: String? = "",
    var description: String? = "",
    var category: String? = "",
    var studentName: String? = "",
    var studentId: String? = "",
    var status: String? = "pending",
    var imageUrl: String? = ""
) {
    val resolvedId: String?
        get() = if (!id.isNullOrEmpty()) id else ideaId?.takeIf { it.isNotEmpty() }
}
