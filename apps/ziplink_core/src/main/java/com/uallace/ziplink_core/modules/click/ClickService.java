package com.uallace.ziplink_core.modules.click;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.uallace.ziplink_core.modules.click.dto.ClickAnalyticsDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClickService {
  private final ClickRepository clickRepository;

  public List<ClickAnalyticsDTO> getClicksByUrlId(UUID urlId) {
    return clickRepository.findAnalyticsByUrlId(urlId);
  }
}
