package com.xawsar.questhelper

data class Quest(
    val id: String,
    val title: String,
    val description: String,
    val completed: Boolean = false
)

fun defaultQuests(): List<Quest> {
    return listOf(
        Quest(
            id = "daily_login",
            title = "দৈনিক লগইন",
            description = "আজকে অ্যাপে লগইন করো"
        ),
        Quest(
            id = "watch_video",
            title = "একটি ভিডিও দেখো",
            description = "আজকের জন্য একটি ভিডিও সম্পূর্ণ দেখো"
        ),
        Quest(
            id = "practice_task",
            title = "প্র্যাকটিস টাস্ক",
            description = "আজকের প্র্যাকটিস টাস্ক শেষ করো"
        ),
        Quest(
            id = "review_progress",
            title = "অগ্রগতি রিভিউ",
            description = "আজকের অগ্রগতি রিভিউ করো"
        )
    )
}
