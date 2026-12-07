package model

/**
 * Represents one line in a customer order: a baked good and how many of it were ordered.
 *
 * @property orderId The id of the [CustomerOrder] this item belongs to.
 * @property bakedGoodId The id of the [BakedGood] being ordered.
 * @property quantity The number of this baked good in the order.
 * @constructor Creates an order item linking the given [orderId] and [bakedGoodId] with a [quantity].
 */
data class OrderItem(
    val orderId: Int,
    val bakedGoodId: Int,
    val quantity: Int,
)
