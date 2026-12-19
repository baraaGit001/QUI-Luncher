package dev.aether.launcher.core.search

import kotlin.math.pow

object CalculatorEngine {
    fun evaluate(expression: String): Double? {
        val cleaned = expression.replace(" ", "").replace("×", "*").replace("÷", "/")
        if (cleaned.length < 2 || cleaned.none { it in "+-*/^" }) return null
        return runCatching {
            val parser = Parser(cleaned)
            val result = parser.parseExpression()
            if (parser.isAtEnd() && result.isFinite()) result else null
        }.getOrNull()
    }

    private class Parser(private val input: String) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= input.length

        fun parseExpression(): Double {
            var value = parseTerm()
            while (!isAtEnd()) {
                when (input[pos]) {
                    '+' -> { pos++; value += parseTerm() }
                    '-' -> { pos++; value -= parseTerm() }
                    else -> break
                }
            }
            return value
        }

        private fun parseTerm(): Double {
            var value = parsePower()
            while (!isAtEnd()) {
                when (input[pos]) {
                    '*' -> { pos++; value *= parsePower() }
                    '/' -> { pos++; value /= parsePower() }
                    else -> break
                }
            }
            return value
        }

        private fun parsePower(): Double {
            var value = parseFactor()
            if (!isAtEnd() && input[pos] == '^') {
                pos++
                value = value.pow(parsePower())
            }
            return value
        }

        private fun parseFactor(): Double {
            if (!isAtEnd() && input[pos] == '-') {
                pos++
                return -parseFactor()
            }
            if (!isAtEnd() && input[pos] == '(') {
                pos++
                val value = parseExpression()
                if (!isAtEnd() && input[pos] == ')') pos++ else error("Unclosed paren")
                return value
            }
            val start = pos
            while (!isAtEnd() && (input[pos].isDigit() || input[pos] == '.')) pos++
            if (start == pos) error("Expected number")
            return input.substring(start, pos).toDouble()
        }
    }
}