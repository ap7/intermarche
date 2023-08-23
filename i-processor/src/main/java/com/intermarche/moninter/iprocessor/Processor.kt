package com.intermarche.moninter.iprocessor

import com.intermarche.moninter.iannotation.FeatureFlippingSource
import com.squareup.kotlinpoet.FileSpec
import java.io.File
import java.net.URI
import javax.annotation.processing.AbstractProcessor
import javax.annotation.processing.RoundEnvironment
import javax.annotation.processing.SupportedSourceVersion
import javax.lang.model.SourceVersion
import javax.lang.model.element.TypeElement

@SupportedSourceVersion(SourceVersion.RELEASE_8)
class Processor : AbstractProcessor() {

    companion object {
        const val KAPT_KOTLIN_GENERATED_OPTION_NAME = "kapt.kotlin.generated"
        const val FEATURE_FLIPPING_CONFIG_FILE_NAME = "FeatureFlippingConfig"
    }

    override fun getSupportedAnnotationTypes() =
        mutableSetOf(FeatureFlippingSource::class.java.canonicalName)

    override fun process(
        annotations: MutableSet<out TypeElement>?,
        roundEnv: RoundEnvironment,
    ): Boolean {
        val kaptKotlinGeneratedDir =
            processingEnv.options[KAPT_KOTLIN_GENERATED_OPTION_NAME]
                ?: return false

        roundEnv.getElementsAnnotatedWith(FeatureFlippingSource::class.java)
            .forEach {
                val annotation = it.getAnnotation(FeatureFlippingSource::class.java)

                val featureFlippingFile = findResource(annotation.source)

                if (!featureFlippingFile.exists()) {
                    throw IllegalStateException("Resource file with the name ${annotation.source} does not exist")
                }

                FileSpec.builder(
                    processingEnv.elementUtils.getPackageOf(it).toString(),
                    FEATURE_FLIPPING_CONFIG_FILE_NAME,
                )
                    .addType(
                        ConfigBuilder(featureFlippingFile).build(
                            FEATURE_FLIPPING_CONFIG_FILE_NAME,
                        ),
                    )
                    .build()
                    .writeTo(File(kaptKotlinGeneratedDir))
            }
        return true // 5
    }

    private fun findResource(filename: String): File {
        val filer = processingEnv.filer
        val dummySourceFile = filer.createSourceFile("dummy" + System.currentTimeMillis())
        var dummySourceFilePath = dummySourceFile.toUri().toString()
        if (dummySourceFilePath.startsWith("file:")) {
            if (!dummySourceFilePath.startsWith("file://")) {
                dummySourceFilePath = "file://" + dummySourceFilePath.substring("file:".length)
            }
        } else {
            dummySourceFilePath = "file://$dummySourceFilePath"
        }
        val cleanURI = URI(dummySourceFilePath)
        val dummyFile = File(cleanURI)
        val projectRoot =
            dummyFile.parentFile.parentFile.parentFile.parentFile.parentFile.parentFile

        return File(projectRoot.absolutePath + "/src/main/resources/$filename")
    }
}
