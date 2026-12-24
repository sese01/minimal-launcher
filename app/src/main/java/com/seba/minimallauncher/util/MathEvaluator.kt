package com.seba.minimallauncher.util

import java.text.DecimalFormat
import java.text.Normalizer

fun String.normalizeSearch(): String {
    val decomposed = Normalizer.normalize(this, Normalizer.Form.NFD)
    return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "").lowercase().trim()
}

object MathEvaluator {
    fun evaluate(raw: String): String? {
        val expr = raw.replace(" ", "").replace("×", "*").replace("x", "*").replace("X", "*").replace("÷", "/")
        if (expr.isEmpty()) return null
        if (!expr.any { it in charArrayOf('+', '-', '*', '/') }) return null
        if (!expr.all { it.isDigit() || it in charArrayOf('+', '-', '*', '/', '.', '(', ')') }) return null

        return runCatching {
            val parser = Parser(expr)
            val result = parser.parseExpression()
            if (parser.pos != expr.length || result.isNaN() || result.isInfinite()) return null
            if (result % 1.0 == 0.0 && kotlin.math.abs(result) < 1e15) {
                DecimalFormat("#,###").format(result.toLong())
            } else {
                DecimalFormat("#,###.####").format(result)
            }
        }.getOrNull()
    }

    private class Parser(private val s: String) {
        var pos = 0

        fun parseExpression(): Double {
            var x = parseTerm()
            while (pos < s.length) {
                when (s[pos]) {
                    '+' -> { pos++; x += parseTerm() }
                    '-' -> { pos++; x -= parseTerm() }
                    else -> break
                }
            }
            return x
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (pos < s.length) {
                when (s[pos]) {
                    '*' -> { pos++; x *= parseFactor() }
                    '/' -> { pos++; x /= parseFactor() }
                    else -> break
                }
            }
            return x
        }

        private fun parseFactor(): Double {
            if (pos < s.length && s[pos] == '+') { pos++; return parseFactor() }
            if (pos < s.length && s[pos] == '-') { pos++; return -parseFactor() }
            if (pos < s.length && s[pos] == '(') {
                pos++
                val x = parseExpression()
                if (pos < s.length && s[pos] == ')') pos++
                return x
            }
            val start = pos
            while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
            if (start == pos) throw IllegalArgumentException("Expected number")
            return s.substring(start, pos).toDouble()
        }
    }
}
