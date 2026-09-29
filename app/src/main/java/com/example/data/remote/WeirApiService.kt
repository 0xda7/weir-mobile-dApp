package com.example.data.remote

import com.example.data.remote.dto.AgentsResponse
import com.example.data.remote.dto.BrowseCreatorsResponse
import com.example.data.remote.dto.BrowsePostsResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeirApiService {
    @GET("api/browse?kind=posts")
    suspend fun getBrowsePosts(): Response<BrowsePostsResponse>

    @GET("api/browse?kind=creators")
    suspend fun getBrowseCreators(): Response<BrowseCreatorsResponse>

    @GET("api/agents")
    suspend fun getAgents(): Response<AgentsResponse>

    @GET("api/names")
    suspend fun getNames(@Query("handle") handle: String): Response<Map<String, Any>>
}
