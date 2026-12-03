package com.example.codebrahma.ui.navigation

sealed class Screen(val route: String, val title: String) {
    data object Home : Screen("home", "Home")
    data object Snippets : Screen("snippets", "Code Snippets")
    data object PythonRunner : Screen("python_runner", "Python Sandbox")
    data object AIDebugAssistant : Screen("ai_debug", "AI Debug Assistant")
    data object Profile : Screen("profile", "Profile")
    data object Tasks : Screen("tasks", "Tasks & Reminders")
    data object Bookmarks : Screen("bookmarks", "Bookmarks")
    data object TechNews : Screen("tech_news", "Developer Insights")
    data object LearningPaths : Screen("learning_paths", "AI Learning Paths")
    data object CodeScanner : Screen("code_scanner", "Code Scanner (OCR)")
    data object CodeOptimizer : Screen("code_optimizer", "Code Optimizer")
    data object Settings : Screen("settings", "Settings")
}
