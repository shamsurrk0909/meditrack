# Setup Instructions

1. Installed OpenJDK 27 (Oracle OpenJDK 27.0.1.1) and configured it in IntelliJ under **File → Project Structure → Platform Settings → SDKs**.
2. Verified the toolchain in the PowerShell terminal with `java -version` and `javac -version`.
3. From the project root (`meditrack`), compile and run as shown in the README:

   ```powershell
   javac -d out (Get-ChildItem -Recurse -Filter *.java).FullName
   java -cp out com.airtribe.meditrack.test.TestRunner
   java -cp out com.airtribe.meditrack.Main
   ```

JDK = JRE plus development tools (javac, javadoc). JRE = JVM plus core libraries.

## Screenshots

![JDK in Project Structure](screenshots/setup-sdk.png)

*JDK configured in IntelliJ Project Structure → SDKs.*

![java -version and javac -version](screenshots/setup-java-version.png)

*Java and javac versions in the IntelliJ Terminal.*

![TestRunner output](screenshots/tests.png)

*Manual TestRunner — all tests passed, exit code 0.*