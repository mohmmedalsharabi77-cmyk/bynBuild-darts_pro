package com.example.scoring

data class CheckoutTarget(
    val label: String,
    val sector: Int,
    val ring: HitRing,
    val points: Int
)

object CheckoutCalculator {

    private val allScoringTargets: List<CheckoutTarget> by lazy {
        val list = mutableListOf<CheckoutTarget>()
        // Prefer 20, 19, 18, Bull, etc. for realistic pro routing
        val preferredOrder = listOf(20, 19, 18, 17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1)
        for (s in preferredOrder) {
            list.add(CheckoutTarget("T$s", s, HitRing.TRIPLE, s * 3))
        }
        list.add(CheckoutTarget("BULL", 0, HitRing.INNER_BULL, 50))
        list.add(CheckoutTarget("25", 0, HitRing.OUTER_BULL, 25))
        for (s in preferredOrder) {
            list.add(CheckoutTarget("D$s", s, HitRing.DOUBLE, s * 2))
        }
        for (s in preferredOrder) {
            list.add(CheckoutTarget("$s", s, HitRing.OUTER_SINGLE, s))
        }
        list
    }

    private val doubleOutFinishes: List<CheckoutTarget> by lazy {
        val preferredDoubles = listOf(20, 16, 18, 12, 10, 8, 14, 6, 4, 2, 19, 17, 15, 13, 11, 9, 7, 5, 3, 1)
        buildList {
            for (s in preferredDoubles) {
                add(CheckoutTarget("D$s", s, HitRing.DOUBLE, s * 2))
            }
            add(CheckoutTarget("BULL", 0, HitRing.INNER_BULL, 50))
        }
    }

    // Iconic tournament checkouts for authentic pro suggestions
    private val preferredThreeDartCheckouts = mapOf(
        170 to listOf("T20", "T20", "BULL"),
        167 to listOf("T20", "T19", "BULL"),
        164 to listOf("T20", "T18", "BULL"),
        161 to listOf("T20", "T17", "BULL"),
        160 to listOf("T20", "T20", "D20"),
        158 to listOf("T20", "T20", "D19"),
        157 to listOf("T20", "T19", "D20"),
        156 to listOf("T20", "T20", "D18"),
        155 to listOf("T20", "T19", "D19"),
        154 to listOf("T20", "T18", "D20"),
        153 to listOf("T20", "T19", "D18"),
        152 to listOf("T20", "T20", "D16"),
        141 to listOf("T20", "T19", "D12"),
        132 to listOf("BULL", "BULL", "D16"),
        121 to listOf("T20", "T11", "D14"),
        120 to listOf("T20", "20", "D20"),
        110 to listOf("T20", "18", "D16"),
        100 to listOf("T20", "D20")
    )

    fun suggestCheckout(remainingScore: Int, dartsInHand: Int): List<CheckoutTarget> {
        if (remainingScore !in 2..170 || dartsInHand <= 0) return emptyList()

        // 1-dart finish
        doubleOutFinishes.firstOrNull { it.points == remainingScore }?.let {
            return listOf(it)
        }
        if (dartsInHand == 1) return emptyList()

        // Preferred signature checkouts if dartsInHand >= needed
        preferredThreeDartCheckouts[remainingScore]?.let { labels ->
            if (labels.size <= dartsInHand) {
                val mapped = labels.mapNotNull { lbl -> findTargetByLabel(lbl) }
                if (mapped.size == labels.size) return mapped
            }
        }

        // 2-dart finish
        for (first in allScoringTargets) {
            val rem = remainingScore - first.points
            if (rem < 2) continue
            val finish = doubleOutFinishes.firstOrNull { it.points == rem }
            if (finish != null) {
                return listOf(first, finish)
            }
        }
        if (dartsInHand == 2) return emptyList()

        // 3-dart finish
        for (first in allScoringTargets) {
            val rem1 = remainingScore - first.points
            if (rem1 < 4) continue
            for (second in allScoringTargets) {
                val rem2 = rem1 - second.points
                if (rem2 < 2) continue
                val finish = doubleOutFinishes.firstOrNull { it.points == rem2 }
                if (finish != null) {
                    return listOf(first, second, finish)
                }
            }
        }
        return emptyList()
    }

    fun findTargetByLabel(label: String): CheckoutTarget? {
        return allScoringTargets.firstOrNull { it.label == label }
    }
}
