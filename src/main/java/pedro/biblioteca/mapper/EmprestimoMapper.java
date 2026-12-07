package pedro.biblioteca.mapper;

import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import pedro.biblioteca.dto.emprestimo.EmprestimoResponse;
import pedro.biblioteca.entity.Emprestimo;

import java.time.Instant;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface EmprestimoMapper {

    @Mapping(target = "livroId", source = "livro.id")
    @Mapping(target = "titulo", source = "livro.titulo")
    @Mapping(target = "leitorId", source = "leitor.id")
    @Mapping(target = "leitor", source = "leitor.nome")
    @Mapping(target = "atrasado", expression = "java(entity.isAtrasado(referencia))")
    EmprestimoResponse toResponse(Emprestimo entity, @Context Instant referencia);
}
