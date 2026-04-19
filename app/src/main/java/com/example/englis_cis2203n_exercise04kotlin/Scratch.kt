package com.example.englis_cis2203n_exercise04kotlin

import kotlin.math.abs

data class User(val username: String, var score: Int)

fun alternatingSumWithTwist(numbers: List<Int>): Int {
    var total = 0
    for (i in numbers.indices) {
        var num = numbers[i]
        
        // Twist: If multiple of 7, replace with sum of digits
        if (num % 7 == 0) {
            num = abs(num).toString().map { it.digitToInt() }.sum()
        }
        
        // Alternating logic: Even index -> Add, Odd index -> Subtract
        if (i % 2 == 0) {
            total += num
        } else {
            total -= num
        }
    }
    return total
}

fun String.vcvShift(): String {
    if (this.length % 2 == 0) return this

    val vowels = "aeiouAEIOU"
    val result = StringBuilder()
    var i = 0

    while (i < this.length) {
        if (i > 0 && i < this.length - 1) {
            val prev = this[i - 1]
            val mid = this[i]
            val next = this[i + 1]

            val isVowel = mid in vowels
            val isConsonant = prev.isLetter() && prev.lowercaseChar() !in vowels
            val identicalConsonants = prev.lowercaseChar() == next.lowercaseChar() && isConsonant

            if (isVowel && identicalConsonants) {
                // Remove the previous character already added to result
                result.deleteCharAt(result.length - 1)
                val block = "${prev}${mid.uppercaseChar()}${next}"
                result.append(block).append(block)
                i += 2 // Skip the next character as it was part of the block
                continue
            }
        }
        result.append(this[i])
        i++
    }
    return result.toString()
}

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

    // Extension Function Task: Vowel-Consonant-Vowel Shift
    val testString = "bab"
    println("Original: $testString, Shifted: ${testString.vcvShift()}")
    val complexString = "cbabc"
    println("Original: $complexString, Shifted: ${complexString.vcvShift()}")

    // Odd-Even Alternating Sum with a Twist
    val numbers = listOf(7, 14, 3) // 7->7, 14->5, 3->3. Logic: 7 - 5 + 3 = 5
    println("Alternating Sum of $numbers: ${alternatingSumWithTwist(numbers)}")
}

fun greetUser(name: String): String {
    return "Hello, $name! Welcome to Kotlin development."
}
