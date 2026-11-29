import model.BakedGood
import service.BakedGoodService

val bakedGoodService = BakedGoodService()

fun mainMenu(): Int {
    print("""
         > ----------------------------------
         > |            BAKE BOX            |
         > ----------------------------------
         > |   1) Add a baked good          |
         > |   2) List all baked goods      |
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
            0 -> println("Exiting Bake Box")
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun main() {
    runMenu()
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