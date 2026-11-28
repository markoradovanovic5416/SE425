package se425.prijavakvarova;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class AccountSetup implements CommandLineRunner {
    private final DataSource dataSource;
    private final PasswordEncoder passwordEncoder;

    public AccountSetup(DataSource dataSource, PasswordEncoder passwordEncoder) {
        this.dataSource = dataSource;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            createAccount(connection, "stanar1@se425.test", "Петар Петровић", "stanar123", "ROLE_RESIDENT");
            createAccount(connection, "stanar2@se425.test", "Милица Јовановић", "stanar123", "ROLE_RESIDENT");
            createAccount(connection, "upravnik@se425.test", "Никола Николић", "upravnik123", "ROLE_MANAGER");
        }
    }

    private void createAccount(Connection connection, String email, String name, String password, String role) throws SQLException {
        try (PreparedStatement check = connection.prepareStatement("SELECT email FROM users WHERE email = ?")) {
            check.setString(1, email);
            try (ResultSet results = check.executeQuery()) {
                if (results.next()) {
                    return;
                }
            }
        }

        String sql = "INSERT INTO users (email, full_name, password, role, enabled) VALUES (?, ?, ?, ?, TRUE)";
        try (PreparedStatement insert = connection.prepareStatement(sql)) {
            insert.setString(1, email);
            insert.setString(2, name);
            insert.setString(3, passwordEncoder.encode(password));
            insert.setString(4, role);
            insert.executeUpdate();
        }
    }
}
