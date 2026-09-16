package com.donatrack.serviciologistica.listeners;

import com.donatrack.serviciologistica.config.DonacionesRabbitMQConfig;
import com.donatrack.serviciologistica.dtos.donaciones.DonacionAsignadaRequest;
import com.donatrack.serviciologistica.services.EntregasService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class DonacionesListener {

    private final EntregasService entregasService;

    public DonacionesListener(EntregasService entregasService)
    {
        this.entregasService = entregasService;
    }

    @RabbitListener(queues = DonacionesRabbitMQConfig.ASIGNACION_QUEUE)
    public void recibirDonacionAsignada(DonacionAsignadaRequest donacion)
    {
        entregasService.crearEntregaConDonacion(donacion);
    }

}
