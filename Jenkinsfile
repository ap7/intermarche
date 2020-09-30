UPLOAD_COMMAND = ""
APK_PATH = "app/build/outputs/apk/auto/app-auto.apk"

pipeline {
    agent none
    parameters {
        choice(name: 'type', choices: ['Auto', 'Sprint', 'Release', 'Test Lab RC'], description: 'Type of build')
        string(defaultValue: "", description: 'The number of the sub version (Integer) => S1, S2, RC1, RC2, ...', name: 'subversion')
    }
    options {
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20', artifactNumToKeepStr: '20'))
        ansiColor('xterm')
    }
    environment {
        NEXUS_CREDENTIALS = credentials('docker-stime-registry-credentials')
        TEAMS_WEBHOOK = "https://outlook.office.com/webhook/c51e9ac4-b41a-47bb-b61e-ba3f0f85185a@ebaeb74c-eeae-40f8-b755-10b0e2bf7528/JenkinsCI/af78def22c6941f9b66f870d01ce2d7c/9d144553-79f1-4bfb-a2cf-357aa1b02c58"
    }
    triggers {
        cron('0 6 * * 1-5')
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
                stage('Install Utils') {
                    when {
                        anyOf {
                            branch 'develop'
                            branch 'release/*'
                        }
                    }
                    steps {
                        sh 'apt-get update && apt-get install git -y -qq'
                        withCredentials([usernamePassword(credentialsId: 'bitbucket-api-credentials', passwordVariable: 'password', usernameVariable: 'username')]) {
                            sh """git remote set-url origin  https://$username:$password@bitbucket.org/Stime_EDC/app-android-moninter.git/"""
                        }
                        sh 'git fetch'
                        sh 'apt-get update && apt-get install curl -y'
                        sh 'apt-get install -y jq'
                        sh 'apt-get install -y python'
                        sh """
                        #!/bin/bash
                        wget -O google-cloud-sdk.tar.gz https://dl.google.com/dl/cloudsdk/channels/rapid/downloads/google-cloud-sdk-295.0.0-linux-x86_64.tar.gz;
                        mkdir GoogleCloudSDK;
                        tar -xvf google-cloud-sdk.tar.gz -C ./GoogleCloudSDK/;
                        ./GoogleCloudSDK/google-cloud-sdk/install.sh -q;
                        ./GoogleCloudSDK/google-cloud-sdk/bin/gcloud auth activate-service-account jenkins-testlab@intermarche-development.iam.gserviceaccount.com --key-file=app/src/debug/jenkins-dev.json;
                        ./GoogleCloudSDK/google-cloud-sdk/bin/gcloud config set project intermarche-development;
                        """
                    }
                }
                stage('Unit Tests, Lint, Detekt') {
                    steps {
                        sh './gradlew clean testDebugUnitTest --stacktrace'
                        sh './gradlew lintDebug --stacktrace'
                        sh './gradlew detekt --stacktrace'
                    }
                }
                stage('Build Auto') {
                    when {
                        branch 'develop'
                        anyOf {
                            expression { params.type == 'Auto' }
                            triggeredBy 'TimerTrigger'
                        }
                    }
                    steps {
                        sh './gradlew assembleAuto -P build_number=$BUILD_NUMBER --info --stacktrace'
                        script {
                            UPLOAD_COMMAND = "appDistributionUploadAuto"
                        }
                    }
                }
                stage('Build RC') {
                    when {
                        anyOf {
                            branch 'release/*'
                            expression { params.type == 'Release' }
                            expression { params.type == 'Test Lab RC' }
                        }
                    }
                    steps {
                        sh './gradlew assembleRc -P rc_number=$BUILD_NUMBER --info --stacktrace'
                        script {
                            APK_PATH = "app/build/outputs/apk/rc/app-rc.apk"
                            UPLOAD_COMMAND = "appDistributionUploadRc"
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
                            UPLOAD_COMMAND = "appDistributionUploadSprint"
                        }
                    }
                }
                stage('App Distribution Upload') {
                    when {
                        not {
                            anyOf {
                                triggeredBy 'TimerTrigger'
                                expression { params.type == 'Test Lab RC' }
                            }
                        }
                    }
                    steps {
                        sh """./gradlew ${UPLOAD_COMMAND} --stacktrace"""
                    }
                }
                stage('Jira update') {
                    when {
                        anyOf {
                            branch 'develop'
                            branch 'release/*'
                        }
                    }

                    steps {
                        catchError(buildResult: 'SUCCESS', stageResult: 'FAILURE') {
                            sh '''
                            version=$(./gradlew -q getAppVersionName)
                            RESULT=$(git log --no-merges -n 1 | grep -o "(.*)")
                            data="{\\"update\\":{\\"labels\\":[{\\"add\\":\\"${version}_$BUILD_NUMBER\\"}]}}"
                            echo $RESULT | awk -v RS="(" -v FS=")" 'NR>1{ print $1 }' | while read jira; do curl \
                            -v \
                            -u 'mathieu.lecoupeur-ext@mousquetaires.com:nFU8opH7lLqXSEROaGxT27AA' \
                            -X PUT \
                            --data ${data} \
                            -H 'Content-Type: application/json' \
                            https://mousquetaires.atlassian.net/rest/api/3/issue/${jira}
                            done
                            '''
                        }
                    }
                }

                stage('Update confluence page') {
                    when {
                        anyOf {
                            branch 'release/*'
                        }

                        not {
                            anyOf {
                                triggeredBy 'TimerTrigger'
                                expression { params.type == 'Test Lab RC' }
                            }
                        }
                    }

                    steps {
                        script {
                            sh """./gradlew -q apkName"""
                            appVersion = readFile("${WORKSPACE}/version.txt")
                            sh """ ./release-publisher -b ${env.BUILD_NUMBER} -v ${appVersion} """
                        }
                    }
                }
                stage('Upload APK') {
                    when {
                        anyOf {
                            allOf {
                                branch 'release/*'
                            }
                        }
                        not {
                            anyOf {
                                triggeredBy 'TimerTrigger'
                                expression { params.type == 'Test Lab RC' }
                            }
                        }
                    }
                    steps {
                        script {
                            sh """./gradlew -q apkName  """
                            apkName = readFile("${WORKSPACE}/version.txt")
                            sh """
                            ./GoogleCloudSDK/google-cloud-sdk/bin/gsutil cp ${APK_PATH} gs://intermarche-development.appspot.com/apk/intermarche_${apkName}_rc${BUILD_NUMBER}.apk
                            """
                        }
                    }
                }
                stage('Test Lab') {
                    when {
                        anyOf {
                            allOf {
                                branch 'develop'
                                triggeredBy 'TimerTrigger'
                            }
                            allOf {
                                branch 'release/*'
                                expression { params.type == 'Test Lab RC' }
                            }
                        }
                    }
                    steps {
                        sh """
                            #!/bin/bash
                            ./GoogleCloudSDK/google-cloud-sdk/bin/gcloud firebase test android run \
                            --type robo \
                            --app ${APK_PATH} \
                            --device model=Nexus5,version=23,locale=fr,orientation=portrait \
                            --device model=Nexus5X,version=24,locale=fr,orientation=portrait \
                            --device model=Nexus6P,version=26,locale=fr,orientation=portrait \
                            --device model=Pixel2,version=28,locale=fr,orientation=portrait \
                            --device model=Pixel2,version=29,locale=fr,orientation=portrait \
                            --device model=zeroflte,version=23,locale=fr,orientation=portrait \
                            --device model=HWMHA,version=24,locale=fr,orientation=portrait \
                            --device model=starlte,version=26,locale=fr,orientation=portrait \
                            --device model=beyond1,version=28,locale=fr,orientation=portrait \
                            --device model=flame,version=29,locale=fr,orientation=portrait \
                            --timeout 2700s;
                        """
                    }
                }
                stage('Build CT') {
                    when {
                        anyOf {
                            branch 'release/*'
                        }
                        not {
                            anyOf {
                                triggeredBy 'TimerTrigger'
                                expression { params.type == 'Test Lab RC' }
                            }
                        }
                    }
                    steps {
                        sh './gradlew clean assembleCt -P ct_number=$BUILD_NUMBER --info --stacktrace'
                        script {
                            UPLOAD_COMMAND = "appDistributionUploadCt"
                        }
                    }
                }

                stage('App Distribution Upload CT') {
                    when {
                        anyOf {
                            branch 'release/*'
                        }
                        not {
                            anyOf {
                                triggeredBy 'TimerTrigger'
                                expression { params.type == 'Test Lab RC' }
                            }
                        }
                    }
                    steps {
                        sh """./gradlew ${UPLOAD_COMMAND} --stacktrace"""
                    }
                }
            }
            post {
                always {
                    sh 'rm -rf .gradle *'
                    sh 'rm -rf .git'

                }
                success {
                    junit testResults: 'app/build/test-results/testAutoUnitTest/TEST-*.xml', allowEmptyResults: true

                    jacoco(
                            execPattern: 'app/build/jacoco/*.exec',
                            classPattern: 'app/build/tmp/kotlin-classes/auto/com/intermarche/moninter',
                            sourcePattern: 'app/src,data/src,domain/src,common/src',
                            exclusionPattern: '**/R.class,**/R$*.class,**/*$ViewInjector*.*,**/*$ViewBinder*.*,**/BuildConfig.*,**/Manifest*.*,**/*$Lambda$*.*,**/*Module.*,**/*Dagger*.*,**/*MembersInjector*.*,**/*_Provide*Factory*.*,**/*_Factory.*,**/*$*$*.*,**/*Activity.*,**/*ActivityKt.*,**/*Activity$Companion.class,**/*View.*,**/*ViewManager.*,**/*ViewExtension.*,**/*ViewHolder.*,**/*Layout*.*,**/*Adapter*.*,**/*Intent*.*,**/*Fragment*.*,**/com/intermarche/moninter/*.class,**/com/intermarche/moninter/data/model/*.class,**/com/intermarche/moninter/data/database,**/com/intermarche/moninter/data/constants,**/com/intermarche/moninter/extensions/android,**/com/intermarche/moninter/extensions/view,**/com/intermarche/moninter/scan,**/com/intermarche/moninter/analytics,**/com/intermarche/moninter/ui,**/com/intermarche/moninter/auth,**/com/intermarche/moninter/analytics,**/com/intermarche/moninter/network/json/*.class,**/com/intermarche/moninter/network/service,**/com/intermarche/moninter/network/error,**/com/intermarche/moninter/network/exception,**/com/intermarche/moninter/util/ProductTypeConverter.class',
                            sourceExclusionPattern: '**/R.class,**/R$*.class,**/*$ViewInjector*.*,**/*$ViewBinder*.*,**/BuildConfig.*,**/Manifest*.*,**/*$Lambda$*.*,**/*Module.*,**/*Dagger*.*,**/*MembersInjector*.*,**/*_Provide*Factory*.*,**/*_Factory.*,**/*$*$*.*,**/*Activity.*,**/*ActivityKt.*,**/*Activity$Companion.class,**/*View.*,**/*ViewManager.*,**/*ViewExtension.*,**/*ViewHolder.*,**/*Layout*.*,**/*Adapter*.*,**/*Intent*.*,**/*Fragment*.*,**/com/intermarche/moninter/*.class,**/com/intermarche/moninter/data/model/*.class,**/com/intermarche/moninter/data/database,**/com/intermarche/moninter/data/constants,**/com/intermarche/moninter/extensions/android,**/com/intermarche/moninter/extensions/view,**/com/intermarche/moninter/scan,**/com/intermarche/moninter/analytics,**/com/intermarche/moninter/ui,**/com/intermarche/moninter/auth,**/com/intermarche/moninter/analytics,**/com/intermarche/moninter/network/json/*.class,**/com/intermarche/moninter/network/service,**/com/intermarche/moninter/network/error,**/com/intermarche/moninter/network/exception,**/com/intermarche/moninter/util/ProductTypeConverter.class'
                    )
                    office365ConnectorSend(message: "[${env.JOB_NAME}][${env.BUILD_NUMBER}] Build succeeded... Please check the report at ${env.RUN_DISPLAY_URL}", status: "Success", color: "#00ff00", webhookUrl: env.TEAMS_WEBHOOK)
                    recordIssues enabledForFailure: true, tools: [
                            androidLintParser(pattern: 'app/build/reports/lint-results*.xml'),
                            checkStyle(pattern: 'build/reports/detekt/detekt.xml'),
                            java()]
                }
                regression {
                    office365ConnectorSend(message: "Build has failed...", status: "Failure", color: "#ff0000", webhookUrl: env.TEAMS_WEBHOOK)
                }
            }
        }
    }
}
