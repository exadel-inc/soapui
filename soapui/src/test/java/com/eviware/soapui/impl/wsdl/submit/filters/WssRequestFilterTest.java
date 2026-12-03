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

import com.eviware.soapui.config.CredentialsConfig.AuthType;
import com.eviware.soapui.impl.wsdl.WsdlRequest;
import com.eviware.soapui.impl.wsdl.WsdlSubmitContext;
import com.eviware.soapui.impl.wsdl.endpoint.DefaultEndpointStrategy;
import com.eviware.soapui.impl.wsdl.support.wss.OutgoingWss;
import com.eviware.soapui.impl.wsdl.support.wss.DefaultWssContainer;
import com.eviware.soapui.impl.wsdl.submit.transports.http.BaseHttpRequestTransport;
import com.eviware.soapui.model.iface.SubmitContext;
import org.junit.Test;

import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class WssRequestFilterTest {

    @Test
    public void noAuthorizationDoesNotApplyRequestOutgoingWss() throws Exception {
        WsdlRequest wsdlRequest = mock(WsdlRequest.class, RETURNS_DEEP_STUBS);
        DefaultWssContainer wssContainer = mock(DefaultWssContainer.class);
        OutgoingWss outgoingWss = mock(OutgoingWss.class);
        DefaultEndpointStrategy endpointStrategy = mock(DefaultEndpointStrategy.class);

        when(wsdlRequest.getOperation().getInterface().getProject().getWssContainer()).thenReturn(wssContainer);
        when(wsdlRequest.getOperation().getInterface().getProject().getEndpointStrategy()).thenReturn(endpointStrategy);
        when(endpointStrategy.getEndpointDefaults(any())).thenReturn(mock(DefaultEndpointStrategy.EndpointDefaults.class));
        when(wsdlRequest.getAuthType()).thenReturn(AuthType.NO_AUTHORIZATION.toString());
        when(wsdlRequest.getOutgoingWss()).thenReturn("outgoing");
        when(wssContainer.getOutgoingWssByName("outgoing")).thenReturn(outgoingWss);

        SubmitContext context = mock(WsdlSubmitContext.class);
        when(context.getProperty(BaseHttpRequestTransport.REQUEST_CONTENT)).thenReturn("<Envelope/>");
        new WssRequestFilter().filterWsdlRequest(context, wsdlRequest);

        verify(outgoingWss, never()).processOutgoing(any(), any());
    }
}
