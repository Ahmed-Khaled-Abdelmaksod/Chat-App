package gov.iti.jets.dao;

import gov.iti.jets.entity.GroupParticipant;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class GroupParticipantsDaoImpl implements GroupParticipantsDao{
    private static final GroupParticipantsDao instance;
    private final DataSource dataSource;
    static {
        instance = new GroupParticipantsDaoImpl(DataSourceProvider.getMysqlDataSource());

    }
    private GroupParticipantsDaoImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }
    @Override
    public Optional<GroupParticipant> findById(Long id) throws SQLException {
        return Optional.empty();
    }

    @Override
    public List<GroupParticipant> findAll() throws SQLException {
        return List.of();
    }

    @Override
    public List<GroupParticipant> findGroupParticipants(Long groupId) throws SQLException {
        return List.of();
    }

    @Override
    public boolean update(GroupParticipant groupParticipant) throws SQLException {
        return false;
    }

    @Override
    public boolean delete(Long id) throws SQLException {
        return false;
    }
}
