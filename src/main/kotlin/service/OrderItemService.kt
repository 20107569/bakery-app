package service

import model.OrderItem

class OrderItemService {
    private val orderItems = ArrayList<OrderItem>()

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
}