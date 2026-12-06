package pedro.biblioteca.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import pedro.biblioteca.dto.autor.AutorRequest;
import pedro.biblioteca.dto.autor.AutorResponse;
import pedro.biblioteca.entity.Autor;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AutorMapper {

    @Mapping(target = "id", ignore = true)
    Autor toEntity(AutorRequest request);

    AutorResponse toResponse(Autor entity);
}