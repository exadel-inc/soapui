package com.smartbear.swagger;

import com.eviware.soapui.impl.rest.support.RestParamsPropertyHolder.ParameterStyle;
import io.swagger.models.parameters.BodyParameter;
import io.swagger.models.parameters.FormParameter;
import io.swagger.models.parameters.HeaderParameter;
import io.swagger.models.parameters.PathParameter;
import io.swagger.models.parameters.QueryParameter;
import io.swagger.models.parameters.RefParameter;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class Swagger2ImporterTest {

    private final Swagger2Importer importer = new Swagger2Importer("application/json");

    @Test
    public void parameterWithoutLocationDefaultsToQuery() {
        RefParameter parameter = new RefParameter("#/parameters/unresolved");
        assertNull(parameter.getIn());

        assertEquals(ParameterStyle.QUERY, importer.getParameterStyle(parameter));
    }

    @Test
    public void parameterLocationIsMappedToStyle() {
        assertEquals(ParameterStyle.QUERY, importer.getParameterStyle(new QueryParameter()));
        assertEquals(ParameterStyle.HEADER, importer.getParameterStyle(new HeaderParameter()));
        assertEquals(ParameterStyle.TEMPLATE, importer.getParameterStyle(new PathParameter()));
        assertEquals(ParameterStyle.QUERY, importer.getParameterStyle(new FormParameter()));
        assertNull(importer.getParameterStyle(new BodyParameter()));
    }
}
