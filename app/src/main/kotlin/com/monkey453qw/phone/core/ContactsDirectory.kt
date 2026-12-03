package com.monkey453qw.phone.core

import android.content.Context
import android.provider.ContactsContract

data class ContactEntry(val name: String, val number: String)

/**
 * Reads the device address book once per grant and answers T9 / digit queries.
 * Nothing is uploaded; the list never leaves process memory.
 */
class ContactsDirectory(private val context: Context) {

    fun load(): List<ContactEntry> {
        if (!PermissionChecks.isGranted(context, PermissionChecks.CONTACTS)) return emptyList()
        val seen = LinkedHashMap<String, ContactEntry>()
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
        )
        runCatching {
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC",
            )?.use { cursor ->
                val nameIndex = cursor.getColumnIndexOrThrow(projection[0])
                val numberIndex = cursor.getColumnIndexOrThrow(projection[1])
                while (cursor.moveToNext()) {
                    val name = cursor.getString(nameIndex)?.trim().orEmpty()
                    val number = cursor.getString(numberIndex)?.trim().orEmpty()
                    if (name.isEmpty() || PhoneNumber.digitsOf(number).length < 3) continue
                    val key = "${name.lowercase()}|${PhoneNumber.normalize(number)}"
                    seen.putIfAbsent(key, ContactEntry(name = name, number = number))
                }
            }
        }
        return seen.values.sortedBy { it.name.lowercase() }
    }

    fun search(contacts: List<ContactEntry>, query: String, limit: Int = 3): List<ContactEntry> {
        val digits = PhoneNumber.digitsOf(query)
        if (digits.length < 2) return emptyList()
        val needle = digits.takeLast(10)
        return contacts.asSequence()
            .mapNotNull { entry ->
                val nameDigits = PhoneNumber.t9For(entry.name)
                val numberDigits = PhoneNumber.normalize(entry.number)
                val rank = when {
                    nameDigits.startsWith(needle) -> 0
                    numberDigits.startsWith(needle) -> 1
                    numberDigits.contains(needle) -> 2
                    else -> null
                }
                rank?.let { it to entry }
            }
            .sortedWith(compareBy({ it.first }, { it.second.name.lowercase() }))
            .map { it.second }
            .distinctBy { "${it.name.lowercase()}|${PhoneNumber.normalize(it.number)}" }
            .take(limit)
            .toList()
    }

    fun exactMatch(contacts: List<ContactEntry>, raw: String): ContactEntry? {
        val digits = PhoneNumber.digitsOf(raw)
        if (digits.length < 3) return null
        val target = PhoneNumber.normalize(raw)
        return contacts.firstOrNull { PhoneNumber.normalize(it.number) == target }
    }
}
