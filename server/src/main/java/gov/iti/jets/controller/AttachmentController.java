package gov.iti.jets.controller;

import gov.iti.jets.service.AttachmentService;

public class AttachmentController {
    private final AttachmentService attachmentService;
    public AttachmentController(AttachmentService attachmentService){
        this.attachmentService = attachmentService;
    }
}
