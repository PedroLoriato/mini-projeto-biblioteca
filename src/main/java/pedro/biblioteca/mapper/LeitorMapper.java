package pedro.biblioteca.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import pedro.biblioteca.dto.leitor.LeitorRequest;
import pedro.biblioteca.dto.leitor.LeitorResponse;
import pedro.biblioteca.entity.Leitor;
import pedro.biblioteca.util.TextoUtil;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = EnderecoMapper.class,
        imports = TextoUtil.class
)
public interface LeitorMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "ativo", ignore = true)
    @Mapping(target = "nome", expression = "java(TextoUtil.normalizar(request.nome()))")
    @Mapping(target = "email", expression = "java(TextoUtil.normalizar(request.email()))")
    Leitor toEntity(LeitorRequest request);

    LeitorResponse toResponse(Leitor entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "ativo", ignore = true)
    @Mapping(target = "nome", expression = "java(TextoUtil.normalizar(request.nome()))")
    @Mapping(target = "email", expression = "java(TextoUtil.normalizar(request.email()))")
    void updateEntity(LeitorRequest request, @MappingTarget Leitor entity);
}
