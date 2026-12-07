package service

import model.BakedGood
import io.github.oshai.kotlinlogging.KotlinLogging
import persistence.Serializer

private val logger = KotlinLogging.logger {}

class BakedGoodService (serializerType: Serializer) {
    private var serializer: Serializer = serializerType
    private var bakedGoods = ArrayList<BakedGood>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    fun addBakedGood(bakedGood: BakedGood) {
        bakedGood.id = getId()
        bakedGoods.add(bakedGood)
    }

    fun getBakedGoods(): List<BakedGood> {
        return bakedGoods
    }

    fun updateBakedGood(id: Int, newName: String): Boolean {
        for (bakedGood in bakedGoods) {
            if (bakedGood.id == id) {
                bakedGood.name = newName
                return true
            }
        }

        return false
    }

    fun deleteBakedGood(id: Int): Boolean {
        val removed = bakedGoods.removeIf { it.id == id }

        if (removed) {
            logger.info { "Deleted baked good with ID $id" }
        } else {
            logger.warn { "Baked good with ID $id not found for deletion" }
        }

        return removed
    }

    fun load() {
        val array = serializer.read(Array<BakedGood>::class.java)
        bakedGoods = array.toCollection(ArrayList())
    }

    //@Throws(Exception::class)
    fun store() {
        serializer.write(bakedGoods)
    }


}

