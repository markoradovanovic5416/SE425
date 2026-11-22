package se425.prijavakvarova;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ReportService {
    private final ConcurrentHashMap<Long, Report> reports = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong();

    public List<Report> findAll() {
        List<Report> reportList = new ArrayList<>(reports.values());

        for (int i = 0; i < reportList.size() - 1; i++) {
            for (int j = i + 1; j < reportList.size(); j++) {
                if (reportList.get(j).getId() > reportList.get(i).getId()) {
                    Report temporary = reportList.get(i);
                    reportList.set(i, reportList.get(j));
                    reportList.set(j, temporary);
                }
            }
        }

        return reportList;
    }

    public Optional<Report> findById(long id) {
        return Optional.ofNullable(reports.get(id));
    }

    public Report create(ReportForm form) {
        long id = nextId.incrementAndGet();
        Report report = new Report(id, form.getTitle(), form.getDescription(), form.getLocation(), LocalDateTime.now());
        reports.put(id, report);
        return report;
    }

    public synchronized String update(long id, String status, String priority) {
        Report report = reports.get(id);
        if (report == null) {
            return "Пријава није пронађена.";
        }

        if (!priority.equals("Низак") && !priority.equals("Средњи") && !priority.equals("Висок")) {
            return "Изаберите један од понуђених приоритета.";
        }

        String currentStatus = report.getStatus();
        if (currentStatus.equals("Решено")) {
            return "Решена пријава се не може мењати.";
        }

        boolean allowedStatus = status.equals(currentStatus);
        if (currentStatus.equals("Пријављено") && status.equals("У току")) {
            allowedStatus = true;
        }
        if (currentStatus.equals("У току") && status.equals("Решено")) {
            allowedStatus = true;
        }
        if (!allowedStatus) {
            return "Недозвољена промена статуса. Редослед је: „Пријављено“, „У току“, „Решено“.";
        }

        if (!status.equals(currentStatus) || !priority.equals(report.getPriority())) {
            report.setStatus(status);
            report.setPriority(priority);
            report.setUpdatedAt(LocalDateTime.now());
        }
        return null;
    }
}
