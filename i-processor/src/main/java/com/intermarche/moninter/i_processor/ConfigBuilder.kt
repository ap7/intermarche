package com.intermarche.moninter.i_processor

import com.google.gson.Gson
import com.intermarche.moninter.i_annotation.Feature
import com.intermarche.moninter.i_annotation.FeaturesData
import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import java.io.File
import java.util.Locale

internal class ConfigBuilder(private val featureFlippingFile: File) {

    companion object {
        const val TEMPORARY_FEATURE_PREFIX = "tech"
    }

    fun build(fileName: String): TypeSpec {

        val featureFlippingJson = featureFlippingFile.readText()

        if (featureFlippingJson.isEmpty()) {
            throw IllegalStateException("Resource debug file $fileName is empty")
        }

        val ffModel = Gson().fromJson(featureFlippingJson, FeaturesData::class.java)

        return TypeSpec.objectBuilder(fileName)
            .addFunctions(ffModel.features)
            .addProperty(
                PropertySpec.builder("defaultValues", List::class.parameterizedBy(Feature::class))
                    .mutable(false)
                    .initializer("%L", "listOf<Feature>(\n${ffModel.toFormattedString()})")
                    .build()
            )
            .build()
    }

    private fun FeaturesData.toFormattedString(): String =
        this.features.joinToString(separator = ",\n") { it.toFormattedString() }

    private fun Feature.toFormattedString(): String {
        return "Feature(id=\"${this.id}\",\n name=\"${this.name}\" ,\n isEnabled=${this.isEnabled})"
    }

    private fun TypeSpec.Builder.addFunctions(features: List<Feature>): TypeSpec.Builder = apply {

        features.forEach {

            val functionName = getFeatureFunName(it.id)

            addFunction(
                FunSpec.builder("is${functionName}Enabled") // 2
                    .returns(BOOLEAN) // 4
                    .addStatement("return FeatureFlippingLocal.isFeatureActivated(\"${it.id}\")") // 5
                    .build()
            )

            addFunction(
                FunSpec.builder("get${functionName}Id") // 2
                    .returns(STRING) // 4
                    .addStatement("return \"${it.id}\"") // 5
                    .build()
            )
        }
    }

    private fun getFeatureFunName(nameOrigin: String): String {
        var functionName =
            nameOrigin.lowercase(Locale.US).removePrefix(TEMPORARY_FEATURE_PREFIX + "_")
                .replace("_", " ")
        functionName = functionName.replaceRange(0, 1, functionName[0].uppercase().toString())

        var cursor = 0
        while (cursor < functionName.length) {
            while (functionName[cursor].isWhitespace()) {
                if (functionName.length > cursor + 1) {
                    functionName = functionName.replaceRange(
                        cursor,
                        cursor + 2,
                        functionName[cursor + 1].uppercase()
                    )
                } else {
                    functionName = functionName.replaceRange(cursor, cursor + 1, "")
                }
            }
            cursor++
        }
        return functionName
    }
}
