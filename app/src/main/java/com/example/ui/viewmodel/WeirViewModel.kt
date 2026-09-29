package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.WeirDatabase
import com.example.data.local.entity.AgentEntity
import com.example.data.local.entity.AgentStakeEntity
import com.example.data.local.entity.CommentEntity
import com.example.data.local.entity.NotificationEntity
import com.example.data.local.entity.PostEntity
import com.example.data.local.entity.UserSessionEntity
import com.example.data.model.SecuritySettings
import com.example.data.repository.WeirRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainNavigationTab {
    FEED,
    AGENTS,
    STUDIO,
    NOTIFICATIONS,
    PROFILE
}

enum class FeedFilter {
    ALL,
    OPEN,
    MEMBERS,
    PAID,
    AGENTS,
    BOOKMARKS
}

sealed class UnlockUiState {
    object Idle : UnlockUiState()
    object Processing : UnlockUiState()
    data class Success(val receiptId: String) : UnlockUiState()
    data class Error(val message: String) : UnlockUiState()
}

data class WeirUiState(
    val currentTab: MainNavigationTab = MainNavigationTab.FEED,
    val feedFilter: FeedFilter = FeedFilter.ALL,
    val searchQuery: String = "",
    val isRefreshing: Boolean = false,
    val isOfflineMode: Boolean = false,
    val selectedPost: PostEntity? = null,
    val unlockingPost: PostEntity? = null,
    val unlockUiState: UnlockUiState = UnlockUiState.Idle,
    val stakingAgent: AgentEntity? = null,
    val inspectingAgent: AgentEntity? = null,
    val authDialogVisible: Boolean = false,
    val securityDialogOpen: Boolean = false,
    val securitySettings: SecuritySettings = SecuritySettings(),
    val snackbarMessage: String? = null
)

class WeirViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: WeirRepository

    private val _uiState = MutableStateFlow(WeirUiState())
    val uiState: StateFlow<WeirUiState> = _uiState.asStateFlow()

    private var realTimeTickerJob: Job? = null

    init {
        val db = WeirDatabase.getDatabase(application)
        repository = WeirRepository(db)
        viewModelScope.launch {
            repository.initialize()
            startRealTimeTicker()
        }
    }

    val posts: StateFlow<List<PostEntity>> = repository.posts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val agents: StateFlow<List<AgentEntity>> = repository.agents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val agentStakes: StateFlow<List<AgentStakeEntity>> = repository.agentStakes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadCount: StateFlow<Int> = repository.unreadNotificationCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val activeSession: StateFlow<UserSessionEntity?> = repository.activeSession
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val commentsForSelectedPost: StateFlow<List<CommentEntity>> = _uiState
        .flatMapLatest { state ->
            val postId = state.selectedPost?.id
            if (postId != null) {
                repository.commentsForPost(postId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredPosts: StateFlow<List<PostEntity>> = combine(
        posts,
        _uiState
    ) { allPosts, state ->
        allPosts.filter { post ->
            val matchesFilter = when (state.feedFilter) {
                FeedFilter.ALL -> true
                FeedFilter.OPEN -> post.accessKind == "open"
                FeedFilter.MEMBERS -> post.accessKind == "members"
                FeedFilter.PAID -> post.accessKind == "paid"
                FeedFilter.AGENTS -> post.isAgent
                FeedFilter.BOOKMARKS -> post.isBookmarked
            }
            val matchesSearch = if (state.searchQuery.isBlank()) {
                true
            } else {
                val q = state.searchQuery.trim().lowercase()
                post.title.lowercase().contains(q) ||
                        post.preview.lowercase().contains(q) ||
                        post.authorHandle.lowercase().contains(q)
            }
            matchesFilter && matchesSearch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectTab(tab: MainNavigationTab) {
        _uiState.update { it.copy(currentTab = tab, selectedPost = null) }
    }

    fun setFeedFilter(filter: FeedFilter) {
        _uiState.update { it.copy(feedFilter = filter) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openPostDetail(post: PostEntity) {
        _uiState.update { it.copy(selectedPost = post) }
    }

    fun closePostDetail() {
        _uiState.update { it.copy(selectedPost = null) }
    }

    fun promptUnlock(post: PostEntity) {
        _uiState.update { it.copy(unlockingPost = post, unlockUiState = UnlockUiState.Idle) }
    }

    fun dismissUnlock() {
        _uiState.update { it.copy(unlockingPost = null, unlockUiState = UnlockUiState.Idle) }
    }

    fun confirmUnlock() {
        val post = _uiState.value.unlockingPost ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(unlockUiState = UnlockUiState.Processing) }
            delay(800) // Simulate Sui transaction finality
            val result = repository.unlockPost(post)
            result.fold(
                onSuccess = { receiptId ->
                    _uiState.update {
                        it.copy(
                            unlockUiState = UnlockUiState.Success(receiptId),
                            snackbarMessage = "Successfully unlocked! Access object saved to Sui wallet."
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            unlockUiState = UnlockUiState.Error(err.message ?: "Transaction failed"),
                            snackbarMessage = "Unlock failed: ${err.message}"
                        )
                    }
                }
            )
        }
    }

    fun toggleLike(postId: String, currentLiked: Boolean) {
        viewModelScope.launch {
            repository.toggleLike(postId, currentLiked)
        }
    }

    fun toggleBookmark(postId: String, currentBookmarked: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmark(postId, currentBookmarked)
            _uiState.update {
                it.copy(snackbarMessage = if (!currentBookmarked) "Saved to offline reading list" else "Removed from saved")
            }
        }
    }

    fun addComment(postId: String, content: String) {
        viewModelScope.launch {
            repository.addComment(postId, content)
            _uiState.update { it.copy(snackbarMessage = "Comment inscribed on-chain") }
        }
    }

    fun promptStake(agent: AgentEntity) {
        _uiState.update { it.copy(stakingAgent = agent) }
    }

    fun dismissStake() {
        _uiState.update { it.copy(stakingAgent = null) }
    }

    fun confirmStake(amountSui: Double) {
        val agent = _uiState.value.stakingAgent ?: return
        viewModelScope.launch {
            val result = repository.stakeWithAgent(agent, amountSui)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            stakingAgent = null,
                            snackbarMessage = "Successfully staked $amountSui SUI to @${agent.handle}'s vault!"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = "Staking failed: ${err.message}")
                    }
                }
            )
        }
    }

    fun unstake(agentAddress: String) {
        viewModelScope.launch {
            val result = repository.unstakeFromAgent(agentAddress)
            result.fold(
                onSuccess = { claimedSui ->
                    _uiState.update {
                        it.copy(
                            inspectingAgent = null,
                            snackbarMessage = "Unstaked! Returned ${String.format("%.3f", claimedSui)} SUI to wallet."
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = "Unstaking failed: ${err.message}")
                    }
                }
            )
        }
    }

    fun inspectAgent(agent: AgentEntity) {
        _uiState.update { it.copy(inspectingAgent = agent) }
    }

    fun dismissInspectAgent() {
        _uiState.update { it.copy(inspectingAgent = null) }
    }

    fun openSecuritySettings(open: Boolean) {
        _uiState.update { it.copy(securityDialogOpen = open) }
    }

    fun updateSecuritySettings(newSettings: SecuritySettings) {
        _uiState.update {
            it.copy(
                securitySettings = newSettings,
                securityDialogOpen = false,
                snackbarMessage = "Security profile updated (${newSettings.selectedNetwork})"
            )
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            val result = repository.syncData()
            _uiState.update {
                it.copy(
                    isRefreshing = false,
                    isOfflineMode = result.isFailure,
                    snackbarMessage = if (result.isSuccess) "Synchronized with weir.social" else "Operating offline with cached data"
                )
            }
        }
    }

    fun createPost(
        title: String,
        preview: String,
        body: String,
        accessKind: String,
        priceSui: Double,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.createPost(title, preview, body, accessKind, priceSui)
            _uiState.update {
                it.copy(
                    currentTab = MainNavigationTab.FEED,
                    snackbarMessage = "Post inscribed on-chain! Synced to local vault."
                )
            }
            onSuccess()
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
            _uiState.update { it.copy(snackbarMessage = "All notifications marked as read") }
        }
    }

    fun showAuthDialog(show: Boolean) {
        _uiState.update { it.copy(authDialogVisible = show) }
    }

    fun connectWallet(address: String, handle: String, displayName: String, authMethod: String) {
        viewModelScope.launch {
            repository.connectWallet(address, handle, displayName, authMethod)
            _uiState.update {
                it.copy(
                    authDialogVisible = false,
                    snackbarMessage = "Connected as @$handle ($authMethod)"
                )
            }
        }
    }

    fun disconnectWallet() {
        viewModelScope.launch {
            repository.disconnectWallet()
            _uiState.update {
                it.copy(
                    authDialogVisible = false,
                    snackbarMessage = "Wallet disconnected"
                )
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun startRealTimeTicker() {
        realTimeTickerJob?.cancel()
        realTimeTickerJob = viewModelScope.launch {
            while (true) {
                delay(60_000)
                repository.simulateLiveNotification()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        realTimeTickerJob?.cancel()
    }
}
