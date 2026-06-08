package com.ebrar.newz.ui.navigation

sealed class Screen(val route: String) {
    data object NewsList : Screen("news_list")
    data object Favorites : Screen("favorites")
    data object NewsDetail : Screen("news_detail")
}
