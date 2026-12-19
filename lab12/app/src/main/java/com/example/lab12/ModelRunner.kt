package com.example.lab12

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import org.pytorch.executorch.EValue
import org.pytorch.executorch.Module
import org.pytorch.executorch.Tensor
import java.io.File
import java.security.MessageDigest
import kotlin.math.abs

class ModelRunner(private val context: Context) {
    private fun asset(name: String) =
        context.assets.open(name).bufferedReader().use { it.readText() }
    private val contract = JSONObject(asset("contract.json"))
    val labels = listOf("Pattern A", "Pattern B", "Pattern C")
    private val module: Module

    init {
        require(contract.getString("executorch_version") == "1.6.0")
        val saved = contract.getJSONObject("output").getJSONArray("labels")
        require(saved.length() == labels.size)
        labels.forEachIndexed { i, label ->
            require(saved.getString(i) == label)
        }
        val bytes = context.assets.open("model.pte").use { it.readBytes() }
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        val hash = digest.joinToString("") { "%02x".format(it.toInt() and 255) }
        require(hash == contract.getString("model_sha256")) {
            "Model and contract hash mismatch"
        }
        val file = File(context.filesDir, "model-$hash.pte")
        file.writeBytes(bytes)
        module = Module.load(file.absolutePath)
    }

    fun predict(values: FloatArray): FloatArray {
        require(values.size == 2 && values.all { it.isFinite() }) {
            "Enter two finite numeric features"
        }
        val tensor = Tensor.fromBlob(values, longArrayOf(1, 2))
        val outputs = module.forward(EValue.from(tensor))
        require(outputs.size == 1) { "Expected one output" }
        val output = outputs[0].toTensor()
        require(output.shape().contentEquals(longArrayOf(1, 3)))
        val scores = output.dataAsFloatArray.copyOf()
        require(scores.size == 3 && scores.all { it.isFinite() })
        return scores
    }

    fun verify(): String {
        val vectors = JSONArray(asset("golden_vectors.json"))
        require(vectors.length() == 15) { "Expected 15 Lab 11 probes" }
        var maxError = 0.0
        for (i in 0 until vectors.length()) {
            val row = vectors.getJSONObject(i)
            val input = row.getJSONArray("input")
            require(input.length() == 1)
            val x = input.getJSONArray(0)
            require(x.length() == 2)
            val actual = predict(FloatArray(2) { x.getDouble(it).toFloat() })
            val expected = row.getJSONArray("logits").getJSONArray(0)
            require(expected.length() == 3)
            for (j in 0..2) {
                val reference = expected.getDouble(j)
                require(reference.isFinite())
                val error = abs(actual[j].toDouble() - reference)
                maxError = maxOf(maxError, error)
                check(error <= 1e-5 + 1e-4 * abs(reference)) {
                    "Parity failed: probe $i, logit $j, error $error"
                }
            }
            val index = actual.indices.maxByOrNull { actual[it] }!!
            check(index == row.getInt("class_index"))
            check(labels[index] == row.getString("label"))
        }
        return "15/15 probes passed; max error = $maxError"
    }
    fun benchmark(): String {
        val input = floatArrayOf(1.2f, 0.8f)
        repeat(10) { predict(input) }
        val times = DoubleArray(100) {
            val start = System.nanoTime()
            predict(input)
            (System.nanoTime() - start) / 1_000_000.0
        }.sorted()
        val median = (times[49] + times[50]) / 2.0
        val p95 = times[94] // nearest-rank 95th percentile
        return "Warm median = $median ms; p95 = $p95 ms"
    }

    fun close() {
        module.destroy()
    }
}
