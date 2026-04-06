package com.wms.essential.service.mantenedores;

import com.wms.essential.domain.Cliente;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public Page<Cliente> buscar(String nombre, String estado, Pageable pageable) {
        Specification<Cliente> spec = Specification.where(null);
        if (nombre != null && !nombre.isBlank()) {
            spec = spec.and((root, q, cb) ->
                cb.like(cb.lower(root.get("nomCliente")), "%" + nombre.toLowerCase() + "%"));
        }
        if (estado != null && !estado.isBlank()) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("codEstado"), estado));
        }
        return clienteRepository.findAll(spec, pageable);
    }

    public Cliente obtener(String codCliente) {
        return clienteRepository.findById(codCliente)
                .orElseThrow(() -> WmsException.notFound("Cliente", codCliente));
    }

    @Transactional
    public Cliente crear(Cliente cliente) {
        if (clienteRepository.existsById(cliente.getCodCliente())) {
            throw WmsException.conflict("Ya existe un cliente con código: " + cliente.getCodCliente());
        }
        return clienteRepository.save(cliente);
    }

    @Transactional
    public Cliente actualizar(String cod, Cliente datos) {
        Cliente cliente = obtener(cod);
        cliente.setNomCliente(datos.getNomCliente());
        cliente.setDireccion(datos.getDireccion());
        cliente.setTelefono(datos.getTelefono());
        cliente.setEmail(datos.getEmail());
        cliente.setCodEstado(datos.getCodEstado());
        return clienteRepository.save(cliente);
    }

    @Transactional
    public void desactivar(String cod) {
        Cliente cliente = obtener(cod);
        cliente.setCodEstado("I");
        clienteRepository.save(cliente);
    }
}
