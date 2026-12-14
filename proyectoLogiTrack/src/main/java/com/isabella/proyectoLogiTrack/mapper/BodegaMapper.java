package com.isabella.proyectoLogiTrack.mapper;

import com.isabella.proyectoLogiTrack.dto.request.BodegaDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.BodegaDtoResponse;
import com.isabella.proyectoLogiTrack.model.Bodega;
import com.isabella.proyectoLogiTrack.model.Persona;
import org.springframework.stereotype.Component;

@Component
public class BodegaMapper {

    public BodegaDtoResponse entityToDto(Bodega bodega) {
        if (bodega == null) return null;

        return new BodegaDtoResponse(
                bodega.getId(),
                bodega.getNombre(),
                bodega.getUbicacion(),
                bodega.getCiudad(),
                bodega.getCapacidad(),
                bodega.getEncargado() != null
                        ? bodega.getEncargado().getId() : null,
                bodega.getEncargado() != null
                        ? bodega.getEncargado().getNombre() + " "
                        + bodega.getEncargado().getApellido() : null
        );
    }

    public Bodega DtoToEntity(
            BodegaDtoRequest dto,
            Persona encargado
    ) {
        if (dto == null) return null;

        Bodega bodega = new Bodega();
        bodega.setNombre(dto.nombre());
        bodega.setUbicacion(dto.ubicacion());
        bodega.setCiudad(dto.ciudad());
        bodega.setCapacidad(dto.capacidad());
        bodega.setEncargado(encargado);

        return bodega;
    }

    public void updateEntityToDto(
            Bodega bodega,
            BodegaDtoRequest dto,
            Persona encargado
    ) {
        bodega.setNombre(dto.nombre());
        bodega.setUbicacion(dto.ubicacion());
        bodega.setCiudad(dto.ciudad());
        bodega.setCapacidad(dto.capacidad());
        bodega.setEncargado(encargado);
    }
}

