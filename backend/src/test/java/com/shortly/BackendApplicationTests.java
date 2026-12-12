package com.shortly;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.shortly.entity.UrlMapping;
import com.shortly.repository.UrlRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BackendApplicationTests {

    @Autowired
    private UrlRepository urlRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void repositoryPersistsUrlMapping() {
        UrlMapping mapping = new UrlMapping();
        mapping.setLongUrl("https://example.com");
        mapping.setShortCode("Ab12Cd");

        UrlMapping saved = urlRepository.saveAndFlush(mapping);

        assertTrue(saved.getId() > 0);
        assertEquals("Ab12Cd", urlRepository.findByShortCode("Ab12Cd").orElseThrow().getShortCode());

        assertEquals(1, urlRepository.incrementClickCount("Ab12Cd"));
        entityManager.clear();
        assertEquals(1L, urlRepository.findByShortCode("Ab12Cd").orElseThrow().getClickCount());
    }
}
