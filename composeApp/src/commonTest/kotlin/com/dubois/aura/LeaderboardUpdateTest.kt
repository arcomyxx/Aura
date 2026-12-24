package com.dubois.aura

import com.dubois.aura.model.RankedUser
import com.dubois.aura.model.UserProfile
import com.dubois.aura.model.withUpdatedProfile
import kotlin.test.Test
import kotlin.test.assertEquals

/** Mise à jour du classement quand mon score change en temps réel. */
class LeaderboardUpdateTest {

    private val me = RankedUser(UserProfile(uid = "me", auraScore = 100), rank = 1, isMe = true)
    private val friend = RankedUser(UserProfile(uid = "ami", auraScore = 90), rank = 2, isMe = false)

    @Test
    fun negativeReportLowersMyScoreAndRank() {
        val updated = listOf(me, friend).withUpdatedProfile(me.profile.copy(auraScore = 80))

        assertEquals(listOf("ami", "me"), updated.map { it.profile.uid })
        assertEquals(listOf(1, 2), updated.map { it.rank })
        assertEquals(80, updated.single { it.isMe }.profile.auraScore)
    }

    @Test
    fun premiumWinsTies() {
        val premium = friend.profile.copy(auraScore = 100, isPremium = true)

        val updated = listOf(me, friend).withUpdatedProfile(premium)

        assertEquals(listOf("ami", "me"), updated.map { it.profile.uid })
    }

    @Test
    fun unknownProfileIsIgnored() {
        val ranking = listOf(me, friend)

        assertEquals(ranking, ranking.withUpdatedProfile(UserProfile(uid = "autre", auraScore = 500)))
    }
}
