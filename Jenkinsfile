pipeline {
    agent any

    tools {
        maven 'maven'
    }

    stages {
        stage('Git Clone') {
            steps {
                script {
                    checkout([$class: 'GitSCM',
                        branches: [[name: 'main']],
                        userRemoteConfigs: [[url: 'https://github.com/agdouz/TP-30-Pipeline-CICD-Jenkins-GitHub-Docker-Ngrok.git']]
                    ])
                }
            }
        }

        stage('Build') {
            steps {
                dir('POV-JAVA') {
                    bat 'mvn clean install'
                }
            }
        }

        stage('Create Docker Image') {
            steps {
                dir('POV-JAVA') {
                    bat 'docker build -t agdouz/pos .'
                }
            }
        }

        stage('Run') {
            steps {
                script {
                    bat 'docker rm -f test-pos 2>nul || exit /b 0'
                    bat 'docker run --name test-pos -d -p 8585:8282 agdouz/pos'
                }
            }
        }
    }

    post {
        success {
            echo 'Pipeline CI/CD exécuté avec succès : application déployée sur http://localhost:8585'
        }
        failure {
            echo 'Échec du pipeline CI/CD. Vérifier les logs Jenkins (Stage View / Console Output).'
        }
    }
}

