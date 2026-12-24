package com.dubois.aura.model

/**
 * Utilisateur enrichi de sa position au classement global. Modèle d'affichage
 * calculé côté ViewModel, utilisé par les onglets Amis et Classement.
 */
data class RankedUser(
    val profile: UserProfile,
    val rank: Int,
    val isMe: Boolean,
) {
    val tier: AuraTier get() = AuraTier.forScore(profile.auraScore)
}

/** Ordre du classement : score décroissant, puis Premium d'abord à égalité. */
val LEADERBOARD_ORDER: Comparator<UserProfile> =
    compareByDescending<UserProfile> { it.auraScore }.thenByDescending { it.isPremium }

/** Remplace le profil de même uid par [updated], puis recalcule l'ordre et les rangs. */
fun List<RankedUser>.withUpdatedProfile(updated: UserProfile): List<RankedUser> =
    map { if (it.profile.uid == updated.uid) it.copy(profile = updated) else it }
        .sortedWith(compareBy(LEADERBOARD_ORDER) { it.profile })
        .mapIndexed { index, user -> user.copy(rank = index + 1) }
