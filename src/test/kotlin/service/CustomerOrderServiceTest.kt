package service

import model.CustomerOrder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.XMLSerializer
import java.io.File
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

        emptyOrderService = CustomerOrderService(XMLSerializer(File("customerorders.xml")))
        populatedOrderService = CustomerOrderService(XMLSerializer(File("customerorders.xml")))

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

            assertEquals(1, orders[0].id)
            assertEquals(2, orders[1].id)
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

    @Nested
    inner class UpdateOrders {
        @Test
        fun `updating an existing order changes its stored values`() {
            val updated = CustomerOrder(1, "Sean Murphy", LocalDate.of(2026, 12, 15), "Collected")

            populatedOrderService.updateOrder(secondOrder.id, updated)

            val retrieved = populatedOrderService.getOrders()[1]
            assertEquals("Sean Murphy", retrieved.customerName)
            assertEquals(LocalDate.of(2026, 12, 15), retrieved.collectionDate)
            assertEquals("Collected", retrieved.status)
        }

        @Test
        fun `updating an order with an unknown ID returns false`() {
            assertFalse(populatedOrderService.updateOrder(99, newOrder))
            assertEquals(listOf(firstOrder, secondOrder), populatedOrderService.getOrders())
        }

        @Test
        fun `updating an order in an empty service returns false`() {
            assertFalse(emptyOrderService.updateOrder(0, newOrder))
        }

        @Test
        fun `updating an existing order returns true`() {
            assertTrue(populatedOrderService.updateOrder(1, newOrder))
        }

        @Test
        fun `updating an existing order does not change the number of orders`() {
            val sizeBefore = populatedOrderService.getOrders().size

            populatedOrderService.updateOrder(1, newOrder)

            assertEquals(sizeBefore, populatedOrderService.getOrders().size)
        }

        @Test
        fun `updating an existing order preserves its ID`() {
            populatedOrderService.updateOrder(secondOrder.id, newOrder)

            val retrieved = populatedOrderService.getOrders()[1]
            assertEquals(secondOrder.id, retrieved.id)
        }
    }

    @Nested
    inner class DeleteOrders {
        @Test
        fun `deleting an existing order removes only that order`() {
            assertTrue(populatedOrderService.deleteOrder(firstOrder.id))
            assertEquals(listOf(secondOrder), populatedOrderService.getOrders())
        }

        @Test
        fun `deleting an order with an unknown ID returns false`() {
            assertFalse(populatedOrderService.deleteOrder(99))
            assertEquals(listOf(firstOrder, secondOrder), populatedOrderService.getOrders())
        }

        @Test
        fun `deleting from an empty service returns false`() {
            assertFalse(emptyOrderService.deleteOrder(0))
        }
    }

    @Nested
    inner class SearchOrders {
        @Test
        fun `searchOrdersByCustomerName finds a partial match`() {
            val result = populatedOrderService.searchOrdersByCustomerName("oif")

            assertEquals(1, result.size)
            assertTrue(result.contains(firstOrder))
        }

        @Test
        fun `searchOrdersByCustomerName is case insensitive`() {
            val result = populatedOrderService.searchOrdersByCustomerName("AOIFE")

            assertEquals(1, result.size)
            assertTrue(result.contains(firstOrder))
        }

        @Test
        fun `searchOrdersByCustomerName returns multiple matching orders`() {
            val anotherOrder = firstOrder.copy(id = 0, customerName = "Aoife Murphy")
            populatedOrderService.addOrder(anotherOrder)

            val result = populatedOrderService.searchOrdersByCustomerName("Aoife")

            assertEquals(2, result.size)
            assertTrue(result.contains(firstOrder))
            assertTrue(result.contains(anotherOrder))
        }

        @Test
        fun `searchOrdersByCustomerName returns empty list when no orders match`() {
            val result = populatedOrderService.searchOrdersByCustomerName("xyz")

            assertTrue(result.isEmpty())
        }

        @Test
        fun `searchOrdersByCustomerName returns empty list when service is empty`() {
            val result = emptyOrderService.searchOrdersByCustomerName("Aoife")

            assertTrue(result.isEmpty())
        }
    }

    @Nested
    inner class FilterOrdersByCollectionDate {
        @Test
        fun `getOrdersByCollectionDate returns all orders for the selected date`() {
            val date = firstOrder.collectionDate
            val sameDayOrder = firstOrder.copy(id = 0, customerName = "Niamh Murphy")
            populatedOrderService.addOrder(sameDayOrder)

            val result = populatedOrderService.getOrdersByCollectionDate(date)

            assertEquals(listOf(firstOrder, sameDayOrder), result)
        }

        @Test
        fun `getOrdersByCollectionDate returns empty list when no dates match`() {
            val result = populatedOrderService.getOrdersByCollectionDate(LocalDate.of(2026, 12, 20))

            assertTrue(result.isEmpty())
        }

        @Test
        fun `getOrdersByCollectionDate returns empty list when service is empty`() {
            val result = emptyOrderService.getOrdersByCollectionDate(firstOrder.collectionDate)

            assertTrue(result.isEmpty())
        }
    }

    @Nested
    inner class PersistenceTests {
        @Test
        fun `saving and loading an empty order collection in XML returns an empty list`() {
            val file = File("customer-orders-test.xml")

            // Save an empty collection to the XML test file
            val storingOrders = CustomerOrderService(XMLSerializer(file))
            storingOrders.store()

            // Load the empty XML file into a new object
            val loadedOrders = CustomerOrderService(XMLSerializer(file))
            loadedOrders.load()

            // Check that the loaded collection is empty
            assertEquals(0, loadedOrders.getOrders().size)
        }

        @Test
        fun `saving and loading customer orders in XML preserves their data`() {
            val file = File("customerorders-test.xml")

            // Save two customer orders to the XML test file
            val storingOrders = CustomerOrderService(XMLSerializer(file))
            storingOrders.addOrder(firstOrder.copy())
            storingOrders.addOrder(secondOrder.copy())
            storingOrders.store()

            // Load the saved orders into a different collection
            val loadedOrders = CustomerOrderService(XMLSerializer(file))
            loadedOrders.load()

            // Check that IDs, customer names, collection dates and statuses were preserved
            assertEquals(
                storingOrders.getOrders(),
                loadedOrders.getOrders(),
            )
        }
    }
}
