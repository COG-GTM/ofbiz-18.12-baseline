/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.ofbiz.base.util.collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Locale;
import java.util.Properties;

import org.apache.ofbiz.base.util.UtilProperties.UtilResourceBundle;
import org.junit.Test;

public class ResourceBundleMapWrapperTests {

    private static UtilResourceBundle bundle(UtilResourceBundle parent, String... keyValues) {
        Properties props = new Properties();
        for (int i = 0; i < keyValues.length; i += 2) {
            props.setProperty(keyValues[i], keyValues[i + 1]);
        }
        return new UtilResourceBundle(props, Locale.ENGLISH, parent);
    }

    @Test
    public void internalWrapperContainsKeyChecksParentBundles() {
        UtilResourceBundle parent = bundle(null, "ParentLabel", "parent");
        ResourceBundleMapWrapper.InternalRbmWrapper wrapper =
                new ResourceBundleMapWrapper.InternalRbmWrapper(bundle(parent, "ChildLabel", "child"));
        assertTrue(wrapper.containsKey("ChildLabel"));
        assertTrue(wrapper.containsKey("ParentLabel"));
        assertFalse(wrapper.containsKey("MissingLabel"));
        assertFalse(wrapper.containsKey(null));
    }

    @Test
    public void stackedLookupFallsThroughMissingBundles() {
        ResourceBundleMapWrapper labels = new ResourceBundleMapWrapper(bundle(null, "FirstLabel", "first"));
        labels.addBottomResourceBundle(bundle(null, "CommonNA", "N/A"));
        assertTrue(labels.containsKey("CommonNA"));
        assertEquals("N/A", labels.get("CommonNA"));
        assertEquals("first", labels.get("FirstLabel"));
        assertFalse(labels.containsKey("MissingLabel"));
        assertEquals("MissingLabel", labels.get("MissingLabel"));
    }
}
