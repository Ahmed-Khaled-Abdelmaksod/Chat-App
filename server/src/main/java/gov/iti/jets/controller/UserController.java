package gov.iti.jets.controller;

import gov.iti.jets.service.UserService;

public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
}
