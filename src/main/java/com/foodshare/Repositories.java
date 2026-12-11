package com.foodshare;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}

interface DonationRepository extends JpaRepository<Donation, Long> {
    List<Donation> findByRestaurantIdOrderByCreatedAtDesc(Long id);
    List<Donation> findByNgoIdOrderByCreatedAtDesc(Long id);
    List<Donation> findByStatusOrderByCreatedAtDesc(String status);
    List<Donation> findAllByOrderByCreatedAtDesc();
}

interface TrackingEventRepository extends JpaRepository<TrackingEvent, Long> {
    List<TrackingEvent> findByDonationIdOrderByTimeAsc(Long donationId);
    void deleteByDonationId(Long donationId);
}
