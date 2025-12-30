package org.example.analytics;

/**
 * Сводка параметров линейной регрессии для зависимости длительности задачи от числа навыков.
 *
 * <p>Модель: {@code duration = slope * skills + intercept}.</p>
 *
 * <p>Используется аналитическим сервисом (например, TaskRegressionService) для:
 * <ul>
 *   <li>вывода рассчитанных коэффициентов (slope, intercept);</li>
 *   <li>оценки качества аппроксимации по коэффициенту детерминации R²;</li>
 *   <li>отображения служебных статистик (средние значения);</li>
 *   <li>понимания, пригодна ли модель для прогноза ({@code valid}).</li>
 * </ul>
 * </p>
 *
 * @param sampleSize   размер выборки (кол-во задач/наблюдений, использованных для построения модели)
 * @param slope        коэффициент наклона b1 (на сколько в среднем меняется длительность при +1 навыке)
 * @param intercept    свободный член b0 (значение длительности при skills=0)
 * @param r2           коэффициент детерминации (0..1), показывает качество модели
 * @param meanSkills   среднее значение количества навыков по выборке
 * @param meanDuration средняя длительность задач по выборке
 * @param valid        признак, что модель построена корректно и может использоваться для прогноза
 */
public record RegressionSummary(
        int sampleSize,
        double slope,
        double intercept,
        double r2,
        double meanSkills,
        double meanDuration,
        boolean valid
) {
    /**
     * Возвращает "пустую" сводку, когда построение модели невозможно
     * (например, недостаточно данных или нет вариативности признака).
     *
     * @return summary с нулевыми коэффициентами и {@code valid=false}
     */
    public static RegressionSummary empty() {
        return new RegressionSummary(0, 0, 0, 0, 0, 0, false);
    }
}
