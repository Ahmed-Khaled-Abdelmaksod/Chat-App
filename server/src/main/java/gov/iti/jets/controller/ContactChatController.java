package gov.iti.jets.controller;

import gov.iti.jets.service.ContactChatService;

public class ContactChatController {
    private final ContactChatService contactChatService;
    public ContactChatController(ContactChatService contactChatService){
        this.contactChatService = contactChatService;
    }
}
