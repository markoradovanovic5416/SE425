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
}
