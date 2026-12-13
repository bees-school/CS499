package cs320;

import java.util.*;
import java.util.function.Predicate;

/** Contact storage with ID/name indexes, filtering, and sorted views. */
public class ContactService {
    private final Map<String, ContactClass> contactsById = new HashMap<>();
    private final Map<String, Set<String>> firstNameIndex = new HashMap<>();
    private final Map<String, Set<String>> lastNameIndex = new HashMap<>();

    public void addContact(ContactClass contact) {
        Objects.requireNonNull(contact, "contact cannot be null");
        String id = contact.getContactId();
        if (contactsById.containsKey(id)) throw new IllegalArgumentException("Contact ID already exists");
        contactsById.put(id, contact);
        addToIndex(firstNameIndex, contact.getFirstName(), id);
        addToIndex(lastNameIndex, contact.getLastName(), id);
    }

    public void deleteContact(String contactId) {
        ContactClass contact = getContact(contactId);
        contactsById.remove(contactId);
        removeFromIndex(firstNameIndex, contact.getFirstName(), contactId);
        removeFromIndex(lastNameIndex, contact.getLastName(), contactId);
    }

    public ContactClass getContactById(String contactId) { return getContact(contactId); }


    public List<ContactClass> findByFirstName(String firstName) { return indexedLookup(firstNameIndex, firstName); }
    public List<ContactClass> findByLastName(String lastName) { return indexedLookup(lastNameIndex, lastName); }


    public List<ContactClass> filter(Predicate<ContactClass> predicate) {
        Objects.requireNonNull(predicate, "predicate cannot be null");
        List<ContactClass> results = new ArrayList<>();
        for (ContactClass contact : contactsById.values()) if (predicate.test(contact)) results.add(contact);
        return results;
    }


    public List<ContactClass> getAllSortedById() { return sorted(Comparator.comparing(ContactClass::getContactId)); }
    public List<ContactClass> getAllSortedByFirstName() { return sorted(Comparator.comparing(ContactClass::getFirstName, String.CASE_INSENSITIVE_ORDER)); }
    public List<ContactClass> getAllSortedByLastName() { return sorted(Comparator.comparing(ContactClass::getLastName, String.CASE_INSENSITIVE_ORDER)); }

    private List<ContactClass> sorted(Comparator<ContactClass> comparator) {
        List<ContactClass> results = new ArrayList<>(contactsById.values());
        results.sort(comparator);
        return results;
    }

    public void updateFirstName(String contactId, String newFirstName) {
        ContactClass contact = getContact(contactId);
        String oldName = contact.getFirstName();
        contact.setFirstName(newFirstName);
        removeFromIndex(firstNameIndex, oldName, contactId);
        addToIndex(firstNameIndex, contact.getFirstName(), contactId);
    }
    public void updateLastName(String contactId, String newLastName) {
        ContactClass contact = getContact(contactId);
        String oldName = contact.getLastName();
        contact.setLastName(newLastName);
        removeFromIndex(lastNameIndex, oldName, contactId);
        addToIndex(lastNameIndex, contact.getLastName(), contactId);
    }
    public void updatePhone(String contactId, String newPhone) { getContact(contactId).setPhone(newPhone); }
    public void updateAddress(String contactId, String newAddress) { getContact(contactId).setAddress(newAddress); }

    private ContactClass getContact(String contactId) {
        ContactClass contact = contactsById.get(contactId);
        if (contact == null) throw new IllegalArgumentException("Contact ID not found");
        return contact;
    }
    private List<ContactClass> indexedLookup(Map<String, Set<String>> index, String key) {
        Set<String> ids = index.get(key);
        if (ids == null) return Collections.emptyList();
        List<ContactClass> results = new ArrayList<>();
        for (String id : ids) results.add(contactsById.get(id));
        results.sort(Comparator.comparing(ContactClass::getContactId));
        return results;
    }
    private void addToIndex(Map<String, Set<String>> index, String key, String id) {
        index.computeIfAbsent(key, ignored -> new HashSet<>()).add(id);
    }
    private void removeFromIndex(Map<String, Set<String>> index, String key, String id) {
        Set<String> ids = index.get(key);
        if (ids != null) { ids.remove(id); if (ids.isEmpty()) index.remove(key); }
    }
}
