import model.BakedGood
import service.BakedGoodService

val bakedGoodService = BakedGoodService()

fun main() {
    runMenu()
}

fun mainMenu(): Int {
    print("""
         > ----------------------------------
         > |            BAKE BOX            |
         > ----------------------------------
         > |   1) Add a baked good          |
         > |   2) List all baked goods      |
         > |   3) Edit a baked good         |
         > |   4) Delete a baked good       |
         > ----------------------------------
         > |   0) Exit                      |
         > ----------------------------------
         > ==>> """.trimMargin(">"))
    return readlnOrNull()?.toIntOrNull() ?: -1
}

fun runMenu() {
    var input: Int
    do {
        input = mainMenu()
        when (input) {
            1 -> addBakedGood()
            2 -> listBakedGoods()
            3 -> editBakedGood()
            4 -> deleteBakedGood()
            0 -> println("Exiting Bake Box")
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun addBakedGood() {
    print("Name: ")
    val name = readlnOrNull() ?: ""

    bakedGoodService.addBakedGood(BakedGood(0, name))

    println("Baked good added")
}

fun listBakedGoods() {
    println(bakedGoodService.getBakedGoods())
}

fun editBakedGood() {
    listBakedGoods()

    print("Enter ID to edit: ")
    val id = readlnOrNull()?.trim()?.toIntOrNull()

    if (id == null) {
        println("Invalid ID")
        return
    }

    print("New name: ")
    val newName = readlnOrNull()?.trim().orEmpty()

    if (newName.isBlank()) {
        println("Please enter a name")
        return
    }

    if (bakedGoodService.updateBakedGood(id, newName)) {
        println("Baked good updated")
    } else {
        println("Baked good not found")
    }
}

fun deleteBakedGood() {
    listBakedGoods()

    print("Enter ID to delete: ")
    val id = readlnOrNull()?.trim()?.toIntOrNull()

    if (id == null) {
        println("Invalid ID")
        return
    }

    if (bakedGoodService.deleteBakedGood(id)) {
        println("Baked good deleted")
    } else {
        println("Baked good not found")
    }
}