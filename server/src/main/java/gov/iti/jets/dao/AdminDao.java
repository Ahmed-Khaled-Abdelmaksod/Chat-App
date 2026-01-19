package gov.iti.jets.dao;

import gov.iti.jets.entity.Admin;
import gov.iti.jets.entity.Gender;

import java.util.List;
import java.util.Optional;

public interface AdminDao {
    Admin add(Admin admin);
    Optional<Admin> findById(Long id);
    Optional<Admin> findByEmail(String email);
    Optional<Admin> findByPhone(String phone);
    List<Admin> findAll();
    List<Admin> findByRole(String role);
    long count();
    Admin update(Admin admin);
}
