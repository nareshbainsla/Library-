package com.libraryhub.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.libraryhub.app.data.DemoRepository
import com.libraryhub.app.presentation.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AppTheme { App() } }
    }
}

@Composable
private fun App() {
    val repo = remember { DemoRepository() }
    var role by rememberSaveable { mutableStateOf("") }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Home" to Icons.Default.Home, "Students" to Icons.Default.Person,
        "Fees" to Icons.Default.ShoppingCart, "Attendance" to Icons.Default.DateRange)
    BackHandler(role == "owner" && tab != 0) { tab = 0 }
    Scaffold(bottomBar = {
        if (role == "owner") NavigationBar {
            tabs.forEachIndexed { i, (label, icon) ->
                NavigationBarItem(tab == i, { tab = i }, { Icon(icon, null) }, label = { Text(label) })
            }
        }
    }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).imePadding()) {
            when {
                role == "admin" -> Admin(repo) { role = "" }
                role == "" -> AuthScreen({ tab = 0; role = "owner" }, { role = "admin" })
                tab == 1 -> Students(repo)
                tab == 2 -> Fees(repo)
                tab == 3 -> Attendance(repo)
                tab == 4 -> Subscription { tab = 0 }
                else -> Dashboard(repo) { tab = 4 }
            }
        }
    }
}
