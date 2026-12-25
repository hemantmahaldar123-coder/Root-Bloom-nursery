package com.plantnursery.service;

import com.plantnursery.dao.AdminDAO;
import com.plantnursery.dao.CustomerDAO;
import com.plantnursery.model.Admin;
import com.plantnursery.model.Customer;
import com.plantnursery.utils.PasswordUtils;
import com.plantnursery.utils.SessionManager;
import com.plantnursery.utils.ValidationUtils;

import java.sql.SQLException;

public class AuthService {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AdminDAO adminDAO = new AdminDAO();

    public Customer registerCustomer(String name, String email, String phone, String password,
                                     String confirmPassword, String address, String city, String pincode)
            throws SQLException {
        if (ValidationUtils.isBlank(name)) throw new IllegalArgumentException("Full name is required.");
        if (!ValidationUtils.isValidEmail(email)) throw new IllegalArgumentException("Please enter a valid email address.");
        if (!ValidationUtils.isValidPhone(phone)) throw new IllegalArgumentException("Phone number must be 10-15 digits.");
        if (password == null || password.length() < 6) throw new IllegalArgumentException("Password must be at least 6 characters.");
        if (!password.equals(confirmPassword)) throw new IllegalArgumentException("Passwords do not match.");
        if (ValidationUtils.isBlank(address)) throw new IllegalArgumentException("Delivery address is required.");
        if (ValidationUtils.isBlank(city)) throw new IllegalArgumentException("City is required.");
        if (!ValidationUtils.isValidPincode(pincode)) throw new IllegalArgumentException("PIN code must be 5-10 digits.");

        if (customerDAO.emailExists(email)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        Customer c = new Customer();
        c.setName(name.trim());
        c.setEmail(email.trim().toLowerCase());
        c.setPhone(phone.trim());
        c.setPasswordHash(PasswordUtils.hashPassword(password));
        c.setAddress(address.trim());
        c.setCity(city.trim());
        c.setPincode(pincode.trim());

        Customer saved = customerDAO.register(c);
        SessionManager.getInstance().setCurrentCustomer(saved);
        return saved;
    }

    public Customer loginCustomer(String email, String password) throws SQLException {
        if (ValidationUtils.isBlank(email) || ValidationUtils.isBlank(password)) {
            throw new IllegalArgumentException("Email and password are required.");
        }
        Customer found = customerDAO.findByEmail(email);
        if (found == null || !PasswordUtils.verifyPassword(password, found.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }
        found.setPasswordHash(null);
        SessionManager.getInstance().setCurrentCustomer(found);
        return found;
    }

    public Admin loginAdmin(String email, String password) throws SQLException {
        if (ValidationUtils.isBlank(email) || ValidationUtils.isBlank(password)) {
            throw new IllegalArgumentException("Admin email and password are required.");
        }
        Admin found = adminDAO.findByEmail(email);
        if (found == null || !PasswordUtils.verifyPassword(password, found.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid administrator credentials.");
        }
        found.setPasswordHash(null);
        SessionManager.getInstance().setCurrentAdmin(found);
        return found;
    }
}
