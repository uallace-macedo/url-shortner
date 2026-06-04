package com.uallace.ziplink_core.modules.url.mappers;

import com.uallace.ziplink_core.modules.url.UrlEntity;
import com.uallace.ziplink_core.modules.url.dto.response.UrlDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface UrlMapper {
    UrlMapper INSTANCE = Mappers.getMapper(UrlMapper.class);
    UrlDTO toDTO(UrlEntity urlEntity);
    List<UrlDTO> toDTO(List<UrlEntity> urlEntities);
}
