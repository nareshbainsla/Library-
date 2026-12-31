package com.libraryhub.app.domain

data class Student(val id: Int, val name: String, val phone: String, val fee: Int, val paid: Boolean = false, val present: Boolean = false)
data class Library(val name: String, val plan: String, val active: Boolean)

/** Screens depend only on this, so Firestore can replace the demo data. */
interface LibraryRepository {
    val students: List<Student>
    val libraries: List<Library>
    fun addStudent(name: String, phone: String, fee: Int): Boolean
    fun markPaid(id: Int)
    fun toggleAttendance(id: Int)
    fun toggleLibrary(name: String)
}
