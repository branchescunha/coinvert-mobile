package com.example.desafiocoinvert

import retrofit2.http.GET

interface CurrencyApi {

    @GET("json/last/USD-BRL,EUR-BRL,GBP-BRL,BTC-BRL")
    suspend fun getCurrencies(): Map<String, CurrencyResponse>
}