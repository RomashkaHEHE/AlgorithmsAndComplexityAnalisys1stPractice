package pavlov24.training;

/**
 * Сводное событие завершения эпохи для обновления интерфейса.
 * Содержит метрики и снимок параметров, соответствующие одному и тому же моменту обучения.
 *
 * @param metrics метрики train/test после эпохи
 * @param weights копия весов сети после этой эпохи
 */
public record TrainingUpdate(TrainingPoint metrics, NetworkWeights weights) { }
