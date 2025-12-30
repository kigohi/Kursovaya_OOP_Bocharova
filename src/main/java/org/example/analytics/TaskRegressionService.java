package org.example.analytics;

import org.example.service.TaskService;
import org.example.service.dto.TaskDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskRegressionService {

    private final TaskService taskService;

    public TaskRegressionService(TaskService taskService) {
        this.taskService = taskService;
    }

    public RegressionSummary buildSummary() {
        List<TaskDto> tasks = taskService.list();
        int n = tasks.size();
        if (n == 0) {
            return RegressionSummary.empty();
        }

        // Массивы наблюдений: x — число навыков, y — длительность.
        double[] x = new double[n];
        double[] y = new double[n];
        double sumX = 0;
        double sumY = 0;

        for (int i = 0; i < n; i++) {
            TaskDto task = tasks.get(i);
            int skillCount = task.requiredSkills() != null ? task.requiredSkills().size() : 0;
            x[i] = skillCount;
            y[i] = task.durationH();
            sumX += x[i];
            sumY += y[i];
        }

        double meanX = sumX / n;
        double meanY = sumY / n;
        double sxx = 0;
        double sxy = 0;
        double sst = 0;

        for (int i = 0; i < n; i++) {
            double dx = x[i] - meanX;
            double dy = y[i] - meanY;
            sxx += dx * dx;
            sxy += dx * dy;
            sst += dy * dy;
        }

        boolean valid = n >= 2 && sxx > 0;
        double slope = valid ? sxy / sxx : 0;
        double intercept = meanY - slope * meanX;
        double ssr = 0;

        for (int i = 0; i < n; i++) {
            double predicted = intercept + slope * x[i];
            double residual = y[i] - predicted;
            ssr += residual * residual;
        }

        double r2 = (sst == 0) ? 0 : 1 - (ssr / sst);
        return new RegressionSummary(n, slope, intercept, r2, meanX, meanY, valid);
    }

    public double predictDuration(int skillCount) {
        RegressionSummary summary = buildSummary();
        if (summary.sampleSize() == 0) {
            return 0;
        }

        double prediction = summary.valid()
                ? summary.intercept() + summary.slope() * skillCount
                : summary.meanDuration();

        return Math.max(0, prediction);
    }
}
