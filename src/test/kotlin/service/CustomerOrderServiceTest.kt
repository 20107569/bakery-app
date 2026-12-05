package service

import model.CustomerOrder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.time.LocalDate

class CustomerOrderServiceTest {

    private lateinit var emptyOrderService: CustomerOrderService
    private lateinit var populatedOrderService: CustomerOrderService
    private lateinit var firstOrder: CustomerOrder
    private lateinit var secondOrder: CustomerOrder
    private lateinit var newOrder: CustomerOrder

    @BeforeEach
    fun setUp() {
        firstOrder = CustomerOrder(0, "Aoife", LocalDate.of(2026, 12, 10), "Pending")
        secondOrder = CustomerOrder(0, "Sean", LocalDate.of(2026, 12, 11), "Ready")
        newOrder = CustomerOrder(0, "Niamh", LocalDate.of(2026, 12, 12), "Pending")

        emptyOrderService = CustomerOrderService()
        populatedOrderService = CustomerOrderService()

        populatedOrderService.addOrder(firstOrder)
        populatedOrderService.addOrder(secondOrder)
    }

    @Nested
    inner class AddOrders {

        @Test
        fun `adding an order to an empty service stores its details`() {
            emptyOrderService.addOrder(newOrder)

            val order = emptyOrderService.getOrders().single()
            assertEquals("Niamh", order.customerName)
            assertEquals(LocalDate.of(2026, 12, 12), order.collectionDate)
            assertEquals("Pending", order.status)
        }

        @Test
        fun `adding an order to a populated service increases the list size by one`() {
            val sizeBefore = populatedOrderService.getOrders().size

            populatedOrderService.addOrder(newOrder)

            assertEquals(sizeBefore + 1, populatedOrderService.getOrders().size)
        }

        @Test
        fun `adding multiple orders assigns each a different ID`() {
            val orders = populatedOrderService.getOrders()

            assertEquals(0, orders[0].id)
            assertEquals(1, orders[1].id)
        }
    }

    @Nested
    inner class GetOrders {

        @Test
        fun `getOrders returns an empty list when the service is empty`() {
            assertTrue(emptyOrderService.getOrders().isEmpty())
        }

        @Test
        fun `getOrders returns all orders when the service is populated`() {
            assertEquals(listOf(firstOrder, secondOrder), populatedOrderService.getOrders())
        }
    }

}