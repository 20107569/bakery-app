import model.BakedGood
import service.BakedGoodService
import service.CustomerOrderService
import service.OrderItemService
import model.CustomerOrder
import utils.readNextInt
import utils.readNextLine
import utils.readValidCollectionDate
import io.github.oshai.kotlinlogging.KotlinLogging
import persistence.XMLSerializer
import java.io.File

val bakedGoodService = BakedGoodService(XMLSerializer(File("bakedgoods.xml")))
val customerOrderService = CustomerOrderService(XMLSerializer(File("customerorders.xml")))
val orderItemService = OrderItemService(XMLSerializer(File("orderitems.xml")))
private val logger = KotlinLogging.logger {}


fun main() {
    logger.info { "Bake Box Started" }
    runMenu()
}

fun mainMenu(): Int {
    print("""
         > -------------------------------------------
         > |               BAKE BOX                  |
         > -------------------------------------------
         > | BAKED GOODS                             |
         > |   1) Add a baked good                   |
         > |   2) List all baked goods               |
         > |   3) Edit a baked good                  |
         > |   4) Delete a baked good                |
         > |                                         |
         > | CUSTOMER ORDERS                         |
         > |   5) Add a customer order               |
         > |   6) List all customer orders           |
         > |   7) Edit a customer order              |
         > |   8) Delete a customer order            |
         > |                                         |
         > | ORDER ITEMS                             |
         > |   9) Add a baked good to an order       |
         > |   10) List all baked goods on an order  |
         > |   11) Update a baked good quantity      |
         > |   12) Remove a baked good from an order |
         > -------------------------------------------
         > |   13) Search orders by customer name    |
         > |   14) List orders by collection date    |
         > -------------------------------------------
         > | REPORTS MENU                            |
         > |   15) View baking quantities report     |
         > -------------------------------------------
         > |   90) Save notes                        |
         > |   91) Load notes                        |
         > -------------------------------------------
         > |   0) Exit                               |
         > -------------------------------------------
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
            9 -> addBakedGoodToOrder()
            10 -> viewOrderItems()
            11 -> updateOrderItemQuantity()
            12 -> removeBakedGoodFromOrder()
            13 -> searchOrdersByCustomerName()
            14 -> listOrdersByCollectionDate()
            15 -> viewBakingQuantitiesReport()
            90 -> save()
            91 -> load()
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

fun searchOrdersByCustomerName() {
    val searchText = readNextLine("Enter customer name to search for: ")?.trim().orEmpty()

    if (searchText.isEmpty()) {
        println("Please enter a customer name")
        return
    }

    val matchingOrders = customerOrderService.searchOrdersByCustomerName(searchText)

    if (matchingOrders.isEmpty()) {
        println("No matching orders found")
    } else {
        matchingOrders.forEach { println(it) }
    }
}

fun listOrdersByCollectionDate() {
    val date = readValidCollectionDate("Enter collection date (YYYY-MM-DD): ") ?: return
    val matchingOrders = customerOrderService.getOrdersByCollectionDate(date)

    if (matchingOrders.isEmpty()) {
        println("No orders found for $date")
    } else {
        matchingOrders.forEach { println(it) }
    }
}

fun viewBakingQuantitiesReport() {
    val date = readValidCollectionDate("Enter collection date (YYYY-MM-DD): ") ?: return
    val orderIds = customerOrderService.getOrdersByCollectionDate(date).map { it.id }
    val quantities = orderItemService.getBakingQuantities(orderIds)

    val bakedGoods = bakedGoodService.getBakedGoods()
    val itemLines = quantities.entries.joinToString("\n") { (id, quantity) ->
        val name = bakedGoods.find { it.id == id }?.name ?: "Baked good #$id"
        "| $name: $quantity"
    }.ifEmpty { "| No baked goods ordered for this date" }

    println(
        """
        >| -------------------------
        >| BAKING QUANTITIES REPORT
        >| -------------------------
        >| Collection date: $date
        >$itemLines
        >| -------------------------
        """.trimMargin(">"),
    )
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

private fun readExistingOrderId(): Int? {
    val orderId = readNextInt("Enter order ID: ") ?: return null

    if (customerOrderService.getOrders().none { it.id == orderId }) {
        println("Customer order not found")
        return null
    }

    return orderId
}

fun addBakedGoodToOrder() {
    listOrders()
    val orderId = readExistingOrderId() ?: return

    listBakedGoods()
    val bakedGoodId = readNextInt("Enter baked good ID: ") ?: return
    if (bakedGoodService.getBakedGoods().none { it.id == bakedGoodId }) {
        println("Baked good not found")
        return
    }

    val quantity = readNextInt("Enter quantity: ") ?: return
    if (quantity < 1) {
        println("Quantity must be at least 1")
        return
    }

    if (orderItemService.addBakedGoodToOrder(orderId, bakedGoodId, quantity)) {
        println("Baked good added to order")
    } else {
        println("That baked good is already on this order")
    }
}

fun viewOrderItems() {
    val orderId = readExistingOrderId() ?: return
    val items = orderItemService.getItemsForOrder(orderId)

    if (items.isEmpty()) {
        println("This order has no baked goods")
        return
    }

    val bakedGoods = bakedGoodService.getBakedGoods()
    items.forEach { item ->
        val bakedGood = bakedGoods.find { it.id == item.bakedGoodId }
        val name = bakedGood?.name ?: "Deleted baked good"
        println("${item.bakedGoodId} - $name x ${item.quantity}")
    }
}

fun updateOrderItemQuantity() {
    val orderId = readExistingOrderId() ?: return
    val bakedGoodId = readNextInt("Enter baked good ID: ") ?: return
    val quantity = readNextInt("Enter new quantity: ") ?: return

    if (quantity < 1) {
        println("Quantity must be at least 1")
        return
    }

    if (orderItemService.updateQuantity(orderId, bakedGoodId, quantity)) {
        println("Quantity updated")
    } else {
        println("That baked good is not on this order")
    }
}

fun removeBakedGoodFromOrder() {
    val orderId = readExistingOrderId() ?: return
    val bakedGoodId = readNextInt("Enter baked good ID: ") ?: return

    if (orderItemService.removeBakedGoodFromOrder(orderId, bakedGoodId)) {
        println("Baked good removed from order")
    } else {
        println("That baked good is not on this order")
    }
}

// -----------------------------------------------------------------------
//   Persistence
// -----------------------------------------------------------------------

fun save() {
    try {
        bakedGoodService.store()
        customerOrderService.store()
        orderItemService.store()
        println("Bakery data saved")
    } catch (e: Exception) {
        System.err.println("Error writing to file: $e")
    }
}

fun load() {
    try {
        bakedGoodService.load()
        customerOrderService.load()
        orderItemService.load()
        println("Bakery data loaded")
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
    }
}