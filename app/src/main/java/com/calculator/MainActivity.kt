package com.calculator

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.TextView
import com.calculator.databinding.ActivityMainBinding
import kotlinx.coroutines.sync.Mutex
import net.objecthunter.exp4j.ExpressionBuilder
import java.net.MalformedURLException

class MainActivity : AppCompatActivity() {

    private val binding: ActivityMainBinding by lazy{
        ActivityMainBinding.inflate(layoutInflater)
    }

    private var expression: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        val buttons = listOf(
            binding.btn0, binding.btn1, binding.btn2, binding.btn3, binding.btn4,
            binding.btn5, binding.btn6, binding.btn7, binding.btn8, binding.btn9,
            binding.btnAdd, binding.btnSub, binding.btnMul, binding.btnDiv, binding.btnDot
        )

        val outputText : TextView = findViewById<TextView>(R.id.Output);

        buttons.forEach { button ->
            button.setOnClickListener {
                expression += button.text
                outputText.text = expression
            }
        }

        binding.btnClear.setOnClickListener {
            expression = ""
            outputText.text = "0"
        }

        binding.btnEqual.setOnClickListener {
            try {
                //val result = getResult(expression)
                val result = ExpressionBuilder(expression).build().evaluate()
                outputText.text = result.toString()
                expression = outputText.text.toString()
            } catch (e: Exception) {
                outputText.text = "Ошибка"
                expression = ""
            }
        }

    }

    private fun getResult(expression: String):String{
        val tokenizedExpression = tokenize(expression)
        return evaluateExpression(tokenizedExpression)
    }

    private fun tokenize (expression: String) : MutableList<String>{
        var copyExpression = expression.replace("\\s+".toRegex(), "")
        val operators : String = "+-/*"
        val tokenizedExpression : MutableList<String> = mutableListOf()

        for (i in copyExpression){
            if (i in operators){
                val index = copyExpression.indexOf(i)
                val token = copyExpression.substring(0,index)
                copyExpression = copyExpression.removeRange(0,index)
                tokenizedExpression.add(token)
                tokenizedExpression.add(i.toString())
                copyExpression = copyExpression.removeRange(0,1)
            }
            else{
                continue
            }

        }

        tokenizedExpression.add(copyExpression)

        return  tokenizedExpression

    }

    private fun evaluateExpression(tokenizedExpression : MutableList<String>): String{
        if (tokenizedExpression.isEmpty()){
            throw IllegalArgumentException("Empty Expression")
        }

        var i = 0
        while (i < tokenizedExpression.size){
            when(tokenizedExpression[i]){
                "*" -> {
                    val left = tokenizedExpression[i-1].toDouble()
                    val right = tokenizedExpression[i+1].toDouble()
                    tokenizedExpression[i-1] = (left * right).toString()
                    tokenizedExpression.removeAt(i)
                    tokenizedExpression.removeAt(i)
                }
                "/"->{
                    val left = tokenizedExpression[i-1].toDouble()
                    val right = tokenizedExpression[i+1].toDouble()
                    if (right == 0.0)throw IllegalArgumentException("Плохиш делит на 0")
                    tokenizedExpression[i-1] = (left / right).toString()
                    tokenizedExpression.removeAt(i)
                    tokenizedExpression.removeAt(i)
                }
                else -> i++
            }
        }

        i = 0
        while (i < tokenizedExpression.size){
            when(tokenizedExpression[i]){
                "+"->{
                    val left = tokenizedExpression[i-1].toDouble()
                    val right = tokenizedExpression[i+1].toDouble()
                    tokenizedExpression[i-1] = (left + right).toString()
                    tokenizedExpression.removeAt(i)
                    tokenizedExpression.removeAt(i)
                }

                "-"->{
                    val left = tokenizedExpression[i-1].toDouble()
                    val right = tokenizedExpression[i+1].toDouble()
                    tokenizedExpression[i-1] = (left - right).toString()
                    tokenizedExpression.removeAt(i)
                    tokenizedExpression.removeAt(i)
                }
                else -> i++
            }
        }

        return tokenizedExpression[0]

    }
}