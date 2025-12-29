package com.example.trueauthprototype.data

// A simple way to represent a User
data class User(
    val phone: String,
    val password: String,
    val role: String // "AGENT" or "CUSTOMER"
)

class LoginRepository {
    // These are your 2 dummy accounts
    private val dummyAccounts = listOf(
        User("9848350950", "Ktv@123", "AGENT"),
        User("9059011220", "Kvr@123", "AGENT"),
        User("9618558420", "Kal@123", "CUSTOMER"),
        User("9849221690", "Unm@123", "CUSTOMER")
    )

    fun login(phone: String, password: String): User? {
        // Checks if the entered phone and password match our dummy list
        return dummyAccounts.find { it.phone == phone && it.password == password }
    }
}