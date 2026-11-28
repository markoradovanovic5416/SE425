package se425.prijavakvarova;

import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ReportRepository {
    private final DataSource dataSource;

    public ReportRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Report> findAll() {
        List<Report> reports = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name FROM reports r LEFT JOIN users u ON r.author_email = u.email ORDER BY r.id DESC";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                reports.add(readReport(results));
            }
            return reports;
        } catch (SQLException exception) {
            throw new IllegalStateException("Није могуће учитати пријаве из базе.", exception);
        }
    }

    public Optional<Report> findById(long id) {
        String sql = "SELECT r.*, u.full_name FROM reports r LEFT JOIN users u ON r.author_email = u.email WHERE r.id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    return Optional.of(readReport(results));
                }
                return Optional.empty();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Није могуће учитати пријаву из базе.", exception);
        }
    }

    public List<Report> findByAuthor(String email) {
        List<Report> reports = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name FROM reports r LEFT JOIN users u ON r.author_email = u.email " + "WHERE r.author_email = ? ORDER BY r.id DESC";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    reports.add(readReport(results));
                }
            }
            return reports;
        } catch (SQLException exception) {
            throw new IllegalStateException("Није могуће учитати пријаве овог корисника.", exception);
        }
    }

    public Report create(ReportForm form, String authorEmail) {
        String sql = "INSERT INTO reports (title, description, location, status, priority, created_at, updated_at, author_email) " + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        LocalDateTime now = LocalDateTime.now();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, form.getTitle());
            statement.setString(2, form.getDescription());
            statement.setString(3, form.getLocation());
            statement.setString(4, "Пријављено");
            statement.setString(5, "Средњи");
            statement.setTimestamp(6, Timestamp.valueOf(now));
            statement.setTimestamp(7, Timestamp.valueOf(now));
            statement.setString(8, authorEmail);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    Report report = new Report(keys.getLong(1), form.getTitle(), form.getDescription(), form.getLocation(), now);
                    report.setAuthorEmail(authorEmail);
                    return report;
                }
                throw new IllegalStateException("Није добијен идентификатор нове пријаве.");
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Није могуће сачувати пријаву у бази.", exception);
        }
    }

    public boolean update(Report report, String previousStatus) {
        String sql = "UPDATE reports SET status = ?, priority = ?, updated_at = ? WHERE id = ? AND status = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, report.getStatus());
            statement.setString(2, report.getPriority());
            statement.setTimestamp(3, Timestamp.valueOf(report.getUpdatedAt()));
            statement.setLong(4, report.getId());
            statement.setString(5, previousStatus);
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new IllegalStateException("Није могуће сачувати измене у бази.", exception);
        }
    }

    private Report readReport(ResultSet results) throws SQLException {
        Report report = new Report(results.getLong("id"), results.getString("title"), results.getString("description"), results.getString("location"), results.getTimestamp("created_at").toLocalDateTime());
        report.setStatus(results.getString("status"));
        report.setPriority(results.getString("priority"));
        report.setUpdatedAt(results.getTimestamp("updated_at").toLocalDateTime());
        report.setAuthorEmail(results.getString("author_email"));
        report.setAuthorName(results.getString("full_name"));
        return report;
    }
}
