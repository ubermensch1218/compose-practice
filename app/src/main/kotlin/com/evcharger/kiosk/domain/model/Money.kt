package com.evcharger.kiosk.domain.model

@JvmInline
value class Money(val value: Long) : Comparable<Money> {

    operator fun plus(other: Money): Money = Money(value + other.value)
    operator fun minus(other: Money): Money = Money(value - other.value)
    operator fun times(multiplier: Double): Money = Money((value * multiplier).toLong())
    operator fun times(multiplier: Int): Money = Money(value * multiplier)
    operator fun div(divisor: Int): Money = Money(value / divisor)

    override fun compareTo(other: Money): Int = value.compareTo(other.value)

    fun format(): String = "₩${String.format("%,d", value)}"

    companion object {
        val ZERO = Money(0)
        fun of(won: Long): Money = Money(won)
        fun of(won: Int): Money = Money(won.toLong())
    }
}
