package gov.iti.jets.controller;

import gov.iti.jets.service.ContactMessageService;

public class ContactMessageController {
    private final ContactMessageService contactMessageService;
    public ContactMessageController(ContactMessageService contactMessageService){
        this.contactMessageService = contactMessageService;
    }
}
