$root = $PSScriptRoot
cd $root
Get-Content .env | ForEach-Object { $k, $v = $_ -split '=', 2; if ($v) { Set-Item "env:$k" $v } }
docker compose -f docker-compose.dev.yml up -d
docker start ollama
function Start-Svc($n) { Start-Process powershell -ArgumentList "-NoExit","-Command","`$host.UI.RawUI.WindowTitle='$n'; cd '$root\$n'; .\mvnw.cmd spring-boot:run" }
Start-Svc "discovery-server"
Start-Svc "config-server"
foreach ($i in 1..18) {
  Start-Sleep -Seconds 10
  try { Invoke-RestMethod http://localhost:8888/auth-service/dev -TimeoutSec 40 | Out-Null; break } catch { Write-Host "waiting for config server..." }
}
Start-Svc "auth-service"
Start-Svc "catalog-service"
Start-Svc "order-service"
Start-Svc "ai-service"
Start-Sleep -Seconds 40
Start-Svc "api-gateway"



