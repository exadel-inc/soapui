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

package com.eviware.soapui.impl.wsdl.submit.filters;

import com.eviware.soapui.config.CredentialsConfig;
import com.eviware.soapui.impl.wsdl.WsdlProject;
import com.eviware.soapui.impl.wsdl.WsdlRequest;
import com.eviware.soapui.impl.wsdl.endpoint.DefaultEndpointStrategy;
import com.eviware.soapui.impl.wsdl.support.wss.DefaultWssContainer;
import com.eviware.soapui.model.iface.SubmitContext;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class WssRequestFilterTest {
    private static final String OUTGOING_WSS = "outgoing";

    private WssRequestFilter filter;
    private WsdlRequest wsdlRequest;
    private DefaultWssContainer wssContainer;

    @Before
    public void setup() {
        filter = new WssRequestFilter();
        wsdlRequest = mock(WsdlRequest.class, Mockito.RETURNS_DEEP_STUBS);
        wssContainer = mock(DefaultWssContainer.class);
        WsdlProject project = wsdlRequest.getOperation().getInterface().getProject();
        DefaultEndpointStrategy endpointStrategy = mock(DefaultEndpointStrategy.class, Mockito.RETURNS_DEEP_STUBS);

        when(project.getWssContainer()).thenReturn(wssContainer);
        when(project.getEndpointStrategy()).thenReturn(endpointStrategy);
        when(endpointStrategy.getEndpointDefaults(Mockito.any()).getOutgoingWss()).thenReturn(null);
        when(wsdlRequest.getOutgoingWss()).thenReturn(OUTGOING_WSS);
    }

    @Test
    public void outgoingWssIsNotAppliedWithNoAuthorization() {
        when(wsdlRequest.getAuthType()).thenReturn(CredentialsConfig.AuthType.NO_AUTHORIZATION.toString());

        filter.filterWsdlRequest(mock(SubmitContext.class), wsdlRequest);

        verify(wssContainer, never()).getOutgoingWssByName(OUTGOING_WSS);
    }

    @Test
    public void outgoingWssIsAppliedWithBasicAuthorization() {
        when(wsdlRequest.getAuthType()).thenReturn(CredentialsConfig.AuthType.GLOBAL_HTTP_SETTINGS.toString());

        filter.filterWsdlRequest(mock(SubmitContext.class), wsdlRequest);

        verify(wssContainer).getOutgoingWssByName(OUTGOING_WSS);
    }
}
