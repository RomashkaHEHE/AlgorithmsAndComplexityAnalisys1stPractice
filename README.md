# Распознавание стрелок

[Шаблон Павлова](https://gitverse.ru/pavlov24/arrow-recognition-student) · [Формулы](TRAINING_ALGORITHMS.md)

Сборка из корня: `mvn package`. Запуск: `java -cp target/classes pavlov24.ArrowRecognitionApp`.

Проверка обучения в PowerShell: `java -ea -cp "target/classes;target/test-classes" CheckTraining`.

Восстановлены инициализация весов, прямой и обратный проходы, накопление градиентов, SGD и обучение по мини-пакетам. Интерфейс и наборы данных из шаблона.

## Состав

- `src/main/java/pavlov24/data/` — готовые классы примеров, классов стрелок, наборов и CSV-генератора.
- `src/main/java/pavlov24/training/` — нейросеть и обучение по эпохам.
- `src/main/java/pavlov24/ui/` — готовое Swing-приложение, поле `16×16`, графики и матрицы весов.
- `data/arrows-train.csv` — 640 примеров для обучения.
- `data/arrows-test.csv` — 160 примеров для проверки.
- `TRAINING_ALGORITHMS.md` — формулы, псевдошаги алгоритмов и порядок реализации.
