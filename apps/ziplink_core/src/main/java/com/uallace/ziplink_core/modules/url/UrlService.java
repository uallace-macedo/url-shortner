package com.uallace.ziplink_core.modules.url;

import com.uallace.ziplink_core.infra.exceptions.custom.BadRequestException;
import com.uallace.ziplink_core.modules.url.dto.request.UrlCreateRequestDTO;
import com.uallace.ziplink_core.modules.url.dto.request.UrlUpdateRequestDTO;
import com.uallace.ziplink_core.modules.url.exceptions.UrlIdentifierAlreadyExistsException;
import com.uallace.ziplink_core.modules.url.exceptions.UrlNotFoundException;
import com.uallace.ziplink_core.modules.url.exceptions.UrlShortMaxClickCountException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UrlService {
    private final UrlRepository urlRepository;

    public UrlEntity create(UUID userId, UrlCreateRequestDTO urlCreateRequestDTO) {
        UUID id = UUID.randomUUID();
        String slug = generateSlug(id);

        Optional<UUID> saved = Optional.empty();
        int tries = 0;

        while(tries < 3 && saved.isEmpty()) {
            saved = urlRepository.create(id, urlCreateRequestDTO.url(), slug, urlCreateRequestDTO.identifier(), urlCreateRequestDTO.maxClickCount(), userId);
            tries++;
        }

        if(tries == 3 && saved.isEmpty()) throw new RuntimeException("Could not save URL due to slug conflict. Try again later.");
        return UrlEntity.builder()
                .id(id)
                .identifier(urlCreateRequestDTO.identifier())
                .slug(slug)
                .build();
    }

    public List<UrlEntity> findAllByUserId(UUID userId) {
        return urlRepository.findAllByUserId(userId);
    }

    @Transactional
    public UrlEntity updateUrl(UUID userId, UUID urlId, UrlUpdateRequestDTO updateRequestDTO) {
        UrlEntity url = urlRepository.findById(urlId)
                .orElseThrow(UrlNotFoundException::new);

        if(updateRequestDTO.identifier() != null && urlRepository.existsByIdentifierAndUserId(
                    updateRequestDTO.identifier(),
                    userId
            )
        ) throw new UrlIdentifierAlreadyExistsException();

        if(updateRequestDTO.identifier() != null) url.setIdentifier(updateRequestDTO.identifier());

        if(updateRequestDTO.maxClickCount() != null) {
            if(updateRequestDTO.maxClickCount() < 0) {
                url.setMaxClickCount(null);
            } else if(updateRequestDTO.maxClickCount() < url.getClickCount()) {
                throw new UrlShortMaxClickCountException();
            } else {
                url.setMaxClickCount(updateRequestDTO.maxClickCount());
            }
        }

        return url;
    }

    public void delete(UUID userId, UUID urlId) {
        UrlEntity url = urlRepository.findByIdAndUserId(urlId, userId)
                .orElseThrow(() -> new BadRequestException("Neither you own this URL nor it exists"));

        urlRepository.delete(url);
    }

    public int deleteUrlsInactivedAbove30Days() {
        OffsetDateTime limit = OffsetDateTime.now().minusDays(30);
        return urlRepository.deleteUrlsInactivedAbove30Days(limit);
    }

    private String generateSlug(UUID id) {
        String BASE64 = "w8N1D7zkYp5L9vM4uG2tRjH6fS3dA0sQeWqErbVcXyZxiToUuIomKLPBJChngF";
        StringBuilder sb = new StringBuilder(6);

        int hashCode = Math.abs(id.hashCode());
        while(sb.length() < 6) {
            int idx = Math.abs(hashCode % 62);
            sb.append(BASE64.charAt(idx));
            hashCode /= 62;
        }

        return sb.toString();
    }
}
