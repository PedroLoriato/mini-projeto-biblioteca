package pedro.biblioteca.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import pedro.biblioteca.dto.livro.LivroRequest;
import pedro.biblioteca.dto.livro.LivroResponse;
import pedro.biblioteca.entity.Livro;
import pedro.biblioteca.entity.LivroAutor;
import pedro.biblioteca.util.TextoUtil;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, imports = TextoUtil.class)
public interface LivroMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "titulo", expression = "java(TextoUtil.normalizar(request.titulo()))")
    @Mapping(target = "quantidadeDisponivel", source = "quantidadeTotal")
    @Mapping(target = "versao", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "autores", ignore = true)
    Livro toEntity(LivroRequest request);

    @Mapping(target = "categoria", source = "categoria.nome")
    @Mapping(target = "autores", expression = "java(mapAutores(entity.getAutores()))")
    LivroResponse toResponse(Livro entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "titulo", expression = "java(TextoUtil.normalizar(request.titulo()))")
    @Mapping(target = "quantidadeDisponivel", ignore = true)
    @Mapping(target = "versao", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "autores", ignore = true)
    void updateEntity(LivroRequest request, @MappingTarget Livro entity);

    default List<String> mapAutores(List<LivroAutor> autores) {
        if (Objects.isNull(autores)) {
            return Collections.emptyList();
        }
        return autores.stream()
                .map(vinculo -> vinculo.getAutor().getNome())
                .toList();
    }
}
