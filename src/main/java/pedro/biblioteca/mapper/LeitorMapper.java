package pedro.biblioteca.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import pedro.biblioteca.dto.leitor.LeitorRequest;
import pedro.biblioteca.dto.leitor.LeitorResponse;
import pedro.biblioteca.entity.Leitor;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = EnderecoMapper.class)
public interface LeitorMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    Leitor toEntity(LeitorRequest request);

    LeitorResponse toResponse(Leitor entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    void updateEntity(LeitorRequest request, @MappingTarget Leitor entity);
}