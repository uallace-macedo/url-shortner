package com.uallace.ziplink_core.modules.click;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.uallace.ziplink_core.modules.click.dto.ClickAnalyticsDTO;

import org.springframework.data.repository.query.Param;
public interface ClickRepository extends JpaRepository<ClickEntity, Long> {
  
  @Query("""
    SELECT new com.uallace.ziplink_core.modules.click.dto.ClickAnalyticsDTO(c.referrer, COUNT(c))
    FROM ClickEntity c
    WHERE c.url.id = :urlId
    GROUP BY c.referrer
    ORDER BY COUNT(c) DESC
  """)
  List<ClickAnalyticsDTO> findAnalyticsByUrlId(@Param("urlId") UUID urlID);
}
