package com.example.myapp014achristmasapp

data class HandballChallenge(
    val titleResId: Int,
    val descriptionResId: Int,
    val iconResId: Int
)

object ChallengeRepository {
    val challenges = listOf(
        HandballChallenge(
            titleResId = R.string.ch_1_title,
            descriptionResId = R.string.ch_1_desc,
            iconResId = R.drawable.ic_ball
        ),
        HandballChallenge(
            titleResId = R.string.ch_2_title,
            descriptionResId = R.string.ch_2_desc,
            iconResId = R.drawable.ic_star
        ),
        HandballChallenge(
            titleResId = R.string.ch_3_title,
            descriptionResId = R.string.ch_3_desc,
            iconResId = R.drawable.ic_gift
        ),
        HandballChallenge(
            titleResId = R.string.ch_4_title,
            descriptionResId = R.string.ch_4_desc,
            iconResId = R.drawable.ic_tree
        ),
        HandballChallenge(
            titleResId = R.string.ch_5_title,
            descriptionResId = R.string.ch_5_desc,
            iconResId = R.drawable.ic_ball
        )
    )
}