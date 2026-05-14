package com.onemediat.test.domain.repository

import kotlinx.coroutines.flow.Flow

interface ContentGateRepository {
    val isContentAvailable: Flow<Boolean>
    suspend fun setContentAvailable(available: Boolean)
}
