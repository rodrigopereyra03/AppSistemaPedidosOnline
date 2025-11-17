#!/bin/bash

# Script para crear los topics de Kafka necesarios
# Requiere que Kafka esté corriendo

KAFKA_BOOTSTRAP_SERVER="localhost:9092"

echo "📋 Creando topics de Kafka..."

# Función para crear topic si no existe
create_topic() {
    local topic=$1
    local partitions=${2:-3}
    local replication=${3:-1}
    
    echo "Creando topic: $topic (partitions: $partitions, replication: $replication)"
    
    kafka-topics.sh --create \
        --bootstrap-server $KAFKA_BOOTSTRAP_SERVER \
        --topic $topic \
        --partitions $partitions \
        --replication-factor $replication \
        --if-not-exists 2>/dev/null
    
    if [ $? -eq 0 ]; then
        echo "✅ Topic $topic creado/verificado"
    else
        echo "⚠️  No se pudo crear $topic (puede que ya exista o Kafka no esté corriendo)"
    fi
}

# Topics principales
create_topic "order.created.v1" 3 1
create_topic "inventory.reserved.v1" 3 1
create_topic "inventory.rejected.v1" 3 1
create_topic "payment.reserved.v1" 3 1
create_topic "payment.rejected.v1" 3 1
create_topic "user.validated.v1" 3 1
create_topic "user.notfound.v1" 3 1
create_topic "order.confirmed.v1" 3 1
create_topic "order.cancelled.v1" 3 1
create_topic "user.created.v1" 3 1

# Topics DLQ (Dead Letter Queue)
create_topic "order.created.v1.dlq" 1 1
create_topic "inventory.reserved.v1.dlq" 1 1
create_topic "payment.reserved.v1.dlq" 1 1

echo ""
echo "✅ Proceso completado"
echo ""
echo "📊 Lista de topics:"
kafka-topics.sh --bootstrap-server $KAFKA_BOOTSTRAP_SERVER --list


