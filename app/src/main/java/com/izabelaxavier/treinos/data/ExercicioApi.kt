
package com.izabelaxavier.treinos.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ExercicioApi {

    // Lista todos os exercícios cadastrados
    @GET("exercicios")
    suspend fun listarExercicios(): List<Exercicio>

    // Cadastra um novo exercício
    @POST("exercicios")
    suspend fun cadastrarExercicio(
        @Body exercicio: Exercicio
    ): Exercicio

    // Lista os exercícios associados a um dia da semana
    @GET("exercicios-dia/{diaSemana}")
    suspend fun listarExerciciosPorDia(
        @Path("diaSemana") diaSemana: String
    ): List<ExercicioDia>

    // Associa um exercício a um dia da semana
    @POST("exercicios-dia")
    suspend fun adicionarExercicioAoDia(
        @Body request: ExercicioDiaRequest
    ): ExercicioDia

    // Remove a associação entre exercício e dia
    @DELETE("exercicios-dia/{id}")
    suspend fun removerExercicioDoDia(
        @Path("id") id: Long
    )
}
