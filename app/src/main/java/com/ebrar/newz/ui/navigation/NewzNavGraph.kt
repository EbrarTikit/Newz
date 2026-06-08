package com.ebrar.newz.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ebrar.newz.domain.model.Article
import com.ebrar.newz.ui.favorites.FavoritesScreen
import com.ebrar.newz.ui.favorites.FavoritesViewModel
import com.ebrar.newz.ui.newsdetail.NewsDetailScreen
import com.ebrar.newz.ui.newsdetail.NewsDetailViewModel
import com.ebrar.newz.ui.newslist.NewsListScreen
import com.ebrar.newz.ui.newslist.NewsListViewModel

@Composable
fun NewzNavGraph(
    navController: NavHostController,
    onArticleSelected: (Article) -> Unit,
    selectedArticle: Article?,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.NewsList.route,
        modifier = modifier
    ) {
        composable(
            route = Screen.NewsList.route,
            enterTransition = { fadeIn(tween(300)) },
            exitTransition = { fadeOut(tween(300)) }
        ) {
            val viewModel: NewsListViewModel = hiltViewModel()
            NewsListScreen(
                viewModel = viewModel,
                onArticleClick = { article ->
                    onArticleSelected(article)
                    navController.navigate(Screen.NewsDetail.route)
                }
            )
        }

        composable(
            route = Screen.Favorites.route,
            enterTransition = { fadeIn(tween(300)) },
            exitTransition = { fadeOut(tween(300)) }
        ) {
            val viewModel: FavoritesViewModel = hiltViewModel()
            FavoritesScreen(
                viewModel = viewModel,
                onArticleClick = { article ->
                    onArticleSelected(article)
                    navController.navigate(Screen.NewsDetail.route)
                }
            )
        }

        composable(
            route = Screen.NewsDetail.route,
            enterTransition = {
                scaleIn(
                    initialScale = 0.9f,
                    animationSpec = tween(350)
                ) + fadeIn(tween(350))
            },
            exitTransition = {
                scaleOut(
                    targetScale = 0.9f,
                    animationSpec = tween(350)
                ) + fadeOut(tween(350))
            },
            popEnterTransition = { fadeIn(tween(300)) },
            popExitTransition = {
                scaleOut(
                    targetScale = 0.9f,
                    animationSpec = tween(350)
                ) + fadeOut(tween(350))
            }
        ) {
            val viewModel: NewsDetailViewModel = hiltViewModel()
            LaunchedEffect(selectedArticle) {
                selectedArticle?.let { viewModel.setArticle(it) }
            }
            selectedArticle?.let {
                NewsDetailScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
