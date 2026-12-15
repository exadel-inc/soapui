package com.eviware.soapui.impl.support;

import com.eviware.soapui.DefaultSoapUICore;
import com.eviware.soapui.SoapUI;
import com.eviware.soapui.SoapUICore;
import com.eviware.soapui.impl.rest.mock.RestMockRequest;
import com.eviware.soapui.impl.wsdl.mock.WsdlMockRequest;
import com.eviware.soapui.impl.wsdl.mock.WsdlMockRunContext;
import com.eviware.soapui.support.xml.XmlUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.Logger;
import org.apache.xmlbeans.XmlException;
import org.apache.xmlbeans.XmlObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

@RunWith(MockitoJUnitRunner.class)
public class AbstractMockRequestTest {

    private static final String ENCRYPTED_VALUE = "<element>ENCRYPTED_VALUE</element>";
    private static final String CLEAR_TEXT_VALUE = "<element>CLEAR_TEXT_VALUE</element>";
    private static final byte[] BINARY_CONTENT =
            {(byte) 0x5D, 0x00, 0x00, (byte) 0x80, 0x00, (byte) 0xFF, (byte) 0xC3, (byte) 0x28};

    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private WsdlMockRunContext context;

    private WsdlMockRequest mockRequest;
    private SoapUICore originalSoapUICore;
    private boolean originalIsCommandLine;
    private Logger originalCoreLog;

    @Before
    public void setUp() throws Exception {
        originalSoapUICore = SoapUI.getSoapUICore();
        originalIsCommandLine = SoapUI.isCommandLine();
        originalCoreLog = DefaultSoapUICore.log;
        when(request.getHeaderNames()).thenReturn(Collections.enumeration(Collections.singletonList("testElement")));
        mockRequest = new WsdlMockRequest(request, response, context);
    }

    @After
    public void tearDown() {
        SoapUI.setSoapUICore(originalSoapUICore, originalIsCommandLine);
        DefaultSoapUICore.log = originalCoreLog;
    }

    @Test
    public void testRefreshRequestXmlObject_whenContentIsNotEmpty_thenReplaceRequestXmlObject() throws XmlException {
        mockRequest.setRequestContent(CLEAR_TEXT_VALUE);
        mockRequest.setRequestXmlObject(createEncryptedXmlObject());

        mockRequest.refreshRequestXmlObject();

        XmlObject requestXmlObject = mockRequest.getRequestXmlObject();
        assertEquals(requestXmlObject.toString(), CLEAR_TEXT_VALUE);
    }

    @Test
    public void testRefreshRequestXmlObject_whenContentIsEmpty_thenNotReplaceRequestXmlObject() throws XmlException {
        mockRequest.setRequestContent(StringUtils.EMPTY);
        mockRequest.setRequestXmlObject(createEncryptedXmlObject());

        mockRequest.refreshRequestXmlObject();

        XmlObject requestXmlObject = mockRequest.getRequestXmlObject();
        assertEquals(requestXmlObject.toString(), ENCRYPTED_VALUE);
    }

    @Test
    public void testGetRawRequestData_whenPostingBinaryContent_thenReturnsOriginalBytes() throws Exception {
        RestMockRequest restMockRequest = createPostRequest(BINARY_CONTENT);

        assertArrayEquals(BINARY_CONTENT, restMockRequest.getRawRequestData());
    }

    @Test
    public void testGetRawRequestData_whenContentChangedAfterPost_thenReturnsUpdatedContent() throws Exception {
        RestMockRequest restMockRequest = createPostRequest(BINARY_CONTENT);

        restMockRequest.setRequestContent(CLEAR_TEXT_VALUE);

        assertEquals(CLEAR_TEXT_VALUE, restMockRequest.getRequestContent());
        assertArrayEquals(CLEAR_TEXT_VALUE.getBytes(), restMockRequest.getRawRequestData());
    }

    private RestMockRequest createPostRequest(byte[] body) throws Exception {
        DefaultSoapUICore.log = mock(Logger.class);
        SoapUI.setSoapUICore(new DefaultSoapUICore(), true);
        SoapUI.getSettings();
        final ByteArrayInputStream source = new ByteArrayInputStream(body);
        when(request.getMethod()).thenReturn("POST");
        when(request.getContentType()).thenReturn("application/octet-stream");
        when(request.getInputStream()).thenReturn(new ServletInputStream() {
            @Override
            public int read() {
                return source.read();
            }
        });
        return new RestMockRequest(request, response, context);
    }

    private XmlObject createEncryptedXmlObject() throws XmlException {
        return XmlUtils.createXmlObject(ENCRYPTED_VALUE);
    }

}