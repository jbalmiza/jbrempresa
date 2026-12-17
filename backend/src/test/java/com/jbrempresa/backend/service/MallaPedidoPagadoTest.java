package com.jbrempresa.backend.service;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import org.junit.jupiter.api.Test;

import com.jbrempresa.backend.entity.DocumentoVenta;
import com.jbrempresa.backend.repository.MallaRepository;

class MallaPedidoPagadoTest {
    @Test
    void unPedidoCobradoLiberaLaPosicionAunqueSigaEmitido() {
        MallaRepository repositorio = mock(MallaRepository.class);
        DocumentoVenta pedido = new DocumentoVenta();
        pedido.setEmpId(1L);
        pedido.setDovId(51L);
        pedido.setDovFilMal(2);
        pedido.setDovColMal(3);
        pedido.setDovEst("EMITIDO");
        pedido.setDovPag(true);

        new MallaService(repositorio).sincronizarPedido(pedido);

        verify(repositorio).deleteByEmpIdAndMalEntAndMalRefId(1L, "PEDIDOS", 51L);
        verifyNoMoreInteractions(repositorio);
    }
}
