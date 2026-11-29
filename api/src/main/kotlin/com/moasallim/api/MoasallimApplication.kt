package com.moasallim.api

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class MoasallimApplication

fun main(args: Array<String>) {
    runApplication<MoasallimApplication>(*args)
}
