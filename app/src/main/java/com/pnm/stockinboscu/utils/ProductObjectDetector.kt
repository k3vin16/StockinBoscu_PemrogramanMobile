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
            val options = Interpreter.Options().apply {
                setNumThreads(4)
                setUseXNNPACK(true) // Mempercepat komputasi & akurasi floating point TFLite di Android
            }
            interpreter = Interpreter(modelBuffer, options)
            labelsList = FileUtil.loadLabels(context, "labels.txt")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            Log.d("ProductObjectDetector", "Model custom dimuat (${labelsList.size} kelas): $labelsList")
        } catch (e: Exception) {
            Log.e("ProductObjectDetector", "Gagal memuat model TFLite: ${e.message}", e)
        }
    }

    fun detectObject(bitmap: Bitmap, minConfidence: Float = 0.35f): DetectionResult? {
        return detectTopProduct(bitmap, minConfidence)
    }

    fun detectTopProduct(bitmap: Bitmap, minConfidence: Float = 0.35f): DetectionResult? {
        val currentInterpreter = interpreter ?: return null
        if (labelsList.isEmpty()) return null

        // Gunakan nilai threshold dinamis dari pemanggil (35%)
        val effectiveThreshold = minConfidence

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
                // Format: [1, 7, 2100] (4 bbox + 3 classes)
                for (boxIdx in 0 until dim2) {
                    var maxClassScore = 0f
                    var maxClassIndex = -1

                    for (classIdx in 0 until numClasses) {
                        val score = outputBuffer[0][4 + classIdx][boxIdx]
                        if (score > maxClassScore) {
                            maxClassScore = score
                            maxClassIndex = classIdx
                        }
                    }

                    if (maxClassScore > bestScore) {
                        bestScore = maxClassScore
                        bestClassIdx = maxClassIndex
                        val cx = outputBuffer[0][0][boxIdx]
                        val cy = outputBuffer[0][1][boxIdx]
                        val w = outputBuffer[0][2][boxIdx]
                        val h = outputBuffer[0][3][boxIdx]
                        bestBox = RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
                    }
                }
            } else if (dim2 == 4 + numClasses) {
                // Format: [1, 2100, 7] (4 bbox + 3 classes)
                for (boxIdx in 0 until dim1) {
                    var maxClassScore = 0f
                    var maxClassIndex = -1

                    for (classIdx in 0 until numClasses) {
                        val score = outputBuffer[0][boxIdx][4 + classIdx]
                        if (score > maxClassScore) {
                            maxClassScore = score
                            maxClassIndex = classIdx
                        }
                    }

                    if (maxClassScore > bestScore) {
                        bestScore = maxClassScore
                        bestClassIdx = maxClassIndex
                        val cx = outputBuffer[0][boxIdx][0]
                        val cy = outputBuffer[0][boxIdx][1]
                        val w = outputBuffer[0][boxIdx][2]
                        val h = outputBuffer[0][boxIdx][3]
                        bestBox = RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
                    }
                }
            } else if (dim2 > numClasses) {
                // Format TFLite Default: [1, 2100, x] dimana classIdx ada di akhir (misal format SSD/MobileNet)
                for (boxIdx in 0 until dim1) {
                    var maxClassScore = 0f
                    var maxClassIndex = -1

                    for (classIdx in 0 until numClasses) {
                        val score = outputBuffer[0][boxIdx][4 + classIdx]
                        if (score > maxClassScore) {
                            maxClassScore = score
                            maxClassIndex = classIdx
                        }
                    }

                    if (maxClassScore > bestScore) {
                        bestScore = maxClassScore
                        bestClassIdx = maxClassIndex
                        val cx = outputBuffer[0][boxIdx][0]
                        val cy = outputBuffer[0][boxIdx][1]
                        val w = outputBuffer[0][boxIdx][2]
                        val h = outputBuffer[0][boxIdx][3]
                        bestBox = RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
                    }
                }
            }

            if (bestClassIdx != -1 && bestScore >= effectiveThreshold) {
                val detectedName = formatLabelName(labelsList[bestClassIdx])
                DetectionResult(
                    label = detectedName,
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