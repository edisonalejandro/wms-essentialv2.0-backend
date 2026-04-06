package com.wms.essential.service.mantenedores;

import com.wms.essential.domain.Parametro;
import com.wms.essential.domain.ParametroId;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.ParametroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ParametroService {

    private final ParametroRepository parametroRepository;

    public List<Parametro> listarPorAlmacen(String codAlmacen) {
        return parametroRepository.findByCodAlmacen(codAlmacen);
    }

    public Parametro obtener(String codParametro, String codAlmacen) {
        return parametroRepository.findById(new ParametroId(codParametro, codAlmacen))
                .orElseThrow(() -> WmsException.notFound("Parametro", codParametro + "/" + codAlmacen));
    }

    @Transactional
    public Parametro guardar(Parametro parametro) {
        return parametroRepository.save(parametro);
    }

    @Transactional
    public Parametro actualizar(String codParametro, String codAlmacen, String nuevoValor) {
        Parametro parametro = obtener(codParametro, codAlmacen);
        parametro.setValor(nuevoValor);
        return parametroRepository.save(parametro);
    }
}
