package service

import model.OrderItem
import persistence.Serializer

class OrderItemService (serializerType: Serializer) {
    private val serializer: Serializer = serializerType
    private var orderItems = ArrayList<OrderItem>()

    fun addBakedGoodToOrder(orderId: Int, bakedGoodId: Int, quantity: Int): Boolean {
        if (quantity < 1) {
            return false
        }

        val alreadyOnOrder = orderItems.any {
            it.orderId == orderId && it.bakedGoodId == bakedGoodId
        }

        if (alreadyOnOrder) {
            return false
        }

        orderItems.add(OrderItem(orderId, bakedGoodId, quantity))
        return true
    }

    fun getItemsForOrder(orderId: Int): List<OrderItem> {
        return orderItems.filter { it.orderId == orderId }
    }
    fun updateQuantity(orderId: Int, bakedGoodId: Int, quantity: Int): Boolean {
        if (quantity < 1) {
            return false
        }

        val index = orderItems.indexOfFirst {
            it.orderId == orderId && it.bakedGoodId == bakedGoodId
        }

        if (index == -1) {
            return false
        }

        orderItems[index] = orderItems[index].copy(quantity = quantity)
        return true
    }

    fun removeBakedGoodFromOrder(orderId: Int, bakedGoodId: Int): Boolean {
        return orderItems.removeIf {
            it.orderId == orderId && it.bakedGoodId == bakedGoodId
        }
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

    fun load() {
        val array = serializer.read(Array<OrderItem>::class.java)
        orderItems = array.toCollection(ArrayList())
    }

    //@Throws(Exception::class)
    fun store() {
        serializer.write(orderItems)
    }
}