
package com.shortly.repository;

import com.shortly.entity.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UrlRepository extends JpaRepository<UrlMapping, Long> {

    Optional<UrlMapping> findByShortCode(String shortCode);

    Optional<UrlMapping> findByLongUrl(String longUrl);

    boolean existsByShortCode(String shortCode);

    @Modifying
    @Query("update UrlMapping u set u.clickCount = coalesce(u.clickCount, 0) + 1 where u.shortCode = :shortCode")
    int incrementClickCount(String shortCode);
}
