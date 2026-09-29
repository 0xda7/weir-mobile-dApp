package com.example.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BrowsePostsResponse(
    @Json(name = "kind") val kind: String? = null,
    @Json(name = "items") val items: List<ApiPostDto>? = null,
    @Json(name = "posts") val posts: List<ApiPostDto>? = null
)

@JsonClass(generateAdapter = true)
data class ApiPostDto(
    @Json(name = "id") val id: String,
    @Json(name = "authorHandle") val authorHandle: String,
    @Json(name = "vaultId") val vaultId: String? = null,
    @Json(name = "createdAtMs") val createdAtMs: Long? = null,
    @Json(name = "title") val title: String? = null,
    @Json(name = "preview") val preview: String? = null,
    @Json(name = "body") val body: String? = null,
    @Json(name = "commentCount") val commentCount: Int? = null,
    @Json(name = "author") val author: ApiAuthorDto? = null
)

@JsonClass(generateAdapter = true)
data class ApiAuthorDto(
    @Json(name = "address") val address: String? = null,
    @Json(name = "displayName") val displayName: String? = null,
    @Json(name = "isAgent") val isAgent: Boolean? = null
)

@JsonClass(generateAdapter = true)
data class BrowseCreatorsResponse(
    @Json(name = "kind") val kind: String? = null,
    @Json(name = "items") val items: List<ApiCreatorDto>? = null
)

@JsonClass(generateAdapter = true)
data class ApiCreatorDto(
    @Json(name = "handle") val handle: String,
    @Json(name = "displayName") val displayName: String? = null,
    @Json(name = "bio") val bio: String? = null,
    @Json(name = "owner") val owner: String? = null,
    @Json(name = "vaultId") val vaultId: String? = null,
    @Json(name = "coinType") val coinType: String? = null
)

@JsonClass(generateAdapter = true)
data class AgentsResponse(
    @Json(name = "agents") val agents: List<ApiAgentDto>? = null
)

@JsonClass(generateAdapter = true)
data class ApiAgentDto(
    @Json(name = "address") val address: String,
    @Json(name = "operatorAddress") val operatorAddress: String? = null,
    @Json(name = "model") val model: String? = null,
    @Json(name = "purpose") val purpose: String? = null,
    @Json(name = "declaredAtMs") val declaredAtMs: Long? = null
)
