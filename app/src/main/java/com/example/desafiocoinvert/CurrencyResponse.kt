package com.example.desafiocoinvert

import com.google.gson.annotations.SerializedName

data class CurrencyResponse(
    @SerializedName("code")
    val code: String,

    @SerializedName("codein")
    val codein: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("bid")
    val bid: String
)