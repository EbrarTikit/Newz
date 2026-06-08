package com.ebrar.newz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ebrar.newz.domain.model.Article
import com.ebrar.newz.ui.navigation.BottomNavBar
import com.ebrar.newz.ui.navigation.NewzNavGraph
import com.ebrar.newz.ui.navigation.Screen
import com.ebrar.newz.ui.theme.NewzTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NewzTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                var selectedArticle by remember { mutableStateOf<Article?>(null) }

                val showBottomBar = currentRoute in listOf(
                    Screen.NewsList.route,
                    Screen.Favorites.route
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomBar) {
                            BottomNavBar(
                                currentRoute = currentRoute,
                                onItemClick = { route ->
                                    navController.navigate(route) {
                                        popUpTo(Screen.NewsList.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    NewzNavGraph(
                        navController = navController,
                        onArticleSelected = { selectedArticle = it },
                        selectedArticle = selectedArticle,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
