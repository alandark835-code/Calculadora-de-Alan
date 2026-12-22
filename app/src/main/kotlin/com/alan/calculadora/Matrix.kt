package com.alan.calculadora

class Matrix(val rows: Int, val cols: Int, val values: List<Double>) {
    init {
        require(rows > 0 && cols > 0) { "Dimensiones no válidas" }
        require(values.size == rows * cols) { "Cantidad de valores no válida" }
    }

    operator fun get(row: Int, col: Int): Double {
        return values[row * cols + col]
    }

    fun add(other: Matrix): Matrix {
        require(rows == other.rows && cols == other.cols) { "Dimensiones diferentes" }
        val result = ArrayList<Double>(values.size)
        for (i in values.indices) {
            result.add(values[i] + other.values[i])
        }
        return Matrix(rows, cols, result)
    }

    fun multiply(other: Matrix): Matrix {
        require(cols == other.rows) { "Dimensiones incompatibles" }
        val result = ArrayList<Double>(rows * other.cols)
        for (i in 0 until rows) {
            for (j in 0 until other.cols) {
                var sum = 0.0
                for (k in 0 until cols) {
                    sum += get(i, k) * other.get(k, j)
                }
                result.add(sum)
            }
        }
        return Matrix(rows, other.cols, result)
    }

    fun determinant(): Double {
        require(rows == cols) { "El determinante requiere una matriz cuadrada" }
        if (rows == 1) {
            return get(0, 0)
        }
        if (rows == 2) {
            return get(0, 0) * get(1, 1) - get(0, 1) * get(1, 0)
        }
        var result = 0.0
        for (col in 0 until cols) {
            val sign = if (col % 2 == 0) 1.0 else -1.0
            result += get(0, col) * minor(0, col).determinant() * sign
        }
        return result
    }

    fun inverse(): Matrix {
        require(rows == cols) { "La inversa requiere una matriz cuadrada" }
        val n = rows
        val width = 2 * n
        val augmented = ArrayList<Double>(n * width)
        for (i in 0 until n) {
            for (j in 0 until n) {
                augmented.add(get(i, j))
            }
            for (j in 0 until n) {
                augmented.add(if (i == j) 1.0 else 0.0)
            }
        }
        for (col in 0 until n) {
            var pivot = col
            for (row in (col + 1) until n) {
                if (Math.abs(augmented[row * width + col]) > Math.abs(augmented[pivot * width + col])) {
                    pivot = row
                }
            }
            if (Math.abs(augmented[pivot * width + col]) < 0.000000000001) {
                throw IllegalArgumentException("Matriz singular")
            }
            if (pivot != col) {
                for (j in 0 until width) {
                    val temp = augmented[col * width + j]
                    augmented[col * width + j] = augmented[pivot * width + j]
                    augmented[pivot * width + j] = temp
                }
            }
            val pivotValue = augmented[col * width + col]
            for (j in 0 until width) {
                augmented[col * width + j] = augmented[col * width + j] / pivotValue
            }
            for (row in 0 until n) {
                if (row == col) {
                    continue
                }
                val factor = augmented[row * width + col]
                for (j in 0 until width) {
                    augmented[row * width + j] = augmented[row * width + j] - factor * augmented[col * width + j]
                }
            }
        }
        val result = ArrayList<Double>(n * n)
        for (i in 0 until n) {
            for (j in 0 until n) {
                result.add(augmented[i * width + n + j])
            }
        }
        return Matrix(n, n, result)
    }

    fun transpose(): Matrix {
        val result = ArrayList<Double>(rows * cols)
        for (j in 0 until cols) {
            for (i in 0 until rows) {
                result.add(get(i, j))
            }
        }
        return Matrix(cols, rows, result)
    }

    fun trace(): Double {
        require(rows == cols) { "La traza requiere una matriz cuadrada" }
        var result = 0.0
        for (i in 0 until rows) {
            result += get(i, i)
        }
        return result
    }

    fun eigenvalues2x2(): Pair<Double, Double> {
        require(rows == 2 && cols == 2) { "Los autovalores 2x2 requieren una matriz 2x2" }
        val a = get(0, 0)
        val b = get(0, 1)
        val c = get(1, 0)
        val d = get(1, 1)
        val matrixTrace = a + d
        val determinant = a * d - b * c
        val discriminant = matrixTrace * matrixTrace - 4.0 * determinant
        if (discriminant < 0.0) {
            throw IllegalArgumentException("Los autovalores son complejos")
        }
        val root = Math.sqrt(discriminant)
        return (matrixTrace - root) / 2.0 to (matrixTrace + root) / 2.0
    }

    override fun toString(): String {
        val builder = StringBuilder()
        for (i in 0 until rows) {
            if (i > 0) {
                builder.append("\n")
            }
            for (j in 0 until cols) {
                if (j > 0) {
                    builder.append(" ")
                }
                builder.append(FinancialCalculator.format(get(i, j)))
            }
        }
        return builder.toString()
    }

    private fun minor(row: Int, col: Int): Matrix {
        val result = ArrayList<Double>((rows - 1) * (cols - 1))
        for (i in 0 until rows) {
            if (i == row) {
                continue
            }
            for (j in 0 until cols) {
                if (j == col) {
                    continue
                }
                result.add(get(i, j))
            }
        }
        return Matrix(rows - 1, cols - 1, result)
    }

    companion object {
        fun parse(text: String): Matrix {
            val rowTexts = text.split(";")
            val rows = rowTexts.size
            val cols = rowTexts[0].split(",").size
            val values = ArrayList<Double>()
            for (rowText in rowTexts) {
                val columns = rowText.split(",")
                if (columns.size != cols) {
                    throw IllegalArgumentException("Matriz no rectangular")
                }
                for (column in columns) {
                    values.add(column.trim().toDouble())
                }
            }
            return Matrix(rows, cols, values)
        }
    }
}
