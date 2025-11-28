package ar.edu.utn.frba.dds.services.impl;

import ar.edu.utn.frba.dds.models.dtos.outputs.HechoOutputDto;
import ar.edu.utn.frba.dds.models.refactor.IProveedorExterno;
import ar.edu.utn.frba.dds.services.ProxyService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProxyServiceImpl implements ProxyService {

    IProveedorExterno[] proveedores;

    public ProxyServiceImpl(IProveedorExterno[] proveedores) {
        this.proveedores = proveedores;
    }

    @Override
    public List<HechoOutputDto> obtenerHechos() {
        List<HechoOutputDto> hechos = new ArrayList<>();
        for (IProveedorExterno proveedor : proveedores) {
            hechos.addAll(proveedor.obtenerDatos());
        }
        return hechos;
    }
    @Override
    public List<String> obtenerFuentes(){
        List<String> fuentes = new ArrayList<>();
        for (IProveedorExterno proveedor : proveedores) {
            proveedor.getNombreProveedor();
            fuentes.add(proveedor.getNombreProveedor());
        }
        return fuentes;
    }

}
