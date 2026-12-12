package com.shortly.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shortly.entity.ClickEvent;

public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {
    long countByShortCode(String shortCode);
    List<ClickEvent> findTop20ByShortCodeOrderByClickedAtDesc(String shortCode);
}
