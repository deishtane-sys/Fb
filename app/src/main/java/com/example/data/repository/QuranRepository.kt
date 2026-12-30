package com.example.data.repository

import com.example.data.local.CachedAyahEntity
import com.example.data.local.CachedSurahEntity
import com.example.data.local.QuranCacheDao
import com.example.data.model.AyahContent
import com.example.data.model.SurahSummary
import com.example.data.remote.QuranCloudApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Fetches verified Quranic text (Uthmani), Indonesian translation, verified murottal audio
 * (Mishary Alafasy), and Tajweed rule markup from Al-Quran Cloud API and caches in Room.
 * Never generates Quranic text with AI.
 */
class QuranRepository(
    private val api: QuranCloudApi,
    private val cacheDao: QuranCacheDao
) {
    val surahsFlow: Flow<List<SurahSummary>> = cacheDao.observeSurahs().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun loadSurahList(forceRefresh: Boolean = false): Result<List<SurahSummary>> =
        withContext(Dispatchers.IO) {
            try {
                val cached = cacheDao.getSurahsOnce()
                if (cached.isNotEmpty() && !forceRefresh) {
                    return@withContext Result.success(cached.map { it.toDomain() })
                }
                val response = api.getAllSurahs()
                val entities = response.data.map { dto ->
                    CachedSurahEntity(
                        number = dto.number,
                        arabicName = dto.name,
                        latinName = dto.englishName,
                        translationId = dto.englishNameTranslation,
                        numberOfAyahs = dto.numberOfAyahs,
                        revelationType = if (dto.revelationType.equals("Meccan", ignoreCase = true)) {
                            "Makkiyah"
                        } else {
                            "Madaniyah"
                        }
                    )
                }
                cacheDao.insertSurahs(entities)
                Result.success(entities.map { it.toDomain() })
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val fallback = cacheDao.getSurahsOnce()
                if (fallback.isNotEmpty()) {
                    Result.success(fallback.map { it.toDomain() })
                } else {
                    Result.failure(e)
                }
            }
        }

    suspend fun loadSurahAyahs(
        surahNumber: Int,
        forceRefresh: Boolean = false
    ): Result<List<AyahContent>> = withContext(Dispatchers.IO) {
        try {
            val cached = cacheDao.getAyahsForSurah(surahNumber)
            if (cached.isNotEmpty() && !forceRefresh) {
                return@withContext Result.success(cached.map { it.toDomain() })
            }
            val response = api.getSurahEditions(surahNumber)
            if (response.data.size < 3) {
                return@withContext Result.failure(
                    IllegalStateException("Data mushaf terverifikasi belum lengkap dari server.")
                )
            }
            val uthmani = response.data.getOrNull(0)?.ayahs.orEmpty()
            val translation = response.data.getOrNull(1)?.ayahs.orEmpty()
            val audio = response.data.getOrNull(2)?.ayahs.orEmpty()
            val tajweed = response.data.getOrNull(3)?.ayahs.orEmpty()

            val entities = uthmani.indices.map { idx ->
                val u = uthmani[idx]
                val tr = translation.getOrNull(idx)?.text.orEmpty()
                val au = audio.getOrNull(idx)?.audio.orEmpty()
                val tj = tajweed.getOrNull(idx)?.text ?: u.text
                CachedAyahEntity(
                    surahNumber = surahNumber,
                    ayahNumberInSurah = u.numberInSurah,
                    uthmaniText = u.text,
                    tajweedRawText = tj,
                    translationId = tr,
                    audioUrl = au,
                    juz = u.juz
                )
            }
            cacheDao.insertAyahs(entities)
            Result.success(entities.map { it.toDomain() })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val fallback = cacheDao.getAyahsForSurah(surahNumber)
            if (fallback.isNotEmpty()) {
                Result.success(fallback.map { it.toDomain() })
            } else {
                Result.failure(e)
            }
        }
    }

    private fun CachedSurahEntity.toDomain() = SurahSummary(
        number = number,
        arabicName = arabicName,
        latinName = latinName,
        translationId = translationId,
        numberOfAyahs = numberOfAyahs,
        revelationType = revelationType
    )

    private fun CachedAyahEntity.toDomain() = AyahContent(
        surahNumber = surahNumber,
        ayahNumberInSurah = ayahNumberInSurah,
        uthmaniText = uthmaniText,
        tajweedRawText = tajweedRawText,
        translationId = translationId,
        audioUrl = audioUrl,
        juz = juz
    )
}
