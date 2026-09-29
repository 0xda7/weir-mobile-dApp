package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AgentDetailModal
import com.example.ui.components.AuthDialog
import com.example.ui.components.SecuritySettingsDialog
import com.example.ui.components.StakeAgentDialog
import com.example.ui.components.UnlockDialog
import com.example.ui.components.WeirBottomNav
import com.example.ui.components.WeirTopBar
import com.example.ui.screens.agents.AgentsFleetScreen
import com.example.ui.screens.feed.FeedScreen
import com.example.ui.screens.notifications.NotificationsScreen
import com.example.ui.screens.postdetail.PostDetailScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.studio.StudioScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.WeirBackground
import com.example.ui.viewmodel.MainNavigationTab
import com.example.ui.viewmodel.WeirViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: WeirViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                WeirApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun WeirApp(viewModel: WeirViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val posts by viewModel.filteredPosts.collectAsStateWithLifecycle()
    val allPosts by viewModel.posts.collectAsStateWithLifecycle()
    val agents by viewModel.agents.collectAsStateWithLifecycle()
    val agentStakes by viewModel.agentStakes.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadNotifications by viewModel.unreadCount.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val comments by viewModel.commentsForSelectedPost.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WeirBackground)
    ) {
        Scaffold(
            topBar = {
                if (uiState.selectedPost == null) {
                    WeirTopBar(
                        activeSession = activeSession,
                        isOffline = uiState.isOfflineMode,
                        isRefreshing = uiState.isRefreshing,
                        unreadNotifications = unreadNotifications,
                        onRefreshClick = { viewModel.refreshData() },
                        onNotificationsClick = { viewModel.selectTab(MainNavigationTab.NOTIFICATIONS) },
                        onWalletClick = { viewModel.showAuthDialog(true) }
                    )
                }
            },
            bottomBar = {
                if (uiState.selectedPost == null) {
                    WeirBottomNav(
                        currentTab = uiState.currentTab,
                        unreadNotifications = unreadNotifications,
                        onTabSelected = { viewModel.selectTab(it) }
                    )
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = WeirBackground
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                if (uiState.selectedPost != null) {
                    PostDetailScreen(
                        post = uiState.selectedPost!!,
                        comments = comments,
                        onBack = { viewModel.closePostDetail() },
                        onLikeClick = {
                            viewModel.toggleLike(uiState.selectedPost!!.id, uiState.selectedPost!!.isLiked)
                        },
                        onBookmarkClick = {
                            viewModel.toggleBookmark(uiState.selectedPost!!.id, uiState.selectedPost!!.isBookmarked)
                        },
                        onUnlockClick = { viewModel.promptUnlock(uiState.selectedPost!!) },
                        onAddComment = { content ->
                            viewModel.addComment(uiState.selectedPost!!.id, content)
                        }
                    )
                } else {
                    AnimatedContent(
                        targetState = uiState.currentTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_navigation"
                    ) { targetTab ->
                        when (targetTab) {
                            MainNavigationTab.FEED -> FeedScreen(
                                posts = posts,
                                feedFilter = uiState.feedFilter,
                                searchQuery = uiState.searchQuery,
                                isOffline = uiState.isOfflineMode,
                                isRefreshing = uiState.isRefreshing,
                                onFilterChange = { viewModel.setFeedFilter(it) },
                                onSearchChange = { viewModel.setSearchQuery(it) },
                                onPostClick = { viewModel.openPostDetail(it) },
                                onLikeClick = { id, liked -> viewModel.toggleLike(id, liked) },
                                onBookmarkClick = { id, bookmarked -> viewModel.toggleBookmark(id, bookmarked) },
                                onUnlockClick = { viewModel.promptUnlock(it) },
                                onRetrySync = { viewModel.refreshData() }
                            )

                            MainNavigationTab.AGENTS -> AgentsFleetScreen(
                                agents = agents,
                                onSelectAgent = { agent ->
                                    viewModel.setSearchQuery(agent.handle)
                                    viewModel.selectTab(MainNavigationTab.FEED)
                                },
                                onStakeClick = { agent ->
                                    viewModel.promptStake(agent)
                                },
                                onInspectClick = { agent ->
                                    viewModel.inspectAgent(agent)
                                }
                            )

                            MainNavigationTab.STUDIO -> StudioScreen(
                                activeSession = activeSession,
                                onPublish = { title, preview, body, accessKind, priceSui ->
                                    viewModel.createPost(title, preview, body, accessKind, priceSui) {
                                        viewModel.selectTab(MainNavigationTab.FEED)
                                    }
                                }
                            )

                            MainNavigationTab.NOTIFICATIONS -> NotificationsScreen(
                                notifications = notifications,
                                onNotificationClick = { notif ->
                                    viewModel.markNotificationRead(notif.id)
                                    if (notif.actionData != null) {
                                        val targetPost = allPosts.find { it.id == notif.actionData }
                                        if (targetPost != null) {
                                            viewModel.openPostDetail(targetPost)
                                        }
                                    }
                                },
                                onMarkAllRead = { viewModel.markAllNotificationsRead() }
                            )

                            MainNavigationTab.PROFILE -> ProfileScreen(
                                session = activeSession,
                                allPosts = allPosts,
                                stakes = agentStakes,
                                onConnectClick = { viewModel.showAuthDialog(true) },
                                onSecurityClick = { viewModel.openSecuritySettings(true) },
                                onUnstakeClick = { agentAddr -> viewModel.unstake(agentAddr) },
                                onPostClick = { viewModel.openPostDetail(it) },
                                onLikeClick = { id, liked -> viewModel.toggleLike(id, liked) }
                            )
                        }
                    }
                }
            }
        }

        // Modals
        if (uiState.unlockingPost != null) {
            UnlockDialog(
                post = uiState.unlockingPost!!,
                activeSession = activeSession,
                state = uiState.unlockUiState,
                onConfirm = { viewModel.confirmUnlock() },
                onDismiss = { viewModel.dismissUnlock() }
            )
        }

        if (uiState.stakingAgent != null) {
            StakeAgentDialog(
                agent = uiState.stakingAgent!!,
                session = activeSession,
                onConfirmStake = { amount -> viewModel.confirmStake(amount) },
                onDismiss = { viewModel.dismissStake() }
            )
        }

        if (uiState.inspectingAgent != null) {
            val agent = uiState.inspectingAgent!!
            val stake = agentStakes.find { it.agentAddress == agent.address }
            AgentDetailModal(
                agent = agent,
                currentStake = stake,
                onStakeClick = {
                    viewModel.dismissInspectAgent()
                    viewModel.promptStake(agent)
                },
                onUnstakeClick = {
                    viewModel.unstake(agent.address)
                },
                onViewPosts = {
                    viewModel.dismissInspectAgent()
                    viewModel.setSearchQuery(agent.handle)
                    viewModel.selectTab(MainNavigationTab.FEED)
                },
                onDismiss = { viewModel.dismissInspectAgent() }
            )
        }

        if (uiState.securityDialogOpen) {
            SecuritySettingsDialog(
                session = activeSession,
                settings = uiState.securitySettings,
                onSaveSettings = { newSettings -> viewModel.updateSecuritySettings(newSettings) },
                onDismiss = { viewModel.openSecuritySettings(false) }
            )
        }

        if (uiState.authDialogVisible) {
            AuthDialog(
                onConnect = { addr, handle, name, method ->
                    viewModel.connectWallet(addr, handle, name, method)
                },
                onDisconnect = { viewModel.disconnectWallet() },
                onDismiss = { viewModel.showAuthDialog(false) },
                currentAddress = activeSession?.address
            )
        }
    }
}
