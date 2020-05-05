UPLOAD_COMMAND = ""

pipeline {
    agent none
    parameters {
        choice(name: 'type', choices: ['Auto', 'Sprint', 'Release'], description: 'Type of build')
        string(defaultValue: "", description: 'The number of the sub version (Integer) => S1, S2, RC1, RC2, ...', name: 'subversion')
    }
    options {
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20', artifactNumToKeepStr: '20'))
        ansiColor('xterm')
    }
    stages {
        stage('Init') {
            agent {
                docker {
                    image 'registry-red.mousquetaires.com/red/app-android-moninter-builder'
                    registryUrl 'https://registry-red.mousquetaires.com'
                    registryCredentialsId 'docker-stime-registry-credentials'
                    args '-u root'
                }
            }
            stages {
                stage('Unit Tests') {
                    steps {
                        sh './gradlew clean testDebugUnitTest --stacktrace'
                    }
                }
                stage('Lint') {
                    steps {
                        sh './gradlew lintDebug --stacktrace'
                    }
                }
                stage('Detekt') {
                    steps {
                        sh './gradlew detekt --stacktrace'
                    }
                }
                stage('Build Auto') {
                    when {
                        allOf {
                            branch 'develop'
                            expression { params.type == 'Auto' }
                        }
                    }
                    steps {
                        sh './gradlew assembleAuto -P build_number=$BUILD_NUMBER --info --stacktrace'
                        script {
                            UPLOAD_COMMAND = "appDistributionUploadAuto crashlyticsUploadDistributionAuto"
                        }
                    }
                }
                stage('Build RC') {
                    when {
                        anyOf {
                            branch 'release/*'
                            expression { params.type == 'Release' }
                        }
                    }
                    steps {
                        sh './gradlew assembleRc -P rc_number=$BUILD_NUMBER --info --stacktrace'
                        script {
                            UPLOAD_COMMAND = "appDistributionUploadRc crashlyticsUploadDistributionRc"
                        }
                    }
                }
                stage('Build SP') {
                    when {
                        allOf {
                            branch 'develop'
                            expression { params.type == 'Sprint' }
                        }
                    }
                    steps {
                        sh "./gradlew assembleSprint -P sprint_number=${params.subversion} --info --stacktrace"
                        script {
                            UPLOAD_COMMAND = "appDistributionUploadSprint crashlyticsUploadDistributionSprint"
                        }
                    }
                }
                stage('App Distribution Upload') {
                    steps {
                        sh """./gradlew ${UPLOAD_COMMAND} --stacktrace"""
                    }
                }
            }
            post {
                always {
                    sh 'rm -rf .gradle *'
                }
                success {
                    junit testResults: 'app/build/test-results/testAutoUnitTest/TEST-*.xml', allowEmptyResults: true

                    slackSend (channel: "#app-mobile-android", message: "[${env.JOB_NAME}][${env.BUILD_NUMBER}] Build succeeded... Please check the report at ${env.RUN_DISPLAY_URL}")

                    jacoco(
                            execPattern: 'app/build/jacoco/*.exec',
                            classPattern: 'app/build/tmp/kotlin-classes/auto/com/intermarche/moninter',
                            sourcePattern: 'app/src,data/src,domain/src,common/src',
                            exclusionPattern: '**/R.class,**/R$*.class,**/*$ViewInjector*.*,**/*$ViewBinder*.*,**/BuildConfig.*,**/Manifest*.*,**/*$Lambda$*.*,**/*Module.*,**/*Dagger*.*,**/*MembersInjector*.*,**/*_Provide*Factory*.*,**/*_Factory.*,**/*$*$*.*,**/*Activity.*,**/*ActivityKt.*,**/*Activity$Companion.class,**/*View.*,**/*ViewManager.*,**/*ViewExtension.*,**/*ViewHolder.*,**/*Layout*.*,**/*Adapter*.*,**/*Intent*.*,**/*Fragment*.*,**/com/intermarche/moninter/*.class,**/com/intermarche/moninter/data/model/*.class,**/com/intermarche/moninter/data/database,**/com/intermarche/moninter/data/constants,**/com/intermarche/moninter/extensions/android,**/com/intermarche/moninter/extensions/view,**/com/intermarche/moninter/scan,**/com/intermarche/moninter/analytics,**/com/intermarche/moninter/ui,**/com/intermarche/moninter/auth,**/com/intermarche/moninter/analytics,**/com/intermarche/moninter/network/json/*.class,**/com/intermarche/moninter/network/service,**/com/intermarche/moninter/network/error,**/com/intermarche/moninter/network/exception,**/com/intermarche/moninter/util/ProductTypeConverter.class',
                            sourceExclusionPattern: '**/R.class,**/R$*.class,**/*$ViewInjector*.*,**/*$ViewBinder*.*,**/BuildConfig.*,**/Manifest*.*,**/*$Lambda$*.*,**/*Module.*,**/*Dagger*.*,**/*MembersInjector*.*,**/*_Provide*Factory*.*,**/*_Factory.*,**/*$*$*.*,**/*Activity.*,**/*ActivityKt.*,**/*Activity$Companion.class,**/*View.*,**/*ViewManager.*,**/*ViewExtension.*,**/*ViewHolder.*,**/*Layout*.*,**/*Adapter*.*,**/*Intent*.*,**/*Fragment*.*,**/com/intermarche/moninter/*.class,**/com/intermarche/moninter/data/model/*.class,**/com/intermarche/moninter/data/database,**/com/intermarche/moninter/data/constants,**/com/intermarche/moninter/extensions/android,**/com/intermarche/moninter/extensions/view,**/com/intermarche/moninter/scan,**/com/intermarche/moninter/analytics,**/com/intermarche/moninter/ui,**/com/intermarche/moninter/auth,**/com/intermarche/moninter/analytics,**/com/intermarche/moninter/network/json/*.class,**/com/intermarche/moninter/network/service,**/com/intermarche/moninter/network/error,**/com/intermarche/moninter/network/exception,**/com/intermarche/moninter/util/ProductTypeConverter.class'
                    )

                    recordIssues enabledForFailure: true, tools: [
                            androidLintParser(pattern: 'app/build/reports/lint-results*.xml'),
                            checkStyle(pattern: 'build/reports/detekt/detekt.xml'),
                            java()]
                }
                regression {
                    slackSend (channel: "#app-mobile-android", message: "[${env.JOB_NAME}][${env.BUILD_NUMBER}] Build has failed... Please check the report at ${env.RUN_DISPLAY_URL}")
                }
            }
        }
    }
}
