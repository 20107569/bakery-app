package service

import model.CustomerOrder

class CustomerOrderService {
    private val orders = ArrayList<CustomerOrder>()
    private var lastId = 0

    fun addOrder(order: CustomerOrder) {
        order.id = lastId++
        orders.add(order)
    }

    fun getOrders(): List<CustomerOrder> {
        return orders
    }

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
        return orders.removeIf { it.id == id }
    }
}