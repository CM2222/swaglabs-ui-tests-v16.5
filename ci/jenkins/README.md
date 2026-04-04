# Jenkins notes

The root `Jenkinsfile` remains the primary Jenkins entry point.

This folder exists to reserve space for future CI helper assets without forcing a multi-file pipeline design immediately.


## Example smoke matrix

A simple CI expansion pattern is to keep the same smoke tag set and fan out only the browser dimension:

```groovy
stage('Smoke matrix') {
    matrix {
        axes {
            axis {
                name 'BROWSER'
                values 'chrome', 'firefox', 'edge'
            }
        }
        stages {
            stage('Run smoke') {
                steps {
                    sh "./mvnw clean verify -Psmoke -Dbrowser=${BROWSER} -Dheadless=true"
                }
            }
        }
    }
}
```

Keep Safari out of the generic matrix unless the agent pool is explicitly macOS-capable.
