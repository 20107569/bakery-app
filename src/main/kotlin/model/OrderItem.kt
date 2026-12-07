package model

data class OrderItem(
    val orderId: Int,
    val bakedGoodId: Int,
    val quantity: Int
)
