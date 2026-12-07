import io.github.oshai.kotlinlogging.KotlinLogging
import model.BakedGood
import model.CustomerOrder
import persistence.XMLSerializer
import service.BakedGoodService
import service.CustomerOrderService
import service.OrderItemService
import utils.readNextInt
import utils.readNextLine
import utils.readValidCollectionDate
import java.io.File
import utils.printError
import utils.printSuccess

/** Manages baked goods, saved to and loaded from `bakedgoods.xml`. */
val bakedGoodService = BakedGoodService(XMLSerializer(File("bakedgoods.xml")))

/** Manages customer orders, saved to and loaded from `customerorders.xml`. */
val customerOrderService = CustomerOrderService(XMLSerializer(File("customerorders.xml")))

/** Manages the baked goods on each order, saved to and loaded from `orderitems.xml`. */
val orderItemService = OrderItemService(XMLSerializer(File("orderitems.xml")))
private val logger = KotlinLogging.logger {}

/**
 * Starts the Bake Box application and runs the main menu.
 */
fun main() {
    logger.info { "Bake Box Started" }
    runMenu()
}

/**
 * Displays the main menu and reads the user's choice.
 *
 * @return the option number entered, or -1 if the input was not a valid number.
 */
fun mainMenu(): Int {
    print(
        """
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
         > |   90) Save bakery data                  |
         > |   91) Load bakery data                  |
         > -------------------------------------------
         > |   0) Exit                               |
         > -------------------------------------------
         > """.trimMargin(">"),
    )
    return readNextInt("==>>") ?: -1
}

/**
 * Shows the main menu repeatedly and runs the chosen option until the user selects 0 to exit.
 */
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

/**
 * Asks the user for a name and adds a new baked good.
 */
fun addBakedGood() {
    val name = readNextLine("Name: ") ?: ""

    bakedGoodService.addBakedGood(BakedGood(0, name))

    printSuccess("Baked good added")
}

/**
 * Prints all baked goods.
 */
fun listBakedGoods() {
    println(bakedGoodService.getBakedGoods())
}

/**
 * Lists the baked goods, then asks for an id and a new name to update that baked good.
 */
fun editBakedGood() {
    listBakedGoods()

    val id = readNextInt("Enter ID to edit: ")

    if (id == null) {
        printError("Invalid ID")
        return
    }

    val newName = readNextLine("New name: ")?.trim().orEmpty()
    if (newName.isBlank()) {
        println("Please enter a name")
        return
    }

    if (bakedGoodService.updateBakedGood(id, newName)) {
        printSuccess("Baked good updated")
    } else {
        printError("Baked good not found")
    }
}

/**
 * Lists the baked goods, then asks for an id and deletes that baked good.
 */
fun deleteBakedGood() {
    listBakedGoods()

    val id = readNextInt("Enter ID to delete: ")

    if (id == null) {
        printError("Invalid ID")
        return
    }

    if (bakedGoodService.deleteBakedGood(id)) {
        printSuccess("Baked good deleted")
    } else {
        printError("Baked good not found")
    }
}

/**
 * Asks the user for the customer name, collection date and status of an order.
 *
 * @return a new [CustomerOrder], or `null` if any detail is missing or invalid.
 */
private fun readOrderDetails(): CustomerOrder? {
    val customerName = readNextLine("Customer name: ")?.trim().orEmpty()
    if (customerName.isBlank()) {
        println("Please enter a customer name")
        return null
    }

    val collectionDate =
        readValidCollectionDate("Collection date (YYYY-MM-DD): ")
            ?: return null

    val status = readNextLine("Status: ")?.trim().orEmpty()

    if (status.isBlank()) {
        println("Please enter a status")
        return null
    }

    return CustomerOrder(0, customerName, collectionDate, status)
}

/**
 * Asks the user for order details and adds a new customer order.
 */
fun addOrder() {
    val order = readOrderDetails() ?: return

    customerOrderService.addOrder(order)
    printSuccess("Customer order added")
}

/**
 * Prints all customer orders, or a message if there are none.
 */
fun listOrders() {
    val orders = customerOrderService.getOrders()

    if (orders.isEmpty()) {
        println("No customer orders stored")
    } else {
        orders.forEach { println(it) }
    }
}

/**
 * Asks for some text and prints the orders whose customer name contains it.
 */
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

/**
 * Asks for a collection date and prints the orders due on that date.
 */
fun listOrdersByCollectionDate() {
    val date = readValidCollectionDate("Enter collection date (YYYY-MM-DD): ") ?: return
    val matchingOrders = customerOrderService.getOrdersByCollectionDate(date)

    if (matchingOrders.isEmpty()) {
        println("No orders found for $date")
    } else {
        matchingOrders.forEach { println(it) }
    }
}

/**
 * Asks for a collection date and prints how many of each baked good
 * need to be baked for the orders due on that date.
 */
fun viewBakingQuantitiesReport() {
    val date = readValidCollectionDate("Enter collection date (YYYY-MM-DD): ") ?: return
    val orderIds = customerOrderService.getOrdersByCollectionDate(date).map { it.id }
    val quantities = orderItemService.getBakingQuantities(orderIds)

    val bakedGoods = bakedGoodService.getBakedGoods()
    val itemLines =
        quantities.entries
            .joinToString("\n") { (id, quantity) ->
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

/**
 * Lists the orders, then asks for an id and new details to update that order.
 */
fun editOrder() {
    listOrders()

    val id = readNextInt("Enter order ID to edit: ")

    if (id == null) {
        printError("Invalid ID")
        return
    }

    val updated = readOrderDetails() ?: return

    if (customerOrderService.updateOrder(id, updated)) {
        printSuccess("Customer order updated")
    } else {
        printError("Customer order not found")
    }
}

/**
 * Lists the orders, then asks for an id and deletes that order.
 */
fun deleteOrder() {
    listOrders()

    val id = readNextInt("Enter order ID to delete: ")

    if (id == null) {
        printError("Invalid ID")
        return
    }

    if (customerOrderService.deleteOrder(id)) {
        printSuccess("Customer order deleted")
    } else {
        printError("Customer order not found")
    }
}

/**
 * Asks the user for an order id and checks that the order exists.
 *
 * @return the order id, or `null` if the input is invalid or the order is not found.
 */
private fun readExistingOrderId(): Int? {
    val orderId = readNextInt("Enter order ID: ") ?: return null

    if (customerOrderService.getOrders().none { it.id == orderId }) {
        println("Customer order not found")
        return null
    }

    return orderId
}

/**
 * Asks for an order, a baked good and a quantity, then adds that baked good to the order.
 */
fun addBakedGoodToOrder() {
    listOrders()
    val orderId = readExistingOrderId() ?: return

    listBakedGoods()
    val bakedGoodId = readNextInt("Enter baked good ID: ") ?: return
    if (bakedGoodService.getBakedGoods().none { it.id == bakedGoodId }) {
        printError("Baked good not found")
        return
    }

    val quantity = readNextInt("Enter quantity: ") ?: return
    if (quantity < 1) {
        printError("Quantity must be at least 1")
        return
    }

    if (orderItemService.addBakedGoodToOrder(orderId, bakedGoodId, quantity)) {
        printSuccess("Baked good added to order")
    } else {
        printError("That baked good is already on this order")
    }
}

/**
 * Asks for an order and prints the baked goods and quantities on it.
 */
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

/**
 * Asks for an order, a baked good and a new quantity, then updates the quantity on that order.
 */
fun updateOrderItemQuantity() {
    val orderId = readExistingOrderId() ?: return
    val bakedGoodId = readNextInt("Enter baked good ID: ") ?: return
    val quantity = readNextInt("Enter new quantity: ") ?: return

    if (quantity < 1) {
        printError("Quantity must be at least 1")
        return
    }

    if (orderItemService.updateQuantity(orderId, bakedGoodId, quantity)) {
        printSuccess("Quantity updated")
    } else {
        printError("That baked good is not on this order")
    }
}

/**
 * Asks for an order and a baked good, then removes that baked good from the order.
 */
fun removeBakedGoodFromOrder() {
    val orderId = readExistingOrderId() ?: return
    val bakedGoodId = readNextInt("Enter baked good ID: ") ?: return

    if (orderItemService.removeBakedGoodFromOrder(orderId, bakedGoodId)) {
        printSuccess("Baked good removed from order")
    } else {
        printError("That baked good is not on this order")
    }
}

// -----------------------------------------------------------------------
//   Persistence
// -----------------------------------------------------------------------

/**
 * Saves the baked goods, customer orders and order items to their files.
 * Prints an error message if saving fails.
 */
fun save() {
    try {
        bakedGoodService.store()
        customerOrderService.store()
        orderItemService.store()
        printSuccess("Bakery data saved")
    } catch (e: Exception) {
        System.err.println("Error writing to file: $e")
    }
}

/**
 * Loads the baked goods, customer orders and order items from their files.
 * Prints an error message if loading fails.
 */
fun load() {
    try {
        bakedGoodService.load()
        customerOrderService.load()
        orderItemService.load()
        printSuccess("Bakery data loaded")
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
    }
}
