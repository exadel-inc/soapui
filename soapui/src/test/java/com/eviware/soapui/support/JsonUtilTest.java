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

package com.eviware.soapui.support;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * @author joel.jonsson
 */
public class JsonUtilTest {
    @Test
    public void canParseWithSurroundingWhitespace() {
        new JsonUtil().parseTrimmedText("    \n\n   {1:2}\n\n \t   ");
    }

    @Test
    public void canParseWithPrecedingWhile1() {
        new JsonUtil().parseTrimmedText(" \n  while(1);  \n\n   {1:2}\n\n \t   ");
    }

    @Test
    public void formatKeepsBigNumbersExact() throws Exception {
        String formatted = JsonUtil.formatResponseContent(
                "{ \"big_int\": 123456789123456789123456789, \"big_dec\": 1234567891234567891.123456789 }");
        assertTrue(formatted, formatted.contains("123456789123456789123456789"));
        assertTrue(formatted, formatted.contains("1234567891234567891.123456789"));
    }

    @Test
    public void formatResponseContentKeepsTopLevelNumber() throws Exception {
        assertEquals("123456789123456789123456789", JsonUtil.formatResponseContent("123456789123456789123456789"));
    }

    @Test
    public void formatResponseContentReportsEmptyContainers() throws Exception {
        assertEquals("<Empty JSON content>", JsonUtil.formatResponseContent("{}"));
        assertEquals("<Empty JSON content>", JsonUtil.formatResponseContent("[]"));
    }

    @Test
    public void formatResponseContentKeepsDField() throws Exception {
        String formatted = JsonUtil.formatResponseContent("{\"d\":{\"id\":42}}");
        assertTrue(formatted, formatted.contains("\"d\""));
        assertTrue(formatted, formatted.contains("\"id\" : 42"));
    }
}
