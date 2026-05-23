package com.example.a206730_caoyunhan_cikguizwan_lab4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import kotlinx.coroutines.launch

// =======================
// ROUTES（统一管理导航）⭐重点
// =======================
sealed class Screen(val route: String, val title: String, val icon: ImageVector) {

    object Home : Screen("home", "Home", Icons.Default.Home)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)

    // 👉 不在底部导航栏
    object Plant : Screen("plant", "Plant", Icons.Default.Favorite)
}

// =======================
// DATA + VIEWMODEL
// =======================
data class TreeOrder(
    val name: String,
    val tree: String,
    val location: String,
    val price: Int
)

class TreeViewModel : ViewModel() {

    var order by mutableStateOf<TreeOrder?>(null)
        private set

    var history by mutableStateOf(listOf<TreeOrder>())
        private set

    fun submitOrder(name: String, tree: String, location: String, price: Int) {
        val newOrder = TreeOrder(name, tree, location, price)
        order = newOrder
        history = history + newOrder
    }
}

// =======================
// MAIN ACTIVITY
// =======================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MainScreen()
            }
        }
    }
}

// =======================
// MAIN SCREEN + NAVIGATION
// =======================
@Composable
fun MainScreen() {

    val navController = rememberNavController()
    val viewModel: TreeViewModel = viewModel()

    var selectedTab by remember { mutableIntStateOf(0) }

    // ⭐底部导航配置（以后扩展只改这里）
    val items = listOf(
        Screen.Home,
        Screen.Profile
    )

    Scaffold(
        bottomBar = {
            NavigationBar {

                items.forEachIndexed { index, screen ->

                    NavigationBarItem(
                        selected = selectedTab == index,

                        onClick = {
                            selectedTab = index

                            navController.navigate(screen.route) {

                                // ⭐防止页面无限叠加（面试/考试重点）
                                popUpTo(navController.graph.startDestinationId)

                                // ⭐避免重复创建同一个页面
                                launchSingleTop = true
                            }
                        },

                        icon = {
                            Icon(screen.icon, contentDescription = screen.title)
                        },
                        label = {
                            Text(screen.title)
                        }
                    )
                }
            }
        }
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(padding)
        ) {

            composable(Screen.Home.route) {
                HomeScreen {
                    navController.navigate(Screen.Plant.route)
                }
            }

            composable(Screen.Profile.route) {
                ProfileScreen(viewModel)
            }

            composable(Screen.Plant.route) {
                PlantScreen(
                    onBack = { navController.popBackStack() },
                    viewModel = viewModel
                )
            }
        }
    }
}

// =======================
// HOME SCREEN
// =======================
@Composable
fun HomeScreen(onPlantClick: () -> Unit) {

    val bg = Brush.verticalGradient(
        listOf(Color(0xFFA5D6A7), Color(0xFFE8F5E9), Color.White)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(16.dp)
    ) {
        item { HeaderSection() }
        item { Spacer(Modifier.height(16.dp)) }
        item { StatsCard() }
        item { Spacer(Modifier.height(20.dp)) }

        item { FeatureCard("Park Trees", Icons.Default.Home) {} }
        item { Spacer(Modifier.height(12.dp)) }

        item { FeatureCard("Ancient Trees", Icons.Default.Star) {} }

        item { Spacer(Modifier.height(20.dp)) }

        item { SectionCard(onPlantClick) }
    }
}

// =======================
// HEADER
// =======================
@Composable
fun HeaderSection() {

    Row(verticalAlignment = Alignment.CenterVertically) {

        Box(
            modifier = Modifier
                .size(50.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, null, tint = Color.White)
        }

        Spacer(Modifier.width(12.dp))

        Column {
            Text("Welcome back,", fontSize = 14.sp)
            Text(
                "Tree Lover 🌿",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// =======================
// STATS
// =======================
@Composable
fun StatsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            StatItem("12", "Trees")
            StatItem("5", "Adopted")
            StatItem("3", "Progress")
        }
    }
}

@Composable
fun StatItem(num: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(num, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, fontSize = 12.sp)
    }
}

// =======================
// FEATURE CARD
// =======================
@Composable
fun FeatureCard(title: String, icon: ImageVector, onClick: () -> Unit) {

    Box(
        Modifier
            .fillMaxWidth()
            .height(110.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
                ),
                RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(
            Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold)
                Text("Tap to explore", color = Color.White.copy(0.8f))
            }

            Icon(icon, null, tint = Color.White)
        }
    }
}

// =======================
// QUICK ACTIONS
// =======================
@Composable
fun SectionCard(onPlantClick: () -> Unit) {

    Column {

        Text(
            "Quick Actions",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(12.dp))

        GridRow("Online Adoption", Icons.Default.Person,
            "Plant Trees", Icons.Default.Favorite,
            onPlantClick)

        GridRow("Special Plants", Icons.Default.Place,
            "Records", Icons.Default.Menu,
            onPlantClick)

        GridRow("Take Photo", Icons.Default.Check,
            "Progress", Icons.Default.Info,
            onPlantClick)
    }
}

@Composable
fun GridRow(
    t1: String, i1: ImageVector,
    t2: String, i2: ImageVector,
    onPlantClick: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        SmallCard(t1, i1, onPlantClick)
        SmallCard(t2, i2, onPlantClick)
    }
}

@Composable
fun SmallCard(
    title: String,
    icon: ImageVector,
    onPlantClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .height(90.dp)
            .padding(6.dp)
            .clickable {
                if (title == "Plant Trees") onPlantClick()
            },
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            Modifier.padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, null)
            Text(title)
        }
    }
}

// =======================
// PROFILE
// =======================
@Composable
fun ProfileScreen(viewModel: TreeViewModel) {

    val history = viewModel.history

    Column(
        Modifier.fillMaxSize().padding(16.dp)
    ) {

        Text("Profile", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(12.dp))

        if (history.isEmpty()) {
            Text("No orders yet")
        } else {
            Text("Order History", fontWeight = FontWeight.Bold)

            history.forEach {
                Card(
                    Modifier
                        .fillMaxWidth()
                        .padding(6.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Name: ${it.name}")
                        Text("Tree: ${it.tree}")
                        Text("Location: ${it.location}")
                        Text("Price: RM ${it.price}")
                    }
                }
            }
        }
    }
}

// =======================
// PLANT SCREEN
// =======================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantScreen(onBack: () -> Unit, viewModel: TreeViewModel) {

    val districts = listOf("Kajang", "Bangi", "Cheras")

    val trees = mapOf(
        "Rambutan Tree" to 60,
        "Mangosteen Tree" to 90,
        "Palm Oil Tree" to 150
    )

    var district by remember { mutableStateOf(districts[0]) }
    var tree by remember { mutableStateOf(trees.keys.first()) }
    var name by remember { mutableStateOf("") }

    var districtExpanded by remember { mutableStateOf(false) }
    var treeExpanded by remember { mutableStateOf(false) }

    val price = trees[tree] ?: 0

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
            }

            Text("Plant Trees 🌱", fontSize = 22.sp, fontWeight = FontWeight.Bold)

            Spacer(Modifier.height(12.dp))

            TextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("Tree Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            // District Dropdown
            ExposedDropdownMenuBox(
                expanded = districtExpanded,
                onExpandedChange = { districtExpanded = !districtExpanded }
            ) {
                OutlinedTextField(
                    value = district,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("District") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = districtExpanded)
                    },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = districtExpanded,
                    onDismissRequest = { districtExpanded = false }
                ) {
                    districts.forEach {
                        DropdownMenuItem(
                            text = { Text(it) },
                            onClick = {
                                district = it
                                districtExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Tree Dropdown
            ExposedDropdownMenuBox(
                expanded = treeExpanded,
                onExpandedChange = { treeExpanded = !treeExpanded }
            ) {
                OutlinedTextField(
                    value = tree,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tree Type") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = treeExpanded)
                    },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = treeExpanded,
                    onDismissRequest = { treeExpanded = false }
                ) {
                    trees.keys.forEach {
                        DropdownMenuItem(
                            text = { Text(it) },
                            onClick = {
                                tree = it
                                treeExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    viewModel.submitOrder(name, tree, district, price)

                    scope.launch {
                        snackbarHostState.showSnackbar("Order Submitted Successfully!")
                    }

                    name = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit")
            }

            Spacer(Modifier.height(10.dp))

            Text("Price: RM $price")
        }
    }
}