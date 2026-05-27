package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.LogoWidget
import com.example.ui.screens.*
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ObsidianGlass
import com.example.viewmodel.EcosystemViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: EcosystemViewModel = viewModel()
                AizenEcosystemApp(viewModel)
            }
        }
    }
}

@Composable
fun AizenEcosystemApp(viewModel: EcosystemViewModel) {
    val currentRoute by viewModel.currentNavRoute.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MatteBlack,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MatteBlack)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LogoWidget(modifier = Modifier.weight(1f))
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Badge(
                        containerColor = DeepCrimson.copy(alpha = 0.15f),
                        contentColor = DeepCrimson,
                        modifier = Modifier.border(0.5.dp, DeepCrimson.copy(alpha = 0.5f), RoundedCornerShape(4.dp)).padding(all = 4.dp)
                    ) {
                        Text("SECURE MT5 v5.8", fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                }
                
                // Active status row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Active",
                        tint = Color(0xFF2ECC71),
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Aizen Core Multi-Agent Thread Online",
                        color = Color(0xFF8E8E93),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                HorizontalDivider(color = Color(0xFF1E1E20), thickness = 1.dp)
            }
        },
        bottomBar = {
            EcosystemNavigationBar(
                currentRoute = currentRoute,
                onRouteSelected = { viewModel.updateNavRoute(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentRoute) {
                "dashboard" -> DashboardScreen(viewModel = viewModel)
                "mt5" -> MT5AccountScreen(viewModel = viewModel)
                "fractal" -> FractalEngineScreen(viewModel = viewModel)
                "planner" -> QuadCalculatorScreen(viewModel = viewModel)
                "dictionary" -> SMCGlossaryScreen()
                "chat" -> GeminiChatScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun EcosystemNavigationBar(
    currentRoute: String,
    onRouteSelected: (String) -> Unit
) {
    // Custom luxury glassmorphic bottom navigation bar
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianGlass)
            .border(1.dp, Color(0xFF2A2A2E), RoundedCornerShape(16.dp))
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavigationTabItem(
            route = "dashboard",
            icon = Icons.Default.CandlestickChart,
            label = "Live Board",
            isSelected = currentRoute == "dashboard",
            onSelected = onRouteSelected
        )
        NavigationTabItem(
            route = "mt5",
            icon = Icons.Default.Wallet,
            label = "MT5 Admin",
            isSelected = currentRoute == "mt5",
            onSelected = onRouteSelected
        )
        NavigationTabItem(
            route = "fractal",
            icon = Icons.Default.Share,
            label = "Fractals",
            isSelected = currentRoute == "fractal",
            onSelected = onRouteSelected
        )
        NavigationTabItem(
            route = "planner",
            icon = Icons.Default.OfflineBolt,
            label = "A.I. Exec",
            isSelected = currentRoute == "planner",
            onSelected = onRouteSelected
        )
        NavigationTabItem(
            route = "dictionary",
            icon = Icons.Default.MenuBook,
            label = "SMC Ref",
            isSelected = currentRoute == "dictionary",
            onSelected = onRouteSelected
        )
        NavigationTabItem(
            route = "chat",
            icon = Icons.Default.Psychology,
            label = "Adviser",
            isSelected = currentRoute == "chat",
            onSelected = onRouteSelected
        )
    }
}

@Composable
fun NavigationTabItem(
    route: String,
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onSelected(route) }
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("nav_item_$route"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) DeepCrimson else Color(0xFF8E8E93),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = if (isSelected) Color.White else Color(0xFF8E8E93),
            fontSize = 8.sp,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
        )
    }
}
