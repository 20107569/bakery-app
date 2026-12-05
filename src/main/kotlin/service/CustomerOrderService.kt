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
}