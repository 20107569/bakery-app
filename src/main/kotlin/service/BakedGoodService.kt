package service

import io.github.oshai.kotlinlogging.KotlinLogging
import model.BakedGood
import persistence.Serializer

private val logger = KotlinLogging.logger {}

/**
 * Manages a list of [BakedGood] items and provides functionality for adding, updating,
 * deleting and retrieving them. It uses a [Serializer] to load and store the baked goods
 * persistently.
 *
 * @property serializer A serializer instance for reading and writing the baked goods.
 * @constructor Initializes the BakedGoodService with the specified [serializerType].
 */
class BakedGoodService(
    serializerType: Serializer,
) {
    private val serializer: Serializer = serializerType
    private var bakedGoods = ArrayList<BakedGood>()
    private var lastId = 0

    private fun getId(): Int = ++lastId

    /**
     * Adds a new [BakedGood] to the list and assigns it a unique id.
     *
     * @param bakedGood The [BakedGood] to be added.
     */
    fun addBakedGood(bakedGood: BakedGood) {
        bakedGood.id = getId()
        bakedGoods.add(bakedGood)
    }

    /**
     * Returns all baked goods currently in the list.
     *
     * @return a list of all [BakedGood] items.
     */
    fun getBakedGoods(): List<BakedGood> = bakedGoods

    /**
     * Updates the name of an existing baked good.
     *
     * @param id The id of the baked good to update.
     * @param newName The new name for the baked good.
     * @return `true` if the baked good was found and updated, `false` otherwise.
     */
    fun updateBakedGood(
        id: Int,
        newName: String,
    ): Boolean {
        for (bakedGood in bakedGoods) {
            if (bakedGood.id == id) {
                bakedGood.name = newName
                return true
            }
        }

        return false
    }

    /**
     * Deletes the baked good with the given id and logs the result.
     *
     * @param id The id of the baked good to delete.
     * @return `true` if the baked good was found and deleted, `false` otherwise.
     */
    fun deleteBakedGood(id: Int): Boolean {
        val removed = bakedGoods.removeIf { it.id == id }

        if (removed) {
            logger.info { "Deleted baked good with ID $id" }
        } else {
            logger.warn { "Baked good with ID $id not found for deletion" }
        }

        return removed
    }

    /**
     * Loads the baked goods from storage using the [serializer], replacing the current list.
     * Also updates the id counter so new baked goods get unused ids.
     */
    fun load() {
        val array = serializer.read(Array<BakedGood>::class.java)
        bakedGoods = array.toCollection(ArrayList())
        lastId = bakedGoods.maxOfOrNull { it.id } ?: 0
    }

    /**
     * Saves the current list of baked goods to storage using the [serializer].
     */
    fun store() {
        serializer.write(bakedGoods)
    }
}
