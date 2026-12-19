pipeline {
    // Create an agent with this label, JDK 21, Maven 3.9+, and Docker access.
    agent { label 'java21-docker' }

    options {
        timestamps()
        skipDefaultCheckout()
        disableConcurrentBuilds()
    }

    stages {
        stage('Checkout') {

            steps {
                script {
                    def scmVars = checkout scm
                    env.GIT_BRANCH = scmVars.GIT_BRANCH
                    echo "Captured GIT_BRANCH = ${env.GIT_BRANCH}"
                }
            }
        }
        stage('Tool versions') {
            steps {
                sh 'java -version'
                sh 'mvn -version'
                sh 'docker version'
            }
        }
        stage('Build, test and package') {
            // Maven Failsafe runs the *IT tests during verify.
            steps { sh 'mvn -B -ntp clean verify' }
        }
        stage('SonarQube Analysis') {
            steps {
                withCredentials([
                    string(
                        credentialsId: 'sonar-token',
                        variable: 'SONAR_TOKEN'
                    )
                ]) {
                    sh '''
                        mvn -B -ntp \
                          org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                          -Dsonar.projectKey=java-cicd-lab \
                          -Dsonar.host.url=http://127.0.0.1:9000 \
                          -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml \
                          -Dsonar.qualitygate.wait=true
                    '''
                }
            }
        }
        stage('Debug Env') {
            steps {
                sh 'echo "BRANCH_NAME=$BRANCH_NAME | GIT_BRANCH=$GIT_BRANCH"'
            }
        }
        stage('Docker image') {
            when {
                expression {
                    env.BRANCH_NAME == 'main' ||
                    env.GIT_BRANCH == 'origin/main'
                }
            }

            steps {
                sh '''
                    docker build -t task-api:${BUILD_NUMBER} .
                    docker image inspect task-api:${BUILD_NUMBER}
                '''
            }
        }

    }

    post {
        always {
            junit allowEmptyResults: true,
                  testResults: '**/target/surefire-reports/TEST-*.xml,**/target/failsafe-reports/TEST-*.xml'
        }
        success {
            archiveArtifacts artifacts: 'target/task-api-*.jar', fingerprint: true
        }
    }
}
