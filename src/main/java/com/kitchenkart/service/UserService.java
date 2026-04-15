package com.kitchenkart.service;

import com.kitchenkart.model.Address;
import com.kitchenkart.model.User;
import com.kitchenkart.repository.AddressRepository;
import com.kitchenkart.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AddressRepository addressRepository;

    /**
     * Registers a new user.
     */
    @Transactional
    public User registerUser(String name, String email, String phone) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already registered: " + email);
        }
        User user = new User(name, email, phone);
        return userRepository.save(user);
    }

    /**
     * Gets a user by ID.
     */
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
    }

    /**
     * Adds a new delivery address for a user.
     */
    @Transactional
    public Address addAddress(Long userId, String street,
                               String city, String pincode, String label) {
        User user = getUserById(userId);
        Address address = new Address(street, city, pincode, label, user);
        return addressRepository.save(address);
    }

    /**
     * Gets all addresses for a user.
     */
    public List<Address> getAddresses(Long userId) {
        return addressRepository.findByUser_UserId(userId);
    }

    /**
     * Deletes an address by ID.
     */
    @Transactional
    public void deleteAddress(Long addressId) {
        addressRepository.deleteById(addressId);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    /**
 * Logs in a user by checking email.
 * Returns the user if found, throws exception if not.
 */
public User login(String email) {
    return userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("No account found with email: " + email));
}
}