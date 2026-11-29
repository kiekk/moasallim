package com.moasallim.api.interfaces.api.notification

import com.moasallim.api.application.budgetbook.request.BudgetBookCreateRequest
import com.moasallim.api.support.E2ETest
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

class NotificationSettingsControllerTest : E2ETest() {

    @Test
    @DisplayName("알림 설정을 처음 조회하면 기본값이 만들어져 나온다")
    fun getCreatesDefault() {
        val json = performPost("/api/v1/budget-books", BudgetBookCreateRequest("테스트"))
            .andReturn().response.contentAsString
        val bookId = objectMapper.readTree(json)["data"]["id"].asLong()

        performGet("/api/v1/budget-books/$bookId/notification-settings")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.budgetAlertEnabled").isBoolean)

        performGet("/api/v1/budget-books/$bookId/notification-settings")
            .andExpect(status().isOk)
    }
}
