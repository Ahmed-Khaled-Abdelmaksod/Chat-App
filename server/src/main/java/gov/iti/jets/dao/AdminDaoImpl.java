package gov.iti.jets.dao;

import gov.iti.jets.entity.Admin;
import gov.iti.jets.entity.Gender;
import gov.iti.jets.provider.DataSourceProvider;
import gov.iti.jets.exceptions.*;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AdminDaoImpl implements AdminDao{

    private final DataSource dataSource;
    private static final AdminDaoImpl instance =
            new AdminDaoImpl(DataSourceProvider.getMysqlDataSource());

    public static AdminDaoImpl getInstance() {
        return instance;
    }

    public AdminDaoImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Admin add(Admin admin) {
        if (findByEmail(admin.getEmail()).isPresent()) {
            throw new EntityAlreadyExistsException("Admin with email " + admin.getEmail() + " already exists");
        }

        if (findByPhone(admin.getPhoneNumber()).isPresent()) {
            throw new EntityAlreadyExistsException("Admin with phone " + admin.getPhoneNumber() + " already exists");
        }

        String sql = "INSERT INTO admins (" +
                "phone_number, first_name, last_name, email, password_hash, " +
                "picture, gender, country, date_of_birth, status, role) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, admin.getPhoneNumber());
            stmt.setString(2, admin.getFirstName());
            stmt.setString(3, admin.getLastName());
            stmt.setString(4, admin.getEmail());
            stmt.setString(5, admin.getPasswordHash());
            stmt.setString(6, admin.getPicture());
            stmt.setString(7, admin.getGender() != null ? admin.getGender().name() : null);
            stmt.setString(8, admin.getCountry());
            stmt.setDate(9, admin.getDateOfBirth() != null ? Date.valueOf(admin.getDateOfBirth()) : null);
            stmt.setString(10, admin.getStatus());
            stmt.setString(11, admin.getRole());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseOperationException("Failed to insert admin, no rows affected");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    admin.setId(generatedKeys.getLong(1));
                } else {
                    throw new DatabaseOperationException("Failed to get generated ID for admin");
                }
            }

            return admin;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error adding admin: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Admin> findById(Long id) {
        String sql = "SELECT * FROM admins WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToAdmin(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error finding admin by ID: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public Optional<Admin> findByEmail(String email) {
        String sql = "SELECT * FROM admins WHERE email = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToAdmin(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error finding admin by email: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public Optional<Admin> findByPhone(String phone) {
        String sql = "SELECT * FROM admins WHERE phone_number = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, phone);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToAdmin(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error finding admin by phone: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public List<Admin> findAll() {
        List<Admin> admins = new ArrayList<>();
        String sql = "SELECT * FROM admins";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                admins.add(mapResultSetToAdmin(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error finding all admins: " + e.getMessage(), e);
        }

        return admins;
    }

    @Override
    public List<Admin> findByRole(String role) {
        List<Admin> admins = new ArrayList<>();
        String sql = "SELECT * FROM admins WHERE role = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, role);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    admins.add(mapResultSetToAdmin(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error finding admins by role: " + e.getMessage(), e);
        }

        return admins;
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM admins";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error counting admins: " + e.getMessage(), e);
        }

        return 0;
    }

    @Override
    public Admin update(Admin admin) {
        if (admin.getId() == null) {
            throw new IllegalArgumentException("Admin ID cannot be null for update operation");
        }

        if (findById(admin.getId()).isEmpty()) {
            throw new EntityNotFoundException("Admin with ID " + admin.getId() + " not found");
        }

        String sql = "UPDATE admins SET phone_number = ?, first_name = ?, last_name = ?, email = ?, " +
                "password_hash = ?, picture = ?, gender = ?, country = ?, date_of_birth = ?, " +
                "status = ?, role = ? WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, admin.getPhoneNumber());
            stmt.setString(2, admin.getFirstName());
            stmt.setString(3, admin.getLastName());
            stmt.setString(4, admin.getEmail());
            stmt.setString(5, admin.getPasswordHash());
            stmt.setString(6, admin.getPicture());
            stmt.setString(7, admin.getGender() != null ? admin.getGender().name() : null);
            stmt.setString(8, admin.getCountry());
            stmt.setDate(9, admin.getDateOfBirth() != null ? Date.valueOf(admin.getDateOfBirth()) : null);
            stmt.setString(10, admin.getStatus());
            stmt.setString(11, admin.getRole());
            stmt.setLong(12, admin.getId());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseOperationException("Failed to update admin, no rows affected");
            }

            return admin;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error updating admin: " + e.getMessage(), e);
        }
    }

    private Admin mapResultSetToAdmin(ResultSet rs) throws SQLException {
        Admin admin = new Admin();
        admin.setId(rs.getLong("id"));
        admin.setPhoneNumber(rs.getString("phone_number"));
        admin.setFirstName(rs.getString("first_name"));
        admin.setLastName(rs.getString("last_name"));
        admin.setEmail(rs.getString("email"));
        admin.setPasswordHash(rs.getString("password_hash"));
        admin.setPicture(rs.getString("picture"));

        String gender = rs.getString("gender");
        if (gender != null) {
            admin.setGender(Gender.valueOf(gender));
        }

        admin.setCountry(rs.getString("country"));

        Date dateOfBirth = rs.getDate("date_of_birth");
        if (dateOfBirth != null) {
            admin.setDateOfBirth(dateOfBirth.toLocalDate());
        }

        admin.setStatus(rs.getString("status"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            admin.setCreatedAt(createdAt.toLocalDateTime());
        }

        admin.setRole(rs.getString("role"));

        return admin;
    }

    public void deleteAll(){

        String sql = "DELETE FROM admins WHERE id > 0";

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();){
            int rowsAffected = stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error deleting admins: " + e.getMessage(), e);
        }
    }
    public boolean updateSecurityDetails(Long id, String newHash, String newStatus) {
        String sql = "UPDATE admins SET password_hash = ?, status = ? WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newHash);
            stmt.setString(2, newStatus);
            stmt.setLong(3, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Update security failed", e);
        }
    }
}
