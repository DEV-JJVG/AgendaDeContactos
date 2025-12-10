package org.izv.dam.psp.agenda.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.izv.dam.psp.agenda.model.data.Contact
import org.izv.dam.psp.agenda.model.repository.ContactFileRepository

class ContactFileViewModel(private val repository: ContactFileRepository) : ViewModel() {

    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts = _contacts.asStateFlow()

    // Variable en la que almaceno el contacto seleccionado para editar
    var currentContact by mutableStateOf<Contact?>(null)
        private set

    fun setCurrentContact(contact: Contact?) {
        currentContact = contact
    }

    fun readContacts() {
        viewModelScope.launch {
            _contacts.value = repository.readContacts()
        }
    }

    fun addContact(name: String, phone: String) {
        viewModelScope.launch {
            // ID 0 temporal, el repo lo asignará
            repository.writeContacts(Contact(0, name, phone))
            readContacts()
        }
    }

    fun editContact(id: Int, name: String, phone: String) {
        viewModelScope.launch {
            repository.editContacts(Contact(id, name, phone))
            readContacts()
        }
    }

    fun deleteContact(contact: Contact) {
        viewModelScope.launch {
            repository.deleteContacts(contact)
            readContacts()
        }
    }
}