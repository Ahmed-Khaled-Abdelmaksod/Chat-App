package gov.iti.jets;

import gov.iti.jets.entity.GroupMessage;
import gov.iti.jets.service.GroupMessageService;
import gov.iti.jets.service.UserService;

import java.sql.Timestamp;

public class Server {
    public static void main(String[] args) {

        GroupMessageService groupMessageService = GroupMessageService.getInstance();

        try {

            GroupMessage groupMessage = new GroupMessage();
            groupMessage.setGroupId(1);
            groupMessage.setSenderId(1);
            groupMessage.setContent("Hello From main method 2nd time");
            groupMessage.setSentAt(new Timestamp(System.currentTimeMillis()));


            long msgId = groupMessageService.sendMessage(groupMessage);
            System.out.println(msgId);
        }
        catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
