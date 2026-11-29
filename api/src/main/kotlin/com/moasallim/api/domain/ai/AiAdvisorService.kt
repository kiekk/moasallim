package com.moasallim.api.domain.ai

interface AiAdvisorService {
    fun getFinancialAdvice(dashboardData: String, apiKey: String?): String
}
