package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class GitHubRepoInfo(
    @Json(name = "full_name") val fullName: String = "",
    @Json(name = "default_branch") val defaultBranch: String = "main",
    @Json(name = "private") val isPrivate: Boolean = false
)

@JsonClass(generateAdapter = true)
data class GitHubTreeResponse(
    @Json(name = "sha") val sha: String = "",
    @Json(name = "tree") val tree: List<GitHubTreeNode> = emptyList(),
    @Json(name = "truncated") val truncated: Boolean = false
)

@JsonClass(generateAdapter = true)
data class GitHubTreeNode(
    @Json(name = "path") val path: String = "",
    @Json(name = "type") val type: String = "",
    @Json(name = "size") val size: Long = 0L
)

interface GitHubApiService {
    @GET("repos/{owner}/{repo}")
    suspend fun getRepoInfo(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Header("Accept") accept: String = "application/vnd.github+json"
    ): GitHubRepoInfo

    @GET("repos/{owner}/{repo}/git/trees/{branch}")
    suspend fun getRepoTree(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("branch") branch: String,
        @Query("recursive") recursive: Int = 1,
        @Header("Accept") accept: String = "application/vnd.github+json"
    ): GitHubTreeResponse
}
