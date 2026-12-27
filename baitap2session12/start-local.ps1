$ErrorActionPreference = 'Stop'
$ports = [Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners().Port
if (55443 -notin $ports) {
    $db = Join-Path $env:LOCALAPPDATA 'MicroservicesExercises\session11-baitap1-medicines'
    $pg = Start-Process -FilePath "$env:ProgramFiles\PostgreSQL\18\bin\pg_ctl.exe" -WorkingDirectory $db -WindowStyle Hidden -PassThru -ArgumentList 'start -D pgdata -l server.log -o "-h 127.0.0.1 -p 55443" -w -t 20'
    if (-not $pg.WaitForExit(25000) -or $pg.ExitCode -ne 0) { throw 'PostgreSQL startup failed' }
}
if (9092 -notin $ports) {
    $startKafka = Join-Path $PSScriptRoot '..\baitap1session10\start-kafka.ps1'
    if (!(Test-Path -LiteralPath $startKafka)) { throw 'Start Kafka at 127.0.0.1:9092 first.' }
    & $startKafka
}
