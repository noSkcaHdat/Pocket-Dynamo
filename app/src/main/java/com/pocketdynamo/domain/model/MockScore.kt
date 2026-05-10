package com.pocketdynamo.domain.model

import java.time.LocalDate

data class MockScore(
    val id: Int = 0,
    val date: LocalDate,
    val varc: Int,
    val dilr: Int,
    val qa: Int,
    val notes: String = ""
) {
    val total: Int get() = varc + dilr + qa
}
