package com.libraryhub.app.data

import androidx.compose.runtime.mutableStateListOf
import com.libraryhub.app.domain.*

class DemoRepository : LibraryRepository {
    override val students = mutableStateListOf(
        Student(1, "Asha Verma", "9000000001", 800, paid = true, present = true),
        Student(2, "Rohit Saini", "9000000002", 800),
        Student(3, "Neha Jain", "9000000003", 1000, present = true))
    override val libraries = mutableStateListOf(
        Library("Demo Study Point", "Monthly", true), Library("Sample Reading Room", "Yearly", false))

    override fun addStudent(name: String, phone: String, fee: Int): Boolean {
        if (students.size >= 500) return false
        students.add(Student(students.size + 1, name, phone, fee))
        return true
    }
    private fun update(id: Int, change: (Student) -> Student) {
        val i = students.indexOfFirst { it.id == id }
        if (i >= 0) students[i] = change(students[i])
    }
    override fun markPaid(id: Int) = update(id) { it.copy(paid = true) }
    override fun toggleAttendance(id: Int) = update(id) { it.copy(present = !it.present) }
    override fun toggleLibrary(name: String) {
        val i = libraries.indexOfFirst { it.name == name }
        if (i >= 0) libraries[i] = libraries[i].copy(active = !libraries[i].active)
    }
}
