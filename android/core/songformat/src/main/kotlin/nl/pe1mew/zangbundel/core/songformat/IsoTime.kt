// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.songformat

/**
 * A date-time with offset, read as `java.time.OffsetDateTime.parse` reads it (ISO_OFFSET_DATE_TIME, strict):
 * `yyyy-MM-ddTHH:mm[:ss[.fraction]]` and `Z` or `±HH[:mm[:ss]]`. Ordered by instant, then by local time, as
 * `OffsetDateTime.compareTo`. Written out because common Kotlin has no such parser and the release index is
 * ordered by it (song-format 12.6); `DifferentialTest` holds it against Java's.
 */
internal class IsoTime private constructor(private val epochSecond: Long, private val nano: Int, private val localSecond: Long) : Comparable<IsoTime> {
    override fun compareTo(other: IsoTime): Int =
        compareValuesBy(this, other, { it.epochSecond }, { it.nano }, { it.localSecond })

    companion object {
        fun parse(s: String): IsoTime? {
            var i = 0
            fun digits(min: Int, max: Int): Long? {
                val start = i
                while (i < s.length && i - start < max && s[i] in '0'..'9') i++
                return if (i - start < min) null else if (i == start) 0 else s.substring(start, i).toLong()
            }
            fun lit(c: Char): Boolean = if (i < s.length && s[i].equals(c, ignoreCase = true)) { i++; true } else false

            // Year: four digits, or a sign and four to nine ('+' only with more than four).
            var sign = 1
            var signed: Char? = null
            if (i < s.length && (s[i] == '+' || s[i] == '-')) { signed = s[i]; if (s[i] == '-') sign = -1; i++ }
            val yStart = i
            val yearAbs = digits(4, if (signed == null) 4 else 9) ?: return null
            if (signed == '+' && i - yStart == 4) return null
            if (signed == '-' && yearAbs == 0L) return null
            val year = sign * yearAbs
            if (!lit('-')) return null
            val month = digits(2, 2)?.toInt() ?: return null
            if (!lit('-')) return null
            val day = digits(2, 2)?.toInt() ?: return null
            if (!lit('T')) return null
            val hour = digits(2, 2)?.toInt() ?: return null
            if (!lit(':')) return null
            val minute = digits(2, 2)?.toInt() ?: return null
            var second = 0
            var nano = 0
            if (lit(':')) {
                second = digits(2, 2)?.toInt() ?: return null
                if (i < s.length && s[i] == '.') {
                    i++
                    val fStart = i
                    val f = digits(0, 9) ?: return null
                    val n = i - fStart
                    var v = f
                    repeat(9 - n) { v *= 10 }
                    nano = v.toInt()
                }
            }
            if (month !in 1..12 || day < 1 || day > daysIn(year, month) || hour > 23 || minute > 59 || second > 59) return null
            val offset: Int
            if (lit('Z')) {
                offset = 0
            } else {
                val neg = when { i < s.length && s[i] == '+' -> false; i < s.length && s[i] == '-' -> true; else -> return null }
                i++
                val oh = digits(2, 2)?.toInt() ?: return null
                var om = 0
                var os = 0
                if (lit(':')) {
                    om = digits(2, 2)?.toInt() ?: return null
                    if (lit(':')) os = digits(2, 2)?.toInt() ?: return null
                }
                if (oh > 18 || om > 59 || os > 59 || (oh == 18 && (om > 0 || os > 0))) return null
                offset = (oh * 3600 + om * 60 + os) * if (neg) -1 else 1
            }
            if (i != s.length) return null
            val local = epochDay(year, month, day) * 86400 + hour * 3600 + minute * 60 + second
            return IsoTime(local - offset, nano, local)
        }

        private fun leap(y: Long) = (y % 4 == 0L && y % 100 != 0L) || y % 400 == 0L
        private fun daysIn(y: Long, m: Int) = when (m) { 2 -> if (leap(y)) 29 else 28; 4, 6, 9, 11 -> 30; else -> 31 }

        /** Days since 1970-01-01 in the proleptic Gregorian calendar. */
        private fun epochDay(year: Long, month: Int, day: Int): Long {
            val y = if (month <= 2) year - 1 else year
            val era = (if (y >= 0) y else y - 399) / 400
            val yoe = y - era * 400
            val mp = (month + 9) % 12
            val doy = (153 * mp + 2) / 5 + day - 1
            val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
            return era * 146097 + doe - 719468
        }
    }
}
