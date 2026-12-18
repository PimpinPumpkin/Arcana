package com.arcana.core.data.repository

import com.arcana.core.data.source.AssetJsonLoader
import com.arcana.core.domain.model.Arcana
import com.arcana.core.domain.model.Card
import com.arcana.core.domain.model.Suit
import com.arcana.core.domain.repository.CardRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class CardRepositoryImpl @Inject constructor(
    private val loader: AssetJsonLoader,
) : CardRepository {

    // Keyed by language: switching back and forth is instant and old text is never reused.
    private val cache = HashMap<String, List<Card>>()
    private val mutex = Mutex()

    private suspend fun cardsFor(language: String): List<Card> = mutex.withLock {
        cache[language] ?: loader.loadCards().also { cache[language] = it }
    }

    override fun observeAllCards(): Flow<List<Card>> =
        loader.languageFlow.mapLatest { language -> cardsFor(language) }

    override suspend fun getAllCards(): List<Card> = cardsFor(loader.currentLanguage())

    override suspend fun getCardById(id: String): Card? =
        getAllCards().firstOrNull { it.id == id }

    override suspend fun searchCards(query: String): List<Card> =
        getAllCards().filter { it.matchesQuery(query) }

    override suspend fun getMajorArcana(): List<Card> =
        getAllCards().filter { it.arcana is Arcana.Major }

    override suspend fun getCardsBySuit(suit: Suit): List<Card> =
        getAllCards().filter { (it.arcana as? Arcana.Minor)?.suit == suit }
}
