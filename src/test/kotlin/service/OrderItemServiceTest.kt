package service

import model.OrderItem
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class OrderItemServiceTest {
    private lateinit var orderItemService: OrderItemService

    @BeforeEach
    fun setUp() {
        orderItemService = OrderItemService()
    }

    @Nested
    inner class AddItems {
        @Test
        fun `add baked good to an order stores the correct quantity`() {
            assertTrue(orderItemService.addBakedGoodToOrder(2, 0, 6))

            assertEquals(
                listOf(OrderItem(2, 0, 6)),
                orderItemService.getItemsForOrder(2)
            )
        }

        @Test
        fun `adding the same baked good twice keeps the original quantity`() {
            orderItemService.addBakedGoodToOrder(2, 0, 6)

            assertFalse(orderItemService.addBakedGoodToOrder(2, 0, 3))
            assertEquals(
                listOf(OrderItem(2, 0, 6)),
                orderItemService.getItemsForOrder(2)
            )
        }

        @Test
        fun `add baked good with a non positive quantity returns false`() {
            assertFalse(orderItemService.addBakedGoodToOrder(2, 0, 0))
            assertFalse(orderItemService.addBakedGoodToOrder(2, 0, -1))
            assertTrue(orderItemService.getItemsForOrder(2).isEmpty())
        }
    }

    @Nested
    inner class GetItems {
        @Test
        fun `getItemsForOrder returns an empty list when the order has no items`() {
            orderItemService.addBakedGoodToOrder(2, 0, 6)

            assertTrue(orderItemService.getItemsForOrder(3).isEmpty())
        }

        @Test
        fun `getItemsForOrder returns only the baked goods and quantities for the selected order`() {
            orderItemService.addBakedGoodToOrder(2, 0, 6)
            orderItemService.addBakedGoodToOrder(2, 1, 1)
            assertTrue(orderItemService.addBakedGoodToOrder(3, 0, 4))

            assertEquals(
                listOf(OrderItem(2, 0, 6), OrderItem(2, 1, 1)),
                orderItemService.getItemsForOrder(2)
            )
            assertEquals(
                listOf(OrderItem(3, 0, 4)),
                orderItemService.getItemsForOrder(3)
            )
        }
    }

    @Nested
    inner class UpdateQuantity {
        @Test
        fun `updating an existing order item changes its stored quantity`() {
            orderItemService.addBakedGoodToOrder(2, 0, 6)

            val updated = orderItemService.updateQuantity(2, 0, 4)

            assertTrue(updated)
            val retrieved = orderItemService.getItemsForOrder(2).single()
            assertEquals(4, retrieved.quantity)
        }

        @Test
        fun `updating a baked good that is not on the order returns false`() {
            orderItemService.addBakedGoodToOrder(2, 0, 6)

            assertFalse(orderItemService.updateQuantity(2, 1, 4))
        }

        @Test
        fun `updating with an invalid quantity returns false and keeps the original quantity`() {
            orderItemService.addBakedGoodToOrder(2, 0, 6)

            assertFalse(orderItemService.updateQuantity(2, 0, 0))
            assertFalse(orderItemService.updateQuantity(2, 0, -1))

            val retrieved = orderItemService.getItemsForOrder(2).single()
            assertEquals(6, retrieved.quantity)
        }
    }

    @Nested
    inner class RemoveItems {
        @Test
        fun `removing a baked good from one order leaves it on the other order`() {
            orderItemService.addBakedGoodToOrder(2, 0, 6)
            orderItemService.addBakedGoodToOrder(3, 0, 4)

            val removed = orderItemService.removeBakedGoodFromOrder(2, 0)

            assertTrue(removed)
            assertTrue(orderItemService.getItemsForOrder(2).isEmpty())
            assertEquals(
                listOf(OrderItem(3, 0, 4)),
                orderItemService.getItemsForOrder(3)
            )
        }

        @Test
        fun `removing a baked good that is not on the order returns false`() {
            orderItemService.addBakedGoodToOrder(2, 0, 6)

            assertFalse(orderItemService.removeBakedGoodFromOrder(2, 1))
        }
    }

    @Nested
    inner class BakingQuantities {
        @Test
        fun `getBakingQuantities gives a total for each baked good across selected orders`() {
            orderItemService.addBakedGoodToOrder(2, 0, 3)
            orderItemService.addBakedGoodToOrder(2, 1, 2)
            orderItemService.addBakedGoodToOrder(3, 0, 4)
            orderItemService.addBakedGoodToOrder(3, 1, 1)

            val result = orderItemService.getBakingQuantities(listOf(2, 3))

            assertEquals(mapOf(0 to 7, 1 to 3), result)
        }

        @Test
        fun `getBakingQuantities excludes orders that are not selected`() {
            orderItemService.addBakedGoodToOrder(2, 0, 3)
            orderItemService.addBakedGoodToOrder(3, 0, 4)
            orderItemService.addBakedGoodToOrder(4, 0, 10)

            val result = orderItemService.getBakingQuantities(listOf(2, 3))

            assertEquals(mapOf(0 to 7), result)
        }

        @Test
        fun `getBakingQuantities returns an empty map when no order IDs are given`() {
            orderItemService.addBakedGoodToOrder(2, 0, 3)

            val result = orderItemService.getBakingQuantities(emptyList())

            assertTrue(result.isEmpty())
        }
    }
}