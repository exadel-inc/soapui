/*
 * SoapUI, Copyright (C) 2004-2022 SmartBear Software
 *
 * Licensed under the EUPL, Version 1.1 or - as soon as they will be approved by the European Commission - subsequent 
 * versions of the EUPL (the "Licence"); 
 * You may not use this work except in compliance with the Licence. 
 * You may obtain a copy of the Licence at: 
 * 
 * http://ec.europa.eu/idabc/eupl 
 * 
 * Unless required by applicable law or agreed to in writing, software distributed under the Licence is 
 * distributed on an "AS IS" basis, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either 
 * express or implied. See the Licence for the specific language governing permissions and limitations 
 * under the Licence. 
 */

package com.smartbear.swagger;

import com.eviware.soapui.impl.rest.RestService;
import com.eviware.soapui.impl.wsdl.WsdlProject;
import com.sun.net.httpserver.HttpServer;
import org.junit.Test;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertNotNull;

public class OpenApiServerEndpointsTest {

    @Test
    public void importsServersOfOpenApi3JsonThroughFactory() throws Exception {
        String url = getClass().getResource("openapi3-servers.json").toString();

        SwaggerImporter importer = SwaggerUtils.createSwaggerImporter(url, new WsdlProject());
        assertNotNull(importer);

        RestService[] services = importer.importSwagger(url);
        assertArrayEquals(new String[]{"https://api.dev.openbankingproject.ch"}, services[0].getEndpoints());
    }

    @Test
    public void resolvesRelativeServerAgainstDefinitionUrl() throws Exception {
        byte[] spec = ("openapi: 3.0.1\n"
                + "info:\n  title: Relative\n  version: '1.0'\n"
                + "servers:\n  - url: /v1\n"
                + "paths:\n  /accounts:\n    get:\n      responses:\n        '200':\n          description: OK\n")
                .getBytes(StandardCharsets.UTF_8);
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/spec.yaml", exchange -> {
            exchange.sendResponseHeaders(200, spec.length);
            try (OutputStream body = exchange.getResponseBody()) {
                body.write(spec);
            }
        });
        server.start();
        try {
            String base = "http://localhost:" + server.getAddress().getPort();
            String url = base + "/spec.yaml";

            RestService[] services = SwaggerUtils.createSwaggerImporter(url, new WsdlProject()).importSwagger(url);
            assertArrayEquals(new String[]{base + "/v1"}, services[0].getEndpoints());
        } finally {
            server.stop(0);
        }
    }
}
