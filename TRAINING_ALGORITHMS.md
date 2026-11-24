# Алгоритмы для восстановления

В проекте сохранены интерфейс, синтетические данные, отображение метрик и структура классов. Вычислительная часть разделена на небольшие классы: сначала реализуются независимые математические операции, затем они подключаются к сети, тренеру эпохи и фасаду приложения. В реализациях методов оставлены TODO и временные заглушки. Для сборки и запуска нужен JDK 17+ и Maven 3.8+.

## Диаграмма классов и зависимостей

Стрелка означает «класс слева использует класс справа». Реализация идёт в обратном направлении стрелок — от независимых классов к тем, которые их соединяют.

```mermaid
classDiagram
    ArrowRecognitionFrame --> ArrowRecognizer
    ArrowRecognitionFrame --> BackpropWalkthroughPanel
    ArrowRecognizer --> DenseNeuralNetwork
    ArrowRecognizer --> EpochTrainer
    ArrowRecognizer --> ClassifierEvaluator
    EpochTrainer --> DenseNeuralNetwork
    ClassifierEvaluator --> DenseNeuralNetwork
    ClassifierEvaluator --> CategoricalCrossEntropy
    DenseNeuralNetwork --> WeightInitializer
    DenseNeuralNetwork --> DenseLayerMath
    DenseNeuralNetwork --> ActivationFunctions
    DenseNeuralNetwork --> Softmax
    DenseNeuralNetwork --> CategoricalCrossEntropy
    DenseNeuralNetwork --> SgdOptimizer
    DenseNeuralNetwork --> NetworkWeights
    BackpropWalkthroughPanel --> BackpropPhase
    BackpropWalkthroughPanel --> BackpropWalkthroughPresenter
    BackpropWalkthroughPanel --> BackpropExample
    TinyNetworkDiagram --> BackpropExample
    TinyNetworkDiagram --> BackpropPhase
```

`ClassifierEvaluator` уже готов: он нужен для графиков и проверки качества, но не относится к восстановлению обучения. UI тоже готов. `BackpropExample` — отдельная численная модель учебного примера `2→2→1`; состояние этапов и их визуальное представление размещены в `ui.BackpropPhase`, `BackpropWalkthroughPresenter` и `BackpropWalkthroughPanel`.

## Топологический порядок реализации

1. **`ActivationFunctions`** — sigmoid и производная через активацию.
2. **`WeightInitializer`** — воспроизводимая инициализация весов по seed.
3. **`DenseLayerMath`** — аффинный слой, накопление градиента весов и передача delta назад.
4. **`Softmax`** — преобразование логитов в вероятности.
5. **`CategoricalCrossEntropy`** — loss правильного класса и `p−oneHot(y)`.
6. **`SgdOptimizer`** — применение обновления к векторам и матрицам.
7. **`DenseNeuralNetwork`** — собрать прямой проход и batch-backprop из готовых функций.
8. **`EpochTrainer`** — перемешать данные, нарезать mini-batch-и и вызвать `trainBatch`.
9. **`ArrowRecognizer` и UI** — уже готовы; связывают реализованные части и показывают результат.

Первые шесть классов независимы и могут быть реализованы в любом порядке. Нумерация — рекомендуемый учебный маршрут от функций и циклов к связанным вычислениям. После шага 7 можно проверить предсказание, после шага 8 — полный цикл обучения.

Пакет `pavlov24.training` содержит следующие TODO:

1. `ActivationFunctions.sigmoid`, `sigmoidDerivativeFromOutput` — активация и производная.
2. `WeightInitializer.fillGaussian` — начальные веса.
3. `DenseLayerMath.affine`, `accumulateWeightGradient`, `propagateDelta` — вычисления слоя.
4. `Softmax.probabilities` — логиты в вероятности.
5. `CategoricalCrossEntropy.loss`, `logitsGradient` — функция потерь и выходная delta.
6. `SgdOptimizer.update` — обновление векторов и матриц.
7. `DenseNeuralNetwork.trainBatch` — собрать forward, loss, обратный проход и обновление.
8. `EpochTrainer.trainEpoch` — перемешивание и обработка mini-batch-ей.

## Размеры сети

На вход поступают 256 пикселей. Скрытый слой содержит 32 нейрона, выходной — четыре класса:

$$
256\longrightarrow32\longrightarrow4.
$$

Матрица весов входного слоя имеет размер `256×32`, bias скрытого слоя — `32`; матрица выходного слоя — `32×4`, bias выходного слоя — `4`. Для mini-batch размера `B` формы основных значений такие:

| Значение | Размер |
|---|---:|
| `X` | `B×256` |
| `Z₁`, `A₁` | `B×32` |
| `W₁` | `256×32` |
| `Z₂`, `P`, `Y`, `Δ₂` | `B×4` |
| `W₂` | `32×4` |

В данном Java-коде отдельный пример считается одномерными массивами, а batch gradients накапливаются циклами. Это эквивалентно матричным формулам.

## 1. Инициализация параметров

Создайте `Random` с переданным seed, чтобы одинаковый seed давал одинаковую модель. Bias оставьте нулевыми. Для каждой матрицы весов сгенерируйте значения из нормального распределения и умножьте на масштаб:

$$
W_1[i,h]\sim\mathcal{N}(0,1)\sqrt{\frac{2}{inputSize+hiddenSize}},\qquad
W_2[h,o]\sim\mathcal{N}(0,1)\sqrt{\frac{2}{hiddenSize+outputSize}}.
$$

В Java метод генерации нормального значения у `Random` — `nextGaussian()`.

## 2. Функция активации

Для каждого скрытого нейрона примените sigmoid:

$$
\sigma(z)=\frac{1}{1+e^{-z}}.
$$

Желательно вычислять её устойчиво: для `z≥0` использовать `1/(1+exp(-z))`, а для `z<0` — `exp(z)/(1+exp(z))`. Производная через уже вычисленную активацию `a`:

$$
\sigma'(z)=a(1-a).
$$

## 3. Прямой проход и softmax

Для одного изображения `x` вычислите скрытый слой:

$$
z_{1,h}=b_{1,h}+\sum_{i=1}^{256}x_iW_{1,i,h},\qquad a_{1,h}=\sigma(z_{1,h}).
$$

Затем выходные логиты:

$$
z_{2,o}=b_{2,o}+\sum_{h=1}^{32}a_{1,h}W_{2,h,o}.
$$

Преобразуйте логиты в вероятности softmax. Чтобы избежать переполнения, до экспоненты вычтите наибольший логит:

$$
p_o=\frac{\exp(z_{2,o}-m)}{\sum_{j=1}^{4}\exp(z_{2,j}-m)},\qquad m=\max_j z_{2,j}.
$$

Проверьте, что все `p_o` лежат от 0 до 1, а их сумма близка к 1.

## 4. Один mini-batch: forward и loss

Создайте нулевые массивы градиентов той же формы, что и все обучаемые параметры. Для каждого примера batch:

1. Выполните прямой проход и сохраните `A₁` и `P` для обратного прохода.
2. Получите индекс правильного класса `c` через `sample.direction().index()`.
3. Добавьте к общей ошибке `−log(max(P[c], 1e−15))`.

Средний loss batch — сумма этих значений, делённая на число примеров.

## 5. Обратное распространение ошибки

Для softmax вместе с categorical cross-entropy производная по выходным логитам упрощается. Для каждого выхода скопируйте вероятности, вычтите единицу у правильного класса и разделите на размер batch:

$$
\delta_{2,o}=\frac{p_o-\mathbb{1}[o=c]}{B}.
$$

Накопите градиенты выходного слоя:

$$
db_{2,o}+=\delta_{2,o},\qquad dW_{2,h,o}+=a_{1,h}\delta_{2,o}.
$$

Для каждого скрытого нейрона передайте ошибку назад через старые (ещё не обновлённые) `W₂`, затем умножьте на производную sigmoid:

$$
\delta_{1,h}=\left(\sum_{o=1}^{4}\delta_{2,o}W_{2,h,o}\right)a_{1,h}(1-a_{1,h}).
$$

Накопите градиенты входного слоя:

$$
db_{1,h}+=\delta_{1,h},\qquad dW_{1,i,h}+=x_i\delta_{1,h}.
$$

Так как `δ₂` уже разделена на `B`, градиенты после суммирования по batch являются средними. Не делите их на `B` повторно.

## 6. Обновление SGD

После обработки всех примеров обновите каждый вес и bias по одному правилу:

$$
\theta\leftarrow\theta-\eta\nabla_{\theta}L.
$$

Используйте один и тот же learning rate для весов и bias. Обновление выполняется один раз после всего mini-batch, а не после каждого отдельного примера.

## 7. Эпоха и mini-batch-и

Одна эпоха — один проход по каждому примеру обучающего набора:

1. Скопируйте список примеров, оригинальный набор не меняйте.
2. Перемешайте копию через переданный `Random`.
3. Идите по списку шагом `batchSize`; последний batch может быть короче.
4. Для каждого отрезка вызовите `network.trainBatch`.
5. Полученные batch loss взвесьте на число примеров в соответствующем batch и поделите сумму на размер всего набора. Так корректно учитывается последний неполный batch.

## Порядок реализации и проверки

После каждого этапа проверяйте соответствующие свойства: воспроизводимость seed, диапазон sigmoid, сумму softmax, размер выхода, конечность loss и изменение весов после шага. Итоговая проверка в интерфейсе: после нескольких эпох loss должен быть конечным и обычно уменьшаться, а вероятности — перестать быть равномерными.

Сборка и запуск:

```bash
mvn package
java -cp target/classes pavlov24.ArrowRecognitionApp
```
