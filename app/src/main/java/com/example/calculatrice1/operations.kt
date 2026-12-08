package com.example.calculatrice1

fun diviser(a: Double, b: Double): Double? {
    if (b == 0.0) return null   // division impossible
    return a / b
}