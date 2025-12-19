package com.vjr.tubero.data

data class MachineryType(
    val id: String = "",
    val name: String = "",
    val country: String = ""
)

data class MachineryVariant(
    val id: String = "",
    val type_id: String = "",
    val make: String = "",
    val model: String = "",
    val capacity_value: String = "",
    val capacity_class: String = ""
)
