# Third-party dependencies

The original project source belongs to its author. This delivery does not assign a new open-source license to that source.
Bundled dependencies retain their own licenses. They are included so the coursework can run and be tested offline.

| Artifact | Version | License / notice location | Official source |
|---|---|---|---|
| SQLite JDBC | 3.46.1.0 | Apache 2.0 and bundled Zentus notice under `licenses/sqlite-jdbc-3.46.1.0/` | https://github.com/xerial/sqlite-jdbc |
| SQLite native engine (inside driver) | Bundled by SQLite JDBC | SQLite public domain; driver license notices retained | https://www.sqlite.org/copyright.html |
| SLF4J API / NOP | 1.7.36 | MIT, `licenses/slf4j/LICENSE.txt` | https://www.slf4j.org/license.html |
| JUnit Platform standalone | 1.10.3 | EPL 2.0 plus bundled component notices under `licenses/junit-platform-console-standalone-1.10.3/` | https://junit.org/junit5/ |

Binary artifacts were downloaded from HTTPS Maven Central at `https://repo.maven.apache.org/maven2/`:

- `org/xerial/sqlite-jdbc/3.46.1.0/sqlite-jdbc-3.46.1.0.jar`
- `org/slf4j/slf4j-api/1.7.36/slf4j-api-1.7.36.jar`
- `org/slf4j/slf4j-nop/1.7.36/slf4j-nop-1.7.36.jar`
- `org/junit/platform/junit-platform-console-standalone/1.10.3/junit-platform-console-standalone-1.10.3.jar`

SLF4J's license text was obtained from its v_1.7.36 source tag. Other notices were extracted from the bundled JARs.
Pinned versions provide reproducibility; they are not a claim to be the latest versions or a security audit.
No Java runtime, IntelliJ distribution or Maven distribution is bundled. Their licenses remain with their suppliers.
`SHA256SUMS.txt` records local integrity hashes of the application and library JARs.
