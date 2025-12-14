package com.coursework.letibot

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.telegram.telegrambots.bots.TelegramLongPollingBot
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow
import java.util.concurrent.ConcurrentHashMap

@Service
class LetiScheduleBot(
    @Value("\${telegram.botName}") private val botName: String,
    @Value("\${telegram.token}") private val token: String,
    private val logic: ScheduleLogic
) : TelegramLongPollingBot() {

    // Store user groups here
    private val userGroups = ConcurrentHashMap<Long, String>()

    override fun getBotUsername(): String = botName
    override fun getBotToken(): String = token

    override fun onUpdateReceived(update: Update) {
        if (update.hasMessage() && update.message.hasText()) {
            val text = update.message.text
            val chatId = update.message.chatId

            val response = when {
                text == "/start" -> "Welcome! 👋\nPlease set your group first.\nExample: /group 4351"

                text.startsWith("/group ") -> {
                    val group = text.substringAfter(" ").trim()
                    userGroups[chatId] = group
                    "✅ Group set to $group! Now click a button below."
                }

                else -> {
                    val group = userGroups[chatId]
                    if (group != null) {
                        logic.getSchedule(group, text)
                    } else {
                        "⚠️ Please set your group first.\nType: /group <number>"
                    }
                }
            }
            sendNotification(chatId, response)
        }
    }

    private fun sendNotification(chatId: Long, responseText: String) {
        val message = SendMessage(chatId.toString(), responseText)
        message.enableMarkdown(true)

        val keyboardMarkup = ReplyKeyboardMarkup()
        val keyboard = ArrayList<KeyboardRow>()

        val row1 = KeyboardRow(); row1.add("Monday"); row1.add("Tuesday")
        val row2 = KeyboardRow(); row2.add("Wednesday"); row2.add("Thursday")
        val row3 = KeyboardRow(); row3.add("Friday"); row3.add("Tomorrow")

        keyboard.add(row1); keyboard.add(row2); keyboard.add(row3)
        keyboardMarkup.keyboard = keyboard
        keyboardMarkup.resizeKeyboard = true
        message.replyMarkup = keyboardMarkup

        execute(message)
    }
}