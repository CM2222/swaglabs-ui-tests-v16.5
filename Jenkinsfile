pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds(abortPrevious: true)
        buildDiscarder(logRotator(numToKeepStr: '20', artifactNumToKeepStr: '20'))
        skipDefaultCheckout()
        skipStagesAfterUnstable()
        timeout(time: 90, unit: 'MINUTES')
    }

    parameters {
        choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge', 'safari'], description: 'Browser for local or remote execution. Safari local execution requires a macOS agent.')
        choice(name: 'EXECUTION_MODE', choices: ['local', 'grid', 'cloud'], description: 'Execution target')
        choice(name: 'ENV', choices: ['qa', 'staging'], description: 'Configuration environment')
        string(name: 'GRID_URL', defaultValue: 'http://localhost:4444', description: 'Grid URL for EXECUTION_MODE=grid')
        string(name: 'REMOTE_URL', defaultValue: '', description: 'Optional explicit remote URL. Leave blank when the framework should derive it from the provider credentials.')
        choice(name: 'REMOTE_PROVIDER', choices: ['', 'browserstack', 'saucelabs'], description: 'Cloud provider identifier when EXECUTION_MODE=cloud')
        booleanParam(name: 'HEADLESS', defaultValue: true, description: 'Headless execution where supported')
        string(name: 'THREADS', defaultValue: '2', description: 'Scenario thread count')
        choice(name: 'TEST_SCOPE', choices: ['smoke', 'regression', 'custom'], description: 'Standard suite selector. Use custom only when TAGS is a custom Cucumber expression.')
        string(name: 'TAGS', defaultValue: '@smoke', description: 'Used only when TEST_SCOPE=custom. Example: @checkout and not @ignore')
        booleanParam(name: 'RUN_SECURITY_SCAN', defaultValue: false, description: 'Enable OWASP dependency-check during the Maven build')
        string(name: 'BROWSERSTACK_CREDENTIALS_ID', defaultValue: '', description: 'Optional Jenkins username/password credential id for BrowserStack')
        string(name: 'SAUCE_CREDENTIALS_ID', defaultValue: '', description: 'Optional Jenkins username/password credential id for Sauce Labs')
    }

    environment {
        MAVEN_CMD = './mvnw --batch-mode --no-transfer-progress'
    }

    stages {
        stage('Checkout') {
            steps {
                deleteDir()
                checkout scm
                sh 'chmod +x mvnw scripts/*.sh || true'
            }
        }

        stage('Validate inputs') {
            steps {
                script {
                    if (!(params.THREADS ==~ /\d+/) || params.THREADS.toInteger() < 1) {
                        error('THREADS must be a positive integer.')
                    }

                    if (params.EXECUTION_MODE == 'grid' && !params.GRID_URL?.trim()) {
                        error('GRID_URL is required when EXECUTION_MODE=grid.')
                    }

                    if (params.EXECUTION_MODE == 'cloud' && !params.REMOTE_PROVIDER?.trim() && !params.REMOTE_URL?.trim()) {
                        error('Provide REMOTE_PROVIDER or REMOTE_URL when EXECUTION_MODE=cloud.')
                    }

                    if (params.TEST_SCOPE == 'custom' && !params.TAGS?.trim()) {
                        error('TAGS must be provided when TEST_SCOPE=custom.')
                    }

                    def provider = params.REMOTE_PROVIDER?.trim()?.toLowerCase()
                    def hasBrowserStackEnv = env.BROWSERSTACK_USERNAME?.trim() && env.BROWSERSTACK_ACCESS_KEY?.trim()
                    def hasSauceEnv = env.SAUCE_USERNAME?.trim() && env.SAUCE_ACCESS_KEY?.trim()

                    if (params.EXECUTION_MODE == 'cloud' && !params.REMOTE_URL?.trim()) {
                        if (provider == 'browserstack' && !params.BROWSERSTACK_CREDENTIALS_ID?.trim() && !hasBrowserStackEnv) {
                            error('BrowserStack cloud execution requires REMOTE_URL or BrowserStack credentials. Configure BROWSERSTACK_CREDENTIALS_ID or inject BROWSERSTACK_USERNAME/BROWSERSTACK_ACCESS_KEY on the agent.')
                        }
                        if (provider == 'saucelabs' && !params.SAUCE_CREDENTIALS_ID?.trim() && !hasSauceEnv) {
                            error('Sauce Labs cloud execution requires REMOTE_URL or Sauce credentials. Configure SAUCE_CREDENTIALS_ID or inject SAUCE_USERNAME/SAUCE_ACCESS_KEY on the agent.')
                        }
                    }

                    def selector = params.TEST_SCOPE == 'custom' ? params.TAGS.trim() : "@${params.TEST_SCOPE}"
                    currentBuild.displayName = "#${env.BUILD_NUMBER} ${params.EXECUTION_MODE} ${params.BROWSER} ${selector}"
                    currentBuild.description = "env=${params.ENV}, threads=${params.THREADS}, securityScan=${params.RUN_SECURITY_SCAN}"
                }
            }
        }

        stage('Preflight') {
            options {
                timeout(time: 10, unit: 'MINUTES')
            }
            steps {
                sh './scripts/validate-repo.sh --ci'
            }
        }

        stage('Build and test') {
            options {
                timeout(time: 75, unit: 'MINUTES')
            }
            steps {
                script {
                    def provider = params.REMOTE_PROVIDER?.trim()?.toLowerCase()
                    def selector = params.TEST_SCOPE == 'custom' ? params.TAGS.trim() : "@${params.TEST_SCOPE}"
                    def mavenProfiles = []
                    if (params.RUN_SECURITY_SCAN) {
                        mavenProfiles << 'security-scan'
                    }
                    if (params.EXECUTION_MODE == 'cloud') {
                        mavenProfiles << 'cloud'
                    }
                    def profileArg = mavenProfiles ? "-P${mavenProfiles.join(',')}" : ''

                    def command = ''
                    if (params.EXECUTION_MODE == 'grid') {
                        command = """
                            set -eu
                            GRID_BROWSER='${params.BROWSER}' \\
                            GRID_URL='${params.GRID_URL}' \\
                            GRID_THREADS='${params.THREADS}' \\
                            ./scripts/run-grid.sh ${profileArg} \\
                              -Denv='${params.ENV}' \\
                              -Dheadless='${params.HEADLESS}' \\
                              -Dcucumber.filter.tags='${selector}' \\
                              -Dci=true
                        """.stripIndent()
                    } else {
                        command = """
                            set -eu
                            ${env.MAVEN_CMD} clean verify ${profileArg} \\
                              -Dbrowser='${params.BROWSER}' \\
                              -Dexecution.mode='${params.EXECUTION_MODE}' \\
                              -Dgrid.url='${params.GRID_URL}' \\
                              -Dremote.url='${params.REMOTE_URL}' \\
                              -Dremote.provider='${provider}' \\
                              -Dheadless='${params.HEADLESS}' \\
                              -Dthreads='${params.THREADS}' \\
                              -Denv='${params.ENV}' \\
                              -Dcucumber.filter.tags='${selector}' \\
                              -Dci=true
                        """.stripIndent()
                    }

                    def executeBuild = {
                        sh label: 'Run Maven verify', script: command
                    }

                    if (params.EXECUTION_MODE == 'cloud' && provider == 'browserstack' && params.BROWSERSTACK_CREDENTIALS_ID?.trim()) {
                        withCredentials([usernamePassword(credentialsId: params.BROWSERSTACK_CREDENTIALS_ID.trim(), usernameVariable: 'BROWSERSTACK_USERNAME', passwordVariable: 'BROWSERSTACK_ACCESS_KEY')]) {
                            executeBuild()
                        }
                    } else if (params.EXECUTION_MODE == 'cloud' && provider == 'saucelabs' && params.SAUCE_CREDENTIALS_ID?.trim()) {
                        withCredentials([usernamePassword(credentialsId: params.SAUCE_CREDENTIALS_ID.trim(), usernameVariable: 'SAUCE_USERNAME', passwordVariable: 'SAUCE_ACCESS_KEY')]) {
                            executeBuild()
                        }
                    } else {
                        executeBuild()
                    }
                }
            }
        }

        stage('Validate outputs') {
            steps {
                sh '''
                    set -eu
                    test -d target/failsafe-reports
                    find target/failsafe-reports -maxdepth 1 -name '*.xml' -print -quit | grep -q .
                    test -f target/allure-results/environment.properties
                '''
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/cucumber-reports/*.xml,target/rerun-cucumber-reports/*.xml,target/failsafe-reports/*.xml,target/surefire-reports/*.xml'
            archiveArtifacts allowEmptyArchive: true, artifacts: 'target/failsafe-reports/**/*,target/surefire-reports/**/*,target/cucumber-reports/**/*,target/rerun-cucumber-reports/**/*,target/allure-results/**/*,target/screenshots/**/*,target/dependency-check-report.*,target/dependency-check-report/**/*', fingerprint: true
        }
        cleanup {
            deleteDir()
        }
    }
}
