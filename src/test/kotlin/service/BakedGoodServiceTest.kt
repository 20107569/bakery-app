package service

import model.BakedGood
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.XMLSerializer
import java.io.File

class BakedGoodServiceTest {
    private lateinit var emptyBakedGoodService: BakedGoodService
    private lateinit var populatedBakedGoodService: BakedGoodService
    private lateinit var brownie: BakedGood
    private lateinit var scone: BakedGood
    private lateinit var muffin: BakedGood

    @BeforeEach
    fun setUp() {
        brownie = BakedGood(0, "Brownie")
        scone = BakedGood(0, "Scone")
        muffin = BakedGood(0, "Muffin")

        emptyBakedGoodService = BakedGoodService(XMLSerializer(File("bakedgoods.xml")))
        populatedBakedGoodService = BakedGoodService(XMLSerializer(File("bakedgoods.xml")))

        populatedBakedGoodService.addBakedGood(brownie)
        populatedBakedGoodService.addBakedGood(scone)
    }

    @AfterEach
    fun tearDown() {
        println("Test completed")
    }

    @Nested
    inner class AddBakedGoods {
        @Test
        fun `adding a baked good to an empty service stores its name`() {
            emptyBakedGoodService.addBakedGood(muffin)

            val addedBakedGood = emptyBakedGoodService.getBakedGoods().single()
            assertEquals("Muffin", addedBakedGood.name)
        }

        @Test
        fun `adding a baked good to a populated service increases the list size`() {
            populatedBakedGoodService.addBakedGood(muffin)

            assertEquals(3, populatedBakedGoodService.getBakedGoods().size)
        }

        @Test
        fun `adding multiple baked goods assigns each a different ID`() {
            val bakedGoods = populatedBakedGoodService.getBakedGoods()

            assertEquals(1, bakedGoods[0].id)
            assertEquals(2, bakedGoods[1].id)
        }
    }

    @Nested
    inner class GetBakedGoods {
        @Test
        fun `getBakedGoods returns an empty list when the service is empty`() {
            assertTrue(emptyBakedGoodService.getBakedGoods().isEmpty())
        }

        @Test
        fun `getBakedGoods returns all baked goods when the service is populated`() {
            assertEquals(listOf(brownie, scone), populatedBakedGoodService.getBakedGoods())
        }
    }

    @Nested
    inner class UpdateBakedGoods {
        @Test
        fun `updating an existing baked good changes its name`() {
            val updated =
                populatedBakedGoodService.updateBakedGood(
                    brownie.id,
                    "Chocolate Brownie",
                )

            assertTrue(updated)
            val bakedGood =
                populatedBakedGoodService
                    .getBakedGoods()
                    .first { it.id == brownie.id }
            assertEquals("Chocolate Brownie", bakedGood.name)
        }

        @Test
        fun `updating a baked good with an unknown ID returns false`() {
            val updated = populatedBakedGoodService.updateBakedGood(99, "Muffin")

            assertFalse(updated)
            assertEquals(
                listOf("Brownie", "Scone"),
                populatedBakedGoodService.getBakedGoods().map { it.name },
            )
        }
    }

    @Nested
    inner class DeleteBakedGoods {
        @Test
        fun `deleting an existing baked good returns true`() {
            assertTrue(populatedBakedGoodService.deleteBakedGood(brownie.id))
        }

        @Test
        fun `deleting a baked good with an unknown ID returns false`() {
            assertFalse(populatedBakedGoodService.deleteBakedGood(99))
        }

        @Test
        fun `deleting from an empty service returns false`() {
            assertFalse(emptyBakedGoodService.deleteBakedGood(brownie.id))
        }

        @Test
        fun `deleting an existing baked good reduces the list size by one`() {
            val sizeBefore = populatedBakedGoodService.getBakedGoods().size

            populatedBakedGoodService.deleteBakedGood(brownie.id)

            assertEquals(sizeBefore - 1, populatedBakedGoodService.getBakedGoods().size)
        }

        @Test
        fun `deleting an existing baked good removes the correct item`() {
            val idToDelete = brownie.id

            populatedBakedGoodService.deleteBakedGood(idToDelete)

            assertFalse(populatedBakedGoodService.getBakedGoods().any { it.id == idToDelete })
        }

        @Test
        fun `deleting one baked good keeps the other baked goods`() {
            val idToKeep = scone.id

            populatedBakedGoodService.deleteBakedGood(brownie.id)

            assertTrue(populatedBakedGoodService.getBakedGoods().any { it.id == idToKeep })
        }
    }

    @Nested
    inner class PersistenceTests {
        @Test
        fun `saving and loading an empty collection in XML returns an empty list`() {
            val file = File("bakedgoods-test.xml")
            // Save an empty collection to the XML test file
            val storingBakedGoods = BakedGoodService(XMLSerializer(file))
            storingBakedGoods.store()

            // Loading the empty XML file into a new object
            val loadedBakedGoods = BakedGoodService(XMLSerializer(file))
            loadedBakedGoods.load()

            // Check that the loaded collection is empty
            assertEquals(0, loadedBakedGoods.getBakedGoods().size)
        }

        @Test
        fun `saving and loading baked goods in XML preserves their data`() {
            val file = File("bakedgoods-test.xml")
            // Save three baked goods to the XML test file
            val storingBakedGoods = BakedGoodService(XMLSerializer(file))
            storingBakedGoods.addBakedGood(brownie.copy())
            storingBakedGoods.addBakedGood(scone.copy())
            storingBakedGoods.addBakedGood(muffin.copy())
            storingBakedGoods.store()

            // Load the saved baked goods into a different collection
            val loadedBakedGoods = BakedGoodService(XMLSerializer(file))
            loadedBakedGoods.load()

            // Compare both lists to check that the IDs and names were preserved
            assertEquals(
                storingBakedGoods.getBakedGoods(),
                loadedBakedGoods.getBakedGoods(),
            )
        }
    }
}
