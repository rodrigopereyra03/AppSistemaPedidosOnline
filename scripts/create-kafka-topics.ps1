# PowerShell script para crear topics de Kafka en Windows

$KAFKA_BOOTSTRAP_SERVER = "localhost:9092"

Write-Host "📋 Creando topics de Kafka..." -ForegroundColor Cyan

# Función para crear topic si no existe
function Create-Topic {
    param(
        [string]$topic,
        [int]$partitions = 3,
        [int]$replication = 1
    )
    
    Write-Host "Creando topic: $topic (partitions: $partitions, replication: $replication)" -ForegroundColor Yellow
    
    $kafkaTopics = Get-Command kafka-topics.bat -ErrorAction SilentlyContinue
    if (-not $kafkaTopics) {
        Write-Host "❌ kafka-topics.bat no encontrado. Asegúrate de tener Kafka instalado." -ForegroundColor Red
        return
    }
    
    & kafka-topics.bat --create `
        --bootstrap-server $KAFKA_BOOTSTRAP_SERVER `
        --topic $topic `
        --partitions $partitions `
        --replication-factor $replication `
        --if-not-exists 2>$null
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Topic $topic creado/verificado" -ForegroundColor Green
    } else {
        Write-Host "⚠️  No se pudo crear $topic (puede que ya exista o Kafka no esté corriendo)" -ForegroundColor Yellow
    }
}

# Topics principales
Create-Topic "order.created.v1" 3 1
Create-Topic "inventory.reserved.v1" 3 1
Create-Topic "inventory.rejected.v1" 3 1
Create-Topic "payment.reserved.v1" 3 1
Create-Topic "payment.rejected.v1" 3 1
Create-Topic "user.validated.v1" 3 1
Create-Topic "user.notfound.v1" 3 1
Create-Topic "order.confirmed.v1" 3 1
Create-Topic "order.cancelled.v1" 3 1
Create-Topic "user.created.v1" 3 1

# Topics DLQ (Dead Letter Queue)
Create-Topic "order.created.v1.dlq" 1 1
Create-Topic "inventory.reserved.v1.dlq" 1 1
Create-Topic "payment.reserved.v1.dlq" 1 1

Write-Host ""
Write-Host "✅ Proceso completado" -ForegroundColor Green
Write-Host ""
Write-Host "📊 Lista de topics:" -ForegroundColor Cyan
& kafka-topics.bat --bootstrap-server $KAFKA_BOOTSTRAP_SERVER --list


