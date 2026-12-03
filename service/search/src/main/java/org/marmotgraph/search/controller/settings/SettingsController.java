/*
 * Copyright 2018 - 2021 Swiss Federal Institute of Technology Lausanne (EPFL)
 * Copyright 2021 - 2024 EBRAINS AISBL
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
 *
 *  This open source software code was developed in part or in whole in the
 *  Human Brain Project, funded from the European Union's Horizon 2020
 *  Framework Programme for Research and Innovation under
 *  Specific Grant Agreements No. 720270, No. 785907, and No. 945539
 *  (Human Brain Project SGA1, SGA2 and SGA3).
 */

package org.marmotgraph.search.controller.settings;

import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.marmotgraph.search.common.controller.translation.models.TranslatorModel;
import org.marmotgraph.search.common.model.target.FieldInfo;
import org.marmotgraph.search.common.model.target.MetaInfo;
import org.marmotgraph.search.common.utils.MetaModelUtils;
import org.marmotgraph.search.common.utils.TranslatorUtils;
import org.marmotgraph.search.controller.facets.FacetsController;
import org.marmotgraph.search.model.Facet;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

import static org.marmotgraph.search.utils.FacetsUtils.FACET_BOOKMARKS;

@AllArgsConstructor
@Component
public class SettingsController {

    private final MetaModelUtils utils;
    private final FacetsController facetsController;

    @Cacheable(value = "typeMappings", unless = "#result == null")
    public Map<String, Object> generateTypeMappings() {
        Map<String, Object> labels = new LinkedHashMap<>();
        for (TranslatorModel model : utils.getTranslatorModels()) {
            Class<?> targetModel = model.targetClass();
            labels.put(MetaModelUtils.getNameForClass(targetModel), generateTypeMappings(targetModel));
            //Also add inner models to the labels
            Arrays.stream(targetModel.getDeclaredClasses()).filter(c -> c.getAnnotation(MetaInfo.class) != null)
                    .forEachOrdered(innerClass -> labels.put(String.format("%s.%s", MetaModelUtils.getNameForClass(targetModel), MetaModelUtils.getNameForClass(innerClass)), generateTypeMappings(innerClass)));
        }
        return labels;
    }

    public Map<String, Object> generateTypeMappings(Class<?> clazz) {
        Map<String, Object> result = new LinkedHashMap<>();
        String type = MetaModelUtils.getNameForClass(clazz);
        result.put("name", type);
        List<MetaModelUtils.FieldWithGenericTypeInfo> allFields = utils.getAllFields(clazz);
        Map<String, Object> fields = new LinkedHashMap<>();
        result.put("fields", fields);
        allFields.forEach(f -> {
            try {
                handleField(f, fields);
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
        });
        return result;
    }

    private Map<String, Object> handleChildren(Type type) {
        Map<String, Object> properties = new LinkedHashMap<>();
        List<MetaModelUtils.FieldWithGenericTypeInfo> allFields = utils.getAllFields(type);
        allFields.forEach(field -> {
            try {
                handleField(field, properties);
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
        });
        return properties;
    }
    
    private void handleField(MetaModelUtils.FieldWithGenericTypeInfo f, Map<String, Object> fields) throws ClassNotFoundException {
        Field field = f.field();
        FieldInfo info = field.getAnnotation(FieldInfo.class);

        if (info != null && info.visible()) {
            Map<String, Object> propertyDefinition = new LinkedHashMap<>();
            fields.put(utils.getPropertyName(field), propertyDefinition);
            if (info.aggregate() != FieldInfo.Aggregate.UNDEFINED) {
                propertyDefinition.put("aggregate", info.aggregate().name().toLowerCase());
            }
            if (StringUtils.isNotBlank(info.hint())) {
                propertyDefinition.put("hint", info.hint());
            }
            if (StringUtils.isNotBlank(info.icon())) {
                propertyDefinition.put("icon", info.icon());
            }
            switch (info.fieldType()){
                case CITATION:
                    propertyDefinition.put("isCitation", true);
                    break;
                case FILE_PREVIEW:
                    propertyDefinition.put("isFilePreview", true);
                    break;
                case IFRAME:
                    propertyDefinition.put("isIframe", true);
                    break;
                case GROUPED_LINKS:
                    propertyDefinition.put("isGroupedLinks", true);
                    break;
                case HIERARCHICAL:
                    propertyDefinition.put("isHierarchical", true);
                    break;
                case HIERARCHICAL_FILES:
                    propertyDefinition.put("isHierarchicalFiles", true);
                    break;
                case HIERARCHICAL_FILES_ASYNC:
                    propertyDefinition.put("isHierarchicalFiles", true);
                    propertyDefinition.put("isAsync", true);
                    break;
                case TABLE:
                    propertyDefinition.put("isTable", true);
                    break;
                case MERMAID:
                    propertyDefinition.put("isMermaid", true);
                    break;
                case MARKDOWN:
                    propertyDefinition.put("isMarkdown", true);
                    break;
                default:
                    break;
            }
            if (StringUtils.isNotBlank(info.label())) {
                propertyDefinition.put("label", info.label());
            }
            if (info.labelHidden()) {
                propertyDefinition.put("hideLabel", true);
            }
            if (StringUtils.isNotBlank(info.layout())) {
                propertyDefinition.put("layout", info.layout());
            }
            if (StringUtils.isNotBlank(info.group())) {
                propertyDefinition.put("group", info.group());
            }
            if (StringUtils.isNotBlank(info.linkIcon())) {
                propertyDefinition.put("linkIcon", info.linkIcon());
            }
            if (info.order() != 0) {
                propertyDefinition.put("order", info.order());
            }
            if (info.overviewMaxDisplay() != 0) {
                propertyDefinition.put("overviewMaxDisplay", info.overviewMaxDisplay());
            }
            if (StringUtils.isNotBlank(info.separator())) {
                propertyDefinition.put("separator", info.separator());
            }
            if (StringUtils.isNotBlank(info.tagIcon())) {
                propertyDefinition.put("tagIcon", info.tagIcon());
            }
            if (info.termsOfUse()) {
                propertyDefinition.put("showTermsOfUse", true);
            }
            if (info.type() != FieldInfo.Type.UNDEFINED) {
                propertyDefinition.put("type", info.type().name().toLowerCase());
            }
            Type topTypeToHandle = f.genericType() != null ? f.genericType() : MetaModelUtils.getTopTypeToHandle(field.getGenericType());
            Map<String, Object> children = handleChildren(topTypeToHandle);
            propertyDefinition.putAll(children);
        }
    }

    @Cacheable(value = "categories", unless = "#result == null")
    public List<Object> generateCategories() {
        Map<Integer, Object> categories = new LinkedHashMap<>();
        categories.put(0, generateCategory("", "All", false, true));
        for (TranslatorModel model : utils.getTranslatorModels()) {
            Class<?> targetModel = model.targetClass();
            Map<String, Object> type = generateCategory(targetModel, MetaModelUtils.getNameForClass(targetModel), true, false);
            if (type != null) {
                categories.put(categories.size(), type);
            }
            //Also add inner models to the types
            Arrays.stream(targetModel.getDeclaredClasses()).filter(c -> c.getAnnotation(MetaInfo.class) != null)
                    .forEachOrdered(innerClass -> {
                        Map<String, Object> innerType = generateCategory(innerClass, String.format("%s.%s", MetaModelUtils.getNameForClass(targetModel), MetaModelUtils.getNameForClass(innerClass)), false, false);
                        if (innerType != null) {
                            categories.put(categories.size() + 1, innerType);
                        }
                    });
        }
        categories.put(categories.size(), generateOthers());
        ArrayList<Map.Entry<Integer, Object>> list = new ArrayList<>(categories.entrySet());
        return list.stream().sorted(new CategoryComparator()).map(Map.Entry::getValue).collect(Collectors.toList());
    }

    private static class CategoryComparator implements Comparator<Map.Entry<Integer, Object>> {
        @Override
        public int compare(Map.Entry<Integer, Object> a, Map.Entry<Integer, Object> b) {
            return a.getKey().compareTo(b.getKey());
        }
    }


    public Map<String, Object> generateCategory(Class<?> clazz, String label, boolean includeBookmarkFacet, boolean defaultSelection) {
        MetaInfo metaInfo = clazz.getAnnotation(MetaInfo.class);
        if (metaInfo == null || !metaInfo.searchable()) {
            return null;
        }
        String type = MetaModelUtils.getNameForClass(clazz);
        return generateCategory(type, label, includeBookmarkFacet, defaultSelection);
    }

    public Map<String, Object> generateOthers() {
        Map<String, Object> others = generateCategory(TranslatorUtils.OTHERS_CATEGORY, TranslatorUtils.OTHERS_CATEGORY, false, false);
        others.put("facets", Collections.singletonList(FacetsController.TYPE_FACET.toSettingsMap()));
        return others;
    }


    public Map<String, Object> generateCategory(String type, String label, boolean includeBookmarkFacet, boolean defaultSelection) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("type", type);
        result.put("label", label);
        List<Object> facets = listFacets(type);
        if (includeBookmarkFacet) {
            Map<String, Object> bookmarksFacet = Map.of(
                    "name", FACET_BOOKMARKS,
                    "label", "Bookmarks",
                    "subLabel", "Only bookmarks",
                    "type", "exists",
                    "authenticationRequired", true
            );
            facets.addFirst(bookmarksFacet);
        }
        result.put("facets", facets);
        List<Map<String, String>> sortFields = new ArrayList<>();
        result.put("sortFields", sortFields);
        if (defaultSelection) {
            result.put("defaultSelection", true);
        }
        return result;
    }


    private List<Object> listFacets(String type) {
        List<Facet> facets = facetsController.getFacets(type);
        List<Object> result = new ArrayList<>();
        facets.forEach(f -> {
            Map<String, Object> facet = new LinkedHashMap<>();
            result.add(facet);
            facet.put("name", f.getName());
            if (StringUtils.isNotBlank(f.getLabel())) {
                facet.put("label", f.getLabel());
            }
            if (StringUtils.isNotBlank(f.getType().name())) {
                facet.put("type", f.getType().name().toLowerCase());
            }
            if (f.getIsFilterable() != null && f.getIsFilterable()) {
                facet.put("isFilterable", true);
            }
            if (f.getIsHierarchical() != null && f.getIsHierarchical()) {
                facet.put("isHierarchical", true);
            }
        });
        return result;
    }
}
