package se425.prijavakvarova;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReportService {
    private final ReportRepository reports;

    public ReportService(ReportRepository reports) {
        this.reports = reports;
    }

    public List<Report> findAll() {
        return reports.findAll();
    }

    public Optional<Report> findById(long id) {
        return reports.findById(id);
    }

    public List<Report> findByAuthor(String email) {
        return reports.findByAuthor(email);
    }

    public Report create(ReportForm form, String authorEmail) {
        return reports.create(form, authorEmail);
    }

    public synchronized String update(long id, String status, String priority) {
        Optional<Report> foundReport = reports.findById(id);
        if (foundReport.isEmpty()) {
            return "Пријава није пронађена.";
        }
        Report report = foundReport.get();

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
            if (!reports.update(report, currentStatus)) {
                return "Пријава је у међувремену промењена. Освежите страницу.";
            }
        }
        return null;
    }
}
