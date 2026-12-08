package com.perrillostv.app.ui.navigation

import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.perrillostv.app.R
import com.perrillostv.app.core.ServiceLocator
import com.perrillostv.app.data.model.Profile
import com.perrillostv.app.data.model.Session
import com.perrillostv.app.data.model.SessionState
import com.perrillostv.app.domain.model.PlayRequest
import com.perrillostv.app.ui.auth.LoginScreen
import com.perrillostv.app.ui.catalog.CatalogScreen
import com.perrillostv.app.ui.catalog.MovieDetailScreen
import com.perrillostv.app.ui.catalog.SeriesDetailScreen
import com.perrillostv.app.ui.components.AppLogo
import com.perrillostv.app.ui.components.FocusableCard
import com.perrillostv.app.ui.components.PinEntryDialog
import com.perrillostv.app.ui.components.ProfileAvatar
import com.perrillostv.app.ui.home.HomeScreen
import com.perrillostv.app.ui.live.LiveTvScreen
import com.perrillostv.app.ui.player.PlayerScreen
import com.perrillostv.app.ui.profiles.ProfilesScreen
import com.perrillostv.app.ui.settings.SettingsScreen
import com.perrillostv.app.ui.theme.Amber
import com.perrillostv.app.ui.theme.Coral
import com.perrillostv.app.ui.theme.Cream
import com.perrillostv.app.ui.theme.Ink
import com.perrillostv.app.ui.theme.Midnight
import com.perrillostv.app.ui.theme.Muted
import kotlinx.coroutines.launch

private object Dest {
    const val HOME = "home"
    const val LIVE = "live"
    const val MOVIES = "movies"
    const val SERIES = "series"
    const val SETTINGS = "settings"
    const val PLAYER =
        "player?url={url}&title={title}&cid={cid}&type={type}&start={start}&image={image}&parent={parent}&s={s}&e={e}"

    fun movie(id: String) = "movie/$id"
    fun series(id: String) = "series/$id"
}

private data class NavItem(
    val route: String,
    @StringRes val label: Int,
    val icon: ImageVector
)

private val navItems = listOf(
    NavItem(Dest.HOME, R.string.nav_home, Icons.Rounded.Home),
    NavItem(Dest.LIVE, R.string.nav_live, Icons.Rounded.LiveTv),
    NavItem(Dest.MOVIES, R.string.nav_movies, Icons.Rounded.Movie),
    NavItem(Dest.SERIES, R.string.nav_series, Icons.Rounded.Tv),
    NavItem(Dest.SETTINGS, R.string.nav_settings, Icons.Rounded.Settings)
)

private enum class GateAction { OpenSettings, SwitchProfile }

private fun buildPlayerRoute(request: PlayRequest): String {
    fun encode(value: String) = Uri.encode(value)
    return "player?url=${encode(request.url)}" +
        "&title=${encode(request.title)}" +
        "&cid=${encode(request.contentId)}" +
        "&type=${encode(request.type)}" +
        "&start=${request.startMs}" +
        "&image=${encode(request.image.orEmpty())}" +
        "&parent=${encode(request.parentId.orEmpty())}" +
        "&s=${request.season ?: 0}" +
        "&e=${request.episode ?: 0}"
}

@Composable
fun AppRoot() {
    val preferences = ServiceLocator.preferences
    val sessionState by preferences.sessionStateFlow
        .collectAsStateWithLifecycle(initialValue = SessionState.Loading)
    val activeProfile by preferences.activeProfileFlow
        .collectAsStateWithLifecycle(initialValue = null)

    when (val state = sessionState) {
        SessionState.Loading -> SplashScreen()
        SessionState.None -> LoginScreen()
        is SessionState.Ready -> {
            val profile = activeProfile
            if (profile == null) {
                ProfilesScreen()
            } else {
                MainShell(session = state.session, profile = profile)
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Midnight, Ink))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AppLogo(compact = true, markSize = 88.dp)
            Spacer(Modifier.height(18.dp))
            Text(
                text = "PERRILLOS TV",
                color = Cream,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(22.dp))
            CircularProgressIndicator(color = Coral)
        }
    }
}

@Composable
private fun MainShell(session: Session, profile: Profile) {
    val navController = rememberNavController()
    val preferences = ServiceLocator.preferences
    val scope = rememberCoroutineScope()
    var gateAction by remember { mutableStateOf<GateAction?>(null) }
    var gateError by remember { mutableStateOf(false) }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    val immersive = route?.startsWith(Dest.LIVE) == true || route?.startsWith("player") == true
    val showNavigation = !immersive

    fun navigate(destination: String) {
        navController.navigate(destination) {
            popUpTo(Dest.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun requestNavigation(destination: String) {
        if (destination == Dest.SETTINGS && profile.kids) {
            scope.launch {
                if (preferences.hasPin()) {
                    gateError = false
                    gateAction = GateAction.OpenSettings
                } else {
                    navigate(destination)
                }
            }
        } else {
            navigate(destination)
        }
    }

    fun requestSwitchProfile() {
        if (profile.kids) {
            scope.launch {
                if (preferences.hasPin()) {
                    gateError = false
                    gateAction = GateAction.SwitchProfile
                } else {
                    preferences.setActiveProfile(null)
                }
            }
        } else {
            scope.launch { preferences.setActiveProfile(null) }
        }
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val compact = maxWidth < 700.dp
        val expandedRail = maxWidth >= 1000.dp

        Row(
            Modifier
                .fillMaxSize()
                .then(if (showNavigation) Modifier.safeDrawingPadding() else Modifier)
        ) {
            if (!compact && showNavigation) {
                NavRail(
                    route = route,
                    profile = profile,
                    expanded = expandedRail,
                    onSelect = ::requestNavigation,
                    onProfile = ::requestSwitchProfile
                )
            }

            Column(Modifier.weight(1f).fillMaxHeight()) {
                NavHost(
                    navController = navController,
                    startDestination = Dest.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Dest.HOME) {
                        HomeScreen(
                            session = session,
                            profile = profile,
                            onOpenMovie = { id -> navController.navigate(Dest.movie(id)) },
                            onOpenSeries = { id -> navController.navigate(Dest.series(id)) },
                            onPlay = { request -> navController.navigate(buildPlayerRoute(request)) }
                        )
                    }

                    composable(Dest.LIVE) {
                        LiveTvScreen(
                            session = session,
                            profile = profile,
                            onExit = { navController.popBackStack() }
                        )
                    }

                    composable(Dest.MOVIES) {
                        CatalogScreen(
                            kind = com.perrillostv.app.domain.model.MediaKind.MOVIE,
                            session = session,
                            profile = profile,
                            onOpen = { kind, id ->
                                navController.navigate(
                                    if (kind == com.perrillostv.app.domain.model.MediaKind.MOVIE) Dest.movie(id)
                                    else Dest.series(id)
                                )
                            },
                            onPlay = { request -> navController.navigate(buildPlayerRoute(request)) }
                        )
                    }

                    composable(Dest.SERIES) {
                        CatalogScreen(
                            kind = com.perrillostv.app.domain.model.MediaKind.SERIES,
                            session = session,
                            profile = profile,
                            onOpen = { kind, id ->
                                navController.navigate(
                                    if (kind == com.perrillostv.app.domain.model.MediaKind.MOVIE) Dest.movie(id)
                                    else Dest.series(id)
                                )
                            },
                            onPlay = { request -> navController.navigate(buildPlayerRoute(request)) }
                        )
                    }

                    composable(Dest.SETTINGS) {
                        SettingsScreen(session = session, profile = profile)
                    }

                    composable("movie/{id}") { entry ->
                        val id = entry.arguments?.getString("id").orEmpty()
                        MovieDetailScreen(
                            session = session,
                            profile = profile,
                            movieId = id,
                            onBack = { navController.popBackStack() },
                            onPlay = { request -> navController.navigate(buildPlayerRoute(request)) }
                        )
                    }

                    composable("series/{id}") { entry ->
                        val id = entry.arguments?.getString("id").orEmpty()
                        SeriesDetailScreen(
                            session = session,
                            profile = profile,
                            seriesId = id,
                            onBack = { navController.popBackStack() },
                            onPlay = { request -> navController.navigate(buildPlayerRoute(request)) }
                        )
                    }

                    composable(
                        route = Dest.PLAYER,
                        arguments = listOf(
                            navArgument("url") { type = NavType.StringType; defaultValue = "" },
                            navArgument("title") { type = NavType.StringType; defaultValue = "" },
                            navArgument("cid") { type = NavType.StringType; defaultValue = "" },
                            navArgument("type") { type = NavType.StringType; defaultValue = "movie" },
                            navArgument("start") { type = NavType.LongType; defaultValue = 0L },
                            navArgument("image") { type = NavType.StringType; defaultValue = "" },
                            navArgument("parent") { type = NavType.StringType; defaultValue = "" },
                            navArgument("s") { type = NavType.IntType; defaultValue = 0 },
                            navArgument("e") { type = NavType.IntType; defaultValue = 0 }
                        )
                    ) { entry ->
                        val args = entry.arguments
                        PlayerScreen(
                            url = args?.getString("url").orEmpty(),
                            title = args?.getString("title").orEmpty(),
                            contentId = args?.getString("cid").orEmpty(),
                            contentType = args?.getString("type").orEmpty().ifBlank { "movie" },
                            startMs = args?.getLong("start") ?: 0L,
                            image = args?.getString("image")?.takeIf { it.isNotBlank() },
                            parentId = args?.getString("parent")?.takeIf { it.isNotBlank() },
                            season = args?.getInt("s")?.takeIf { it > 0 },
                            episode = args?.getInt("e")?.takeIf { it > 0 },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                if (compact && showNavigation) {
                    BottomBar(route = route, onSelect = ::requestNavigation)
                }
            }
        }
    }

    gateAction?.let { action ->
        PinEntryDialog(
            title = stringResource(R.string.pin_title),
            subtitle = stringResource(R.string.pin_subtitle),
            error = if (gateError) stringResource(R.string.pin_wrong) else null,
            onDismiss = {
                gateAction = null
                gateError = false
            },
            onConfirm = { pin ->
                scope.launch {
                    if (preferences.verifyPin(pin)) {
                        gateAction = null
                        gateError = false
                        when (action) {
                            GateAction.OpenSettings -> navigate(Dest.SETTINGS)
                            GateAction.SwitchProfile -> preferences.setActiveProfile(null)
                        }
                    } else {
                        gateError = true
                    }
                }
            }
        )
    }
}

@Composable
private fun NavRail(
    route: String?,
    profile: Profile,
    expanded: Boolean,
    onSelect: (String) -> Unit,
    onProfile: () -> Unit
) {
    Column(
        Modifier
            .fillMaxHeight()
            .width(if (expanded) 246.dp else 96.dp)
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppLogo(
            compact = !expanded,
            markSize = if (expanded) 50.dp else 42.dp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Spacer(Modifier.height(26.dp))
        navItems.forEach { item ->
            RailItem(
                item = item,
                selected = isSelected(route, item.route),
                expanded = expanded,
                onClick = { onSelect(item.route) }
            )
        }
        Spacer(Modifier.weight(1f))
        FocusableCard(
            onClick = onProfile,
            modifier = Modifier.padding(horizontal = 12.dp),
            shape = RoundedCornerShape(18.dp),
            focusedScale = 1.04f
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(18.dp))
                    .padding(vertical = 14.dp, horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileAvatar(
                    name = profile.name,
                    avatarIndex = profile.avatarIndex,
                    size = if (expanded) 48.dp else 38.dp,
                    kids = profile.kids
                )
                if (expanded) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (profile.kids) {
                        Text(
                            text = stringResource(R.string.kids_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = Amber
                        )
                    }
                }
            }
        }
        if (expanded) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.profiles_switch),
                style = MaterialTheme.typography.labelSmall,
                color = Muted
            )
        }
    }
}

@Composable
private fun RailItem(
    item: NavItem,
    selected: Boolean,
    expanded: Boolean,
    onClick: () -> Unit
) {
    FocusableCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 3.dp),
        shape = RoundedCornerShape(14.dp),
        focusedScale = 1.03f
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(
                    if (selected) Coral.copy(alpha = 0.16f) else Color.Transparent,
                    RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (expanded) Arrangement.Start else Arrangement.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = if (selected) Coral else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (expanded) {
                Spacer(Modifier.width(12.dp))
                Text(
                    text = stringResource(item.label),
                    color = if (selected) Coral else MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun BottomBar(route: String?, onSelect: (String) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        navItems.forEach { item ->
            NavigationBarItem(
                selected = isSelected(route, item.route),
                onClick = { onSelect(item.route) },
                icon = { Icon(item.icon, contentDescription = null) },
                label = {
                    Text(
                        text = stringResource(item.label),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Coral,
                    selectedTextColor = Coral,
                    indicatorColor = Coral.copy(alpha = 0.18f)
                )
            )
        }
    }
}

private fun isSelected(route: String?, destination: String): Boolean =
    route == destination || route?.startsWith("$destination/") == true
