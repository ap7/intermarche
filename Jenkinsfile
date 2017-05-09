node {
    def projectName = "app-android-moninter"
    def dockerRegistryUrl = 'dockerhub.sandbox.pfex.digitas.fr/'
    def builderImageName = dockerRegistryUrl + "red/$projectName-builder"

    docker.withTool('docker') {
        withDockerServer([credentialsId: 'docker-server-credentials', uri: 'tcp://itm.docker:2376']) {
            docker.withRegistry('https://' + dockerRegistryUrl, 'docker-registry-credentials') {
#                docker.image(builderImageName).inside {
#                    stage("checkout") {
#                        checkout scm
#                    }

                    stage('Build') {
                        sh "./gradlew clean testDebug assembleDebug --info --stacktrace"
                    }
#                }
            }
        }
    }
}