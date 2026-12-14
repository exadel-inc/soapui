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

package com.eviware.soapui.impl.wsdl.teststeps.assertions.json;

import com.eviware.soapui.config.TestAssertionConfig;
import com.eviware.soapui.impl.wsdl.WsdlSubmitContext;
import com.eviware.soapui.model.testsuite.Assertable;
import com.eviware.soapui.model.testsuite.AssertionException;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class JsonPathExistenceAssertionTest {
    private static final String JSON = "{\"a\":{\"b\":1}}";

    private Assertable assertable;
    private JsonPathExistenceAssertion assertion;

    @Before
    public void setUp() {
        assertable = mock(Assertable.class);
        assertion = new JsonPathExistenceAssertion(TestAssertionConfig.Factory.newInstance(), assertable);
    }

    @Test
    public void missingLeafMatchesFalse() throws Exception {
        assertPasses("$.a.missing", "false");
    }

    @Test(expected = AssertionException.class)
    public void missingLeafFailsTrue() throws Exception {
        assertPasses("$.a.missing", "true");
    }

    @Test
    public void missingIntermediateMatchesFalse() throws Exception {
        assertPasses("$.missing.b", "false");
    }

    @Test(expected = AssertionException.class)
    public void missingIntermediateFailsTrue() throws Exception {
        assertPasses("$.missing.b", "true");
    }

    @Test
    public void existingPathMatchesTrue() throws Exception {
        assertPasses("$.a.b", "true");
    }

    @Test(expected = AssertionException.class)
    public void existingPathFailsFalse() throws Exception {
        assertPasses("$.a.b", "false");
    }

    @Test(expected = AssertionException.class)
    public void invalidJsonFails() throws Exception {
        assertion.setPath("$.a.b");
        assertion.setExpectedContent("false");
        assertion.assertContent("{\"a\":", new WsdlSubmitContext(null), "Response");
    }

    @Test(expected = AssertionException.class)
    public void invalidJsonPathFails() throws Exception {
        assertPasses("$.a[", "false");
    }

    @Test
    public void selectFromCurrentReturnsFalseForMissingPath() {
        when(assertable.getAssertableContent()).thenReturn(JSON);
        assertion.setPath("$.a.missing");

        assertion.selectFromCurrent();

        assertEquals("false", assertion.getExpectedContent());
    }

    private void assertPasses(String path, String expected) throws AssertionException {
        assertion.setPath(path);
        assertion.setExpectedContent(expected);
        assertNotNull(assertion.assertContent(JSON, new WsdlSubmitContext(null), "Response"));
    }
}
