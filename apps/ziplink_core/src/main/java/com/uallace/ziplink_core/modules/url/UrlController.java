package com.uallace.ziplink_core.modules.url;

import com.uallace.ziplink_core.infra.exceptions.custom.BadRequestException;
import com.uallace.ziplink_core.modules.click.ClickService;
import com.uallace.ziplink_core.modules.click.dto.ClickAnalyticsDTO;
import com.uallace.ziplink_core.modules.url.dto.request.UrlCreateRequestDTO;
import com.uallace.ziplink_core.modules.url.dto.request.UrlUpdateRequestDTO;
import com.uallace.ziplink_core.modules.url.dto.response.UrlCreateResponseDTO;
import com.uallace.ziplink_core.modules.url.dto.response.UrlDTO;
import com.uallace.ziplink_core.modules.url.mappers.UrlMapper;
import com.uallace.ziplink_core.modules.user.model.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/urls")
@RequiredArgsConstructor
public class UrlController {
    private final UrlService urlService;
    private final ClickService clickService;

    @GetMapping("")
    public ResponseEntity<List<UrlDTO>> findAll(@AuthenticationPrincipal UserPrincipal user) {
        List<UrlDTO> urls = UrlMapper.INSTANCE.toDTO(urlService.findAllByUserId(user.getId()));
        return ResponseEntity.ok(urls);
    }

    @PostMapping("")
    public ResponseEntity<UrlCreateResponseDTO> create(@AuthenticationPrincipal UserPrincipal user, @Valid @RequestBody UrlCreateRequestDTO urlCreateRequestDTO) {
        UrlEntity url = urlService.create(user.getId(), urlCreateRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(new UrlCreateResponseDTO(url.getSlug(), url.getIdentifier()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable("id") String urlId,
            @Valid @RequestBody UrlUpdateRequestDTO updateRequestDTO
    ) {
        if(updateRequestDTO.identifier() == null && updateRequestDTO.maxClickCount() == null) {
            throw new BadRequestException("Please provide at least either valid identifier or max_click_count");
        }

        try {
            UUID parsedUrlId = UUID.fromString(urlId);

            UrlEntity updated = urlService.updateUrl(
                    user.getId(),
                    parsedUrlId,
                    updateRequestDTO
            );

            return ResponseEntity.ok(
                    UrlMapper.INSTANCE.toDTO(updated)
            );
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Please provide a valid url_id");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable("id") String urlId
    ) {
        try {
            UUID parsedUrlId = UUID.fromString(urlId);
            urlService.delete(user.getId(), parsedUrlId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Please provide a valid url_id");
        }
    }

    @GetMapping("/{id}/clicks")
    public ResponseEntity<?> getClicks(
        @PathVariable("id") String urlId
    ) {
        try {
            UUID parsedUrlId = UUID.fromString(urlId);
            List<ClickAnalyticsDTO> analytics = clickService.getClicksByUrlId(parsedUrlId);
            return ResponseEntity.ok(analytics);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Please provide a valid url_id");
        }
    }
}
