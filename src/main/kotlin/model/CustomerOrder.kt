package model

import java.time.LocalDate

data class CustomerOrder(
    var id: Int,
    var customerName: String,
    var collectionDate: LocalDate,
    var status: String
)
