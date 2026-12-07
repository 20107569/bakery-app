package model

/**
 * Represents a baked good that can be added to an order.
 *
 * @property id The unique identifier of the baked good.
 * @property name The name of the baked good.
 * @constructor Creates a baked good with the given [id] and [name].
 */
data class BakedGood(
    var id: Int,
    var name: String,
)
