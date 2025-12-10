package org.izv.dam.psp.agenda.model.repository

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.izv.dam.psp.agenda.model.data.Contact
import java.io.File

class ContactFileRepository(private val context: Context) {

    private val fileName = "contacts.csv"

    private fun getFile(): File = File(context.filesDir, fileName)

    suspend fun readContacts(): List<Contact> = withContext(Dispatchers.IO) {
        val file = getFile()
        if (!file.exists()) return@withContext emptyList()

        file.readLines().mapNotNull { line ->
            val parts = line.split(";")
            if (parts.size >= 3) {
                Contact(parts[0].toInt(), parts[1], parts[2])
            } else null
        }
    }

    private fun saveAll(contacts: List<Contact>) {
        val file = getFile()
        val content = contacts.joinToString("\n") { "${it.id};${it.name};${it.phone}" }
        file.writeText(content)
    }

    suspend fun writeContacts(contact: Contact) = withContext(Dispatchers.IO) {
        val list = readContacts().toMutableList()
        val newId = (list.maxOfOrNull { it.id } ?: 0) + 1
        list.add(contact.copy(id = newId))
        saveAll(list)
    }

    suspend fun editContacts(contact: Contact) = withContext(Dispatchers.IO) {
        val list = readContacts().toMutableList()
        val index = list.indexOfFirst { it.id == contact.id }
        if (index != -1) {
            list[index] = contact
            saveAll(list)
        }
    }

    suspend fun deleteContacts(contact: Contact) = withContext(Dispatchers.IO) {
        val list = readContacts().toMutableList()
        list.removeIf { it.id == contact.id }
        saveAll(list)
    }
}