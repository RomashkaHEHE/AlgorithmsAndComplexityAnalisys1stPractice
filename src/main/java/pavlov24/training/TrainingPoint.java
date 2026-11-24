package pavlov24.training;

/**
 * Неизменяемая строка истории обучения после завершения эпохи.
 * Метрики train и test хранятся раздельно, чтобы сравнивать обучение и обобщение модели.
 *
 * @param epoch порядковый номер эпохи
 * @param trainLoss средний loss на обучающем наборе
 * @param testLoss средний loss на тестовом наборе
 * @param testAccuracy доля правильных предсказаний на тестовом наборе в диапазоне [0, 1]
 */
public record TrainingPoint(int epoch, double trainLoss, double testLoss, double testAccuracy) { }
