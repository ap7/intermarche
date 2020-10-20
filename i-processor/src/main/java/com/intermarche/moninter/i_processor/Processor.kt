package com.intermarche.moninter.i_processor

import com.intermarche.moninter.i_annotation.FeatureFlippingSource
import com.squareup.kotlinpoet.FileSpec
import java.io.File
import java.lang.IllegalStateException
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

    override fun process(annotations: MutableSet<out TypeElement>?,
                         roundEnv: RoundEnvironment): Boolean {
        val kaptKotlinGeneratedDir =
                processingEnv.options[KAPT_KOTLIN_GENERATED_OPTION_NAME]
                        ?: return false

        roundEnv.getElementsAnnotatedWith(FeatureFlippingSource::class.java)
                .forEach {
                    val annotation = it.getAnnotation(FeatureFlippingSource::class.java)


                    val featureFlippingFiles = findResource(annotation.source)

                    if (!featureFlippingFiles.first.exists()){
                        throw IllegalStateException("Resource debug file with the name ${annotation.source} does not exist")
                    }

                    if (!featureFlippingFiles.second.exists()){
                        throw IllegalStateException("Resource release file with the name ${annotation.source} does not exist")
                    }

                    FileSpec.builder(processingEnv.elementUtils.getPackageOf(it).toString(), FEATURE_FLIPPING_CONFIG_FILE_NAME)
                            .addType(ConfigBuilder(featureFlippingFiles.first, featureFlippingFiles.second).build(FEATURE_FLIPPING_CONFIG_FILE_NAME))
                            .build()
                            .writeTo(File(kaptKotlinGeneratedDir))
                }
        return true // 5
    }

    private fun findResource(filename: String): Pair<File, File> {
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
        val projectRoot = dummyFile.parentFile.parentFile.parentFile.parentFile.parentFile.parentFile
        val debugPath = projectRoot.absolutePath + "/src/main/resources/debug/$filename"
        val releasePath = projectRoot.absolutePath + "/src/main/resources/release/$filename"
        return File(debugPath) to File(releasePath)
    }

}