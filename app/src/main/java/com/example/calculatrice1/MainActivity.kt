package com.example.calculatrice1
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import android.util.Log

class MainActivity : AppCompatActivity() {

    private lateinit var tvResultat: TextView
    private lateinit var tvExpression: TextView

    // État de la calculatrice
    private var saisie = "0"                       // nombre en cours de saisie
    private val tokens = mutableListOf<String>()   // expression en attente : ["2", "+", "3", "×"]
    private var ecraser = false                    // true : le prochain chiffre démarre un nouveau nombre
    private var erreur = false                     // true : l'écran affiche "Error"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvResultat = findViewById(R.id.tvResultat)
        tvExpression = findViewById(R.id.tvExpression)

        // Chiffres
        val chiffres = mapOf(
            R.id.btn0 to "0", R.id.btn1 to "1", R.id.btn2 to "2",
            R.id.btn3 to "3", R.id.btn4 to "4", R.id.btn5 to "5",
            R.id.btn6 to "6", R.id.btn7 to "7", R.id.btn8 to "8",
            R.id.btn9 to "9"
        )
        for ((id, chiffre) in chiffres) {
            findViewById<Button>(id).setOnClickListener { onChiffre(chiffre) }
        }

        // Opérateurs
        val operateurs = mapOf(
            R.id.btnAddition to "+", R.id.btnSoustraction to "-",
            R.id.btnMultiplication to "×", R.id.btnDivision to "÷",R.id.btnPuissance to "^"
        )
        for ((id, op) in operateurs) {
            findViewById<Button>(id).setOnClickListener { onOperateur(op) }
        }

        // Autres boutons
        findViewById<Button>(R.id.btnPoint).setOnClickListener { onPoint() }
        findViewById<Button>(R.id.btnEgal).setOnClickListener { onEgal() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { onClear() }
        findViewById<Button>(R.id.btnDel).setOnClickListener { onDel() }
        findViewById<Button>(R.id.btnSigne).setOnClickListener { onSigne() }
        findViewById<Button>(R.id.btnPourcent).setOnClickListener { onPourcent() }
    }

    private fun onChiffre(chiffre: String) {
        if (erreur) onClear()
        if (ecraser || saisie == "0") {
            saisie = chiffre
            ecraser = false
        } else if (saisie.length < 12) {
            saisie += chiffre
        }
        afficher()
    }

    private fun onPoint() {
        if (erreur) onClear()
        if (ecraser) {
            saisie = "0."
            ecraser = false
        } else if (!saisie.contains(".")) {
            saisie += "."
        }
        afficher()
    }

    private fun onOperateur(op: String) {
        if (erreur) return
        if (ecraser && tokens.isNotEmpty()) {
            // Deux opérateurs de suite : le dernier remplace le précédent
            tokens[tokens.size - 1] = op
        } else {
            tokens.add(formater(saisie.toDouble()))
            tokens.add(op)
        }
        ecraser = true
        tvExpression.text = tokens.joinToString(" ")
        afficher()
    }

    private fun onEgal() {
        if (erreur) return
        if (tokens.isEmpty()) return

        val expr = tokens.toMutableList()
        if (ecraser) {
            // Expression qui finit par un opérateur ("5 +") : on l'ignore
            expr.removeAt(expr.size - 1)
        } else {
            expr.add(formater(saisie.toDouble()))
        }
        if (expr.isEmpty()) return

        val resultat = evaluer(expr)
        if (resultat == null) {             // division par zéro
            erreur = true
            tokens.clear()
            tvExpression.text = expr.joinToString(" ")
            afficher()
            return
        }

        tvExpression.text = expr.joinToString(" ") + " ="
        saisie = formater(resultat)
        tokens.clear()
        ecraser = true
        afficher()
    }

    // Évalue avec les priorités : × et ÷ d'abord, puis + et -
    private fun evaluer(expression: List<String>): Double? {
        val expr = expression.toMutableList()   // copie modifiable

        var k = expr.lastIndexOf("^")           // position du dernier ^
        while (k != -1) {                       // -1 = il n'y en a plus
            val puissance = expr[k - 1].toDouble().pow(expr[k + 1].toDouble())
            expr[k - 1] = puissance.toString()  // le résultat remplace la base
            expr.removeAt(k)                    // retire ^
            expr.removeAt(k)                    // retire l'exposant
            k = expr.lastIndexOf("^")
        }
        val nombres = mutableListOf(expr[0].toDouble())
        val ops = mutableListOf<String>()

        // Passe 1 : × et ÷
        var i = 1
        while (i < expr.size) {
            val op = expr[i]
            val n = expr[i + 1].toDouble()
            when (op) {
                "×" -> nombres[nombres.size - 1] = nombres.last() * n
                "÷" -> {
                    if (n == 0.0) {
                        Log.e("CALC", "Division par zero !")
                        Toast.makeText(this, "Erreur : division par zéro impossible", Toast.LENGTH_LONG).show()
                        return null
                    }
                    Log.d("CALC", "dividende=${nombres.last()}, diviseur=$n")
                    nombres[nombres.size - 1] = diviser(nombres.last(), n) ?: return null
                }
                else -> {          // + ou - : on garde pour la passe 2
                    ops.add(op)
                    nombres.add(n)
                }
            }
            i += 2
        }

        // Passe 2 : + et -
        var resultat = nombres[0]
        for (j in ops.indices) {
            resultat = if (ops[j] == "+") resultat + nombres[j + 1] else resultat - nombres[j + 1]
        }
        return resultat
    }

    private fun onClear() {
        saisie = "0"
        tokens.clear()
        ecraser = false
        erreur = false
        tvExpression.text = ""
        afficher()
    }

    private fun onDel() {
        if (erreur) return
        if (ecraser) return
        saisie = saisie.dropLast(1)
        if (saisie.isEmpty() || saisie == "-") saisie = "0"
        afficher()
    }

    private fun onSigne() {
        if (erreur) return
        if (saisie == "0") return
        saisie = if (saisie.startsWith("-")) saisie.substring(1) else "-$saisie"
        afficher()
    }

    private fun onPourcent() {
        if (erreur) return
        saisie = formater(saisie.toDouble() / 100)
        ecraser = true
        afficher()
    }

    // 15.0 -> "15" ; 2.50 -> "2.5" ; 0.1+0.2 -> "0.3"
    private fun formater(v: Double): String {
        if (abs(v) >= 1e15) return v.toString()
        if (v == floor(v)) return v.toLong().toString()
        return String.format(Locale.US, "%.10f", v).trimEnd('0').trimEnd('.')
    }

    private fun afficher() {
        tvResultat.text = if (erreur) "Error" else saisie
    }
}