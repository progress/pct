/**
 * Copyright 2005-2026 Progress Software Corporation
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 *
 */
package com.phenix.pct.test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;

import org.testng.annotations.Test;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import com.phenix.pct.DLCVersion;

/**
 * Test JsonDocumentation task
 * 
 * @author <a href="mailto:g.querret+PCT@gmail.com">Gilles QUERRET</a>
 */
public class JsonDocumentationTest extends BuildFileTestNg {
    private static final String CLASSNAME = "className";
    private static final String CONSTRUCTORS = "constructors";
    private static final String PROPERTIES = "properties";
    private static final String COMMENTS = "comments";
    private static final String DEPRECATED = "deprecated";
    private static final String SINCE = "since";
    private static final String MESSAGE = "message";

    @Test(groups = {"v11", "win"})
    public void test1() {
        configureProject("JsonDocumentation/test1/build.xml");
        executeTarget("test");

        File f1 = new File("JsonDocumentation/test1/doc/out.json");
        assertTrue(f1.exists());
        Gson gson = new Gson();
        try (Reader r = new FileReader(f1); JsonReader reader = new JsonReader(r)) {
            JsonArray array = gson.fromJson(reader, JsonArray.class);
            assertEquals(array.size(), 9);
            JsonObject xClass = findObject(array, CLASSNAME, "eu.rssw.pct.X");
            JsonObject event = findObject(xClass.getAsJsonArray("events"), "name", "isSomething");
            assertEquals(event.get("returnType").getAsString(), "V");
            assertEquals(event.get("modifier").getAsString(), "public");
            assertEquals(event.getAsJsonArray("parameters").size(), 1);

            JsonArray datasets = xClass.getAsJsonArray("datasets");
            JsonObject dataset = findObject(datasets, "name", "ds1");
            assertEquals(dataset.getAsJsonArray("buffers").get(0).getAsString(), "tt1");
            assertTrue(dataset.has("dataRelations"));

            JsonArray properties = xClass.getAsJsonArray(PROPERTIES);
            JsonObject staticProperty = findObject(properties, "name", "foo5");
            assertTrue(staticProperty.get("static").getAsBoolean());
            assertFalse(staticProperty.get("abstract").getAsBoolean());
            JsonObject extentProperty = findObject(properties, "name", "foo6");
            assertEquals(extentProperty.get("extent").getAsInt(), 3);
            JsonObject accessorsProperty = findObject(properties, "name", "foo1");
            assertEquals(accessorsProperty.get("getModifier").getAsString(), "public");
            assertEquals(accessorsProperty.get("setModifier").getAsString(), "private");
            JsonObject getterOnlyProperty = findObject(properties, "name", "foo4");
            assertEquals(getterOnlyProperty.get("getModifier").getAsString(), "public");
            assertTrue(getterOnlyProperty.get("setModifier").isJsonNull());

            JsonObject yClass = findObject(array, CLASSNAME, "eu.rssw.pct.AbstractPropertyClass");
            JsonObject abstractProperty =
                    findObject(yClass.getAsJsonArray(PROPERTIES), "name", "abstractProperty");
            assertTrue(abstractProperty.get("abstract").getAsBoolean());

            JsonObject testClass = findObject(array, CLASSNAME, "eu.rssw.pct.TestClass");
            JsonObject finalMethod = findObject(testClass.getAsJsonArray("methods"), "name",
                    "DoSomething");
            assertTrue(finalMethod.get("final").getAsBoolean());
        } catch (IOException caught) {
            fail("Unable to read out.json", caught);
        }

        File f2 = new File("JsonDocumentation/test1/doc2/out.json");
        assertTrue(f2.exists());
        Gson gson2 = new Gson();
        try (Reader r = new FileReader(f2); JsonReader reader = new JsonReader(r)) {
            JsonArray array = gson2.fromJson(reader, JsonArray.class);
            assertEquals(array.size(), 9);
        } catch (IOException caught) {
            fail("Unable to read out.json", caught);
        }
    }

    @Test(groups = {"v11"})
    public void test2() {
        configureProject("JsonDocumentation/test2/build.xml");
        executeTarget("test");

        File f1 = new File("JsonDocumentation/test2/doc/out.json");
        assertTrue(f1.exists());
        Gson gson = new Gson();
        try (Reader r = new FileReader(f1); JsonReader reader = new JsonReader(r)) {
            JsonArray array = gson.fromJson(reader, JsonArray.class);
            assertEquals(array.size(), 3);
            JsonObject firstObj = gson.fromJson(array.get(0), JsonObject.class);
            assertEquals(firstObj.get(CLASSNAME).getAsString(), "base.class");
            assertEquals(firstObj.getAsJsonArray(COMMENTS).size(), 16);
            JsonObject secondObj = gson.fromJson(array.get(1), JsonObject.class);
            assertEquals(secondObj.get(CLASSNAME).getAsString(), "test");
            JsonArray props = secondObj.getAsJsonArray(PROPERTIES);
            JsonObject firstProp = props.get(0).getAsJsonObject();
            assertEquals(firstProp.get("name").getAsString(), "Entity");
            JsonArray comments = firstProp.getAsJsonArray(COMMENTS);
            assertEquals(comments.get(0).getAsString(), "Object containing the message body/entity. The object can be of any type,");
            assertEquals(comments.get(4).getAsString(), "the formatted, strongly-typed version");
        } catch (IOException caught) {
            fail("Unable to read out.json", caught);
        }
    }

    @Test(groups = {"v11"})
    public void test3() {
        configureProject("JsonDocumentation/test3/build.xml");
        executeTarget("test");

        File f1 = new File("JsonDocumentation/test3/doc/out.json");
        assertTrue(f1.exists());
        File f2 = new File("JsonDocumentation/test3/doc/out2.json");
        assertTrue(f2.exists());
        Gson gson = new Gson();
        try (Reader r = new FileReader(f1);
                JsonReader reader = new JsonReader(r);
                Reader r2 = new FileReader(f2);
                JsonReader reader2 = new JsonReader(r2)) {
            JsonArray array = gson.fromJson(reader, JsonArray.class);
            assertEquals(array.size(), 12);
            JsonArray array2 = gson.fromJson(reader2, JsonArray.class);
            assertEquals(array2.size(), 12);
            JsonArray constrComments = array.get(0).getAsJsonObject().getAsJsonArray(CONSTRUCTORS)
                    .get(0).getAsJsonObject().getAsJsonArray(COMMENTS);
            assertNull(constrComments);
            JsonArray constrComments2 = array2.get(0).getAsJsonObject().getAsJsonArray(CONSTRUCTORS)
                    .get(0).getAsJsonObject().getAsJsonArray(COMMENTS);
            assertEquals(constrComments2.size(), 5);
        } catch (IOException caught) {
            fail("Unable to read out.json", caught);
        }

    }

    @Test(groups = {"v12"})
    public void test4() {
        // Only work with 12.8+
        DLCVersion version = DLCVersion.getObject(new File(System.getProperty("DLC")));
        if ((version.getMajorVersion() == 12) && (version.getMinorVersion() <= 7))
            return;

        configureProject("JsonDocumentation/test4/build.xml");
        executeTarget("test");

        File f1 = new File("JsonDocumentation/test4/doc/out.json");
        assertTrue(f1.exists());
        Gson gson = new Gson();
        try (Reader r = new FileReader(f1); JsonReader reader = new JsonReader(r)) {
            JsonArray array = gson.fromJson(reader, JsonArray.class);
            assertEquals(array.size(), 2);

            JsonObject firstObj = gson.fromJson(array.get(0), JsonObject.class);
            assertEquals(firstObj.get(CLASSNAME).getAsString(), "rssw.TestGenerics");
            JsonArray methods = firstObj.getAsJsonArray("methods");
            JsonObject firstMethod = methods.get(0).getAsJsonObject();
            assertEquals(firstMethod.get("name").getAsString(), "foobar");
            assertEquals(firstMethod.get("returnType").getAsString(),
                    "Progress.Collections.List<Progress.Lang.Object>");
            assertEquals(firstMethod.get("signature").getAsString(),
                    "foobar(IZProgress.Collections.List<Progress.Lang.Object>)U");
            JsonArray props = firstObj.getAsJsonArray(PROPERTIES);
            JsonObject firstProp = props.get(0).getAsJsonObject();
            assertEquals(firstProp.get("name").getAsString(), "mBackingHashMap");
            assertEquals(firstProp.get("type").getAsString(),
                    "Progress.Collections.HashMap<Progress.Lang.Object,Progress.Lang.Object>");
            assertEquals(firstProp.getAsJsonArray(COMMENTS).get(0).getAsString(),
                    "Variable documentation 1");
            JsonObject secondProp = props.get(1).getAsJsonObject();
            assertEquals(secondProp.get("name").getAsString(), "localInt");
            assertEquals(secondProp.get("type").getAsString(), "I");
            assertEquals(secondProp.getAsJsonArray(COMMENTS).get(0).getAsString(),
                    "Variable documentation 2");

            JsonObject secondObj = gson.fromJson(array.get(1), JsonObject.class);
            assertEquals(secondObj.get(CLASSNAME).getAsString(), "rssw.X");
            JsonObject prop1 = secondObj.getAsJsonArray(PROPERTIES).get(0).getAsJsonObject();
            assertEquals(prop1.get(DEPRECATED).getAsJsonObject().get(MESSAGE).getAsString(), "");
            JsonObject prop2 = secondObj.getAsJsonArray(PROPERTIES).get(1).getAsJsonObject();
            assertFalse(prop2.has(DEPRECATED));

            JsonObject constr1 = secondObj.getAsJsonArray(CONSTRUCTORS).get(0).getAsJsonObject();
            assertEquals(constr1.get(DEPRECATED).getAsJsonObject().get(SINCE).getAsString(), "1.0");
            assertEquals(constr1.get(DEPRECATED).getAsJsonObject().get(MESSAGE).getAsString(), "");
            JsonObject constr2 = secondObj.getAsJsonArray(CONSTRUCTORS).get(1).getAsJsonObject();
            assertEquals(constr2.get(DEPRECATED).getAsJsonObject().get(SINCE).getAsString(), "1.0");
            assertEquals(constr2.get(DEPRECATED).getAsJsonObject().get(MESSAGE).getAsString(), "xxxx");

            JsonArray methods2 = secondObj.getAsJsonArray("methods");
            JsonObject firstMethod2 = methods2.get(0).getAsJsonObject();
            assertFalse(firstMethod2.get(DEPRECATED).getAsJsonObject().has(SINCE));
            assertEquals(firstMethod2.get(DEPRECATED).getAsJsonObject().get(MESSAGE).getAsString(), "yyyy");
        } catch (IOException caught) {
            fail("Unable to read out.json", caught);
        }
    }

    private JsonObject findObject(JsonArray array, String field, String value) {
        for (int i = 0; i < array.size(); i++) {
            JsonObject object = array.get(i).getAsJsonObject();
            if (object.has(field) && value.equals(object.get(field).getAsString()))
                return object;
        }
        fail("Unable to find object with " + field + "=" + value);
        return null;
    }
}
