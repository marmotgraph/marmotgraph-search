/*
 * Copyright 2024 - 2026 ETH Zurich
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0.
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *   limitations under the License.
 */

package org.marmotgraph.search.controller.settings;

import org.junit.jupiter.api.Test;
import org.marmotgraph.search.common.model.target.FieldInfo;
import org.marmotgraph.search.common.model.target.TargetExternalReference;
import org.marmotgraph.search.common.utils.MetaModelUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;

class SettingsControllerTest {

    @SuppressWarnings("unused")
    private static class ModelWithIframe {
        @FieldInfo(label = "Viewer", fieldType = FieldInfo.FieldType.IFRAME)
        private TargetExternalReference viewer;

        @FieldInfo(label = "Data descriptor", fieldType = FieldInfo.FieldType.FILE_PREVIEW)
        private TargetExternalReference dataDescriptor;
    }

    @Test
    @SuppressWarnings("unchecked")
    void iframeFieldTypeIsExposedInTypeMappings() {
        SettingsController settingsController = new SettingsController(mock(MetaModelUtils.class, CALLS_REAL_METHODS), null);

        Map<String, Object> fields = (Map<String, Object>) settingsController.generateTypeMappings(ModelWithIframe.class).get("fields");

        Map<String, Object> viewer = (Map<String, Object>) fields.get("viewer");
        assertEquals(true, viewer.get("isIframe"));
        assertEquals("Viewer", viewer.get("label"));
        assertFalse(viewer.containsKey("isFilePreview"));

        Map<String, Object> dataDescriptor = (Map<String, Object>) fields.get("dataDescriptor");
        assertEquals(true, dataDescriptor.get("isFilePreview"));
        assertFalse(dataDescriptor.containsKey("isIframe"));
    }
}
