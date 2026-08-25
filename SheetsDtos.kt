package com.companion.sheets.data.remote.api

import com.companion.sheets.data.remote.dto.sheets.*
import retrofit2.Response
import retrofit2.http.*

interface GoogleSheetsApi {

    @GET("v4/spreadsheets/{spreadsheetId}")
    suspend fun getSpreadsheet(
        @Path("spreadsheetId") spreadsheetId: String,
        @Query("includeGridData") includeGridData: Boolean = false
    ): Response<SpreadsheetDto>

    @GET("v4/spreadsheets/{spreadsheetId}/values/{range}")
    suspend fun getValues(
        @Path("spreadsheetId") spreadsheetId: String,
        @Path("range") range: String,
        @Query("majorDimension") majorDimension: String = "ROWS",
        @Query("valueRenderOption") valueRenderOption: String = "FORMATTED_VALUE"
    ): Response<ValueRangeDto>

    @PUT("v4/spreadsheets/{spreadsheetId}/values/{range}")
    suspend fun updateValues(
        @Path("spreadsheetId") spreadsheetId: String,
        @Path("range") range: String,
        @Query("valueInputOption") valueInputOption: String = "USER_ENTERED",
        @Body body: ValueRangeDto
    ): Response<UpdateValuesResponseDto>

    @POST("v4/spreadsheets/{spreadsheetId}/values:batchUpdate")
    suspend fun batchUpdateValues(
        @Path("spreadsheetId") spreadsheetId: String,
        @Body body: BatchUpdateValuesRequestDto
    ): Response<BatchUpdateValuesResponseDto>

    @POST("v4/spreadsheets/{spreadsheetId}:batchUpdate")
    suspend fun batchUpdateSpreadsheet(
        @Path("spreadsheetId") spreadsheetId: String,
        @Body body: BatchUpdateSpreadsheetRequestDto
    ): Response<BatchUpdateSpreadsheetResponseDto>
}