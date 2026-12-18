package com.pawcare.repository;

import com.pawcare.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByFlagged(boolean flagged);
    List<Review> findByService_Provider_ProviderID(Integer providerID);
    List<Review> findByServiceServiceID(Long serviceID); // <-- match ProvService.getServiceID()
}
