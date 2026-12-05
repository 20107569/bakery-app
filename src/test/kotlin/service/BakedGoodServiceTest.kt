package service

import model.BakedGood
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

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

        emptyBakedGoodService = BakedGoodService()
        populatedBakedGoodService = BakedGoodService()

        populatedBakedGoodService.addBakedGood(brownie)
        populatedBakedGoodService.addBakedGood(scone)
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

            assertEquals(0, bakedGoods[0].id)
            assertEquals(1, bakedGoods[1].id)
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
            val updated = populatedBakedGoodService.updateBakedGood(
                brownie.id, "Chocolate Brownie"
            )

            assertTrue(updated)
            val bakedGood = populatedBakedGoodService.getBakedGoods()
                .first { it.id == brownie.id }
            assertEquals("Chocolate Brownie", bakedGood.name)
        }

        @Test
        fun `updating a baked good with an unknown ID returns false`() {
            val updated = populatedBakedGoodService.updateBakedGood(99, "Muffin")

            assertFalse(updated)
            assertEquals(
                listOf("Brownie", "Scone"),
                populatedBakedGoodService.getBakedGoods().map { it.name }
            )
        }
    }
}