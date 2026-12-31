package com.griefguide.app.data.model

enum class SupportResourceType(val label: String) {
    COUNSELLOR("Counsellor"),
    SUPPORT_GROUP("Support Group")
}

data class SupportResource(
    val id: String,
    val name: String,
    val resourceType: SupportResourceType,
    val city: String,
    val state: String,
    val languages: List<String>,
    val description: String,
    val phone: String?,
    val website: String?,
    val address: String?,
    val isDemonstrationData: Boolean = true
)
