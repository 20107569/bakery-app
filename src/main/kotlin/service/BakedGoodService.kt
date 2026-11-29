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
}