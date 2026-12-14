package com.isabella.proyectoLogiTrack.mapper;

import com.isabella.proyectoLogiTrack.dto.request.ClienteDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.ClienteDtoResponse;
import com.isabella.proyectoLogiTrack.model.Cliente;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public ClienteDtoResponse entityToDto(Cliente cliente) {
        if (cliente == null) return null;

        return new ClienteDtoResponse(
                cliente.getId(),
                cliente.getNombre(),
                cliente.getApellido(),
                cliente.getDocumento(),
                cliente.getTelefono(),
                cliente.getCorreo()
        );
    }

    public Cliente DtoToEntity(ClienteDtoRequest dto) {
        if (dto == null) return null;

        Cliente cliente = new Cliente();
        cliente.setNombre(dto.nombre());
        cliente.setApellido(dto.apellido());
        cliente.setDocumento(dto.documento());
        cliente.setTelefono(dto.telefono());
        cliente.setCorreo(dto.correo());

        return cliente;
    }

    public void updateEntityToDto(
            Cliente cliente,
            ClienteDtoRequest dto
    ) {
        cliente.setNombre(dto.nombre());
        cliente.setApellido(dto.apellido());
        cliente.setDocumento(dto.documento());
        cliente.setTelefono(dto.telefono());
        cliente.setCorreo(dto.correo());
    }
}
