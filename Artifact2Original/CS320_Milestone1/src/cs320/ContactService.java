package cs320;

import java.util.HashMap;
import java.util.Map;

public class ContactService {
    private final Map<String, ContactClass> contacts = new HashMap<>();

    // Add a new contact if ID is unique
    public void addContact(ContactClass contact) {
        if (contacts.containsKey(contact.getContactId())) {
            throw new IllegalArgumentException("Contact ID already exists");
        }
        contacts.put(contact.getContactId(), contact);
    }

    // Delete a contact by ID
    public void deleteContact(String contactId) {
        if (!contacts.containsKey(contactId)) {
            throw new IllegalArgumentException("Contact ID not found");
        }
        contacts.remove(contactId);
    }

    // Update first name
    public void updateFirstName(String contactId, String newFirstName) {
        ContactClass contact = getContact(contactId);
        contact.setFirstName(newFirstName);
    }

    // Update last name
    public void updateLastName(String contactId, String newLastName) {
        ContactClass contact = getContact(contactId);
        contact.setLastName(newLastName);
    }

    // Update phone number
    public void updatePhone(String contactId, String newPhone) {
        ContactClass contact = getContact(contactId);
        contact.setPhone(newPhone);
    }

    // Update address
    public void updateAddress(String contactId, String newAddress) {
        ContactClass contact = getContact(contactId);
        contact.setAddress(newAddress);
    }

    // Helper function to retrieve a contact or throw exception
    private ContactClass getContact(String contactId) {
        ContactClass contact = contacts.get(contactId);
        if (contact == null) {
            throw new IllegalArgumentException("Contact ID not found");
        }
        return contact;
    }
}

