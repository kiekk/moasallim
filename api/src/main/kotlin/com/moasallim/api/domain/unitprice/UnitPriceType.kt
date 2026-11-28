package com.moasallim.api.domain.unitprice

enum class UnitPriceType(val label: String, val defaultUnit: String) {
    FOOD_WASTE("음식물 쓰레기", "kg"),
    ELECTRICITY("전기", "kWh"),
    GAS("가스", "m³"),
    WATER("수도", "m³"),
}
