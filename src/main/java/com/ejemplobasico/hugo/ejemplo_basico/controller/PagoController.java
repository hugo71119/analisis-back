package com.ejemplobasico.hugo.ejemplo_basico.controller;

import com.ejemplobasico.hugo.ejemplo_basico.dto.PreferenciaDTO;
import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.preference.Preference;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pagos")
public class PagoController {

    @PostMapping("/crear-preferencia")
    public String crearPreferencia(@RequestBody PreferenciaDTO datos) throws MPException, MPApiException {

        MercadoPagoConfig.setAccessToken("APP_USR-8617259963283058-072916-82635c18c805cde0b5f195ba1e3a9259-2584906319");

        PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
            .success("http://localhost:5173/")
            .failure("http://localhost:5173/nosotros")
            .pending("http://localhost:5173/reservaciones")
            .build();

        PreferenceItemRequest itemRequest =
        PreferenceItemRequest.builder()
            .title(datos.getTitulo())
            .quantity(datos.getCantidad())
            .currencyId("MXN")
            .unitPrice(new BigDecimal(datos.getPrecio()))
            .build();

        List<PreferenceItemRequest> items = new ArrayList<>();
        items.add(itemRequest);

        PreferenceRequest preferenceRequest = PreferenceRequest.builder()
        .items(items).backUrls(backUrls).build();

        PreferenceClient client = new PreferenceClient();

        Preference preference = client.create(preferenceRequest);

        return preference.getInitPoint(); // esta URL la abres en el frontend
    }
}
