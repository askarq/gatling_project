# Gatling Project — API Load Testing with x2i → InfluxDB

Нагрузочное тестирование API эмулятора Kafka (out/rs) с отправкой сырых метрик в InfluxDB через [x2i](https://github.com/perfana/x2i).

## Симуляции

| Класс | Описание |
|-------|----------|
| `mypackage.ApiToKafkaParallelSimulation` | `/api/emulate/out` и  `/api/emulate/rs`|


## Быстрый старт

### Debug-режим (1 пользователь, 1 итерация)

```bash
./mvnw gatling:test -Dgatling.simulationClass=mypackage.ApiToKafkaParallelSimulation -Dload=debug
```

### Load-режим (нарастающая нагрузка)

```bash
./mvnw gatling:test -Dgatling.simulationClass=mypackage.ApiToKafkaParallelSimulation
```

### С отправкой метрик в InfluxDB через x2i

```bash
./run-with-x2i.sh mypackage.ApiToKafkaParallelSimulation
```

Или вручную в два шага:

```bash
# Терминал 1: запустить x2i (ждёт results)
x2i /app/gatling/target/gatling -a http://201.50.100.47:8086 -b gatling -d -l ./log/x2i.log

# Терминал 2: запустить Gatling
./mvnw gatling:test -Dgatling.simulationClass=mypackage.ApiToKafkaParallelSimulation
```

### Debug с метриками

```bash
./run-with-x2i.sh mypackage.ApiToKafkaParallelSimulation debug
```

## Архитектура

```
Gatling (Maven) ──simulation.log──▶ x2i ──HTTP──▶ InfluxDB
```

- Gatling пишет сырые данные в `target/gatling/<simulation>-<timestamp>/simulation.log`
- x2i парсит лог и отправляет point'ы в InfluxDB (requests, groups, users, errors, tests)
- `gatling.conf`: `writers = [console, file]` — file writer обязателен для x2i

