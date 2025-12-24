# Debug script to check database contents
$dbPath = "A:\Projects\VS - Code\Building\cloud-loadbalance\loadbalancer.db"

Write-Host "`n==== USERS_CACHE TABLE ====" -ForegroundColor Cyan
java -cp "C:\Users\siddh\.m2\repository\org\xerial\sqlite-jdbc\3.42.0.0\sqlite-jdbc-3.42.0.0.jar" org.sqlite.JDBC "jdbc:sqlite:$dbPath" "SELECT * FROM users_cache;"

Write-Host "`n==== FOLDERS TABLE ====" -ForegroundColor Cyan
java -cp "C:\Users\siddh\.m2\repository\org\xerial\sqlite-jdbc\3.42.0.0\sqlite-jdbc-3.42.0.0.jar" org.sqlite.JDBC "jdbc:sqlite:$dbPath" "SELECT * FROM folders;"

Write-Host "`n==== FILES TABLE ====" -ForegroundColor Cyan
java -cp "C:\Users\siddh\.m2\repository\org\xerial\sqlite-jdbc\3.42.0.0\sqlite-jdbc-3.42.0.0.jar" org.sqlite.JDBC "jdbc:sqlite:$dbPath" "SELECT file_id, filename, owner_id, folder_id FROM files;"
