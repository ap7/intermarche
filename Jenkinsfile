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
                stage('Build Auto') {
                    when {
                        allOf {
                            branch 'develop'
                            expression { params.type == 'Auto' }
                        }
                    }
                    steps {
                        sh './gradlew clean testProdStoreV2AutoUnitTest assembleProdStoreV2Auto -P build_number=$BUILD_NUMBER crashlyticsUploadDistributionProdStoreV2Auto --info --stacktrace'
                    }
                }
                stage('Build RC Auto') {
                    when {
                        allOf {
                            branch 'release/*'
                            expression { params.type == 'Auto' }
                        }
                    }
                    steps {
                        sh './gradlew clean testProdStoreV2RcUnitTest assembleProdStoreV2Rc -P rc_number=$BUILD_NUMBER crashlyticsUploadDistributionProdStoreV2Rc --info --stacktrace'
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
                        sh "./gradlew clean testProdStoreV2SprintTest assembleProdStoreV2Sprint -P sprint_number=${params.subversion} crashlyticsUploadDistributionProdStoreV2Sprint --info --stacktrace"
                    }
                }
                stage('Build RC') {
                    when { expression { params.type == 'Release' } }
                    steps {
                        sh './gradlew clean testProdStoreV2RcDebugUnitTest assembleProdStoreV2Rc -P rc_number=$BUILD_NUMBER crashlyticsUploadDistributionProdStoreV2Rc --info --stacktrace'
                    }
                }
            }
            post {
                always {
                    sh 'rm -rf .gradle build'
                }
            }
        }
    }
}
