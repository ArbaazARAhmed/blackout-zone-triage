package com.blackoutzone.triage

import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import com.blackoutzone.triage.LLM.GemmaInferenceEngine
import com.blackoutzone.triage.LLM.TriageFunctionBridge
import com.blackoutzone.triage.db.BlackoutZoneDatabase 
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MainActivity : FlutterActivity() {
    private val CHANNEL = "com.blackoutzone/triage"

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL)
            .setMethodCallHandler { call, result ->
                if (call.method == "analyzeSymptoms") {
                    val symptoms = call.argument<String>("symptoms") ?: ""

                    CoroutineScope(Dispatchers.Main).launch {
                        try {
                            val modelPath = prepareModel("gemma4.task")
                            val db = BlackoutZoneDatabase(context)
                            val bridge = TriageFunctionBridge(context) 
                            val engine = GemmaInferenceEngine(context, modelPath, bridge)
                            val response = engine.generateTriageResponse(symptoms)
                            result.success(response)
                        } catch (e: Exception) {
                            result.error("GEMMA_ERROR", "AI Engine failed: ${e.message}", null)
                        }
                    }
                } else {
                    result.notImplemented()
                }
            }
    }

    private suspend fun prepareModel(modelName: String): String = withContext(Dispatchers.IO) {
        val destinationFile = File(context.filesDir, modelName)
        
        if (destinationFile.exists()) {
            return@withContext destinationFile.absolutePath
        }

        val assetManager = context.assets
        val possiblePaths = arrayOf("flutter_assets/assets/$modelName", "assets/$modelName")
        var success = false

        for (path in possiblePaths) {
            try {
                assetManager.open(path).use { inputStream ->
                    FileOutputStream(destinationFile).use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                success = true
                break 
            } catch (e: Exception) { }
        }

        if (!success) {
            throw Exception("Could not find $modelName in any asset folder. Check your pubspec.yaml!")
        }

        return@withContext destinationFile.absolutePath
    }
}