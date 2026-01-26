package gov.iti.jets.dao;

import gov.iti.jets.entity.Gender;
import gov.iti.jets.entity.User;
import gov.iti.jets.entity.UserStatus;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
    public Optional<User> findById(Long id) throws SQLException {
        String sql = """
                SELECT
                    id,
                    first_name,
                    last_name,
                    phone_number,
                    email,
                    password_hash,
                    date_of_birth,
                    gender,
                    country,
                    picture,
                    bio,
                    status
                FROM users
                WHERE id = ?
                """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setLong(1, id);

            ResultSet resultSet = statement.executeQuery();

            /*
            * If next returns true, then there's a user with this id.
            * Otherwise, we return an empty Optional.
            * */
            if (resultSet.next()) {
                // This is a duplicate code. How can we solve it?
                User user = new User();
                user.setId(resultSet.getLong("id"));
                user.setFirstName(resultSet.getString("first_name"));
                user.setLastName(resultSet.getString("last_name"));
                user.setPhoneNumber(resultSet.getString("phone_number"));
                user.setEmail(resultSet.getString("email"));
                user.setPassword(resultSet.getString("password_hash"));
                user.setDateOfBirth(resultSet.getTimestamp("date_of_birth"));
                user.setGender(resultSet.getString("gender").equals("MALE") ? Gender.MALE : Gender.FEMALE);
                user.setCountry(resultSet.getString("country"));
                user.setPictureUrl(resultSet.getString("picture"));
                user.setBio(resultSet.getString("bio"));
                String statusStr = resultSet.getString("status");
                user.setStatus(statusStr == null ? UserStatus.OFFLINE : UserStatus.valueOf(statusStr));
//                try {
//                    user.setStatus(UserStatus.valueOf(resultSet.getString("status")));
//                } catch (IllegalArgumentException e) {
//                    System.out.println("Warning: Invalid status '" + resultSet.getString("status") + "' for user id "
//                            + user.getId());
//                    user.setStatus(UserStatus.OFFLINE);
//                }
                return Optional.of(user);
            } else {
                return Optional.empty();
            }
        }
    }

    @Override
    public List<User> findAll() throws SQLException {
        String sql = """
                SELECT
                    id,
                    first_name,
                    last_name,
                    phone_number,
                    email,
                    password_hash,
                    date_of_birth,
                    gender,
                    country,
                    picture,
                    bio,
                    status
                FROM users
                """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            ResultSet resultSet = statement.executeQuery();

            List<User> users = new ArrayList<>();
            while (resultSet.next()) {
                // This is a duplicate code. How can we solve it?
                User user = new User();
                user.setId(resultSet.getLong("id"));
                user.setFirstName(resultSet.getString("first_name"));
                user.setLastName(resultSet.getString("last_name"));
                user.setPhoneNumber(resultSet.getString("phone_number"));
                user.setEmail(resultSet.getString("email"));
                user.setPassword(resultSet.getString("password_hash"));
                user.setDateOfBirth(resultSet.getTimestamp("date_of_birth"));
                user.setGender(Gender.valueOf(resultSet.getString("gender")));
                user.setCountry(resultSet.getString("country"));
                user.setPictureUrl(resultSet.getString("picture"));
                user.setBio(resultSet.getString("bio"));
                try {
                    user.setStatus(UserStatus.valueOf(resultSet.getString("status")));
                } catch (IllegalArgumentException e) {
                    System.out.println("Warning: Invalid status '" + resultSet.getString("status") + "' for user id "
                            + user.getId());
                    user.setStatus(UserStatus.OFFLINE);
                }
                users.add(user);
            }

            return users;
        }
    }

    @Override
    public Optional<User> findByEmail(String email) throws SQLException {
        String sql = """
                SELECT
                    id,
                    first_name,
                    last_name,
                    phone_number,
                    email,
                    password_hash,
                    date_of_birth,
                    gender,
                    country,
                    picture,
                    bio,
                    status
                FROM users
                WHERE email = ?
                """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, email);

            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                User user = new User();
                user.setId(resultSet.getLong("id"));
                user.setFirstName(resultSet.getString("first_name"));
                user.setLastName(resultSet.getString("last_name"));
                user.setPhoneNumber(resultSet.getString("phone_number"));
                user.setEmail(resultSet.getString("email"));
                user.setPassword(resultSet.getString("password_hash"));
                user.setDateOfBirth(resultSet.getTimestamp("date_of_birth"));
                user.setGender(resultSet.getString("gender").equals("MALE") ? Gender.MALE : Gender.FEMALE);
                user.setCountry(resultSet.getString("country"));
                user.setPictureUrl(resultSet.getString("picture"));
                user.setBio(resultSet.getString("bio"));
                try {
                    user.setStatus(UserStatus.valueOf(resultSet.getString("status")));
                } catch (IllegalArgumentException e) {
                    System.out.println("Warning: Invalid status '" + resultSet.getString("status") + "' for user id "
                            + user.getId());
                    user.setStatus(UserStatus.OFFLINE);
                }
                return Optional.of(user);
            } else {
                return Optional.empty();
            }
        }
    }

    @Override
    public Optional<User> findByPhoneNumber(String phoneNumber) throws SQLException {
        String sql = """
                SELECT
                    id,
                    first_name,
                    last_name,
                    phone_number,
                    email,
                    password_hash,
                    date_of_birth,
                    gender,
                    country,
                    picture,
                    bio,
                    status
                FROM users
                WHERE phone_number = ?
                """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, phoneNumber);

            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                User user = new User();
                user.setId(resultSet.getLong("id"));
                user.setFirstName(resultSet.getString("first_name"));
                user.setLastName(resultSet.getString("last_name"));
                user.setPhoneNumber(resultSet.getString("phone_number"));
                user.setEmail(resultSet.getString("email"));
                user.setPassword(resultSet.getString("password_hash"));
                user.setDateOfBirth(resultSet.getTimestamp("date_of_birth"));
                user.setGender(resultSet.getString("gender").equals("MALE") ? Gender.MALE : Gender.FEMALE);
                user.setCountry(resultSet.getString("country"));
                user.setPictureUrl(resultSet.getString("picture"));
                user.setBio(resultSet.getString("bio"));
                try {
                    user.setStatus(UserStatus.valueOf(resultSet.getString("status")));
                } catch (IllegalArgumentException e) {
                    System.out.println("Warning: Invalid status '" + resultSet.getString("status") + "' for user id "
                            + user.getId());
                    user.setStatus(UserStatus.OFFLINE);
                }
                return Optional.of(user);
            } else {
                return Optional.empty();
            }
        }
    }

    @Override
    public User save(User user) throws SQLException {
        String sql = """
                Insert into users
                    (first_name,
                    last_name,
                    phone_number,
                    email,
                    password_hash,
                    date_of_birth,
                    gender,
                    country,
                    picture,
                    bio,
                    status)
                    Values ( ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ? )
                """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement statement = conn.prepareStatement((sql), Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getFirstName());
            statement.setString(2, user.getLastName());
            statement.setString(3, user.getPhoneNumber());
            statement.setString(4, user.getEmail());
            statement.setString(5, user.getPassword());
            statement.setTimestamp(6, user.getDateOfBirth());
            statement.setString(7, user.getGender().name());
            statement.setString(8, user.getCountry());
            statement.setString(9, user.getPictureUrl());
            statement.setString(10, user.getBio());
            statement.setString(11, user.getStatus().name());
            statement.executeUpdate();
            ResultSet keys = statement.getGeneratedKeys();
            if (keys.next()) {
                user.setId(keys.getLong(1));
                return user;
            }
            else {
                return null;
            }
        }
    }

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
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, user.getFirstName());
            statement.setString(2, user.getLastName());
            statement.setString(3, user.getPhoneNumber());
            statement.setString(4, user.getEmail());
            statement.setString(5, user.getPassword());
            statement.setTimestamp(6, user.getDateOfBirth());
            statement.setString(7, user.getGender().toString());
            statement.setString(8, user.getCountry());
            statement.setString(9, user.getPictureUrl());
            statement.setString(10, user.getBio());
            statement.setString(11, user.getStatus().toString());
            statement.setLong(12, user.getId());

            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public boolean updateUserStatus(Long userId, UserStatus newStatus) {
        // Here we go...
        return false;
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
}
