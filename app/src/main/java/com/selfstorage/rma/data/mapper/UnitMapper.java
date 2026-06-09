package com.selfstorage.rma.data.mapper;

import com.selfstorage.rma.data.local.UnitEntity;
import com.selfstorage.rma.data.remote.dto.UnitResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Mapira između {@link UnitResponse} DTO objekata i {@link UnitEntity} redova u kešu.
 */
public final class UnitMapper {

    private UnitMapper() {
    }

    public static UnitEntity toEntity(UnitResponse dto) {
        UnitEntity e = new UnitEntity();
        e.id = dto.id;
        e.broj = dto.broj;
        e.sprat = dto.sprat;
        e.status = dto.status;
        e.unitTypeId = dto.unitTypeId == null ? 0 : dto.unitTypeId;
        e.unitTypeNaziv = dto.unitTypeNaziv;
        e.cenaMesec = dto.cenaMesec;
        e.klimatizovano = dto.klimatizovano;
        e.povrsinaM2 = dto.povrsinaM2;
        return e;
    }

    public static UnitResponse toResponse(UnitEntity e) {
        UnitResponse dto = new UnitResponse();
        dto.id = e.id;
        dto.broj = e.broj;
        dto.sprat = e.sprat;
        dto.status = e.status;
        dto.unitTypeId = e.unitTypeId;
        dto.unitTypeNaziv = e.unitTypeNaziv;
        dto.cenaMesec = e.cenaMesec;
        dto.klimatizovano = e.klimatizovano;
        dto.povrsinaM2 = e.povrsinaM2;
        return dto;
    }

    public static List<UnitEntity> toEntities(List<UnitResponse> dtos) {
        List<UnitEntity> list = new ArrayList<>();
        for (UnitResponse dto : dtos) {
            list.add(toEntity(dto));
        }
        return list;
    }

    public static List<UnitResponse> toResponses(List<UnitEntity> entities) {
        List<UnitResponse> list = new ArrayList<>();
        for (UnitEntity e : entities) {
            list.add(toResponse(e));
        }
        return list;
    }
}
