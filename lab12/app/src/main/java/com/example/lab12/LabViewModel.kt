package com.example.lab12

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executors

data class ScreenState(
    val ready: Boolean = false,
    val busy: Boolean = true,
    val message: String = "Loading and verifying model..."
)

class LabViewModel(app: Application) : AndroidViewModel(app) {
    private val worker = Executors.newSingleThreadExecutor()
    private val mutable = MutableStateFlow(ScreenState())
    val state = mutable.asStateFlow()
    private var runner: ModelRunner? = null

    init {
        worker.execute {
            try {
                val start = System.nanoTime()
                val loaded = ModelRunner(app.applicationContext)
                runner = loaded
                val result = loaded.verify()
                val ms = (System.nanoTime() - start) / 1_000_000.0
                mutable.value = ScreenState(true, false,
                    "$result; load + verification = $ms ms")
            } catch (e: Exception) {
                mutable.value = ScreenState(false, false,
                    "Setup failed: ${e.message}")
            } catch (e: LinkageError) {
                mutable.value = ScreenState(false, false,
                    "Native runtime unavailable: check ABI and AAR")
            }
        }
    }

    fun predict(first: String, second: String) {
        val a = first.trim().toFloatOrNull()
        val b = second.trim().toFloatOrNull()
        if (!state.value.ready || state.value.busy) return
        if (a == null || b == null || !a.isFinite() || !b.isFinite()) {
            mutable.value = ScreenState(true, false,
                "Enter two finite numbers, using a decimal point.")
            return
        }
        submit {
            val scores = it.predict(floatArrayOf(a, b))
            val index = scores.indices.maxByOrNull { j -> scores[j] }!!
            "${it.labels[index]} | logits: ${scores.joinToString()}"
        }
    }

    fun benchmark() = submit { it.benchmark() }

    private fun submit(action: (ModelRunner) -> String) {
        if (!state.value.ready || state.value.busy) return
        mutable.value = ScreenState(true, true, "Working...")
        worker.execute {
            try {
                mutable.value = ScreenState(true, false, action(runner!!))
            } catch (e: Exception) {
                mutable.value = ScreenState(false, false,
                    "Inference failed: ${e.message}. Relaunch after fixing.")
            } catch (e: LinkageError) {
                mutable.value = ScreenState(false, false,
                    "Native runtime error: check runtime and ABI.")
            }
        }
    }

    override fun onCleared() {
        worker.execute { runner?.close(); runner = null }
        worker.shutdown()
        super.onCleared()
    }
}
