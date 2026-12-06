package pedro.biblioteca.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import pedro.biblioteca.dto.endereco.EnderecoDTO;
import pedro.biblioteca.entity.embeddable.Endereco;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface EnderecoMapper {

    Endereco toEntity(EnderecoDTO dto);

    EnderecoDTO toDto(Endereco entity);
}