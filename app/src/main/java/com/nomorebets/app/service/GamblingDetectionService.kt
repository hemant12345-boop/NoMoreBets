package com.nomorebets.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.nomorebets.app.data.UserPreferences
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first

class GamblingDetectionService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var lastDetectedApp = ""

    companion object {
        const val CHANNEL_ID = "gambling_detection"
        const val NOTIFICATION_ID = 1

        val GAMBLING_PACKAGES = setOf(

            // ─── GLOBAL SPORTS BETTING ────────────────────────────────
            "com.bet365.android",
            "com.bet365",
            "com.draftkings.android",
            "com.draftkings",
            "com.fanduel.android",
            "com.fanduel",
            "com.pointsbet.android",
            "com.betmgm.android",
            "com.betmgm",
            "com.caesars.sportsbook",
            "com.caesars.android",
            "com.williamhill.android",
            "com.williamhill",
            "com.ladbrokes.android",
            "com.ladbrokes",
            "com.paddypower.android",
            "com.paddypower",
            "com.betway.android",
            "com.betway",
            "com.unibet.android",
            "com.unibet",
            "com.coral.android",
            "com.coral",
            "com.skybet.android",
            "com.skybet",
            "com.betfair.android",
            "com.betfair",
            "com.bwin.android",
            "com.bwin",
            "com.marathonbet.android",
            "com.1xbet.android",
            "com.x1bet",
            "com.melbet.android",
            "com.betwinner.android",
            "com.mostbet.android",
            "com.parimatch.android",
            "com.sportsbet.android",
            "com.pointsbet",
            "com.foxbet.android",
            "com.barstoolsportsbook.android",
            "com.wynnbet.android",
            "com.betrivers.android",
            "com.sugarhouse.android",
            "com.hardrock.sportsbook",
            "com.espnbet.android",
            "com.fanatics.sportsbook",
            "com.nfl.fantasy.mobile",
            "com.espn.fantasy.sports",

            // ─── INDIAN FANTASY SPORTS ────────────────────────────────
            "com.dream11",
            "com.dream11.fantasy",
            "in.dream11",
            "com.sporta.mpl",
            "com.mpl.fantasy",
            "com.mpl.android",
            "com.my11circle",
            "com.my11circle.android",
            "com.myteam11.android",
            "com.myteam11",
            "com.vision11.android",
            "com.vision11",
            "com.halaplay.android",
            "com.halaplay",
            "com.fanfight.android",
            "com.fanfight",
            "com.balleBaazi.android",
            "com.ballebaazi",
            "com.playerzpot.android",
            "com.playerzpot",
            "com.myfab11.android",
            "com.myfab11",
            "com.howzat.android",
            "com.howzat",
            "com.fantasyakhada.android",
            "com.fantasyakhada",
            "com.real11.android",
            "com.real11",
            "com.nostra.android",
            "com.nostra",
            "com.winzo.android",
            "com.winzo",
            "com.a23games.android",
            "com.a23games",
            "com.gamezy.android",
            "com.gamezy",
            "com.zupee.android",
            "com.zupee",
            "com.paytmfirstgames.android",
            "com.paytmfirstgames",
            "com.junglee.games",
            "com.junglee.android",
            "com.khelo.android",
            "com.khelo",
            "com.myplayer11.android",
            "com.myplayer11",
            "com.cricplay.android",
            "com.cricplay",
            "com.fantain.android",
            "com.fantain",

            // ─── ONLINE POKER ─────────────────────────────────────────
            "com.pokerstars.android",
            "com.pokerstars",
            "com.partypoker.android",
            "com.partypoker",
            "com.zynga.poker",
            "com.playtika.wsop",
            "com.wsop.android",
            "com.adda52.android",
            "com.adda52",
            "com.spartan.poker",
            "com.spartan.android",
            "com.pokerbaazi.android",
            "com.pokerbaazi",
            "com.junglee.poker",
            "com.junglee.rummy",
            "com.rummycircle.android",
            "com.rummycircle",
            "com.ace2three.android",
            "com.ace2three",
            "com.rummypassion.android",
            "com.rummypassion",
            "com.khelplay.rummy",
            "com.rummytime.android",
            "com.rummytime",
            "com.rummynabob.android",
            "com.rummynabob",
            "com.rummyculture.android",
            "com.rummyculture",
            "com.indianrummy.android",
            "com.rummygold.android",

            // ─── ONLINE CASINOS & SLOTS ───────────────────────────────
            "com.slotomania.android",
            "com.slotomania",
            "com.doubledown.android",
            "com.doubledown",
            "com.bigfishgames.android",
            "com.bigfishgames",
            "com.playtika.android",
            "com.playtika.solitaire",
            "com.playtika.bingo",
            "com.huuuge.casino",
            "com.huuuge.android",
            "com.jackpotmagic.android",
            "com.gsn.android",
            "com.gsn.casino",
            "com.wms.android",
            "com.sciplay.android",
            "com.lotteryhq.android",
            "com.caesars.slots",
            "com.betrivers.casino",
            "com.draftkings.casino",
            "com.fanduel.casino",
            "com.mgm.resorts.android",
            "com.hardrock.casino",

            // ─── TEEN PATTI / INDIAN CARD GAMES ──────────────────────
            "com.teenpatti.octro",
            "com.teenpatti.android",
            "com.teenpattistars.android",
            "com.teenpattistars",
            "com.teenpattigold.android",
            "com.teenpattivungo",
            "com.teenpatti3patti",
            "com.ultimateTeenPatti.android",
            "com.gametion.ludokingemperor",
            "com.gametion.ludoking",

            // ─── LOTTERY & SCRATCH CARDS ──────────────────────────────
            "com.lotterysamurai.android",
            "com.lotterytycoon.android",
            "com.jackpot.android",
            "com.scratchlottery.android",
            "com.lottoland.android",
            "com.lottoland",
            "com.lotto24.android",
            "com.lotto24",
            "com.nla.android",
            "com.playwin.android",

            // ─── CRYPTO / TRADING GAMBLING ────────────────────────────
            "com.bitmex.android",
            "com.binance.dev",
            "com.bybit.android",
            "com.kucoin.android",
        )
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        startMonitoring()
    }

    private fun startMonitoring() {
        serviceScope.launch {
            while (isActive) {
                checkForGamblingApps()
                delay(30_000) // check every 30 seconds
            }
        }
    }

    private suspend fun checkForGamblingApps() {
        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY, now - 60_000, now
        )

        val recentApp = stats
            ?.filter { it.lastTimeUsed > now - 60_000 }
            ?.maxByOrNull { it.lastTimeUsed }
            ?.packageName ?: return

        if (recentApp in GAMBLING_PACKAGES && recentApp != lastDetectedApp) {
            lastDetectedApp = recentApp
            val prefs = UserPreferences(applicationContext)
            val userName = prefs.userName.first().ifEmpty { "Your friend" }
            val partnerTokens = prefs.partnerTokens.first()
            if (partnerTokens.isNotEmpty()) {
                AlertSender.sendGamblingAlert(applicationContext, userName, partnerTokens)
            }
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Protection Active",
            NotificationManager.IMPORTANCE_LOW
        ).apply { description = "NoMoreBets is protecting you in the background" }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification() = NotificationCompat.Builder(this, CHANNEL_ID)
        .setContentTitle("NoMoreBets")
        .setContentText("Protection active")
        .setSmallIcon(android.R.drawable.ic_lock_lock)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .build()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}