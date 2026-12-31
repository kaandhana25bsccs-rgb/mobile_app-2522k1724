package com.griefguide.app.data.repository

import com.griefguide.app.data.model.SupportResource
import com.griefguide.app.data.model.SupportResourceType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface SupportRepository {
    fun observeResources(): Flow<List<SupportResource>>
    suspend fun getResourceById(id: String): SupportResource?
}

class LocalSupportRepository : SupportRepository {
    private val demonstrationResources = listOf(
        SupportResource(
            id = "demo-1",
            name = "Willowbrook Grief Counselling (Demo)",
            resourceType = SupportResourceType.COUNSELLOR,
            city = "Seattle",
            state = "WA",
            languages = listOf("English", "Spanish"),
            description = "Demonstration entry: Individual bereavement counselling focused on compassionate listening.",
            phone = "+1-555-0101",
            website = "https://example.org/willowbrook-demo",
            address = "100 Calm Way, Suite 200, Seattle, WA",
            isDemonstrationData = true
        ),
        SupportResource(
            id = "demo-2",
            name = "Harbor Light Support Circle (Demo)",
            resourceType = SupportResourceType.SUPPORT_GROUP,
            city = "Portland",
            state = "OR",
            languages = listOf("English"),
            description = "Demonstration entry: Weekly peer-led grief support group in a welcoming community room.",
            phone = "+1-555-0102",
            website = "https://example.org/harbor-light-demo",
            address = "240 Oak Street, Portland, OR",
            isDemonstrationData = true
        ),
        SupportResource(
            id = "demo-3",
            name = "Meadows Bereavement Care (Demo)",
            resourceType = SupportResourceType.COUNSELLOR,
            city = "Austin",
            state = "TX",
            languages = listOf("English", "Spanish"),
            description = "Demonstration entry: Trauma-informed grief support for adults and families.",
            phone = "+1-555-0103",
            website = null,
            address = "450 Cedar Ave, Austin, TX",
            isDemonstrationData = true
        ),
        SupportResource(
            id = "demo-4",
            name = "Quiet Horizon Peer Group (Demo)",
            resourceType = SupportResourceType.SUPPORT_GROUP,
            city = "Chicago",
            state = "IL",
            languages = listOf("English", "French"),
            description = "Demonstration entry: Open-format remembrance and sharing circle.",
            phone = null,
            website = "https://example.org/quiet-horizon-demo",
            address = "88 Lakeview Blvd, Chicago, IL",
            isDemonstrationData = true
        )
    )

    override fun observeResources(): Flow<List<SupportResource>> = flowOf(demonstrationResources)

    override suspend fun getResourceById(id: String): SupportResource? =
        demonstrationResources.firstOrNull { it.id == id }
}
