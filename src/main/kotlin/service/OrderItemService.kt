package service

import model.OrderItem
import persistence.Serializer

/**
 * Manages the items in customer orders: which baked goods are on each order and how many of each.
 * It uses a [Serializer] to load and store the order items persistently.
 *
 * @property serializer A serializer instance for reading and writing the order items.
 * @constructor Initializes the OrderItemService with the specified [serializerType].
 */
class OrderItemService(
    serializerType: Serializer,
) {
    private val serializer: Serializer = serializerType
    private var orderItems = ArrayList<OrderItem>()

    /**
     * Adds a baked good to an order with the given quantity.
     *
     * @param orderId The id of the order to add to.
     * @param bakedGoodId The id of the baked good to add.
     * @param quantity The number of this baked good, which must be at least 1.
     * @return `true` if the item was added, `false` if the quantity is less than 1
     *     or the baked good is already on that order.
     */
    fun addBakedGoodToOrder(
        orderId: Int,
        bakedGoodId: Int,
        quantity: Int,
    ): Boolean {
        if (quantity < 1) {
            return false
        }

        val alreadyOnOrder =
            orderItems.any {
                it.orderId == orderId && it.bakedGoodId == bakedGoodId
            }

        if (alreadyOnOrder) {
            return false
        }

        orderItems.add(OrderItem(orderId, bakedGoodId, quantity))
        return true
    }

    /**
     * Returns all items on the given order.
     *
     * @param orderId The id of the order.
     * @return a list of [OrderItem] entries for that order, or an empty list if there are none.
     */
    fun getItemsForOrder(orderId: Int): List<OrderItem> = orderItems.filter { it.orderId == orderId }

    /**
     * Changes the quantity of a baked good already on an order.
     *
     * @param orderId The id of the order.
     * @param bakedGoodId The id of the baked good to update.
     * @param quantity The new quantity, which must be at least 1.
     * @return `true` if the quantity was updated, `false` if the quantity is less than 1
     *     or the item is not on the order.
     */
    fun updateQuantity(
        orderId: Int,
        bakedGoodId: Int,
        quantity: Int,
    ): Boolean {
        if (quantity < 1) {
            return false
        }

        val index =
            orderItems.indexOfFirst {
                it.orderId == orderId && it.bakedGoodId == bakedGoodId
            }

        if (index == -1) {
            return false
        }

        orderItems[index] = orderItems[index].copy(quantity = quantity)
        return true
    }

    /**
     * Removes a baked good from an order.
     *
     * @param orderId The id of the order.
     * @param bakedGoodId The id of the baked good to remove.
     * @return `true` if the item was found and removed, `false` otherwise.
     */
    fun removeBakedGoodFromOrder(
        orderId: Int,
        bakedGoodId: Int,
    ): Boolean =
        orderItems.removeIf {
            it.orderId == orderId && it.bakedGoodId == bakedGoodId
        }

    /**
     * Adds up the quantities of each baked good across the selected orders.
     *
     * For example, if order 2 has 3 brownies and order 3 has 4 brownies,
     *  * `getBakingQuantities(listOf(2, 3))` returns the brownie ID mapped to 7.
     *
     * @param orderIds the IDs of the orders to include
     * @return the total quantity for each baked good ID, or an empty map
     *     if the selected orders contain no items or [orderIds] is empty
     */
    fun getBakingQuantities(orderIds: List<Int>): Map<Int, Int> {
        // Baked good ID -> total quantity counted so far. Starts empty.
        val totals = mutableMapOf<Int, Int>()

        for (orderId in orderIds) {
            for (orderItem in getItemsForOrder(orderId)) {
                val totalSoFar = totals[orderItem.bakedGoodId] ?: 0
                totals[orderItem.bakedGoodId] = totalSoFar + orderItem.quantity
            }
        }

        return totals
    }

    /**
     * Loads the order items from storage using the [serializer], replacing the current list.
     */
    fun load() {
        val array = serializer.read(Array<OrderItem>::class.java)
        orderItems = array.toCollection(ArrayList())
    }

    /**
     * Saves the current list of order items to storage using the [serializer].
     */
    fun store() {
        serializer.write(orderItems)
    }
}
