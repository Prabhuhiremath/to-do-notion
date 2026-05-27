package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AppDatabase
import com.example.data.WorkspaceRepository
import com.example.ui.WorkspaceViewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.serialization.Serializable

@Serializable data object DashboardRoute
@Serializable data object NotesRoute
@Serializable data object TasksRoute
@Serializable data object CalendarRoute
@Serializable data object SettingsRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val database = AppDatabase.getDatabase(this)
        val repository = WorkspaceRepository(database.noteDao(), database.taskDao())

        setContent {
            MyApplicationTheme {
                val viewModel: WorkspaceViewModel = viewModel(factory = WorkspaceViewModel.Factory(repository))
                WorkspaceApp(viewModel)
            }
        }
    }
}

@Composable
fun WorkspaceApp(viewModel: WorkspaceViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination?.route

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val isWideScreen = maxWidth > 600.dp

        if (isWideScreen) {
            Row(modifier = Modifier.fillMaxSize()) {
                Sidebar(navController, currentDestination)
                VerticalDivider(color = MaterialTheme.colorScheme.outline)
                Box(modifier = Modifier.weight(1f)) {
                    AppNavHost(navController, viewModel, Modifier.fillMaxSize())
                }
            }
        } else {
            Scaffold(
                topBar = {
                    TopHeader()
                },
                containerColor = MaterialTheme.colorScheme.background
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    AppNavHost(navController, viewModel, Modifier.fillMaxSize())
                    
                    // Floating Bottom Glass Navigation
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 24.dp)
                            .fillMaxWidth(0.9f)
                    ) {
                        FloatingBottomNav(navController, currentDestination)
                    }
                }
            }
        }
    }
}

@Composable
fun TopHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text("N", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
            Column {
                Text("Acme Workspace", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                Text("PERSONAL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = {}, modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.surface, CircleShape).border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha=0.5f), CircleShape)) {
                Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = {}, modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.surface, CircleShape).border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha=0.5f), CircleShape)) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Notifications", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun FloatingBottomNav(navController: NavHostController, currentDestination: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .shadow(16.dp, RoundedCornerShape(36.dp), spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f), RoundedCornerShape(36.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(36.dp))
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavIconButton(navController, currentDestination, "Dashboard", Icons.Default.Dashboard, "com.example.DashboardRoute")
        BottomNavIconButton(navController, currentDestination, "Notes", Icons.AutoMirrored.Filled.Notes, "com.example.NotesRoute")
        
        // Center Add Button
        Box(
            modifier = Modifier
                .offset(y = (-24).dp)
                .size(64.dp)
                .background(MaterialTheme.colorScheme.background, CircleShape)
                .padding(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(12.dp, CircleShape, spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .clickable { navController.navigate("com.example.NotesRoute") { launchSingleTop = true } },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(32.dp))
            }
        }
        
        BottomNavIconButton(navController, currentDestination, "Calendar", Icons.Default.CalendarMonth, "com.example.CalendarRoute")
        BottomNavIconButton(navController, currentDestination, "Settings", Icons.Default.Settings, "com.example.SettingsRoute")
    }
}

@Composable
fun BottomNavIconButton(navController: NavHostController, currentDestination: String?, label: String, icon: ImageVector, route: String) {
    val selected = currentDestination == route
    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    IconButton(onClick = { if (!selected) navController.navigate(route) { launchSingleTop = true } }) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(28.dp))
    }
}

@Composable
fun Sidebar(navController: NavHostController, currentDestination: String?) {
    Column(
        modifier = Modifier
            .width(260.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 32.dp, top = 24.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text("W", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text("Workspace", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
        }

        Text("WORKSPACE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp, start = 8.dp))

        SidebarItem(navController, currentDestination, "Dashboard", Icons.Default.Dashboard, "com.example.DashboardRoute")
        SidebarItem(navController, currentDestination, "Notes", Icons.AutoMirrored.Filled.Notes, "com.example.NotesRoute")
        SidebarItem(navController, currentDestination, "Tasks", Icons.AutoMirrored.Filled.List, "com.example.TasksRoute")
        SidebarItem(navController, currentDestination, "Calendar", Icons.Default.CalendarMonth, "com.example.CalendarRoute")
        
        Spacer(modifier = Modifier.weight(1f))
        
        SidebarItem(navController, currentDestination, "Settings", Icons.Default.Settings, "com.example.SettingsRoute")
        
        // User Profile
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable {  }
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondary))
            Spacer(modifier = Modifier.width(12.dp))
            Text("User Profile", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun SidebarItem(navController: NavHostController, currentDestination: String?, label: String, icon: ImageVector, route: String) {
    val selected = currentDestination == route
    val bgColor = if (selected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f) else Color.Transparent
    val contentColor = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable { if (!selected) navController.navigate(route) { launchSingleTop = true } }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, color = contentColor, style = MaterialTheme.typography.bodyMedium, fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal)
    }
}

@Composable
fun AppNavHost(navController: NavHostController, viewModel: WorkspaceViewModel, modifier: Modifier = Modifier) {
    NavHost(navController = navController, startDestination = DashboardRoute::class.qualifiedName!!, modifier = modifier) {
        composable(DashboardRoute::class.qualifiedName!!) { DashboardScreen(viewModel) }
        composable(NotesRoute::class.qualifiedName!!) { NotesScreen(viewModel) }
        composable(TasksRoute::class.qualifiedName!!) { TasksScreen(viewModel) }
        composable(CalendarRoute::class.qualifiedName!!) { CalendarScreen(viewModel) }
        composable(SettingsRoute::class.qualifiedName!!) { SettingsScreen() }
    }
}
