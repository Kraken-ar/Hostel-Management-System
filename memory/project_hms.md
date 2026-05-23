---
name: SoftTechnology HMS project
description: Enterprise hotel management system built at C:\Hostel manager
type: project
---

Complete JavaFX + SQLite hotel management system generated at `C:\Hostel manager`.

**Why:** User requested a full enterprise HMS with 10 modules.

**How to apply:** When the user asks to run or modify this project, note that Java 8 is in PATH but the project requires JDK 21 (`C:\Program Files\openlogic-openjdk-21.0.3+9-windows-x64`). Must set JAVA_HOME before running Maven.

Run command:
```bash
export JAVA_HOME="C:/Program Files/openlogic-openjdk-21.0.3+9-windows-x64"
export PATH="$JAVA_HOME/bin:$PATH"
mvn javafx:run
```

Default credentials: admin / admin123
DB stored at: %USERPROFILE%\.softtechnology-hms\hms.db
