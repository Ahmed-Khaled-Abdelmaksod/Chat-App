package gov.iti.jets.dao;

import gov.iti.jets.entity.Gender;
import gov.iti.jets.entity.User;
import gov.iti.jets.enums.UserStatus;
import gov.iti.jets.exceptions.DatabaseOperationException;
import gov.iti.jets.exceptions.EntityAlreadyExistsException;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.*;
import java.sql.Date;
import java.util.*;


public class UserDaoImpl implements UserDao {

    private static final UserDao instance;

    static {
        instance = new UserDaoImpl(DataSourceProvider.getMysqlDataSource());
    }

    public static UserDao getInstance() {
        return instance;
    }

    private final DataSource dataSource;

    public UserDaoImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public User addUser(User user) throws SQLException {

        if (findByEmail(user.getEmail()).isPresent()) {
            throw new EntityAlreadyExistsException(
                    "User with email " + user.getEmail() + " already exists");
        }

        if (findByPhone(user.getPhoneNumber()).isPresent()) {
            throw new EntityAlreadyExistsException(
                    "User with phone " + user.getPhoneNumber() + " already exists");
        }

        String sql = """
                INSERT INTO users (
                    phone_number, first_name, last_name, email,
                    password_hash, picture, gender, country,
                    date_of_birth, status, bio
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?)
                """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getPhoneNumber());
            stmt.setString(2, user.getFirstName());
            stmt.setString(3, user.getLastName());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getPassword());
            stmt.setString(6, user.getPictureUrl());
            stmt.setString(7, user.getGender() != null ? user.getGender().name() : null);
            stmt.setString(8, user.getCountry());
            stmt.setDate(9,
                    user.getDateOfBirth() != null
                            ? Date.valueOf(user.getDateOfBirth())
                            : null);
            stmt.setString(10, user.getStatus().name());

            stmt.setString(11, user.getBio());

            int affected = stmt.executeUpdate();
            if (affected == 0) {
                throw new DatabaseOperationException("Failed to insert user");
            }

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getLong(1));
                } else {
                    throw new DatabaseOperationException("Failed to retrieve generated user ID");
                }
            }
            return user;
        }
        catch (SQLException e) {
            throw new DatabaseOperationException("Error adding user: " + e.getMessage(), e);
        }
    }

    // ======================================================
    // ====================== READ ==========================
    // ======================================================

    @Override
    public Optional<User> findByEmail(String email) throws SQLException {
        return findSingle("SELECT * FROM users WHERE email = ?", ps -> ps.setString(1, email));
    }

    @Override
    public Optional<User> findByPhone(String phone) throws SQLException {
        return findSingle("SELECT * FROM users WHERE phone_number = ?", ps -> ps.setString(1, phone));
    }

    @Override
    public Optional<User> findById(Long id) throws SQLException {
        return findSingle("SELECT * FROM users WHERE id = ?", ps -> ps.setLong(1, id));
    }

    @Override
    public List<User> findAll() throws SQLException {

        String sql = "SELECT * FROM users";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            List<User> users = new ArrayList<>();
            while (rs.next()) {
                users.add(mapRow(rs));
            }
            return users;
        }
    }

    // ======================================================
    // ====================== UPDATE ========================
    // ======================================================

    @Override
    public boolean update(User user) throws SQLException {

        String sql = """
                UPDATE users
                SET
                    first_name = ?,
                    last_name = ?,
                    phone_number = ?,
                    email = ?,
                    password_hash = ?,
                    date_of_birth = ?,
                    gender = ?,
                    country = ?,
                    picture = ?,
                    bio = ?,
                    status = ?
                WHERE id = ?
                """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getFirstName());
            stmt.setString(2, user.getLastName());
            stmt.setString(3, user.getPhoneNumber());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getPassword());
            stmt.setDate(6,
                    user.getDateOfBirth() != null
                            ? Date.valueOf(user.getDateOfBirth())
                            : null);
            stmt.setString(7,
                    user.getGender() != null ? user.getGender().name() : null);
            stmt.setString(8, user.getCountry());
            stmt.setString(9, user.getPictureUrl());
            stmt.setString(10, user.getBio());
            stmt.setString(11, user.getStatus().name());
            stmt.setLong(12, user.getId());

            return stmt.executeUpdate() == 1;
        }
    }

    @Override
    public boolean updateUserStatus(Long userId, UserStatus newStatus) {

        String sql = "UPDATE users SET status = ? WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newStatus.name());
            stmt.setLong(2, userId);

            return stmt.executeUpdate() == 1;
        }
        catch (SQLException e) {
            throw new DatabaseOperationException(
                    "Error updating user status: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updatePictureUrl(String url, Long id)
    {
        String sql = "UPDATE users SET picture = ? WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, url);
            stmt.setLong(2, id);

            return stmt.executeUpdate() == 1;
        }
        catch (SQLException e) {
            throw new DatabaseOperationException(
                    "Error updating picture url: " + e.getMessage(), e);
        }
    }

    @Override
    public long getCount() throws SQLException {
        String sql = """
                Select count(*) from users;
            """;
        long count = 0;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            ResultSet rs = statement.executeQuery();
            if(rs.next()) {
                count = rs.getLong(1);
            }
        }
        return count;
    }

    @Override
    public Map<gov.iti.jets.enums.Gender, Long> getGenderCount() throws SQLException {
        Map<gov.iti.jets.enums.Gender, Long> genderData = new HashMap<>();
        String sql = """
                SELECT gender,COUNT(*)
                FROM users
                GROUP BY gender;
                """;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)){
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String genderStr = rs.getString("gender");
                genderData.put(gov.iti.jets.enums.Gender.valueOf(genderStr.toUpperCase()),rs.getLong(2));
            }
        }
        return genderData;
    }


    @Override
    public Map<String, Long> getCountryCount() throws SQLException {
        Map<String, Long> genderData = new HashMap<>();
        String sql = """
                SELECT country,COUNT(*)
                FROM users
                GROUP BY country;
                """;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)){
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String countryStr = rs.getString("country");
                genderData.put(countryStr,rs.getLong(2));
            }
        }
        return genderData;
    }

    @Override
    public boolean updateName(Long id, String firstName, String lastName) {
        String sql = "UPDATE users " +
                "SET first_name = ? , last_name = ?" +
                "WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setLong(3, id);

            return stmt.executeUpdate() == 1;
        }
        catch (SQLException e) {
            throw new DatabaseOperationException(
                    "Error updating user Name: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateBio(Long id, String bio){

        String sql = "UPDATE users " +
                "SET bio = ?" +
                "WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, bio);
            stmt.setLong(2, id);

            return stmt.executeUpdate() == 1;
        }
        catch (SQLException e) {
            throw new DatabaseOperationException(
                    "Error updating user bio: " + e.getMessage(), e);
        }
    }

    // ======================================================
    // ====================== UTIL ==========================
    // ======================================================

    public void clean() {
        String sql = "DELETE FROM users WHERE id > 0";

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(sql);

        } catch (SQLException e) {
            throw new DatabaseOperationException("Error deleting users: " + e.getMessage(), e);
        }
    }

    // ======================================================
    // ================= PRIVATE HELPERS ====================
    // ======================================================

    private Optional<User> findSingle(String sql, SqlConsumer<PreparedStatement> binder)
            throws SQLException {

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            binder.accept(stmt);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {

        User user = new User();

        user.setId(rs.getLong("id"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setPhoneNumber(rs.getString("phone_number"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password_hash"));

        Date dob = rs.getDate("date_of_birth");
        if (dob != null) user.setDateOfBirth(dob.toLocalDate());


        String gender = rs.getString("gender");
        if (gender != null) user.setGender(Gender.valueOf(gender));

        String country = rs.getString("country");
        if(country != null) user.setCountry(country);

        String url = rs.getString("picture");
        if(url != null) user.setPictureUrl(url);

        String bio = rs.getString("bio");
        if(bio != null)  user.setBio(bio);


        try {
            user.setStatus(UserStatus.valueOf(rs.getString("status")));
        } catch (Exception e) {
            user.setStatus(UserStatus.OFFLINE);
        }

        return user;
    }

    @FunctionalInterface
    private interface SqlConsumer<T> {
        void accept(T t) throws SQLException;
    }
}
