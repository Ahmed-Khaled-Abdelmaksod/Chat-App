package gov.iti.jets.service;

import gov.iti.jets.dao.AdminDaoImpl;
import gov.iti.jets.entity.Admin;
import gov.iti.jets.exceptions.EntityNotFoundException;
import gov.iti.jets.exceptions.InvalidEntityException;

import java.util.List;
import java.util.Objects;

public class AdminService {

    private final AdminDaoImpl adminDao;
    private static final AdminService instance =
            new AdminService(AdminDaoImpl.getInstance());

    public static AdminService getInstance() {
        return instance;
    }

    private AdminService(AdminDaoImpl adminDao) {
        this.adminDao = adminDao;
    }

    // ------------------- CREATE -------------------

    public Admin create(Admin admin) {
        validateAdmin(admin);
        return adminDao.add(admin);
    }

    // ------------------- READ -------------------

    public Admin getById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Admin id cannot be null");
        }

        return adminDao.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Admin with id " + id + " not found"));
    }


    public Admin getByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }

        return adminDao.findByEmail(email)
                .orElseThrow(() ->
                        new EntityNotFoundException("Admin with email " + email + " not found"));
    }


    public Admin getByPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone cannot be empty");
        }

        return adminDao.findByPhone(phone)
                .orElseThrow(() ->
                        new EntityNotFoundException("Admin with phone " + phone + " not found"));
    }


    public List<Admin> getAll() {
        return adminDao.findAll();
    }


    public List<Admin> getByRole(String role) {
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Role cannot be empty");
        }
        return adminDao.findByRole(role);
    }


    public long count() {
        return adminDao.count();
    }

    // ------------------- UPDATE -------------------


    public Admin update(Admin admin) {
        if (admin == null || admin.getId() == null) {
            throw new InvalidEntityException("Admin and admin id must not be null");
        }
        validateAdmin(admin);
        return adminDao.update(admin);
    }

    // ------------------- DELETE -------------------


    public void deleteAll() {
        adminDao.deleteAll();
    }

    // ------------------- VALIDATION -------------------

    private void validateAdmin(Admin admin) {
        Objects.requireNonNull(admin, "Admin cannot be null");

        if (isBlank(admin.getFirstName())) {
            throw new InvalidEntityException("First name is required");
        }

        if (isBlank(admin.getLastName())) {
            throw new InvalidEntityException("Last name is required");
        }

        if (isBlank(admin.getEmail())) {
            throw new InvalidEntityException("Email is required");
        }

        if (isBlank(admin.getPhoneNumber())) {
            throw new InvalidEntityException("Phone number is required");
        }

        if (isBlank(admin.getPasswordHash())) {
            throw new InvalidEntityException("Password is required");
        }

        if (isBlank(admin.getRole())) {
            throw new InvalidEntityException("Role is required");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
