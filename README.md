# AlgoGraph 002 — каталог учебных графов

Класс `pavlov24.GraphExamples` содержит именованные фабрики графов. Каждый
вызов создаёт новый `AdjacencyListGraph`, поэтому пример можно безопасно
передавать в алгоритм, не изменяя исходный шаблон.

## Как получить граф

```java
Graph graph = GraphExamples.create("graph003");
int[] parents = BFS.search(graph, 0);
```

Также доступны методы с именами `graph001DfsTree()` ...
`graph011TopologicalCycle()`.

## Каталог и Mermaid-визуализации

| ID | Назначение | Тип графа |
|---|---|---|
| `graph001` | Дерево для DFS | неориентированный |
| `graph002` | Ветвление и цикл для DFS | неориентированный |
| `graph003` | Уровни для BFS | неориентированный |
| `graph004` | Альтернативные маршруты | ориентированный, веса ≥ 0 |
| `graph005` | Устаревшие записи кучи | ориентированный, веса ≥ 0 |
| `graph006` | Недостижимые вершины | ориентированный, веса ≥ 0 |
| `graph007` | Связная сеть Краскала | неориентированный, взвешенный |
| `graph008` | Минимальный остовный лес | неориентированный, взвешенный |
| `graph009` | Зависимости сборки | ориентированный DAG |
| `graph010` | Параллельные ветви | ориентированный DAG |
| `graph011` | Цикл зависимостей | ориентированный, содержит цикл |

### graph001 — дерево для DFS

```mermaid
graph TD
  v0 --- v1
  v0 --- v2
  v1 --- v3
  v1 --- v4
  v2 --- v5
  v2 --- v6
```

### graph002 — ветвление и цикл для DFS

```mermaid
graph LR
  v0 --- v1
  v0 --- v2
  v1 --- v3
  v2 --- v3
  v2 --- v4
  v3 --- v5
  v4 --- v6
  v5 --- v7
  v6 --- v7
```

### graph003 — уровни для BFS

```mermaid
graph TD
  v0 --- v1
  v0 --- v2
  v0 --- v3
  v1 --- v4
  v1 --- v5
  v2 --- v6
  v3 --- v7
  v3 --- v8
  v5 --- v8
```

### graph004 — маршруты для Дейкстры

```mermaid
graph LR
  v0 -->|4| v1
  v0 -->|1| v2
  v2 -->|2| v1
  v1 -->|1| v3
  v2 -->|5| v3
  v3 -->|3| v4
  v1 -->|10| v4
  v4 -->|2| v5
```

### graph005 — альтернативные маршруты

```mermaid
graph LR
  v0 -->|10| v1
  v0 -->|3| v2
  v2 -->|1| v1
  v2 -->|2| v3
  v3 -->|2| v1
  v1 -->|4| v4
  v3 -->|8| v4
```

### graph006 — недостижимые вершины

```mermaid
graph LR
  v0 -->|3| v1
  v1 -->|4| v2
  v0 -->|10| v2
  v2 -->|2| v3
  v4:::isolated
  v5:::isolated
  classDef isolated fill:#eee,stroke:#777
```

### graph007 — связная сеть для Краскала

```mermaid
graph LR
  v0 ---|4| v1
  v0 ---|1| v2
  v1 ---|2| v2
  v1 ---|5| v3
  v2 ---|3| v3
  v2 ---|8| v4
  v3 ---|2| v4
  v4 ---|1| v5
  v3 ---|7| v5
```

### graph008 — несвязная сеть для Краскала

```mermaid
graph LR
  v0 ---|2| v1
  v1 ---|3| v2
  v0 ---|5| v2
  v3 ---|1| v4
  v4 ---|4| v5
  v3 ---|6| v5
  v6:::isolated
  classDef isolated fill:#eee,stroke:#777
```

### graph009 — зависимости сборки

```mermaid
graph LR
  v0 --> v2
  v0 --> v3
  v1 --> v3
  v1 --> v4
  v2 --> v5
  v3 --> v5
  v4 --> v6
  v5 --> v6
```

### graph010 — параллельные ветви

```mermaid
graph LR
  v0 --> v1
  v0 --> v3
  v2 --> v4
  v2 --> v5
  v4 --> v6
  v5 --> v6
  v6 --> v7
```

### graph011 — цикл зависимостей

```mermaid
graph LR
  v0 --> v1
  v1 --> v2
  v2 --> v3
  v3 --> v1
  v3 --> v4
```

## Быстрая проверка

```java
Graph graph = GraphExamples.create("graph003");
int[] parents = BFS.search(graph, 0);
System.out.println(java.util.Arrays.toString(parents));
```

`graph001`–`graph003` предназначены для DFS/BFS, `graph004`–`graph006` — для
Дейкстры, `graph007`–`graph008` — для Краскала и DSU, `graph009`–`graph011` —
для топологической сортировки.
