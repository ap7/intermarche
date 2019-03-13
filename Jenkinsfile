def exec(container, cmd) {
    sh "docker exec -i ${container.id} sh -c \"$cmd\""
}

node {
    properties([[$class: 'BuildDiscarderProperty', strategy: [$class: 'LogRotator', daysToKeepStr: '21', numToKeepStr: '30']]]);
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
                        exec(c, "./gradlew clean jenkinsTest assembleBetaCrashlyticsLatest --info --stacktrace")
                    }

//                    if (branchName == "develop") {
                        stage('Deploy') {
                            exec(c, "./gradlew crashlyticsUploadDistributionBetaCrashlyticsLatest")
                        }
//                    }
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
