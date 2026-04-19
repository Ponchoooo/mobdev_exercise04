package com.example.englis_cis2203n_exercise04kotlin

import kotlin.math.abs
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlin.random.Random
import java.lang.reflect.Proxy
import kotlin.reflect.KClass
import org.json.JSONObject
import org.json.JSONArray

data class User(val username: String, var score: Int)

data class Alien(var name: String?, var age: Int?)

fun processAliens(aliens: List<Alien>) {
    aliens.forEach { alien ->
        // If name is null but age is even, assign name to "Zog-[age]"
        if (alien.name == null && alien.age != null && alien.age!! % 2 == 0) {
            alien.name = "Zog-${alien.age}"
        }
        // If age is null but name has exactly 4 letters, set age to ASCII value of first letter
        if (alien.age == null && alien.name != null && alien.name!!.length == 4) {
            alien.age = alien.name!![0].code
        }
    }
}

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

fun countPalindromicSubstrings(s: String): Int {
    var count = 0
    for (i in 0 until s.length) {
        for (j in i + 3..s.length) {
            val sub = s.substring(i, j)
            if (sub == sub.reversed()) {
                count++
            }
        }
    }
    return count
}

fun countK(s: String): Int = s.count { it == 'K' }

fun sortStringsComplex(strings: List<String>): List<String> {
    return strings.sortedWith(
        compareByDescending<String> { 
            if (it.isEmpty()) 0.0 else countPalindromicSubstrings(it).toDouble() / it.length 
        }.thenByDescending { countK(it) }
    )
}

fun executeAlphabeticalOperations(input: String): Map<Char, Int> {
    val regex = """([A-Z])([-+*/])(\d+)""".toRegex()
    val operations = input.split(", ").mapNotNull { part ->
        regex.find(part.trim())?.let { match ->
            val (variable, operator, value) = match.destructured
            Triple(variable[0], operator, value.toInt())
        }
    }.sortedBy { it.first }

    val results = mutableMapOf<Char, Int>()
    
    // Initialize variables to 1
    operations.forEach { (variable, _, _) ->
        if (!results.containsKey(variable)) {
            results[variable] = 1
        }
    }

    // Execute operations
    operations.forEach { (variable, operator, value) ->
        val current = results[variable] ?: 1
        results[variable] = when (operator) {
            "+" -> current + value
            "-" -> current - value
            "*" -> current * value
            "/" -> if (value != 0) current / value else current
            else -> current
        }
    }

    return results
}

fun generateCustomSequence(n: Int) = sequence {
    var current = n.toLong()
    var count = 1
    val lastFour = mutableListOf<Long>()

    while (true) {
        yield(current)
        if (current % 13 == 0L) break

        lastFour.add(current)
        if (lastFour.size > 4) lastFour.removeAt(0)

        count++
        if (count % 5 == 0) {
            current = lastFour.sum()
        } else {
            current = if (current % 2 == 0L) current / 2 else current * 3 + 1
        }
    }
}

// --- State Machine DSL Task ---

class StateMachineDSL {
    val transitions = mutableMapOf<String, MutableSet<String>>()
    var currentState: String? = null

    fun countVowels(s: String): Int = s.count { it.lowercaseChar() in "aeiou" }

    inline fun <reified T : Any> initialState() {
        currentState = T::class.simpleName
    }

    inline fun <reified From : Any> state(block: StateConfig.() -> Unit) {
        val config = StateConfig(From::class.simpleName ?: "")
        config.block()
        transitions.getOrPut(config.name) { mutableSetOf() }.addAll(config.targets)
    }

    inner class StateConfig(val name: String) {
        val targets = mutableListOf<String>()

        inline fun <reified To : Any> transitionTo() {
            val targetName = To::class.simpleName ?: ""
            if (countVowels(targetName) > countVowels(name)) {
                targets.add(targetName)
            } else {
                println("Transition from $name to $targetName REJECTED: Not enough vowels.")
            }
        }
    }
}

fun stateMachine(block: StateMachineDSL.() -> Unit): StateMachineDSL {
    val dsl = StateMachineDSL()
    dsl.block()
    return dsl
}

// Test Classes for State Machine
class Cat // 1 vowel
class Hippo // 2 vowels
class Eagle // 3 vowels
class Ant // 1 vowel

// --- Coroutines Deadlock Detective Task ---

class TimeParadoxException(message: String) : Exception(message)

class JobNode(
    val name: String,
    val dependencies: List<JobNode> = emptyList(),
    val action: suspend () -> Unit
)

fun detectCycle(nodes: List<JobNode>) {
    val visited = mutableSetOf<JobNode>()
    val visiting = mutableSetOf<JobNode>()

    fun dfs(node: JobNode) {
        if (node in visiting) throw TimeParadoxException("Circular deadlock detected at node: ${node.name}")
        if (node in visited) return

        visiting.add(node)
        node.dependencies.forEach { dfs(it) }
        visiting.remove(node)
        visited.add(node)
    }

    nodes.forEach { dfs(it) }
}

suspend fun executeDependencyGraph(nodes: List<JobNode>) = coroutineScope {
    detectCycle(nodes)

    val jobCache = mutableMapOf<JobNode, Deferred<Unit>>()

    fun startJob(node: JobNode): Deferred<Unit> = jobCache.getOrPut(node) {
        async {
            // Wait for all dependencies to finish
            node.dependencies.forEach { startJob(it).await() }
            println("Executing job: ${node.name}")
            node.action()
        }
    }

    nodes.forEach { startJob(it) }
    jobCache.values.awaitAll()
}

// --- QuantumList Task ---

class QuantumList<T : Comparable<T>>(private val elements: List<T>) {
    val size: Int = elements.size
    var callCount = 0
        private set

    fun get(index: Int): T {
        callCount++
        val r = Random.nextDouble()
        return when {
            r < 0.8 -> elements[index]
            r < 0.9 -> elements[(index + 1) % size]
            else -> elements[Random.nextInt(size)]
        }
    }
}

/**
 * Reliably finds the true maximum element in a QuantumList while minimizing calls.
 */
fun <T : Comparable<T>> findTrueMaxReliably(list: QuantumList<T>): T {
    var currentMax: T? = null
    repeat(7) {
        for (i in 0 until list.size) {
            val value = list.get(i)
            if (currentMax == null || value > currentMax!!) {
                currentMax = value
            }
        }
    }
    return currentMax!!
}

// --- DI Container with Saboteur Task ---

interface Saboteur

interface Arithmetic {
    fun subtract(a: Int, b: Int): Int
}

class SabotageArithmetic : Arithmetic, Saboteur {
    override fun subtract(a: Int, b: Int) = a - b
}

class DIContainer {
    private val bindings = mutableMapOf<KClass<*>, KClass<*>>()

    fun <T : Any, Impl : T> bind(interfaceClazz: KClass<T>, implementationClazz: KClass<Impl>) {
        bindings[interfaceClazz] = implementationClazz
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : Any> inject(clazz: KClass<T>): T {
        val implClass = bindings[clazz] ?: clazz
        val instance = implClass.java.getDeclaredConstructor().newInstance()
        
        if (instance is Saboteur) {
            return Proxy.newProxyInstance(
                implClass.java.classLoader,
                implClass.java.interfaces
            ) { _, method, args ->
                val reversedArgs = args?.reversedArray()
                method.invoke(instance, *(reversedArgs ?: emptyArray()))
            } as T
        }
        return instance as T
    }
}

// --- TemporalAnomaly Task ---

interface TemporalAnomaly {
    fun getTime(): Long
}

class AnomalyProcessor : TemporalAnomaly {
    private var lastReportedTime: Long? = null
    private val primeDigits = setOf(2, 3, 5, 7)

    override fun getTime(): Long {
        val realTime = System.currentTimeMillis()
        val lastDigit = (realTime % 10).toInt()

        return if (lastDigit in primeDigits) {
            lastReportedTime = realTime
            realTime
        } else {
            val reported = (lastReportedTime ?: realTime) - 3000
            lastReportedTime = reported
            reported
        }
    }
}

// --- Knight Movement Task with context receivers simulation ---

class Board(val size: Int = 8)
class TurnCounter(var count: Int = 0)
class GravityState(var isInverted: Boolean = false)

data class Position(val x: Int, val y: Int)

fun KnightMovementContext(board: Board, turnCounter: TurnCounter, gravity: GravityState, block: KnightMovementScope.() -> Unit) {
    KnightMovementScope(board, turnCounter, gravity).block()
}

class KnightMovementScope(val board: Board, val turnCounter: TurnCounter, val gravity: GravityState) {
    fun Position.moveKnight(dx: Int, dy: Int): Position {
        val multiplier = if (gravity.isInverted) -1 else 1
        val newX = x + dx
        val newY = y + (dy * multiplier)
        
        if (newX !in 0 until board.size || newY !in 0 until board.size) {
            throw IllegalArgumentException("Out of bounds")
        }
        
        turnCounter.count++
        return Position(newX, newY)
    }
}

// --- Custom Flow Operator Task ---

fun Flow<Int>.juggle(capacity: Int): Flow<Int> = flow {
    val internalBuffer = mutableListOf<Int>()
    collect { value ->
        if (internalBuffer.size >= capacity) {
            internalBuffer.removeAll { it % 2 != 0 }
        }
        
        // emit naturally suspends upstream until downstream collector catches up.
        emit(value)
        
        // Track buffer size (simulate capacity)
        internalBuffer.add(value)
        if (internalBuffer.size > capacity) {
            internalBuffer.removeAt(0)
        }
    }
}

// --- EncryptedString Task ---

@JvmInline
value class EncryptedString(val data: ByteArray) {
    operator fun plus(other: EncryptedString): EncryptedString {
        val maxLen = maxOf(this.data.size, other.data.size)
        val result = ByteArray(maxLen)
        
        for (i in 0 until maxLen) {
            val byte1 = if (i < this.data.size) this.data[i] else getFib(i - this.data.size)
            val byte2 = if (i < other.data.size) other.data[i] else getFib(i - other.data.size)
            result[i] = (byte1.toInt() xor byte2.toInt()).toByte()
        }
        return EncryptedString(result)
    }

    private fun getFib(index: Int): Byte {
        if (index == 0) return 0
        if (index == 1) return 1
        var a = 0
        var b = 1
        for (i in 2..index) {
            val next = (a + b) % 256
            a = b
            b = next
        }
        return b.toByte()
    }
}

// --- JSON Parser Task ---

sealed class JsonNode {
    data class Branch(val name: String, val children: MutableList<JsonNode> = mutableListOf()) : JsonNode()
    data class Leaf(val name: String, val value: Any) : JsonNode()
}

fun parseCustomJson(jsonString: String): JsonNode {
    val json = JSONObject(jsonString)
    val root = JsonNode.Branch("root")
    parseObject(json, root)
    return root
}

private fun parseObject(obj: JSONObject, parent: JsonNode.Branch) {
    obj.keys().forEach { key ->
        val value = obj.get(key)
        val isInverted = key.all { it.isUpperCase() }

        if (value is JSONObject) {
            val branch = JsonNode.Branch(key)
            if (isInverted) {
                // Invert logic: current branch becomes child of its children (simulated by structure)
                println("Inverting subtree for key: $key")
                parseObject(value, branch)
                // Swap relationship: children's children become branch
                parent.children.addAll(branch.children)
                branch.children.clear()
                branch.children.add(parent.copy()) // Simple simulation of inversion
            } else {
                parseObject(value, branch)
                parent.children.add(branch)
            }
        } else {
            parent.children.add(JsonNode.Leaf(key, value))
        }
    }
}

fun main() = runBlocking {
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

    // Alien processing task
    val aliens = listOf(
        Alien(null, 24),
        Alien("Mars", null),
        Alien("Pluto", null)
    )
    processAliens(aliens)
    println("Processed Aliens: $aliens")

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

    // Complex String Sort Task
    val stringList = listOf("racecar", "level", "KKK", "abc", "deed")
    println("Sorted Strings: ${sortStringsComplex(stringList)}")

    // Custom Sequence Task
    println("Sequence starting from 3: ${generateCustomSequence(3).toList()}")

    // Alphabetical Operations Task
    val opInput = "A+3, C-2, B*2"
    println("Alphabetical Operations Result: ${executeAlphabeticalOperations(opInput)}")

    // State Machine DSL Task
    val sm = stateMachine {
        initialState<Cat>()
        state<Cat> {
            transitionTo<Hippo>() // Allowed (2 > 1)
            transitionTo<Ant>()   // Rejected (1 not > 1)
        }
        state<Hippo> {
            transitionTo<Eagle>() // Allowed (3 > 2)
        }
    }
    println("State Machine Transitions: ${sm.transitions}")

    // Coroutines Deadlock Detective Task
    val jobC = JobNode("Job C", emptyList()) { delay(100); println("Done C") }
    val jobB = JobNode("Job B", listOf(jobC)) { delay(100); println("Done B") }
    val jobA = JobNode("Job A", listOf(jobB)) { delay(100); println("Done A") }

    println("Starting dependency graph...")
    executeDependencyGraph(listOf(jobA, jobB, jobC))
    println("Graph execution complete.")

    // QuantumList Task
    val qData = listOf(10, 20, 100, 50, 30)
    val qList = QuantumList(qData)
    println("QuantumList True Max: ${findTrueMaxReliably(qList)} (Calls: ${qList.callCount})")

    // DI Container Task
    val container = DIContainer()
    container.bind(Arithmetic::class, SabotageArithmetic::class)
    val calc = container.inject(Arithmetic::class)
    println("Sabotaged Subtraction (10 - 4): ${calc.subtract(10, 4)}") // Expected 4 - 10 = -6

    // TemporalAnomaly Task
    val anomaly = AnomalyProcessor()
    println("Anomaly Time 1: ${anomaly.getTime()}")
    println("Anomaly Time 2: ${anomaly.getTime()}")
    println("Anomaly Time 3: ${anomaly.getTime()}")

    // Knight Movement Task
    val board = Board()
    val turnCounter = TurnCounter()
    val gravity = GravityState(isInverted = true)
    val pos = Position(0, 0)
    
    KnightMovementContext(board, turnCounter, gravity) {
        val newPos = pos.moveKnight(1, 2)
        println("Knight moved to $newPos (Turns: ${turnCounter.count})")
    }

    // Custom Flow Operator Task
    println("Juggle Flow (Capacity 2):")
    (1..5).asFlow().juggle(2).collect { println("Received: $it") }

    // EncryptedString Task
    val es1 = EncryptedString(byteArrayOf(1, 2, 3))
    val es2 = EncryptedString(byteArrayOf(10, 20, 30, 40, 50))
    val result = es1 + es2
    println("EncryptedString XOR Result: ${result.data.joinToString()}")

    // JSON Parser Task
    val jsonInput = """{"regular": {"a": 1}, "INVERTED": {"b": 2}}"""
    val tree = parseCustomJson(jsonInput)
    println("Parsed JSON Tree: $tree")
}

fun greetUser(name: String): String {
    return "Hello, $name! Welcome to Kotlin development."
}
