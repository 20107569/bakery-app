import model.BakedGood
import service.BakedGoodService
import service.CustomerOrderService
import model.CustomerOrder
import utils.readNextInt
import utils.readNextLine
import utils.readValidCollectionDate
import io.github.oshai.kotlinlogging.KotlinLogging

val bakedGoodService = BakedGoodService()
val customerOrderService = CustomerOrderService()
private val logger = KotlinLogging.logger {}


fun main() {
    logger.info { "Bake Box Started" }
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
         > |   5) Add a customer order      |
         > |   6) List all customer orders  |
         > |   7) Edit a customer order     |
         > |   8) Delete a customer order   |
         > ----------------------------------
         > |   0) Exit                      |
         > ----------------------------------
         > """.trimMargin(">"))
    return readNextInt("==>>") ?: -1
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
            5 -> addOrder()
            6 -> listOrders()
            7 -> editOrder()
            8 -> deleteOrder()
            0 -> logger.info { "Bake Box Exiting" }

            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun addBakedGood() {
    val name = readNextLine("Name: ") ?: ""

    bakedGoodService.addBakedGood(BakedGood(0, name))

    println("Baked good added")
}

fun listBakedGoods() {
    println(bakedGoodService.getBakedGoods())
}

fun editBakedGood() {
    listBakedGoods()

    val id = readNextInt("Enter ID to edit: ")

    if (id == null) {
        println("Invalid ID")
        return
    }

    val newName = readNextLine("New name: ")?.trim().orEmpty()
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

    val id = readNextInt("Enter ID to delete: ")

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

private fun readOrderDetails(): CustomerOrder? {
    val customerName = readNextLine("Customer name: ")?.trim().orEmpty()
    if (customerName.isBlank()) {
        println("Please enter a customer name")
        return null
    }

    val collectionDate = readValidCollectionDate("Collection date (YYYY-MM-DD): ") ?:
    return null

    val status = readNextLine("Status: ")?.trim().orEmpty()

    if (status.isBlank()) {
        println("Please enter a status")
        return null
    }

    return CustomerOrder(0, customerName, collectionDate, status)
}

fun addOrder() {
    val order = readOrderDetails() ?: return

    customerOrderService.addOrder(order)
    println("Customer order added")
}

fun listOrders() {
    val orders = customerOrderService.getOrders()

    if (orders.isEmpty()) {
        println("No customer orders stored")
    } else {
        orders.forEach { println(it) }
    }
}

fun editOrder() {
    listOrders()

    val id = readNextInt("Enter order ID to edit: ")

    if (id == null) {
        println("Invalid ID")
        return
    }

    val updated = readOrderDetails() ?: return

    if (customerOrderService.updateOrder(id, updated)) {
        println("Customer order updated")
    } else {
        println("Customer order not found")
    }
}

fun deleteOrder() {
    listOrders()

    val id = readNextInt("Enter order ID to delete: ")

    if (id == null) {
        println("Invalid ID")
        return
    }

    if (customerOrderService.deleteOrder(id)) {
        println("Customer order deleted")
    } else {
        println("Customer order not found")
    }
}