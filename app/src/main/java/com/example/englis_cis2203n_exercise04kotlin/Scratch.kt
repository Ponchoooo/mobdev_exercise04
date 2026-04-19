package com.example.englis_cis2203n_exercise04kotlin

data class User(val username: String, var score: Int)

fun main() {
    // Task A2 (General)
    val name = "Clint" // Replace with your actual name
    var age = 23           // Replace with your actual age
    age += 1
    println("Hello, my name is $name and next year I am $age years old.")

    // Data Class and List task
    val users = listOf(
        User("Alice", 100),
        User("Bob", 150),
        User("Charlie", 200)
    )
    for (user in users) {
        println("User: ${user.username}, Score: ${user.score}")
    }

    // For loop task
    for (i in 1..5) {
        println("Number: $i")
    }

    // Nullable variables task
    var nickname: String? = null
    println("Nickname length (null): ${nickname?.length}")
    nickname = "Clinty"
    println("Nickname length (not null): ${nickname?.length}")

    // Task A3 (General) - greetUser
    val greeting = greetUser(name)
    println(greeting)
}

fun greetUser(name: String): String {
    return "Hello, $name! Welcome to Kotlin development."
}
