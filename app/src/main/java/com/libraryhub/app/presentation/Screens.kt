package com.libraryhub.app.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.libraryhub.app.domain.LibraryRepository

@Composable
fun AuthScreen(onOwner: () -> Unit, onAdmin: () -> Unit) {
    var register by rememberSaveable { mutableStateOf(false) }
    var library by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(color = Ink, contentColor = Brass, shape = MaterialTheme.shapes.extraLarge, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(28.dp)) {
                Text("LibraryHub", style = MaterialTheme.typography.displaySmall)
                Text("Seats, students and fees in one place")
            }
        }
        Text(if (register) "Register your library" else "Owner sign in", style = MaterialTheme.typography.headlineSmall)
        if (register) Field(library, "Library name") { library = it }
        Field(email, "Email", KeyboardType.Email) { email = it }
        Field(password, "Password", KeyboardType.Password) { password = it }
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
        Button({
            error = when {
                register && library.isBlank() -> "Enter your library name"
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Enter a valid email"
                password.length < 6 -> "Use at least 6 characters"
                else -> ""
            }
            if (error.isEmpty()) onOwner()
        }, Modifier.fillMaxWidth()) { Text(if (register) "Register" else "Sign in") }
        TextButton({ register = !register; error = "" }) { Text(if (register) "I already have an account" else "Register a new library") }
        OutlinedButton(onAdmin, Modifier.fillMaxWidth()) { Text("Open Super Admin demo") }
        Text("Demo mode: nothing is saved or verified yet.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun Page(title: String, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) =
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text(title, Modifier.padding(vertical = 12.dp), style = MaterialTheme.typography.headlineMedium) }
        content()
    }

@Composable
fun Dashboard(repo: LibraryRepository, onPlan: () -> Unit) = Page("Today at your library") {
    val s = repo.students
    item {
        Surface(color = Ink, contentColor = Brass, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp)) {
                Text("₹${s.filter { it.paid }.sumOf { it.fee }}", style = MaterialTheme.typography.displaySmall)
                Text("collected this month, ₹${s.filterNot { it.paid }.sumOf { it.fee }} pending")
            }
        }
    }
    item {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Stat("Students of 500", "${s.size}", Modifier.weight(1f))
            Stat("Present today", "${s.count { it.present }}", Modifier.weight(1f))
        }
    }
    item { Row2("Subscription", "Demo trial") { TextButton(onPlan) { Text("Manage") } } }
}

@Composable
fun Students(repo: LibraryRepository) {
    var adding by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    Page("Students") {
        item { Button({ adding = true }) { Text("Add student") } }
        item { Field(query, "Search by name or phone") { query = it } }
        val found = repo.students.filter { it.name.contains(query, true) || query in it.phone }
        if (found.isEmpty()) item { Text("No student matches this search.") }
        items(found, key = { it.id }) { Row2(it.name, "${it.phone}, ₹${it.fee} a month") }
    }
    if (adding) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var fee by remember { mutableStateOf("") }
        val valid = name.isNotBlank() && phone.length == 10 && phone.all { it.isDigit() } && (fee.toIntOrNull() ?: 0) > 0
        AlertDialog(onDismissRequest = { adding = false }, title = { Text("Add student") },
            text = {
                Column {
                    Field(name, "Full name") { name = it }
                    Field(phone, "10-digit phone", KeyboardType.Phone) { phone = it }
                    Field(fee, "Monthly fee (₹)", KeyboardType.Number) { fee = it }
                }
            },
            confirmButton = { TextButton({ repo.addStudent(name.trim(), phone, fee.toInt()); adding = false }, enabled = valid) { Text("Save") } },
            dismissButton = { TextButton({ adding = false }) { Text("Cancel") } })
    }
}

@Composable
fun Fees(repo: LibraryRepository) = Page("This month’s fees") {
    items(repo.students, key = { it.id }) {
        Row2(it.name, "₹${it.fee}, ${if (it.paid) "paid" else "due"}") {
            if (!it.paid) Button({ repo.markPaid(it.id) }) { Text("Mark paid") }
        }
    }
}

@Composable
fun Attendance(repo: LibraryRepository) = Page("Attendance today") {
    items(repo.students, key = { it.id }) {
        Row2(it.name, if (it.present) "Present" else "Absent") { Switch(it.present, { _ -> repo.toggleAttendance(it.id) }) }
    }
}

@Composable
fun Subscription(onBack: () -> Unit) = Page("Subscription") {
    item { TextButton(onBack) { Text("Back to dashboard") } }
    items(listOf("Monthly", "Quarterly", "Yearly")) { Row2("$it plan", "Up to 500 students. Price set by the Super Admin.") }
}

@Composable
fun Admin(repo: LibraryRepository, onExit: () -> Unit) = Page("All libraries") {
    item { TextButton(onExit) { Text("Sign out") } }
    items(repo.libraries, key = { it.name }) {
        Row2(it.name, "${it.plan}, ${if (it.active) "active" else "suspended"}") {
            TextButton({ repo.toggleLibrary(it.name) }) { Text(if (it.active) "Suspend" else "Activate") }
        }
    }
}
