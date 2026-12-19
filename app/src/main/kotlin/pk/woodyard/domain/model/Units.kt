package pk.woodyard.domain.model

/**
 * Money is stored as whole paisa so totals such as "20 kg at Rs 450 per munn" are exact.
 * Kotlin analogy: a branded `number` type in TypeScript, but enforced by the compiler and free at runtime.
 */
@JvmInline
value class Money(val paisa: Long) : Comparable<Money> {
    operator fun plus(other: Money): Money = Money(paisa + other.paisa)
    operator fun minus(other: Money): Money = Money(paisa - other.paisa)
    operator fun unaryMinus(): Money = Money(-paisa)
    override fun compareTo(other: Money): Int = paisa.compareTo(other.paisa)

    val isZero: Boolean get() = paisa == 0L
    val isPositive: Boolean get() = paisa > 0L
    val isNegative: Boolean get() = paisa < 0L

    /** Whole rupees, rounded half up for display-independent comparisons. */
    val rupees: Long get() = Math.floorDiv(paisa + HALF_RUPEE, PAISA_PER_RUPEE)

    fun coerceAtLeastZero(): Money = if (paisa < 0L) ZERO else this
    fun min(other: Money): Money = if (paisa <= other.paisa) this else other

    companion object {
        const val PAISA_PER_RUPEE: Long = 100L
        private const val HALF_RUPEE: Long = 50L
        val ZERO: Money = Money(0L)
        fun ofRupees(rupees: Long): Money = Money(rupees * PAISA_PER_RUPEE)
    }
}

/** Weight is stored as whole kilograms. 1 munn = 40 kg. */
@JvmInline
value class Weight(val kg: Long) : Comparable<Weight> {
    operator fun plus(other: Weight): Weight = Weight(kg + other.kg)
    operator fun minus(other: Weight): Weight = Weight(kg - other.kg)
    override fun compareTo(other: Weight): Int = kg.compareTo(other.kg)

    val isZero: Boolean get() = kg == 0L
    val isPositive: Boolean get() = kg > 0L
    val isNegative: Boolean get() = kg < 0L

    /** Whole munn contained in this weight (towards zero). */
    val wholeMunn: Long get() = kg / KG_PER_MUNN

    /** Kilograms left after removing whole munn (towards zero). */
    val remainderKg: Long get() = kg % KG_PER_MUNN

    companion object {
        const val KG_PER_MUNN: Long = 40L
        val ZERO: Weight = Weight(0L)
        fun of(munn: Long, kg: Long): Weight = Weight(munn * KG_PER_MUNN + kg)
    }
}

/** Pricing helpers shared by purchases, collections, deliveries and loading cost. */
object Pricing {
    /** Amount for [weight] at a rate quoted per munn, rounded half up to the nearest paisa. */
    fun amountFor(weight: Weight, ratePerMunn: Money): Money {
        require(weight.kg >= 0L) { "Weight cannot be negative." }
        require(ratePerMunn.paisa >= 0L) { "Rate cannot be negative." }
        val numerator = ratePerMunn.paisa * weight.kg
        return Money((numerator + Weight.KG_PER_MUNN / 2) / Weight.KG_PER_MUNN)
    }

    /** Portion of [total] that belongs to [part] out of [whole]; rounds half up and is zero for an empty whole. */
    fun proportion(total: Money, part: Weight, whole: Weight): Money {
        if (whole.kg <= 0L || part.kg <= 0L) return Money.ZERO
        val numerator = total.paisa * part.kg
        return Money((numerator + whole.kg / 2) / whole.kg)
    }
}
