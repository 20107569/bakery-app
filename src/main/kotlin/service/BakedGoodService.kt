package service

import model.BakedGood

class BakedGoodService {
    private val bakedGoods = ArrayList<BakedGood>()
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
        return bakedGoods.removeIf { it.id == id }
    }

}

