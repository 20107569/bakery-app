package service

import model.CustomerOrder
import io.github.oshai.kotlinlogging.KotlinLogging
import java.time.LocalDate
import persistence.Serializer

private val logger = KotlinLogging.logger {}

class CustomerOrderService (serializerType: Serializer) {
    private val serializer: Serializer = serializerType
    private var orders = ArrayList<CustomerOrder>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    fun addOrder(order: CustomerOrder) {
        order.id = getId()
        orders.add(order)
    }

    fun getOrders(): List<CustomerOrder> {
        return orders
    }

    fun searchOrdersByCustomerName(searchText: String) =
        orders
            .filter { order ->
                order.customerName.contains(
                    searchText,
                    ignoreCase = true,
                )
            }

    fun getOrdersByCollectionDate(date: LocalDate): List<CustomerOrder> =
        orders
            .filter { order -> order.collectionDate == date }

    fun updateOrder(id: Int, updated: CustomerOrder): Boolean {
        val index = orders.indexOfFirst { it.id == id }

        if (index != -1) {
            updated.id = id
            orders[index] = updated
            return true
        }

        return false
    }

    fun deleteOrder(id: Int): Boolean {
        val removed = orders.removeIf { it.id == id }

        if (removed) {
            logger.info { "Deleted customer order with ID $id" }
        } else {
            logger.warn { "Customer order with ID $id not found for deletion" }
        }

        return removed
    }

    fun load() {
        val array = serializer.read(Array<CustomerOrder>::class.java)
        orders = array.toCollection(ArrayList())
    }

    //@Throws(Exception::class)
    fun store() {
        serializer.write(orders)
    }

}