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

package com.eviware.soapui;

import com.eviware.soapui.model.settings.Settings;
import com.eviware.soapui.settings.SecuritySettings;
import org.apache.commons.io.FileUtils;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.charset.StandardCharsets;

import static org.hamcrest.core.Is.is;
import static org.junit.Assert.assertThat;

public class DefaultSoapUICoreTest {
    private static final String SETTINGS_PASSWORD = "secret";
    private static final String SETTING_KEY = "DefaultSoapUICoreTest@value";
    private static final String ASCII_TEXT = "Plain ASCII value 123";
    private static final String NON_ASCII_TEXT = "Caf\u00e9 \u00e7\u00e0 \u00fc\u00df \u20ac \u4e2d\u6587";

    @BeforeClass
    public static void initGlobalSoapUICore() {
        // initSettings touches HttpClientSupport, whose static initialiser needs a global core in place
        SoapUI.getSettings();
    }

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void encryptedSettingsPreserveAsciiTextAfterSaveAndLoad() throws Exception {
        assertThat(saveEncryptedAndReloadSetting(ASCII_TEXT), is(ASCII_TEXT));
    }

    @Test
    public void encryptedSettingsPreserveNonAsciiTextAfterSaveAndLoad() throws Exception {
        assertThat(saveEncryptedAndReloadSetting(NON_ASCII_TEXT), is(NON_ASCII_TEXT));
    }

    private String saveEncryptedAndReloadSetting(String value) throws Exception {
        File settingsFile = temporaryFolder.newFile("soapui-settings.xml");

        DefaultSoapUICore core = new DefaultSoapUICore(true, SETTINGS_PASSWORD);
        core.initLog();
        Settings settings = core.initSettings(settingsFile.getAbsolutePath());
        settings.setString(SecuritySettings.SHADOW_PASSWORD, SETTINGS_PASSWORD);
        settings.setString(SETTING_KEY, value);
        core.saveSettings();
        assertThat(FileUtils.readFileToString(settingsFile, StandardCharsets.UTF_8).contains(value), is(false));

        return new DefaultSoapUICore(true, SETTINGS_PASSWORD)
                .initSettings(settingsFile.getAbsolutePath())
                .getString(SETTING_KEY, null);
    }
}
