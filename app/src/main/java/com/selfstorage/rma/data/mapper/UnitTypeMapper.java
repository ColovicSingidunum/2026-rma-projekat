package com.selfstorage.rma.data.mapper;

import com.selfstorage.rma.data.local.UnitTypeEntity;
import com.selfstorage.rma.data.remote.dto.UnitTypeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Mapira između {@link UnitTypeResponse} DTO objekata i {@link UnitTypeEntity} redova u kešu.
 */
public final class UnitTypeMapper {

    private UnitTypeMapper() {
    }

    public static UnitTypeEntity toEntity(UnitTypeResponse dto) {
        UnitTypeEntity e = new UnitTypeEntity();
        e.id = dto.id;
        e.naziv = dto.naziv;
        e.povrsinaM2 = dto.povrsinaM2;
        e.klimatizovano = dto.klimatizovano;
        e.cenaMesec = dto.cenaMesec;
        return e;
    }

    public static UnitTypeResponse toResponse(UnitTypeEntity e) {
        UnitTypeResponse dto = new UnitTypeResponse();
        dto.id = e.id;
        dto.naziv = e.naziv;
        dto.povrsinaM2 = e.povrsinaM2;
        dto.klimatizovano = e.klimatizovano;
        dto.cenaMesec = e.cenaMesec;
        return dto;
    }

    public static List<UnitTypeEntity> toEntities(List<UnitTypeResponse> dtos) {
        List<UnitTypeEntity> list = new ArrayList<>();
        for (UnitTypeResponse dto : dtos) {
            list.add(toEntity(dto));
        }
        return list;
    }

    public static List<UnitTypeResponse> toResponses(List<UnitTypeEntity> entities) {
        List<UnitTypeResponse> list = new ArrayList<>();
        for (UnitTypeEntity e : entities) {
            list.add(toResponse(e));
        }
        return list;
    }
}
