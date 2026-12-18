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
            steps { checkout scm }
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
        stage('Docker image') {
            when { branch 'main' }
            steps { sh 'docker build -t task-api:${BUILD_NUMBER} .' }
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
