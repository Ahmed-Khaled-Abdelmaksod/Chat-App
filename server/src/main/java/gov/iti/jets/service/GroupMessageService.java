package gov.iti.jets.service;

import gov.iti.jets.dao.GroupMessageDao;
import gov.iti.jets.dao.GroupMessageDaoImpl;
import gov.iti.jets.entity.GroupMessage;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

public class GroupMessageService {

    private static final GroupMessageService instance;
    private final GroupMessageDao groupMessageDao;

    static {
        instance = new GroupMessageService(GroupMessageDaoImpl.getInstance());
    }

    private GroupMessageService(GroupMessageDao groupMessageDao) {
        this.groupMessageDao = groupMessageDao;
    }

    public static GroupMessageService getInstance() {
        return instance;
    }

    public int sendMessage(GroupMessage message) {
        try {
            return groupMessageDao.create(message);
        } catch (SQLException e) {
            return -1;
        }
    }

    public List<GroupMessage> getMessagesByGroup(int groupId) {
        try {
            return groupMessageDao.findByGroupId(groupId);
        } catch (SQLException e) {
            return Collections.emptyList();
        }
    }
}
