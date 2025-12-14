package com.coursework.letibot

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.telegram.telegrambots.meta.TelegramBotsApi
import org.telegram.telegrambots.meta.exceptions.TelegramApiException
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession

@Configuration
class BotInitializer {

    @Bean
    fun telegramBotsApi(bot: LetiScheduleBot): TelegramBotsApi {
        val api = TelegramBotsApi(DefaultBotSession::class.java)
        try {
            api.registerBot(bot)
            println("SUCCESS: Bot Registered Manually!")
        } catch (e: TelegramApiException) {
            println("ERROR: Could not register bot: ${e.message}")
        }
        return api
    }
}