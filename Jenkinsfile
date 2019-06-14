def exec(container, cmd) {
    sh "docker exec -i ${container.id} sh -c \"$cmd\""
}

node {
    properties([[$class: 'BuildDiscarderProperty', strategy: [$class: 'LogRotator', daysToKeepStr: '21', numToKeepStr: '30']]]);
    def types = ['Auto', 'Sprint', 'Release']
    properties([[$class: 'RebuildSettings', autoRebuild: false, rebuildDisabled: false],
                parameters([
                        choice(
                                name: 'type',
                                choices: types,
                                description: 'Type of build'
                        ),
                        string(
                                defaultValue: "",
                                description: 'The number of the sub version (Integer) => S1, S2, RC1, RC2, ...',
                                name: 'subversion')
                ])
    ]
    )
    def branchName = "${env.BRANCH_NAME}"
    def projectName = "app-android-moninter"
    def dockerRegistryUrl = 'registry-red.mousquetaires.com/'
    def builderImageName = dockerRegistryUrl + "red/$projectName-builder"

    stage("checkout") {
        checkout scm
    }

    docker.withTool('docker') {
        withDockerServer([credentialsId: 'docker-server-credentials', uri: 'tcp://itm.docker:2376']) {
            docker.withRegistry('https://' + dockerRegistryUrl, 'docker-stime-registry-credentials') {
                docker.image(builderImageName).withRun('-i -w /source -v ${WORKSPACE}:/source -v /usr/local/share/configs/docker/ssl:/etc/docker -e DOCKER_TLS_VERIFY="1" -e DOCKER_CERT_PATH=/etc/docker --add-host itm.docker:172.17.0.1 -e DOCKER_HOST=tcp://itm.docker:2376 --entrypoint sh') { c ->

                    stage('Build') {
                        if ("${params.type}" == "Auto") {
                            if (branchName == "develop") {
                                //Build latest Debug
                                // vX.X.X#jenkinsBuild
                                exec(c, "./gradlew clean testProdStoreV1AutoUnitTest assembleProdStoreV1Auto -P build_number=${env.BUILD_NUMBER} crashlyticsUploadDistributionProdStoreV1Auto --info --stacktrace")

                            } else if (branchName.startsWith("release")) {
                                // Build RC Debug
                                // vX.X.X#RCX
                                // env variable
                                exec(c, "./gradlew clean testProdStoreV1RcUnitTest assembleProdStoreV1Rc -P rc_number=${env.BUILD_NUMBER} crashlyticsUploadDistributionProdStoreV1Rc --info --stacktrace")
                            }

                        } else if ("${params.type}" == "Sprint") {
                            if (branchName == "develop") {
                                //Build Sprint Debug
                                // env variable
                                exec(c, "./gradlew clean testProdStoreV1SprintTest assembleProdStoreV1Sprint -P sprint_number=${params.subversion} crashlyticsUploadDistributionProdStoreV1Sprint --info --stacktrace")
                            }

                        } else if ("${params.type}" == "Release") {
                            //Build Release candidate
                            // vX.X.X#RCX
                            // env variable
                            exec(c, "./gradlew clean testProdStoreV1RcDebugUnitTest assembleProdStoreV1Rc -P rc_number=${env.BUILD_NUMBER} crashlyticsUploadDistributionProdStoreV1Rc --info --stacktrace")
                        }
                    }

                }
            }
        }
    }


    stage("Clean Workspace") {
        dir("$WORKSPACE") {
            deleteDir()
        }
    }
}
