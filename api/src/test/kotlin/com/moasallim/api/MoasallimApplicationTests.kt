package com.moasallim.api

import com.moasallim.api.support.TestcontainersConfiguration
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import

@SpringBootTest
@Import(TestcontainersConfiguration::class)
class MoasallimApplicationTests {

    @Test
    fun contextLoads() {
    }
}
