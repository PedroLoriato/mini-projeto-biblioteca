package pedro.biblioteca.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import pedro.biblioteca.dto.categoria.CategoriaRequest;
import pedro.biblioteca.dto.categoria.CategoriaResponse;
import pedro.biblioteca.entity.Categoria;
import pedro.biblioteca.util.TextoUtil;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, imports = TextoUtil.class)
public interface CategoriaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "nome", expression = "java(TextoUtil.normalizar(request.nome()))")
    @Mapping(target = "descricao", expression = "java(TextoUtil.normalizar(request.descricao()))")
    Categoria toEntity(CategoriaRequest request);

    CategoriaResponse toResponse(Categoria entity);
}
