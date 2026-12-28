package org.example.service.api;

import org.example.model.vo.Address;

/**
 * Inbound use-case API for managing a customer's delivery address book (ISP).
 */
public interface AddressBookUseCase {

    /**
     * Unidentified address input submitted by a caller so the service layer owns ID generation.
     */
    record AddressDraft(
            String recipientName,
            String phone,
            String province,
            String city,
            String streetAddress,
            String postalCode,
            String title,
            boolean isDefault
    ) {
    }

    /**
     * Adds a delivery address to the user's address book.
     *
     * @param userId  non-blank user identifier
     * @param address non-null address value object
     */
    void addAddress(String userId, Address address);

    /**
     * Generates a new address identifier and adds a delivery address from the provided draft.
     *
     * @param userId non-blank user identifier
     * @param draft  non-null address draft without an assigned identifier
     * @return the persisted {@link Address} including its generated identifier
     */
    Address addAddress(String userId, AddressDraft draft);

    /**
     * Updates an existing owned delivery address.
     *
     * @param userId  non-blank user identifier
     * @param address updated address sharing an existing {@code addressId}
     */
    void updateAddress(String userId, Address address);

    /**
     * Removes a delivery address by its identifier.
     *
     * @param userId    non-blank user identifier
     * @param addressId non-blank address identifier
     */
    void removeAddress(String userId, String addressId);

    /**
     * Designates an owned address as the customer's default delivery address.
     *
     * @param userId    non-blank user identifier
     * @param addressId non-blank address identifier
     */
    void setDefaultAddress(String userId, String addressId);
}
