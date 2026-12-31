package com.example.campusconnectadmin

data class Event(
    var id: String? = null,
    var eventId: String? = "",
    var title: String? = "",
    var date: String? = "",
    var time: String? = "",
    var location: String? = null,
    var venue: String? = "",
    var category: String? = "",
    var description: String? = "",
    var imageUrl: String? = "",
    var status: String? = "approved",
    var eventStatus: String? = "UPCOMING",
    var capacity: Int = 100,
    var registeredCount: Int = 0,
    var isFeatured: Boolean = false,
    var type: String? = "Technical",
    var organizerName: String? = "RKU ACM Student Chapter",
    var organizerEmail: String? = "contact@rku.ac.in"
) {
    val resolvedId: String?
        get() = if (!id.isNullOrEmpty()) id else eventId?.takeIf { it.isNotEmpty() }

    val resolvedLocation: String
        get() = when {
            !location.isNullOrEmpty() -> location!!
            !venue.isNullOrEmpty() -> venue!!
            else -> ""
        }
}
