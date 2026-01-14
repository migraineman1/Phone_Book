package phonebook

import java.io.File
import kotlin.math.floor
import kotlin.math.sqrt
import kotlin.math.min as mathMin

fun findValue(list: MutableList<List<String>>, value: String): Boolean {
    for (index in 1 until list.size) {
        if (list[index][1] == value) return true
    }
    return false
}

fun createHashTable(list: MutableList<List<String>>): Map<String, Int> {
    val hashTable = mutableMapOf<String, Int>()
    for (index in 1 until list.size) {
        val name = list[index][1]
        hashTable[name] = index
    }
    return hashTable
}

fun hashSearch(table: Map<String, Int>, names: MutableList<String>): Int {
    var counter = 0
    for (name in names) {
        if (table.containsKey(name)) counter++
    }
    return counter
}

fun quickSort(list: List<List<String>>): List<List<String>> {
    val (lowList, highList) = list.partition { it[1] < list[0][1] }
    if (lowList.size <= 1 && highList.size <= 1) return list
    return quickSort(lowList) + quickSort(highList)
}

fun binarySearch(list: MutableList<List<String>>, names: MutableList<String>): Int {
    var counter = 0
    for (name in names) {
        var lowIndex = 0
        var highIndex = list.size - 1
        while (lowIndex < highIndex) {
            val midIndex = (lowIndex + highIndex) / 2
            if (list[midIndex][1] == name) {
                counter++
                continue
            } else if (list[midIndex][1] < name) lowIndex = midIndex
            else highIndex = midIndex
        }
    }
    return counter
}

fun jumpSearch(list: MutableList<List<String>>, names: MutableList<String>): Int {
    var counter = 0
    for (name in names) {
        var curr = 1                             // current position, to begin with is 1
        var prev = 1                             // keep track of previous position
        val last = list.size                    // last element of the array
        val step = floor(sqrt(last.toDouble())).toInt()           // size of blocks

        while (list[curr][1] < name) {          // moving from block to block
            if (curr == last) {            // if we have reached the end, and still not found
                continue                   // it means the element is not in the array
            }
            prev = curr                      // store position before moving forward
            curr = mathMin(
                (curr + step),
                last
            )    // move to the next block or the last element if we already are in the last block
        }


        while (list[curr][1] > name && curr > prev) {        // performing backwards linear search until we find it
            curr = curr - 1                    // move backwards
        }
        if (curr <= prev) continue             // if we move to the previous block and still not found
        // it means the element is not there

        if (list[curr][1] == name) counter++       // if there is a match it means we found the element

    }
    return counter
}


fun linearSearch(list: MutableList<List<String>>, names: MutableList<String>): Int {
    var counter = 0
    for (name in names) {
        if (findValue(list, name)) counter++
    }
    return counter
}

fun bubbleSort(list: MutableList<List<String>>, timeLimit: Long): MutableList<List<String>> {
    val sortStartTime = System.currentTimeMillis()
    for (i in list.indices) {
        for (j in 0 until list.size - i - 1) {
            if (System.currentTimeMillis() - sortStartTime > timeLimit) return list.toMutableList()
            if (list[j][1].compareTo(list[j + 1][1]) > 0) {
                val temp = list[j]
                list[j] = list[j + 1]
                list[j + 1] = temp
            }
        }
    }
    return list
}


fun fileExists(file: File): Boolean {
    return file.exists() && file.isFile
}

fun main() {
    val directoryFileName = "/home/charles-perry/Downloads/directory.txt"
    val directoryFile = File(directoryFileName)
    val namesToSearchFileName = "/home/charles-perry/Downloads/find.txt"
    val namesToSearchFile = File(namesToSearchFileName)

    if (fileExists(directoryFile) && fileExists(namesToSearchFile)) {
        val directory = mutableListOf<List<String>>()
        directoryFile.forEachLine { line ->
            directory.add(line.split(" ", limit = 2))
        }

        val namesToSearch = mutableListOf<String>()
        namesToSearchFile.forEachLine { line ->
            namesToSearch.add(line)
        }

        println("Start searching (linear search)...")
        var startTime = System.currentTimeMillis()
        var counter = linearSearch(directory, namesToSearch)
        var endTime = System.currentTimeMillis()
        var duration = endTime - startTime
        var minutes = duration / 60000
        var seconds = (duration % 60000) / 1000
        var milliseconds = duration % 1000
        println("Found $counter / ${namesToSearch.size} entries.")
        println("Time taken: $minutes min. $seconds sec. $milliseconds ms.")
        println()

        println("Start searching (bubble sort + jump search)...")
        startTime = System.currentTimeMillis()
        var sortedDirectory = bubbleSort(directory, duration)
        var endSortTime = System.currentTimeMillis()
        var sortDuration = endSortTime - startTime
        if (sortedDirectory.isEmpty()) {
            counter = linearSearch(directory, namesToSearch)
        } else {
            counter = jumpSearch(sortedDirectory, namesToSearch)
        }
        endTime = System.currentTimeMillis()
        duration = endTime - startTime
        minutes = duration / 60000
        seconds = (duration % 60000) / 1000
        milliseconds = duration % 1000
        println("Found $counter / ${namesToSearch.size} entries.")
        println("Time taken: $minutes min. $seconds sec. $milliseconds ms.")
        minutes = sortDuration / 60000
        seconds = (sortDuration % 60000) / 1000
        milliseconds = sortDuration % 1000
        if (sortedDirectory.isEmpty()) {
            println("Sorting time: $minutes min. $seconds sec. $milliseconds ms. - STOPPED, moved to linear search")
        } else {
            println("Sorting time: $minutes min. $seconds sec. $milliseconds ms.")
        }
        var searchDuration = endTime - endSortTime
        minutes = searchDuration / 60000
        seconds = (searchDuration % 60000) / 1000
        milliseconds = searchDuration % 1000
        println("Searching time: $minutes min. $seconds sec. $milliseconds ms.")

        println("Start searching (quick sort + binary search)...")
        startTime = System.currentTimeMillis()
        sortedDirectory = quickSort(directory).toMutableList()
        endSortTime = System.currentTimeMillis()
        sortDuration = endSortTime - startTime
        counter = jumpSearch(sortedDirectory, namesToSearch)
        endTime = System.currentTimeMillis()
        duration = endTime - startTime
        minutes = duration / 60000
        seconds = (duration % 60000) / 1000
        milliseconds = duration % 1000
        println("Found $counter / ${namesToSearch.size} entries.")
        println("Time taken: $minutes min. $seconds sec. $milliseconds ms.")
        minutes = sortDuration / 60000
        seconds = (sortDuration % 60000) / 1000
        milliseconds = sortDuration % 1000
        println("Sorting time: $minutes min. $seconds sec. $milliseconds ms.")
        searchDuration = endTime - endSortTime
        minutes = searchDuration / 60000
        seconds = (searchDuration % 60000) / 1000
        milliseconds = searchDuration % 1000
        println("Searching time: $minutes min. $seconds sec. $milliseconds ms.")

        println("Start searching (hash table)...")
        startTime = System.currentTimeMillis()
        val hashTable = createHashTable(directory)
        val endCreateTime = System.currentTimeMillis()
        val createDuration = endCreateTime - startTime
        counter = hashSearch(hashTable, namesToSearch)
        endTime = System.currentTimeMillis()
        duration = endTime - startTime
        minutes = duration / 60000
        seconds = (duration % 60000) / 1000
        milliseconds = duration % 1000
        println("Found $counter / ${namesToSearch.size} entries.")
        println("Time taken: $minutes min. $seconds sec. $milliseconds ms.")
        minutes = createDuration / 60000
        seconds = (createDuration % 60000) / 1000
        milliseconds = createDuration % 1000
        println("Creating time: $minutes min. $seconds sec. $milliseconds ms.")
        searchDuration = endTime - endCreateTime
        minutes = searchDuration / 60000
        seconds = (searchDuration % 60000) / 1000
        milliseconds = searchDuration % 1000
        println("Searching time: $minutes min. $seconds sec. $milliseconds ms.")
    }
}


