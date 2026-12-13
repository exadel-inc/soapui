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

package com.eviware.soapui.impl.wsdl.support.wsdl;

import com.ibm.wsdl.extensions.soap.SOAPHeaderImpl;
import com.ibm.wsdl.extensions.soap12.SOAP12HeaderImpl;
import org.junit.Test;

import javax.wsdl.BindingInput;
import javax.wsdl.BindingOperation;
import javax.wsdl.BindingOutput;
import javax.wsdl.Definition;
import javax.wsdl.Message;
import javax.wsdl.Part;
import javax.wsdl.extensions.ExtensibilityElement;
import javax.wsdl.extensions.soap.SOAPHeader;
import javax.wsdl.extensions.soap12.SOAP12Header;
import javax.wsdl.factory.WSDLFactory;
import javax.xml.namespace.QName;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class WsdlUtilsHeaderPartTest {

    private static final QName MESSAGE_NAME = new QName("urn:test", "RequestMessage");

    @Test
    public void detectsSoap11HeaderParts() throws Exception {
        SOAPHeader input = new SOAPHeaderImpl();
        input.setMessage(MESSAGE_NAME);
        input.setPart("header");
        SOAPHeader output = new SOAPHeaderImpl();
        output.setMessage(MESSAGE_NAME);
        output.setPart("header");

        assertHeaderDetection(input, output);
    }

    @Test
    public void detectsSoap12HeaderParts() throws Exception {
        SOAP12Header input = new SOAP12HeaderImpl();
        input.setMessage(MESSAGE_NAME);
        input.setPart("header");
        SOAP12Header output = new SOAP12HeaderImpl();
        output.setMessage(MESSAGE_NAME);
        output.setPart("header");

        assertHeaderDetection(input, output);
    }

    private void assertHeaderDetection(ExtensibilityElement inputHeader,
                                       ExtensibilityElement outputHeader) throws Exception {
        Definition definition = WSDLFactory.newInstance().newDefinition();
        Message message = definition.createMessage();
        message.setQName(MESSAGE_NAME);
        Part headerPart = definition.createPart();
        headerPart.setName("header");
        Part bodyPart = definition.createPart();
        bodyPart.setName("body");

        BindingInput bindingInput = definition.createBindingInput();
        bindingInput.addExtensibilityElement(inputHeader);
        BindingOutput bindingOutput = definition.createBindingOutput();
        bindingOutput.addExtensibilityElement(outputHeader);
        BindingOperation bindingOperation = definition.createBindingOperation();
        bindingOperation.setBindingInput(bindingInput);
        bindingOperation.setBindingOutput(bindingOutput);

        assertTrue(WsdlUtils.isHeaderInputPart(headerPart, message, bindingOperation));
        assertFalse(WsdlUtils.isHeaderInputPart(bodyPart, message, bindingOperation));
        assertTrue(WsdlUtils.isHeaderOutputPart(headerPart, message, bindingOperation));
        assertFalse(WsdlUtils.isHeaderOutputPart(bodyPart, message, bindingOperation));
    }
}
