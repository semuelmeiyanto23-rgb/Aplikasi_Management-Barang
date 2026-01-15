package org.example.app

class UserDao {

    fun validate(username: String, password: String): Boolean {
        return username == "Admin" && password == "Login"
    }
}
