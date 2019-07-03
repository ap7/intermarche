pipeline {
    agent none
    parameters {
        choice(name: 'type', choices: ['Auto', 'Sprint', 'Release'], description: 'Type of build')
        string(defaultValue: "", description: 'The number of the sub version (Integer) => S1, S2, RC1, RC2, ...', name: 'subversion')
    }
    stages {
        stage('Build') {
            agent {
                    docker {
                        image 'registry-red.mousquetaires.com/red/app-android-moninter-builder'
                        registryUrl 'https://registry-red.mousquetaires.com'
                        registryCredentialsId 'docker-stime-registry-credentials'
                        args '-u root'
                    }
            }
            stages {
                stage('Build Auto Develop') {
                    when {
                        allOf {
                            branch 'develop'
                            expression { params.type == 'Auto' }
                        }
                    }
                    steps {
                        sh './gradlew clean testProdStoreV1AutoUnitTest assembleProdStoreV1Auto -P build_number=$BUILD_NUMBER crashlyticsUploadDistributionProdStoreV1Auto --info --stacktrace'
                    }
                }
                stage('Build') {
                    when {
                        allOf {
                            branch 'release/*'
                            expression { params.type == 'Auto' }
                        }
                    }
                    steps {
                        sh './gradlew clean testProdStoreV1RcUnitTest assembleProdStoreV1Rc -P rc_number=$BUILD_NUMBER crashlyticsUploadDistributionProdStoreV1Rc --info --stacktrace'
                    }
                }
                stage('Build') {
                    when {
                        allOf {
                            branch 'develop'
                            expression { params.type == 'Sprint' }
                        }
                    }
                    steps {
                        sh "./gradlew clean testProdStoreV1SprintTest assembleProdStoreV1Sprint -P sprint_number=${params.subversion} crashlyticsUploadDistributionProdStoreV1Sprint --info --stacktrace"
                    }
                }
                stage('Build') {
                    when { expression { params.type == 'Release' } }
                    steps {
                        sh './gradlew clean testProdStoreV1RcDebugUnitTest assembleProdStoreV1Rc -P rc_number=$BUILD_NUMBER crashlyticsUploadDistributionProdStoreV1Rc --info --stacktrace'
                    }
                }
            }
        }
    }
}
