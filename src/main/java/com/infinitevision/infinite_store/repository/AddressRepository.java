package com.infinitevision.infinite_store.repository;

import com.infinitevision.infinite_store.domain.model.enums.Address;
import com.infinitevision.infinite_store.domain.model.enums.User;
import com.infinitevision.infinite_store.domain.model.enums.AddressType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {

    // Check if user has any address
    boolean existsByUser(User user);

    // Check if user already has HOME / WORK
    boolean existsByUserAndAddressType(User user, AddressType addressType);

    // Get all addresses of a user
    List<Address> findByUser(User user);


    Optional<Address> findByUserAndAddressLine1AndAddressLine2AndCityAndStateAndPincodeAndAddressType(
            User user,
            String addressLine1,
            String addressLine2,
            String city,
            String state,
            String pincode,
            AddressType addressType
    );
    void deleteByUserId(Long userId);
    boolean existsByUserAndAddressTypeAndIdNot(
            User user,
            AddressType addressType,
            Long id
    );
    @Modifying
    @Query("UPDATE Address a SET a.defaultAddress = false WHERE a.user = :user")
    void clearDefaultAddress(@Param("user") User user);



}
