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

package com.eviware.soapui.impl.rest.panels.request.views.json;

import com.eviware.soapui.support.UISupport;
import com.eviware.x.dialogs.XFileDialogs;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class JsonResponseViewTest {
    private static final String JSON = "{\"myvalue\": \"abc\u011E\u00DC\u015E\u0130\u00D6\u00C7def\"}";

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    private XFileDialogs originalFileDialogs;

    @Before
    public void setUp() {
        originalFileDialogs = UISupport.getFileDialogs();
    }

    @After
    public void tearDown() {
        UISupport.setFileDialogs(originalFileDialogs);
    }

    @Test
    public void savedJsonMatchesTextAreaContentInUtf8() throws Exception {
        File file = tempFolder.newFile("response.json");
        XFileDialogs fileDialogs = mock(XFileDialogs.class);
        when(fileDialogs.saveAs(any(), anyString(), anyString(), anyString(), any())).thenReturn(file);
        UISupport.setFileDialogs(fileDialogs);

        RSyntaxTextArea textArea = new RSyntaxTextArea();
        textArea.setText(JSON);
        new JsonResponseView.SaveJsonTextAreaAction(textArea, "Save").actionPerformed(null);

        assertEquals(JSON, new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
    }
}
