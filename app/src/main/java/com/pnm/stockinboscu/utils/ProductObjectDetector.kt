package com.pnm.stockinboscu.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.RectF
import android.util.Log
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import org.tensorflow.lite.support.common.ops.NormalizeOp
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp

data class DetectionResult(
    val label: String,
    val confidence: Float,
    val box: RectF? = null
)

class ProductObjectDetector(private val context: Context) {

    private var interpreter: Interpreter? = null
    private var labelsList: List<String> = emptyList()
    private val inputSize = 320

    private val imageProcessor = ImageProcessor.Builder()
        .add(ResizeOp(inputSize, inputSize, ResizeOp.ResizeMethod.BILINEAR))
        .add(NormalizeOp(0f, 255f))
        .build()

    init {
        try {
            val modelBuffer = FileUtil.loadMappedFile(context, "model_produk.tflite")
            val options = Interpreter.Options().apply { setNumThreads(4) }
            interpreter = Interpreter(modelBuffer, options)
            labelsList = FileUtil.loadLabels(context, "labels.txt")
        } catch (e: Exception) {
            Log.e("ProductObjectDetector", "Gagal memuat model TFLite: ${e.message}", e)
        }
    }

    // Alias agar langsung cocok dengan pemanggilan di TambahProdukActivity, TransaksiActivity, dan UpdateStokActivity
    fun detectObject(bitmap: Bitmap, minConfidence: Float = 0.35f): DetectionResult? {
        return detectTopProduct(bitmap, minConfidence)
    }

    fun detectTopProduct(bitmap: Bitmap, minConfidence: Float = 0.35f): DetectionResult? {
        val currentInterpreter = interpreter ?: return null
        if (labelsList.isEmpty()) return null

        return try {
            var tensorImage = TensorImage.fromBitmap(bitmap)
            tensorImage = imageProcessor.process(tensorImage)

            val outputShape = currentInterpreter.getOutputTensor(0).shape()
            val dim1 = outputShape[1]
            val dim2 = outputShape[2]
            val outputBuffer = Array(1) { Array(dim1) { FloatArray(dim2) } }

            currentInterpreter.run(tensorImage.buffer, outputBuffer)

            var bestScore = 0f
            var bestClassIdx = -1
            var bestBox: RectF? = null

            val numClasses = labelsList.size

            if (dim1 == 4 + numClasses) {
                for (boxIdx in 0 until dim2) {
                    val w = outputBuffer[0][2][boxIdx]
                    val h = outputBuffer[0][3][boxIdx]
                    val isBoxValid = (w >= 10f && h >= 10f) || (w in 0.04f..1.0f && h in 0.04f..1.0f)

                    if (isBoxValid) {
                        for (classIdx in 0 until numClasses) {
                            val score = outputBuffer[0][4 + classIdx][boxIdx]
                            if (score > bestScore) {
                                bestScore = score
                                bestClassIdx = classIdx
                                val cx = outputBuffer[0][0][boxIdx]
                                val cy = outputBuffer[0][1][boxIdx]
                                bestBox = RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
                            }
                        }
                    }
                }
            } else if (dim2 == 4 + numClasses) {
                for (boxIdx in 0 until dim1) {
                    val w = outputBuffer[0][boxIdx][2]
                    val h = outputBuffer[0][boxIdx][3]
                    val isBoxValid = (w >= 10f && h >= 10f) || (w in 0.04f..1.0f && h in 0.04f..1.0f)

                    if (isBoxValid) {
                        for (classIdx in 0 until numClasses) {
                            val score = outputBuffer[0][boxIdx][4 + classIdx]
                            if (score > bestScore) {
                                bestScore = score
                                bestClassIdx = classIdx
                                val cx = outputBuffer[0][boxIdx][0]
                                val cy = outputBuffer[0][boxIdx][1]
                                bestBox = RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
                            }
                        }
                    }
                }
            }

            if (bestClassIdx != -1 && bestScore >= minConfidence) {
                DetectionResult(
                    label = formatLabelName(labelsList[bestClassIdx]),
                    confidence = bestScore,
                    box = bestBox
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("ProductObjectDetector", "Error saat inferensi TFLite: ${e.message}", e)
            null
        }
    }

    private fun formatLabelName(raw: String): String {
        return raw.replace("_", " ")
            .replace("-", " ")
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
    }

    fun close() {
        try {
            interpreter?.close()
        } catch (_: Exception) {
        }
    }
}