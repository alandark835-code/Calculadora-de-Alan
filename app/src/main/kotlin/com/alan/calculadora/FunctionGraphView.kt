package com.alan.calculadora

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.View

class FunctionGraphView(context: Context) : View(context) {
    private var expression = "x^2"
    private var variable = "x"
    private var variables: Map<String, Double> = emptyMap()
    private var functions: Map<String, UserFunction> = emptyMap()

    fun setExpression(
        expression: String,
        variable: String,
        variables: Map<String, Double>,
        functions: Map<String, UserFunction>
    ) {
        this.expression = expression
        this.variable = variable
        this.variables = HashMap<String, Double>(variables)
        this.functions = HashMap<String, UserFunction>(functions)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = Color.rgb(0, 105, 109)
        paint.strokeWidth = 3f
        paint.style = Paint.Style.STROKE
        val path = Path()
        val viewWidth = width.toFloat()
        val viewHeight = height.toFloat()
        val xMin = -10.0
        val xMax = 10.0
        val yMin = -10.0
        val yMax = 10.0
        var started = false
        for (i in 0..500) {
            val x = xMin + (xMax - xMin) * i / 500.0
            val localVariables = HashMap<String, Double>(variables)
            localVariables[variable] = x
            try {
                val y = ExpressionParser(expression, localVariables, functions).parse()
                if (y < yMin || y > yMax) {
                    started = false
                    continue
                }
                val px = ((x - xMin) / (xMax - xMin) * viewWidth).toFloat()
                val py = (viewHeight - (y - yMin) / (yMax - yMin) * viewHeight).toFloat()
                if (!started) {
                    path.moveTo(px, py)
                    started = true
                } else {
                    path.lineTo(px, py)
                }
            } catch (_: Exception) {
                started = false
            }
        }
        canvas.drawPath(path, paint)
    }
}
