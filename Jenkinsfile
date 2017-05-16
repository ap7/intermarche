def exec(container, cmd) {
    sh "docker exec -i ${container.id} sh -c \"$cmd\""
}

node {
    def projectName = "app-android-moninter"
    def dockerRegistryUrl = 'dockerhub.sandbox.pfex.digitas.fr/'
    def builderImageName = dockerRegistryUrl + "red/$projectName-builder"

    stage("checkout"){
        checkout scm
    }

    docker.withTool('docker') {
        withDockerServer([credentialsId: 'docker-server-credentials', uri: 'tcp://itm.docker:2376']) {
            docker.withRegistry('https://' + dockerRegistryUrl, 'docker-registry-credentials') {
                docker.image(builderImageName).withRun('-i -w /source -v ${WORKSPACE}:/source -v /usr/local/share/configs/docker/ssl:/etc/docker -e DOCKER_TLS_VERIFY="1" -e DOCKER_CERT_PATH=/etc/docker --add-host itm.docker:172.17.0.1 -e DOCKER_HOST=tcp://itm.docker:2376 --entrypoint sh') { c ->
                    stage('building code and docker image') {
                        sh "docker exec -i ${c.id} sh -c \"./gradlew clean testDebug assembleDebug --info --stacktrace\""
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