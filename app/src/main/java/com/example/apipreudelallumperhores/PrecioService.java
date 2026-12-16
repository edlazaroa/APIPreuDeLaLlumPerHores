package com.example.apipreudelallumperhores; // CAMBIA por el package de tu proyecto

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface PrecioService {
    @GET("/es/datos/mercados/precios-mercados-tiempo-real")
    Call<PrecioResponse> getPrecios(
            @Query("start_date") String inicio,
            @Query("end_date") String fin,
            @Query("time_trunc") String trunc);
}
