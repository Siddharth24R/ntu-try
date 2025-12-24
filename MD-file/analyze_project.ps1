Write-Host "
========================================" -ForegroundColor Cyan
Write-Host "PROJECT STRUCTURE ANALYSIS" -ForegroundColor Cyan
Write-Host "========================================
" -ForegroundColor Cyan
Write-Host "=== 1. PROJECT FILES ===" -ForegroundColor Green
tree /F /A src
Write-Host "
=== 2. JAVA CLASSES ===" -ForegroundColor Yellow
Get-ChildItem -Recurse -Filter "*.java" | ForEach-Object {
    $content = Get-Content $_.FullName -Raw
    if ($content -match "public class (\w+)") {
        Write-Host "$($_.FullName) -> Class: $($matches[1])" -ForegroundColor White
    }
}
Write-Host "
=== 3. FXML FILES ===" -ForegroundColor Magenta
Get-ChildItem -Recurse -Filter "*.fxml" | ForEach-Object {
    Write-Host $_.FullName -ForegroundColor White
}
Write-Host "
=== 4. NOTE-RELATED FILES ===" -ForegroundColor Red
Get-ChildItem -Recurse | Where-Object { $_.Name -like "*Note*" } | ForEach-Object {
    Write-Host $_.FullName -ForegroundColor White
}
Write-Host "
=== 5. DATABASE MODELS ===" -ForegroundColor Cyan
if (Test-Path "src\main\java\com\cloudfilesystem\model\") {
    Get-ChildItem "src\main\java\com\cloudfilesystem\model\" -Filter "*.java" | ForEach-Object {
        Write-Host "Model: $($_.Name)" -ForegroundColor White
    }
}
Write-Host "
=== 6. DAO CLASSES ===" -ForegroundColor Green
if (Test-Path "src\main\java\com\cloudfilesystem\dao\") {
    Get-ChildItem "src\main\java\com\cloudfilesystem\dao\" -Filter "*.java" | ForEach-Object {
        Write-Host "DAO: $($_.Name)" -ForegroundColor White
    }
}
Write-Host "
=== 7. CONTROLLERS ===" -ForegroundColor Yellow
if (Test-Path "src\main\java\com\cloudfilesystem\controller\") {
    Get-ChildItem "src\main\java\com\cloudfilesystem\controller\" -Filter "*.java" | ForEach-Object {
        Write-Host "Controller: $($_.Name)" -ForegroundColor White
    }
}
Write-Host "
========================================" -ForegroundColor Cyan
Write-Host "ANALYSIS COMPLETE" -ForegroundColor Cyan
Write-Host "========================================
" -ForegroundColor Cyan
