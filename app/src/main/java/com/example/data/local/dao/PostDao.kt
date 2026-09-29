package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.PostEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {
    @Query("SELECT * FROM posts ORDER BY createdAtMs DESC")
    fun getAllPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE id = :id")
    fun getPostById(id: String): Flow<PostEntity?>

    @Query("SELECT * FROM posts WHERE authorHandle = :handle ORDER BY createdAtMs DESC")
    fun getPostsByAuthor(handle: String): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE isPurchased = 1 ORDER BY createdAtMs DESC")
    fun getPurchasedPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE isBookmarked = 1 ORDER BY createdAtMs DESC")
    fun getBookmarkedPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE accessKind = :accessKind ORDER BY createdAtMs DESC")
    fun getPostsByAccess(accessKind: String): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE isAgent = 1 ORDER BY createdAtMs DESC")
    fun getAgentPosts(): Flow<List<PostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<PostEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity)

    @Update
    suspend fun updatePost(post: PostEntity)

    @Query("UPDATE posts SET isLiked = :isLiked WHERE id = :postId")
    suspend fun setLiked(postId: String, isLiked: Boolean)

    @Query("UPDATE posts SET isBookmarked = :isBookmarked WHERE id = :postId")
    suspend fun setBookmarked(postId: String, isBookmarked: Boolean)

    @Query("UPDATE posts SET isPurchased = 1 WHERE id = :postId")
    suspend fun markPurchased(postId: String)

    @Query("UPDATE posts SET commentCount = commentCount + 1 WHERE id = :postId")
    suspend fun incrementCommentCount(postId: String)

    @Query("DELETE FROM posts")
    suspend fun clearAll()
}
