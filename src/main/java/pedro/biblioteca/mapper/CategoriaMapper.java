package pedro.biblioteca.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import pedro.biblioteca.dto.categoria.CategoriaRequest;
import pedro.biblioteca.dto.categoria.CategoriaResponse;
import pedro.biblioteca.entity.Categoria;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CategoriaMapper {

    @Mapping(target = "id", ignore = true)
    Categoria toEntity(CategoriaRequest request);

    CategoriaResponse toResponse(Categoria entity);
}