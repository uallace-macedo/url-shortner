package com.uallace.ziplink_core.modules.click.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface ClickMapper {
  ClickMapper INSTANCE = Mappers.getMapper(ClickMapper.class);
}
