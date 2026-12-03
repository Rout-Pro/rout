package com.gyan.rout

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gyan.rout.ui.RoutViewModel
import com.gyan.rout.ui.components.AuroraBackground
import com.gyan.rout.ui.components.GlassFillStrong
import com.gyan.rout.ui.screens.ChatScreen
import com.gyan.rout.ui.screens.ChatsScreen
import com.gyan.rout.ui.screens.ModelsScreen
import com.gyan.rout.ui.screens.PalsScreen
import com.gyan.rout.ui.screens.SettingsScreen
import com.gyan.rout.ui.theme.AuroraCyan
import com.gyan.rout.ui.theme.RoutTheme
import com.gyan.rout.ui.theme.TextMuted
import com.gyan.rout.ui.theme.TextSecondary

/** App destinations. Top-level tabs: Chats, Models, Pals, Settings. */
sealed interface Route {
    data object Chats : Route
    data object Models : Route
    data object Pals : Route
    data object Settings : Route
    data class ChatDetail(val sessionId: String) : Route
}

class RoutViewModelFactory(private val app: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RoutViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RoutViewModel(app) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoutTheme {
                RoutRoot()
            }
        }
    }
}

@Composable
private fun RoutRoot() {
    val context = LocalContext.current
    val app = context.applicationContext as Application
    val viewModel: RoutViewModel = viewModel(factory = RoutViewModelFactory(app))
    val state by viewModel.state.collectAsState()
    var route by remember { mutableStateOf<Route>(Route.Chats) }

    val isDetail = route is Route.ChatDetail

    BackHandler(enabled = isDetail) {
        route = Route.Chats
    }

    AuroraBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = route,
                transitionSpec = {
                    (fadeIn() + slideInHorizontally { it / 4 }) togetherWith
                        (fadeOut() + slideOutHorizontally { -it / 4 })
                },
                label = "route",
                modifier = Modifier.fillMaxSize()
            ) { currentRoute ->
                when (currentRoute) {
                    is Route.Chats -> ChatsScreen(
                        state = state,
                        onOpenChat = { route = Route.ChatDetail(it) },
                        onNewChat = { route = Route.ChatDetail(viewModel.newChat()) },
                        onDeleteChat = { viewModel.deleteChat(it) }
                    )

                    is Route.ChatDetail -> {
                        val session = state.chats.firstOrNull { it.id == currentRoute.sessionId }
                        if (session != null) {
                            ChatScreen(
                                session = session,
                                state = state,
                                onBack = { route = Route.Chats },
                                onSend = { viewModel.sendMessage(session.id, it) },
                                onRegenerate = { viewModel.regenerate(session.id) },
                                onModelChange = { viewModel.setChatModel(session.id, it) }
                            )
                        } else {
                            // Chat was deleted while open — go back to the list.
                            route = Route.Chats
                        }
                    }

                    is Route.Models -> ModelsScreen(
                        state = state,
                        onSelectDefault = { viewModel.setDefaultModel(it) }
                    )

                    is Route.Pals -> PalsScreen(
                        state = state,
                        onSelectPal = { viewModel.setActivePal(it) },
                        onCreatePal = { name, personality ->
                            viewModel.addCustomPal(name, personality)
                        },
                        onDeleteCustomPal = { viewModel.deleteCustomPal(it) }
                    )

                    is Route.Settings -> SettingsScreen(
                        state = state,
                        onUserNameChange = { viewModel.setUserName(it) },
                        onDefaultModelChange = { viewModel.setDefaultModel(it) },
                        onClearAllChats = { viewModel.clearAllChats() }
                    )
                }
            }

            // Floating glass bottom tab bar (hidden inside a chat).
            if (!isDetail) {
                GlassTabBar(
                    currentRoute = route,
                    onSelect = { route = it },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                )
            }
        }
    }
}

private data class Tab(
    val route: Route,
    val label: String,
    val icon: ImageVector
)

private val TABS = listOf(
    Tab(Route.Chats, "Chats", Icons.Filled.ChatBubble),
    Tab(Route.Models, "Models", Icons.Filled.AutoAwesome),
    Tab(Route.Pals, "Pals", Icons.Filled.People),
    Tab(Route.Settings, "Settings", Icons.Filled.Settings)
)

@Composable
private fun GlassTabBar(
    currentRoute: Route,
    onSelect: (Route) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(GlassFillStrong, CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TABS.forEach { tab ->
            val selected = currentRoute == tab.route
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(
                        if (selected) Color.White.copy(alpha = 0.14f) else Color.Transparent,
                        CircleShape
                    )
                    .clickable { onSelect(tab.route) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.label,
                    tint = if (selected) AuroraCyan else TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = tab.label,
                    color = if (selected) Color.White else TextMuted,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}
