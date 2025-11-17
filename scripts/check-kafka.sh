#!/bin/bash

echo "🔍 Verificando estado de Kafka..."

# Verificar si Kafka está corriendo
if ! nc -z localhost 9092 2>/dev/null; then
    echo "❌ Kafka no está corriendo en localhost:9092"
    echo ""
    echo "Para iniciar Kafka:"
    echo "1. Si usas Docker: docker-compose up -d kafka"
    echo "2. Si lo instalaste localmente:"
    echo "   - Zookeeper: bin/zookeeper-server-start.sh config/zookeeper.properties"
    echo "   - Kafka: bin/kafka-server-start.sh config/server.properties"
    exit 1
else
    echo "✅ Kafka está corriendo en localhost:9092"
fi

# Verificar topics (requiere kafka-topics.sh en PATH)
if command -v kafka-topics.sh &> /dev/null; then
    echo ""
    echo "📋 Topics existentes:"
    kafka-topics.sh --bootstrap-server localhost:9092 --list 2>/dev/null || echo "   No se pudieron listar topics"
else
    echo ""
    echo "ℹ️  kafka-topics.sh no está en PATH. Para verificar topics manualmente:"
    echo "   kafka-topics.sh --bootstrap-server localhost:9092 --list"
fi

echo ""
echo "✅ Kafka está listo para usar"


