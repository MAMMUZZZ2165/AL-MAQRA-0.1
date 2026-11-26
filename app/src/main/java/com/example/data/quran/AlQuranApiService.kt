package com.example.data.quran

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path

@JsonClass(generateAdapter = true)
data class SurahListResponse(
    val code: Int = 200,
    val status: String = "",
    val data: List<SurahDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SurahDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val numberOfAyahs: Int,
    val revelationType: String
)

@JsonClass(generateAdapter = true)
data class SurahEditionsResponse(
    val code: Int = 200,
    val status: String = "",
    val data: List<SurahEditionDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SurahEditionDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val revelationType: String,
    val numberOfAyahs: Int,
    val ayahs: List<AyahDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AyahDto(
    val number: Int,
    val text: String = "",
    val audio: String? = null,
    val numberInSurah: Int,
    val juz: Int = 1,
    val page: Int = 1
)

interface AlQuranApiService {
    @GET("surah")
    suspend fun getAllSurahs(): SurahListResponse

    @GET("surah/{surahNumber}/editions/{editions}")
    suspend fun getSurahEditions(
        @Path("surahNumber") surahNumber: Int,
        @Path("editions") editions: String
    ): SurahEditionsResponse
}
