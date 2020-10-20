package com.intermarche.moninter.i_processor

import com.google.gson.Gson
import com.intermarche.moninter.i_annotation.Feature
import com.intermarche.moninter.i_annotation.FeaturesData
import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import java.io.File
import java.lang.IllegalStateException
import java.util.Locale

internal class ConfigBuilder(private val featureFlippingDebugFile: File, private val featureFlippingReleaseFile: File) {

    companion object {
        const val TEMPORARY_FEATURE_PREFIX = "tech"
    }

    fun build(fileName: String): TypeSpec {


        val featureFlippingJsonDebug = featureFlippingDebugFile.readText()
        val featureFlippingJsonRelease = featureFlippingReleaseFile.readText()


        if (featureFlippingJsonDebug.isEmpty()){
            throw IllegalStateException("Resource debug file $fileName is empty")
        }

        if (featureFlippingJsonRelease.isEmpty()){
            throw IllegalStateException("Resource release file $fileName is empty")
        }

        val ffModelDebug = Gson().fromJson(featureFlippingJsonDebug, FeaturesData::class.java)
        val ffModelRelease = Gson().fromJson(featureFlippingJsonRelease, FeaturesData::class.java)


        return TypeSpec.objectBuilder(fileName)
                .addProperty(PropertySpec.builder("isDebug", BOOLEAN)
                                     .mutable(true)
                                     .initializer("false")
                                     .build())

                .mergedFunctions(ffModelDebug.features, ffModelRelease.features)


                .addType(TypeSpec.objectBuilder("Debug")
                                 .addFunctions(ffModelDebug.features)
                                 .addFunction(FunSpec.builder("getFeatureFlippingPair")
                                                      .addStatement("return " +
                                                                            "\"${featureFlippingDebugFile.getBaseName()}\" " +
                                                                            "to" +
                                                                            " \"${featureFlippingJsonDebug.formatLineBreak()}\"")
                                                      .build())
                                 .build())
                .addType(TypeSpec.objectBuilder("Release")
                                 .addFunctions(ffModelRelease.features)
                                 .addFunction(FunSpec.builder("getFeatureFlippingPair")
                                                      .addStatement("return " +
                                                                            "\"${featureFlippingReleaseFile.getBaseName()}\" " +
                                                                            "to" +
                                                                            " \"${featureFlippingJsonRelease.formatLineBreak()}\"")
                                                      .build())
                                 .build())

                .addFunction(FunSpec.builder("getFeatureFlippingPair")
                                     .addStatement("return if(isDebug) Debug.getFeatureFlippingPair() else Release.getFeatureFlippingPair()")
                                     .build())

                .build()
    }

    private fun TypeSpec.Builder.addFunctions(features: List<Feature>): TypeSpec.Builder = apply {

        features.forEach {


            val functionName = getFeatureFunName(it.id)


            addFunction(FunSpec.builder("is${functionName}Enabled") // 2
                                .returns(BOOLEAN) // 4
                                .addStatement("return FeatureFlippingLocal.isFeatureActivated(\"${it.id}\")") // 5
                                .build())

            addFunction(FunSpec.builder("get${functionName}Id") // 2
                                .returns(STRING) // 4
                                .addStatement("return \"${it.id}\"") // 5
                                .build())

        }
    }

    private fun TypeSpec.Builder.mergedFunctions(featuresDebug: List<Feature>, featuresRelease: List<Feature>): TypeSpec.Builder = apply {

        featuresRelease.forEach { release ->
            var isCommonId = false

            featuresDebug.forEach debug@{ debug ->
                if (release.hasSameId(debug)) {
                    addFeatureFunSpec(getFeatureFunName(release.id), true, true)
                    isCommonId = true
                    return@debug
                }
            }

            if (!isCommonId) {
                addFeatureFunSpec(getFeatureFunName(release.id), false, true)
            }
        }

        mutableListOf<Feature>().apply {
            featuresDebug.forEach debug@{ debug ->
                var isCommonId = false
                featuresRelease.forEach release@{ release ->
                    if (debug.hasSameId(release)) {
                        isCommonId = true
                        return@release
                    }
                }
                if (!isCommonId) {
                    addFeatureFunSpec(getFeatureFunName(debug.id), true, false)
                }
            }
        }
    }

    private fun TypeSpec.Builder.addFeatureFunSpec(functionName: String, forDebug: Boolean, forRelease: Boolean) {
        val statementFeatureEnabled = if (forDebug && forRelease) {
            "return if (isDebug) Debug.is${functionName}Enabled() else Release.is${functionName}Enabled()"
        } else if (forDebug) {
            "return Debug.is${functionName}Enabled()"
        } else {
            "return Release.is${functionName}Enabled()"
        }
        addFunction(FunSpec.builder("is${functionName}Enabled") // 2
                            .returns(BOOLEAN) // 4
                            .addStatement(statementFeatureEnabled) // 5
                            .build())

        val statementFeatureId = if (forDebug && forRelease) {
            "return if (isDebug) Debug.get${functionName}Id() else Release.get${functionName}Id()"
        } else if (forDebug) {
            "return Debug.get${functionName}Id()"
        } else {
            "return Release.get${functionName}Id()"
        }

        addFunction(FunSpec.builder("get${functionName}Id") // 2
                            .returns(STRING) // 4
                            .addStatement(statementFeatureId) // 5
                            .build())
    }


    private fun getFeatureFunName(nameOrigin: String): String {
        var functionName = nameOrigin.toLowerCase(Locale.US).removePrefix(TEMPORARY_FEATURE_PREFIX + "_").replace("_", " ")
        functionName = functionName.replaceRange(0, 1, functionName[0].toUpperCase().toString())

        var cursor = 0
        while (cursor < functionName.length) {
            while (functionName[cursor].isWhitespace()) {
                if (functionName.length > cursor + 1) {
                    functionName = functionName.replaceRange(cursor, cursor + 2, functionName[cursor + 1].toUpperCase().toString())
                } else {
                    functionName = functionName.replaceRange(cursor, cursor + 1, "")
                }
            }
            cursor++
        }
        return functionName
    }

    private fun File.getBaseName(): String {
        val index = name.lastIndexOf('.')
        return if (index == -1) {
            name
        } else {
            name.substring(0, index)
        }
    }


    private fun String.formatLineBreak(): String {
        try {
            return replace("\"", "\\\"").replace("\n", "\" + \n\"")
        } catch (e : Exception){
            throw Exception("Could not format json file.")
        }
    }

    private fun Feature.hasSameId(feature: Feature) = id == feature.id || id == "${TEMPORARY_FEATURE_PREFIX}_${feature.id}" || "${TEMPORARY_FEATURE_PREFIX}_${id}" == feature.id

}