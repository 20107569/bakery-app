import model.BakedGood
import service.BakedGoodService
import service.CustomerOrderService
import model.CustomerOrder
import java.time.LocalDate
import java.time.format.DateTimeParseException // Catches invalid dates entered by the user

val bakedGoodService = BakedGoodService()
val customerOrderService = CustomerOrderService()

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
         > |   5) Add a customer order      |
         > |   6) List all customer orders  |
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
            5 -> addOrder()
            6 -> listOrders()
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

fun addOrder() {
    print("Customer name: ")
    val customerName = readlnOrNull()?.trim().orEmpty()

    if (customerName.isBlank()) {
        println("Please enter a customer name")
        return
    }

    print("Collection date (YYYY-MM-DD): ")
    val dateInput = readlnOrNull()?.trim().orEmpty()

    // Convert the input to a date. If it's invalid, show a message and stop adding the order.
    val collectionDate = try {
        LocalDate.parse(dateInput)
    } catch (e: DateTimeParseException) { // Catches invalid dates entered by the user
        println("Enter a valid collection date, e.g. 2026-12-10")
        return
    }

    print("Status: ")
    val status = readlnOrNull()?.trim().orEmpty()

    if (status.isBlank()) {
        println("Please enter a status")
        return
    }

    customerOrderService.addOrder(CustomerOrder(0, customerName, collectionDate, status))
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