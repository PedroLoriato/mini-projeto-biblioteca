package pedro.biblioteca.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import pedro.biblioteca.dto.endereco.EnderecoDTO;
import pedro.biblioteca.entity.embeddable.Endereco;
import pedro.biblioteca.util.TextoUtil;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, imports = TextoUtil.class)
public interface EnderecoMapper {

    @Mapping(target = "logradouro", expression = "java(TextoUtil.normalizar(dto.logradouro()))")
    @Mapping(target = "cidade", expression = "java(TextoUtil.normalizar(dto.cidade()))")
    Endereco toEntity(EnderecoDTO dto);

    EnderecoDTO toDto(Endereco entity);
}
