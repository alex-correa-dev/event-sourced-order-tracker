package io.github.alexcorreadev.event_sourced_order_tracker.application.port;

import java.util.List;

public interface EventStoreRepository {

    /**
     * Carrega todos os eventos de um stream de pedido.
     * @return lista de eventos (pode ser vazia se o stream não existir)
     */
    List<Object> load(String orderId);

    /**
     * Anexa novos eventos a um stream com controle de concorrência otimista.
     * @param expectedRevision versão esperada do stream (-1 para novo stream)
     */
    void save(String orderId, List<Object> events, long expectedRevision);

    /**
     * Retorna a versão atual do stream (número de eventos - 1). Retorna -1 se não existir.
     */
    long getCurrentRevision(String orderId);
}