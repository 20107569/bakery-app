package service

import io.github.oshai.kotlinlogging.KotlinLogging
import model.CustomerOrder
import persistence.Serializer
import java.time.LocalDate

private val logger = KotlinLogging.logger {}

/**
 * Manages a list of [CustomerOrder] items and provides functionality for adding, updating,
 * deleting, retrieving and searching them. It uses a [Serializer] to load and store the orders
 * persistently.
 *
 * @property serializer A serializer instance for reading and writing the orders.
 * @constructor Initializes the CustomerOrderService with the specified [serializerType].
 */
class CustomerOrderService(
    serializerType: Serializer,
) {
    private val serializer: Serializer = serializerType
    private var orders = ArrayList<CustomerOrder>()
    private var lastId = 0

    private fun getId(): Int = ++lastId

    /**
     * Adds a new [CustomerOrder] to the list and assigns it a unique id.
     *
     * @param order The [CustomerOrder] to be added.
     */
    fun addOrder(order: CustomerOrder) {
        order.id = getId()
        orders.add(order)
    }

    /**
     * Returns all customer orders currently in the list.
     *
     * @return a list of all [CustomerOrder] items.
     */
    fun getOrders(): List<CustomerOrder> = orders

    /**
     * Finds orders whose customer name contains the given text, ignoring upper and lower case.
     *
     * @param searchText The text to look for in the customer name.
     * @return a list of matching [CustomerOrder] items.
     */
    fun searchOrdersByCustomerName(searchText: String) =
        orders
            .filter { order ->
                order.customerName.contains(
                    searchText,
                    ignoreCase = true,
                )
            }

    /**
     * Finds all orders due for collection on the given date.
     *
     * @param date The collection date to filter by.
     * @return a list of [CustomerOrder] items with that collection date.
     */
    fun getOrdersByCollectionDate(date: LocalDate): List<CustomerOrder> =
        orders
            .filter { order -> order.collectionDate == date }

    /**
     * Replaces an existing order with an updated one, keeping the original id.
     *
     * @param id The id of the order to update.
     * @param updated The [CustomerOrder] holding the new details.
     * @return `true` if the order was found and updated, `false` otherwise.
     */
    fun updateOrder(
        id: Int,
        updated: CustomerOrder,
    ): Boolean {
        val index = orders.indexOfFirst { it.id == id }

        if (index != -1) {
            updated.id = id
            orders[index] = updated
            return true
        }

        return false
    }

    /**
     * Deletes the order with the given id and logs the result.
     *
     * @param id The id of the order to delete.
     * @return `true` if the order was found and deleted, `false` otherwise.
     */
    fun deleteOrder(id: Int): Boolean {
        val removed = orders.removeIf { it.id == id }

        if (removed) {
            logger.info { "Deleted customer order with ID $id" }
        } else {
            logger.warn { "Customer order with ID $id not found for deletion" }
        }

        return removed
    }

    /**
     * Loads the orders from storage using the [serializer], replacing the current list.
     * Also updates the id counter so new orders get unused ids.
     */
    fun load() {
        val array = serializer.read(Array<CustomerOrder>::class.java)
        orders = array.toCollection(ArrayList())
        lastId = orders.maxOfOrNull { it.id } ?: 0
    }

    /**
     * Saves the current list of orders to storage using the [serializer].
     */
    fun store() {
        serializer.write(orders)
    }
}
