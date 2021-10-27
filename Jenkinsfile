enum JobTypes {
    AUTO, TESTLAB_AUTO, RC, TESTLAB_RC, CT, DEBUG_SETUP, DEBUG_BUILD; JobTypes() {}
}

String UPLOAD_COMMAND = ""
String APK_PATH = ""
JobTypes JOB_TYPE = JobTypes.AUTO

pipeline {
    agent {
        docker {
            image 'registry-red.mousquetaires.com/red/app-android-moninter-builder'
            registryUrl 'https://registry-red.mousquetaires.com'
            registryCredentialsId 'docker-stime-registry-credentials'
            args '-u root'
        }
    }
    parameters {
        choice(name: 'type', choices: ['Auto', 'RC', 'Test Lab RC', 'CT'], description: 'Type of build')
        string(defaultValue: "", description: 'The number of the sub version (Integer) => S1, S2, RC1, RC2, ...', name: 'subversion')
    }
    options {
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20', artifactNumToKeepStr: '20'))
        ansiColor('xterm')
    }
    environment {
        NEXUS_CREDENTIALS = credentials('docker-stime-registry-credentials')
        TEAMS_WEBHOOK = "https://mousquetaires.webhook.office.com/webhookb2/23c1a09a-845a-4208-887d-453f02808def@ebaeb74c-eeae-40f8-b755-10b0e2bf7528/JenkinsCI/24633dd5410f4f6c948c63d274f06482/c1083a02-4421-47c5-a4e3-c3d324c03713"
    }
    triggers {
        cron(env.BRANCH_NAME == "develop" ? "0 22 * * 2,4,6,7" : "0 22 * * 1-5")
    }
    stages {
        stage('Setup') {
            steps {
                script {
                    setupGit()

                    JOB_TYPE = getJobType()

                    if (JOB_TYPE != JobTypes.DEBUG_SETUP) {
                        flutterTask()
                    }

                }
            }
        }
        stage('Unit Tests, Lint') {
            when {
                anyOf {
                    expression { JOB_TYPE == JobTypes.AUTO }
                    expression { JOB_TYPE == JobTypes.RC }
                    expression { JOB_TYPE == JobTypes.TESTLAB_AUTO }
                    expression { JOB_TYPE == JobTypes.TESTLAB_RC }
                }
            }
            steps {
                sh './gradlew clean testDebugUnitTest --stacktrace --info'
            }
        }
        stage('Build') {
            when {
                expression { JOB_TYPE != JobTypes.DEBUG_SETUP }
            }
            steps {
                script {
                    (UPLOAD_COMMAND, APK_PATH) = createBuildStage(JOB_TYPE.toString(), env.BUILD_NUMBER)
                    println("UPLOAD_COMMAND = ${UPLOAD_COMMAND}")
                }

            }
        }
        stage('App Distribution Upload') {
            when {
                anyOf {
                    expression { JOB_TYPE == JobTypes.AUTO }
                    expression { JOB_TYPE == JobTypes.RC }
                    expression { JOB_TYPE == JobTypes.CT }
                }
            }
            steps {
                sh """./gradlew ${UPLOAD_COMMAND} --stacktrace"""
            }
        }
        stage('Jira update') {
            when {
                anyOf {
                    expression { JOB_TYPE == JobTypes.AUTO }
                    expression { JOB_TYPE == JobTypes.RC }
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
                expression { JOB_TYPE == JobTypes.RC }
            }
            steps {
                script {
                    sh """./gradlew -q apkName"""
                    appVersion = readFile("${WORKSPACE}/version.txt")
                    sh """ ./release-publisher -b ${env.BUILD_NUMBER} -v ${appVersion} """
                }
            }
        }
        stage('Test Lab') {
            when {
                anyOf {
                    expression { JOB_TYPE == JobTypes.TESTLAB_AUTO }
                    expression { JOB_TYPE == JobTypes.TESTLAB_RC }
                }
            }
            steps {
                sh """
                            #!/bin/bash
                            gcloud auth activate-service-account testlab@intermarche-tools.iam.gserviceaccount.com --key-file=app/intermarche-tools-b73ad099e1ee.json
                            gcloud config set project intermarche-tools;
                            gcloud firebase test android run \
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
    }
    post {
        always {
            sh 'rm -rf .gradle *'
            sh 'rm -rf .git'
        }
        success {
            junit testResults: 'app/build/test-results/testDebugUnitTest/TEST-*.xml', allowEmptyResults: true

            jacoco(
                    execPattern: 'app/build/jacoco/*.exec',
                    classPattern: 'app/build/tmp/kotlin-classes/debug/com/intermarche/moninter',
                    sourcePattern: 'app/src,data/src,domain/src,commons/src',
                    exclusionPattern: '**/R.class,**/R$*.class,**/*$ViewInjector*.*,**/*$ViewBinder*.*,**/BuildConfig.*,**/Manifest*.*,**/*$Lambda$*.*,**/*Module.*,**/*Dagger*.*,**/*MembersInjector*.*,**/*_Provide*Factory*.*,**/*_Factory.*,**/*$*$*.*,**/*Activity.*,**/*ActivityKt.*,**/*Activity$Companion.class,**/*View.*,**/*ViewManager.*,**/*ViewExtension.*,**/*ViewHolder.*,**/*Layout*.*,**/*Adapter*.*,**/*Intent*.*,**/*Fragment*.*,**/com/intermarche/moninter/*.class,**/com/intermarche/moninter/data/model/*.class,**/com/intermarche/moninter/data/database,**/com/intermarche/moninter/data/constants,**/com/intermarche/moninter/extensions/android,**/com/intermarche/moninter/extensions/view,**/com/intermarche/moninter/scan,**/com/intermarche/moninter/analytics,**/com/intermarche/moninter/ui,**/com/intermarche/moninter/auth,**/com/intermarche/moninter/analytics,**/com/intermarche/moninter/network/json/*.class,**/com/intermarche/moninter/network/service,**/com/intermarche/moninter/network/error,**/com/intermarche/moninter/network/exception,**/com/intermarche/moninter/util/ProductTypeConverter.class',
                    sourceExclusionPattern: '**/R.class,**/R$*.class,**/*$ViewInjector*.*,**/*$ViewBinder*.*,**/BuildConfig.*,**/Manifest*.*,**/*$Lambda$*.*,**/*Module.*,**/*Dagger*.*,**/*MembersInjector*.*,**/*_Provide*Factory*.*,**/*_Factory.*,**/*$*$*.*,**/*Activity.*,**/*ActivityKt.*,**/*Activity$Companion.class,**/*View.*,**/*ViewManager.*,**/*ViewExtension.*,**/*ViewHolder.*,**/*Layout*.*,**/*Adapter*.*,**/*Intent*.*,**/*Fragment*.*,**/com/intermarche/moninter/*.class,**/com/intermarche/moninter/data/model/*.class,**/com/intermarche/moninter/data/database,**/com/intermarche/moninter/data/constants,**/com/intermarche/moninter/extensions/android,**/com/intermarche/moninter/extensions/view,**/com/intermarche/moninter/scan,**/com/intermarche/moninter/analytics,**/com/intermarche/moninter/ui,**/com/intermarche/moninter/auth,**/com/intermarche/moninter/analytics,**/com/intermarche/moninter/network/json/*.class,**/com/intermarche/moninter/network/service,**/com/intermarche/moninter/network/error,**/com/intermarche/moninter/network/exception,**/com/intermarche/moninter/util/ProductTypeConverter.class'
            )

            office365ConnectorSend(message: "Build ${env.BUILD_NUMBER} succeeded. Please check the report at ${env.RUN_DISPLAY_URL}", status: "Success", color: "#00ff00", webhookUrl: env.TEAMS_WEBHOOK)

            recordIssues enabledForFailure: true, tools: [
                    androidLintParser(pattern: 'app/build/reports/lint-results-debug.xml'),
                    checkStyle(pattern: 'build/reports/detekt/detekt.xml'),
                    java()]
        }
        failure {
            office365ConnectorSend(message: "Build ${env.BUILD_NUMBER} has failed. Please check the report at ${env.RUN_DISPLAY_URL}", status: "Failure", color: "#ff0000", webhookUrl: env.TEAMS_WEBHOOK)
        }
    }
}

def setupGit() {
    withCredentials(
            [[
                     $class: 'UsernamePasswordMultiBinding',
                     credentialsId: 'gitlab-red-auth',
                     usernameVariable: 'GITLAB_USERNAME',
                     passwordVariable: 'GITLAB_PASSWORD'
             ]]) {
        sh """git remote set-url origin git@gitlab-ecommerce.intermarche.com:red/mobile/app-android-moninter.git/"""
    }

    sh 'git config --add remote.origin.fetch +refs/heads/release/*:refs/remotes/origin/release/*'
}

def getJobType() {
    String causeDescriptionBranchEvent = "Push event to branch"
    String causeDescriptionCron = "Started by timer"
    def jobType = JobTypes.AUTO

    def causes = currentBuild.getBuildCauses()
    causes.each {
        echo "$it"
    }
    echo "${causes.iterator().next().shortDescription}"
    echo "${causes.iterator().next().userId}"

    def causeDescription = causes.iterator().next().shortDescription
    def userId = causes.iterator().next().userId

    if (causeDescription == causeDescriptionCron) {
        String latestReleaseBranch = getLatestReleaseBranch()
        def buildToCheck = currentBuild.getPreviousSuccessfulBuild()
        def okForCTBuild = false
        if (buildToCheck != null && buildToCheck.getBuildCauses().iterator().next().shortDescription != causeDescriptionCron) {
            okForCTBuild = true
        }
        println("okForCTBuild = $okForCTBuild")

        if (env.BRANCH_NAME == "develop") {
            jobType = JobTypes.TESTLAB_AUTO
        } else if (env.BRANCH_NAME == latestReleaseBranch && okForCTBuild) {
            jobType = JobTypes.CT
        } else {
            currentBuild.result = 'ABORTED'
            error("CRON was triggered on a branch that is not develop or the latest release with new commits")
        }
    } else if (causeDescription.contains(causeDescriptionBranchEvent)) {
        if (env.BRANCH_NAME == "develop") {
            jobType = JobTypes.AUTO
        } else if (env.BRANCH_NAME.contains("debug_setup")) {
            jobType = JobTypes.DEBUG_SETUP
        } else if (env.BRANCH_NAME.contains("debug_build")) {
            jobType = JobTypes.DEBUG_BUILD
        } else if (env.BRANCH_NAME.contains("release")) {
            jobType = JobTypes.RC
        }
    } else if (userId != null) {
        if (params.type == "Auto") jobType = JobTypes.AUTO
        if (params.type == "RC") jobType = JobTypes.RC
        if (params.type == "Test Lab RC") jobType = JobTypes.TESTLAB_RC
        if (params.type == "CT") jobType = JobTypes.CT
    }

    println("jobType = ${jobType}")

    return jobType
}

def flutterTask() {
    sh"""git submodule update --remote"""
    dir("flutter") {
        try {
            git(
                    url:'git@gitlab-ecommerce.intermarche.com:red/mobile/app-flutter-moninter.git',
                    credentialsId: 'gitlab-red-auth',
                    branch: scm.branches[0].name
            )
        } catch (Exception ignored) {
            if (env.BRANCH_NAME =~ /^release\/(\d{1,3})\.(\d{1,3})\.(\d{1,3})$/) {
                // we're trying to build a real release (for example, release/1.0.0) and we forgot to create the flutter branch
                currentBuild.result = 'FAILURE'
                error("Please create ${env.BRANCH_NAME} in the Flutter repository!")
            }
            git(
                    url:'git@gitlab-ecommerce.intermarche.com:red/mobile/app-flutter-moninter.git',
                    credentialsId: 'gitlab-red-auth',
                    branch: 'develop'
            )
        }

        sh """flutter doctor"""
        sh """flutter upgrade"""
        sh """flutter pub get"""
    }
}

def getLatestReleaseBranch() {
    // Detecting 5 latest release branches - used for branch sync between native and Flutter: Firebase dashboard
    String latestFiveReleaseBranches = sh (
            script: "(git fetch 2>&1; echo $env.BRANCH_NAME) | sed -E s:.+origin/:: | sort -u | grep 'release/[0-9]' | tail -5",
            returnStdout: true).trim().replaceAll("\n",";")
    sh """curl -X PATCH -d '{"android":"$latestFiveReleaseBranches"}' 'https://intermarche-tools.firebaseio.com/.json'"""

    // Detecting latest release branch - useful for CT builds
    String latestReleaseBranch = latestFiveReleaseBranches.split(";").last()
    println("env.BRANCH_NAME = ${env.BRANCH_NAME}")
    println("latestReleaseBranch = ${latestReleaseBranch}")

    return latestReleaseBranch
}

def createBuildStage(stageName, buildNumber) {
    stage(stageName) {
        // default values -> Auto, TestLab Auto
        def buildCommand = "assembleAuto"
        def uploadCommand = "appDistributionUploadAuto"
        def apkPath = "app/build/outputs/apk/auto/app-auto.apk"
        def additionalParams = "-Ditm.dynatrace.enabled=false"

        if (stageName.contains("RC")) {
            buildCommand = "compileReleaseSources assembleRc"
            uploadCommand = "appDistributionUploadRc"
            apkPath = "app/build/outputs/apk/rc/app-rc.apk"
            additionalParams = "-Ditm.dynatrace.enabled=false"
        } else if (stageName == "CT") {
            buildCommand = "assembleCt"
            uploadCommand = "appDistributionUploadCt"
            apkPath = "app/build/outputs/apk/ct/app-ct.apk"
            additionalParams = "-Ditm.dynatrace.enabled=false"
        }

        sh "./gradlew $buildCommand -P build_number=$buildNumber $additionalParams --info --stacktrace"

        return [uploadCommand, apkPath]
    }
}
