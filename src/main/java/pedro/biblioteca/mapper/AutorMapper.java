package pedro.biblioteca.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import pedro.biblioteca.dto.autor.AutorRequest;
import pedro.biblioteca.dto.autor.AutorResponse;
import pedro.biblioteca.entity.Autor;
import pedro.biblioteca.util.TextoUtil;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, imports = TextoUtil.class)
public interface AutorMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "nome", expression = "java(TextoUtil.normalizar(request.nome()))")
    @Mapping(target = "nacionalidade", expression = "java(TextoUtil.normalizar(request.nacionalidade()))")
    Autor toEntity(AutorRequest request);

    AutorResponse toResponse(Autor entity);
}
