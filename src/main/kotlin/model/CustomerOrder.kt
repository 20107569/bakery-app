package model

import java.time.LocalDate

/**
 * Represents an order placed by a customer.
 *
 * @property id The unique identifier of the order.
 * @property customerName The name of the customer who placed the order.
 * @property collectionDate The date the customer will collect the order.
 * @property status The current status of the order.
 * @constructor Creates a customer order with the given [id], [customerName], [collectionDate] and [status].
 */
data class CustomerOrder(
    var id: Int,
    var customerName: String,
    var collectionDate: LocalDate,
    var status: String,
)
